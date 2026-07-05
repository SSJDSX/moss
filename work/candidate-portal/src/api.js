import axios from 'axios';
import { ElMessage } from 'element-plus';

const TOKEN_KEY = 'candidate_portal_token';
const AUTH_FAILURE_MESSAGE =
  /login expired|token replaced|missing authorization token|invalid or expired token|access denied:|unauthorized|登录失效|登录过期|令牌失效/i;
const FORBIDDEN_MESSAGE =
  /permission denied|forbidden|no permission|无权|越权|禁止访问/i;

let authFailureHandler = null;
let authFailurePending = false;

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || '';
}

export function saveToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY);
}

export function setAuthFailureHandler(handler) {
  authFailureHandler = typeof handler === 'function' ? handler : null;
}

export const api = axios.create({
  baseURL: '/api',
  timeout: 20000,
});

api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

function isAuthFailure(status, payload, fallbackMessage = '') {
  const code = Number(payload?.code);
  const message = String(payload?.msg || payload?.message || fallbackMessage || '');
  return status === 401
    || ((status === 403 || code === 401 || code === 403) && AUTH_FAILURE_MESSAGE.test(message));
}

function isForbiddenFailure(status, payload, fallbackMessage = '') {
  const code = Number(payload?.code);
  const message = String(payload?.msg || payload?.message || fallbackMessage || '');
  return status === 403
    || code === 403
    || FORBIDDEN_MESSAGE.test(message);
}

function handleAuthFailure(error, payload, status) {
  error.__handled = true;
  error.__authExpired = true;
  error.httpStatus = status;
  error.businessCode = payload?.code;
  if (!authFailurePending && authFailureHandler) {
    authFailurePending = true;
    try {
      authFailureHandler({
        message: payload?.msg || payload?.message || error.message || '登录状态已失效，请重新登录',
        status,
        code: payload?.code,
      });
    } finally {
      setTimeout(() => {
        authFailurePending = false;
      }, 0);
    }
  }
}

function handleForbiddenFailure(error, payload, status) {
  error.__handled = true;
  error.httpStatus = status;
  error.businessCode = payload?.code;
  error.message = '';
  ElMessage.error('当前账号无权执行该操作。(Error: 403)');
}

function handleServerFailure(error, payload, status) {
  error.__handled = true;
  error.httpStatus = status;
  error.businessCode = payload?.code;
  error.message = '';
  ElMessage.error('服务开小差了，请稍后重试或联系管理员。(Error: 500)');
}

function handleNetworkFailure(error) {
  error.__handled = true;
  error.message = '';
  ElMessage.error('网络连接异常，请检查本地前后端服务是否正常运行。');
}

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error?.response?.status;
    const payload = error?.response?.data;
    const message = payload?.msg || payload?.message || error?.message || '';

    if (isAuthFailure(status, payload, message)) {
      handleAuthFailure(error, payload, status);
      error.message = '';
      return Promise.reject(error);
    }

    if (isForbiddenFailure(status, payload, message)) {
      handleForbiddenFailure(error, payload, status);
      return Promise.reject(error);
    }

    if (status === 500 || Number(payload?.code) === 500) {
      handleServerFailure(error, payload, status);
      return Promise.reject(error);
    }

    if (!error?.response) {
      handleNetworkFailure(error);
    }

    return Promise.reject(error);
  },
);

export async function request(config) {
  const response = await api(config);
  const body = response.data;
  if (!body || body.code !== 200) {
    const error = new Error(body?.msg || body?.message || '请求失败');
    error.businessCode = body?.code;
    error.httpStatus = response.status;
    if (isAuthFailure(response.status, body, error.message)) {
      handleAuthFailure(error, body, response.status);
      error.message = '';
    } else if (isForbiddenFailure(response.status, body, error.message)) {
      handleForbiddenFailure(error, body, response.status);
    } else if (response.status === 500 || Number(body?.code) === 500) {
      handleServerFailure(error, body, response.status);
    }
    throw error;
  }
  return body.data;
}
