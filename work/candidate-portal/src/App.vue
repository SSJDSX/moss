<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue';
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus';
import * as echarts from 'echarts';
import {
  Aim,
  Bell,
  Briefcase,
  CircleCheck,
  Connection,
  DataAnalysis,
  Files,
  Promotion,
  Search,
  SwitchButton,
} from '@element-plus/icons-vue';
import confetti from 'canvas-confetti';
import draggable from 'vuedraggable';
import { clearToken, getToken, request, saveToken, setAuthFailureHandler } from './api';

const loginFormRef = ref();
const registerFormRef = ref();
const resumeUploadRef = ref();
const copilotRadarRef = ref();
const dashboardFunnelRef = ref();
const dashboardCategoryRef = ref();
const dashboardTrendRef = ref();
const hrKanbanTopScrollRef = ref();
const hrKanbanContentScrollRef = ref();
const hrKanbanTopTrackWidth = ref(0);
const authMode = ref('login');
let copilotRadarChart = null;
let dashboardFunnelChart = null;
let dashboardCategoryChart = null;
let dashboardTrendChart = null;
let syncingHrKanbanScroll = false;

const state = reactive({
  token: getToken(),
  user: null,
  booting: false,
  loggingIn: false,
  registering: false,
  activeSpace: 'candidate',
  candidateTab: 'jobs',
  candidateHomeFeedTab: 'featured',
  adminTab: 'dashboard',
  adminTopNav: 'dashboard',
  loadingMap: {
    jobs: false,
    jobDetail: false,
    resumes: false,
    applications: false,
    recommendations: false,
    schedules: false,
    offers: false,
    onboarding: false,
    dashboard: false,
    adminJobs: false,
    kanban: false,
    resumePool: false,
    hc: false,
    talent: false,
    system: false,
    copilot: false,
    adminMutation: false,
    adminDetail: false,
  },
  keyword: '',
  selectedResumeId: null,
  candidateJobSplitView: false,
  candidateJobPage: 1,
  candidateJobPageSize: 12,
  candidateApplyingJobId: null,
  candidateJobs: [],
  candidateJobTotal: 0,
  activeCandidateJobId: null,
  activeCandidateJobDetail: null,
  resumeList: [],
  applicationList: [],
  applicationTotal: 0,
  recommendationList: [],
  scheduleList: [],
  scheduleTotal: 0,
  offerList: [],
  offerTotal: 0,
  onboardingListCandidate: [],
  onboardingTotalCandidate: 0,
  selectedApplicationId: null,
  selectedOfferId: null,
  selectedOnboardingOfferId: null,
  applicationTimelineVisible: false,
  applicationTimeline: [],
  offerDialogVisible: false,
  activeOfferDetail: null,
  onboardingDialogVisible: false,
  resumeMatchDialogVisible: false,
  resumeMatchResult: null,
  recommendationDrawerVisible: false,
  parsedResumeDialogVisible: false,
  adminJobPage: 1,
  adminJobPageSize: 10,
  adminJobs: [],
  adminJobTotal: 0,
  kanbanColumns: {
    APPLIED: [],
    SCREENING: [],
    INTERVIEW: [],
    OFFERED: [],
    REJECTED: [],
  },
  dashboard: {
    summary: null,
    conversion: null,
    funnel: [],
    interviewStats: null,
    aging: [],
    jobCategoryDistribution: [],
    applicationTrend: [],
    leaderboard: [],
    scoreDispersion: [],
    offerRanking: [],
    offerQuality: null,
  },
  resumePoolPage: 1,
  resumePoolPageSize: 10,
  resumePool: [],
  resumePoolTotal: 0,
  hcPage: 1,
  hcPageSize: 10,
  hcList: [],
  hcTotal: 0,
  hcViewMode: 'ALL',
  talentPage: 1,
  talentPageSize: 10,
  talentList: [],
  talentTotal: 0,
  systemDictList: [],
  departmentList: [],
  departmentTree: [],
  adminSchedulePage: 1,
  adminSchedulePageSize: 10,
  adminScheduleList: [],
  adminScheduleTotal: 0,
  adminOfferPage: 1,
  adminOfferPageSize: 10,
  adminOfferList: [],
  adminOfferTotal: 0,
  adminOnboardingPage: 1,
  adminOnboardingPageSize: 10,
  adminOnboardingList: [],
  adminOnboardingTotal: 0,
  adminSelectedJobId: null,
  adminSelectedApplicationId: null,
  adminSelectedScheduleId: null,
  adminSelectedOfferId: null,
  adminSelectedOnboardingId: null,
  copilotData: null,
  interviewDetail: null,
  detailDialogVisible: false,
  detailDialogTitle: '',
  detailPayload: null,
  scheduleActionLoadingKey: '',
  kanbanMovingId: null,
  roleViewTooltip: '后端暂无角色视图接口',
});

const kanbanStatusOrder = ['APPLIED', 'SCREENING', 'INTERVIEW', 'OFFERED', 'REJECTED'];
const smartCalendarSlotTemplates = [
  { label: '09:00 - 10:00', startTime: '09:00:00', startHour: 9, endHour: 10 },
  { label: '10:30 - 11:30', startTime: '10:30:00', startHour: 10.5, endHour: 11.5 },
  { label: '14:00 - 15:00', startTime: '14:00:00', startHour: 14, endHour: 15 },
  { label: '15:30 - 16:30', startTime: '15:30:00', startHour: 15.5, endHour: 16.5 },
  { label: '19:00 - 20:00', startTime: '19:00:00', startHour: 19, endHour: 20 },
];

const loginForm = reactive({
  username: 'candidate_zhang',
  password: '123456',
});

const candidateFilters = reactive({
  city: '',
  jobCategory: '',
  salaryMin: null,
  salaryMax: null,
  salaryTag: '',
  skillTag: '',
  experienceTag: '',
});

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: '',
});

const onboardingForm = reactive({
  realName: '',
  phone: '',
  email: '',
  idCardNo: '',
  bankAccountName: '',
  bankAccountNo: '',
  bankName: '',
  emergencyContactName: '',
  emergencyContactPhone: '',
  educationProofUrl: '',
  identityCardFrontUrl: '',
  identityCardBackUrl: '',
  address: '',
  remark: '',
});

const onboardingUploadState = reactive({
  educationProofUrl: false,
  identityCardFrontUrl: false,
  identityCardBackUrl: false,
});

const scheduleCalendar = reactive({
  panelDate: new Date(),
  selectedDate: formatDateKey(new Date()),
  busySchedules: [],
  loading: false,
});

const scheduleConfirmForm = reactive({
  accept: 1,
  reason: '',
});

const offerConfirmForm = reactive({
  accept: 1,
  remark: '',
});

const adminFilters = reactive({
  jobKeyword: '',
  jobStatus: '',
  jobUrgentOnly: false,
  resumeKeyword: '',
  resumeSkill: '',
  resumeEducation: '',
  resumeCompany: '',
  hcStatus: '',
  talentStatus: '',
  blacklistOnly: false,
  scheduleStatus: '',
  offerStatus: '',
  onboardingStatus: '',
  dictType: 'education_level',
});

const adminForms = reactive({
  job: {
    id: null,
    title: '',
    companyName: '',
    city: '',
    jobCategory: '',
    salaryMin: null,
    salaryMax: null,
    experienceRequirement: '',
    educationRequirement: '',
    description: '',
    requiredSkills: '',
    status: 'OPEN',
    urgentFlag: 0,
  },
  hc: {
    editId: null,
    deptId: null,
    jobTitle: '',
    levelName: '',
    headcount: 1,
    budgetMin: null,
    budgetMax: null,
    urgency: 'MEDIUM',
    reason: '',
    managerApproverUserId: null,
    hrbpApproverUserId: null,
    remark: '',
  },
  schedule: {
    editId: null,
    applicationId: null,
    interviewerUserId: null,
    scheduledTime: '',
    durationMinutes: 60,
    meetingType: 'ONLINE',
    meetingLink: '',
    meetingAddress: '',
    remark: '',
  },
  evaluation: {
    applicationId: null,
    technicalScore: null,
    communicationScore: null,
    potentialScore: null,
    riskNotes: '',
    overallComment: '',
  },
  offer: {
    applicationId: null,
    offerTitle: '',
    offerContent: '',
    salaryMonthly: null,
    expectedOnboardDate: '',
    remark: '',
  },
  talent: {
    candidateUserId: null,
    resumeId: null,
    ownerUserId: null,
    source: 'MANUAL',
    poolStatus: 'RESERVE',
    tags: '',
    remark: '',
  },
  dict: {
    id: null,
    dictType: 'education_level',
    dictCode: '',
    dictLabel: '',
    sortNo: 0,
    enabled: 1,
    remark: '',
  },
  department: {
    id: null,
    parentId: 0,
    name: '',
    managerUserId: null,
    sortNo: 0,
  },
});

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
};

const registerRules = {
  username: [{ required: true, message: '请输入注册用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入登录密码', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'));
          return;
        }
        callback();
      },
      trigger: 'blur',
    },
  ],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }],
};

const roleViewOptions = ['系统管理员', 'HRBP', '部门主管', '技术面试官'];

const salaryTags = [
  { label: '6K-10K', min: 6000, max: 10000 },
  { label: '10K-15K', min: 10000, max: 15000 },
  { label: '15K-25K', min: 15000, max: 25000 },
  { label: '25K+', min: 25000, max: null },
];
const cityOptions = ['上海', '北京', '深圳', '广州', '杭州', '成都'];
const jobCategoryOptions = ['后端开发', '前端开发', 'AI工程', '数据分析', '产品经理', '运维/测试'];
const experienceTags = ['经验不限', '1年以内', '1-3年', '3-5年', '5年以上'];
const recommendationLimit = 3;

const applicationStatusMap = {
  APPLIED: '已投递',
  SCREENING: 'HR 已阅',
  INTERVIEW: '安排面试',
  OFFERED: '已发 Offer',
  REJECTED: '淘汰退回',
};

const scheduleStatusMap = {
  PENDING: '待确认',
  CONFIRMED: '已确认',
  CANCELLED: '已取消',
  COMPLETED: '已完成',
};

const offerStatusMap = {
  DRAFT: '草稿',
  PENDING_APPROVAL: '待审批',
  APPROVED: '已审批',
  REJECTED: '已驳回',
  CANDIDATE_PENDING: '候选人待确认',
  CANDIDATE_ACCEPTED: '候选人已接受',
  CANDIDATE_DECLINED: '候选人已拒绝',
  CANCELLED: '已取消',
};

const onboardingStatusMap = {
  PENDING_SUBMISSION: '待填写',
  SUBMITTED: '已提交',
  VERIFIED: '已通过',
  REJECTED: '已驳回',
};

const hcStatusMap = {
  DRAFT: '草稿',
  PENDING_MANAGER: '待主管审批',
  PENDING_HRBP: '待 HRBP 审批',
  APPROVED: '已批准',
  REJECTED: '已驳回',
  CANCELLED: '已取消',
};

const talentStatusMap = {
  ACTIVE: '激活',
  COMMUNICATING: '沟通中',
  RESERVE: '储备',
  BLACKLISTED: '黑名单',
};

const meetingTypeMap = {
  ONLINE: '线上',
  OFFLINE: '线下',
  PHONE: '电话',
};

const roleTypeMap = {
  1: '系统管理员',
  2: 'HRBP',
  3: '求职者',
  4: '部门主管',
  5: '求职者',
  6: '技术面试官',
};

const offerFieldLabelMap = {
  id: 'Offer ID',
  applicationId: '投递记录 ID',
  candidateUserId: '候选人 ID',
  jobPostId: '岗位 ID',
  hrUserId: 'HR 负责人 ID',
  status: 'Offer 状态',
  offerTitle: 'Offer 标题',
  offerContent: 'Offer 正文',
  salaryMonthly: '月薪（元）',
  expectedOnboardDate: '预计入职日期',
  approveUserId: '审批人 ID',
  approveTime: '审批时间',
  issueTime: '下发时间',
  candidateConfirmTime: '候选人确认时间',
  candidateRemark: '候选人反馈',
  remark: '备注',
  createTime: '创建时间',
  updateTime: '更新时间',
};

const isLoggedIn = computed(() => Boolean(state.token && state.user));
const currentRoleType = computed(() => Number(state.user?.roleType || 0));
const isAdmin = computed(() => currentRoleType.value === 1);
const isHrbp = computed(() => currentRoleType.value === 2);
const isDeptManager = computed(() => currentRoleType.value === 4);
const isInterviewer = computed(() => currentRoleType.value === 6);
const isHrRole = computed(() => [2, 4].includes(currentRoleType.value));
const canAccessAdminSpace = computed(() => [1, 2, 4, 6].includes(currentRoleType.value));
const isHrOrAdmin = computed(() => isAdmin.value || isHrRole.value);

const workspaceTabRegistry = {
  admin: ['dashboard', 'system'],
  hr: ['hc', 'jobs', 'resumes', 'kanban', 'interview', 'offer', 'talent'],
  interviewer: ['kanban', 'interview'],
};

const canShowDashboardTab = computed(() => isAdmin.value);
const canShowHcTab = computed(() => isHrRole.value);
const canCreateHcRequest = computed(() => [1, 4].includes(currentRoleType.value));
const canShowJobTab = computed(() => isHrRole.value);
const canShowResumeTab = computed(() => isHrRole.value);
const canShowKanbanTab = computed(() => isHrRole.value || isInterviewer.value);
const canShowInterviewTab = computed(() => isHrRole.value || isInterviewer.value);
const canShowOfferTab = computed(() => isHrRole.value);
const canShowTalentTab = computed(() => isHrRole.value);
const canShowSystemTab = computed(() => isAdmin.value);
const canApproveOffer = computed(() => isAdmin.value || isHrRole.value);
const canManageOfferLifecycle = computed(() => isHrRole.value);
const canOperateTalentPool = computed(() => isHrRole.value);
const canManageApplicationFlow = computed(() => isHrRole.value);
const canManageInterviewSchedule = computed(() => isHrRole.value);
const canUseInterviewCopilot = computed(() => isHrRole.value || isInterviewer.value);
const canSubmitInterviewEvaluation = computed(() => isHrRole.value || isInterviewer.value);
const canConfirmInterviewSchedule = computed(() => isInterviewer.value);
const allowedAdminTabs = computed(() => workspaceTabRegistry[state.activeSpace] || []);
const currentRoleLabel = computed(() => roleTypeMap[currentRoleType.value] || '未知角色');
const detailViewType = computed(() => resolveDetailViewType(state.detailPayload));

const filteredCandidateJobs = computed(() => {
  return state.candidateJobs;
});

const homepageCandidateJobs = computed(() => {
  const jobs = [...filteredCandidateJobs.value];
  if (state.candidateHomeFeedTab === 'latest') {
    return jobs.sort((a, b) => {
      const aTime = new Date(a?.updateTime || a?.createTime || 0).getTime();
      const bTime = new Date(b?.updateTime || b?.createTime || 0).getTime();
      return bTime - aTime;
    });
  }
  return jobs;
});

const topJobSkills = computed(() => {
  const bucket = new Map();
  for (const job of state.candidateJobs) {
    for (const item of String(job.requiredSkills || '').split(',')) {
      const key = item.trim();
      if (!key) continue;
      bucket.set(key, (bucket.get(key) || 0) + 1);
    }
  }
  return [...bucket.entries()]
    .sort((a, b) => b[1] - a[1])
    .slice(0, 8)
    .map(([name]) => name);
});

const candidateSummaryCards = computed(() => [
  { label: '岗位总量', value: state.candidateJobTotal, icon: Briefcase, tab: 'jobs' },
  { label: '我的简历', value: state.resumeList.length, icon: Files, tab: 'resumes' },
  { label: '我的投递', value: state.applicationTotal, icon: Promotion, tab: 'applications' },
  { label: '面试安排', value: state.scheduleTotal, icon: Bell, tab: 'schedule' },
  { label: 'Offer', value: state.offerTotal, icon: CircleCheck, tab: 'offer' },
]);

const adminSummaryCards = computed(() => {
  const summary = state.dashboard.summary || {};
  return [
    { label: '岗位总数', value: summary.jobPostCount ?? '-', icon: Briefcase, tab: 'dashboard' },
    { label: '简历总数', value: summary.resumeCount ?? '-', icon: Files, tab: 'dashboard' },
    { label: '投递总数', value: summary.applicationCount ?? '-', icon: Promotion, tab: 'dashboard' },
    { label: '面评总数', value: summary.interviewEvaluationCount ?? '-', icon: DataAnalysis, tab: 'dashboard' },
    { label: '系统字典', value: state.systemDictList.length || '-', icon: Aim, tab: 'system' },
  ];
});

const hrSummaryCards = computed(() => [
  { label: '待审 HC', value: state.hcTotal || 0, icon: Promotion, tab: 'hc' },
  { label: '在招职位', value: state.adminJobTotal || 0, icon: Briefcase, tab: 'jobs' },
  { label: '简历库候选人', value: state.resumePoolTotal || 0, icon: Files, tab: 'resumes' },
  { label: '待处理 Offer', value: state.adminOfferTotal || 0, icon: CircleCheck, tab: 'offer' },
  { label: '人才池记录', value: state.talentTotal || 0, icon: Aim, tab: 'talent' },
]);

const interviewerKanbanTotal = computed(() => kanbanStatusOrder.reduce((sum, status) => sum + (state.kanbanColumns?.[status]?.length || 0), 0));
const interviewerPendingCount = computed(() => state.adminScheduleList.filter((row) => normalizeStatus(row?.status) === 'PENDING').length);
const interviewerConfirmedCount = computed(() => state.adminScheduleList.filter((row) => normalizeStatus(row?.status) === 'CONFIRMED').length);
const interviewerCompletedCount = computed(() => state.adminScheduleList.filter((row) => normalizeStatus(row?.status) === 'COMPLETED').length);

const interviewerSummaryCards = computed(() => [
  { label: '待确认面试', value: interviewerPendingCount.value, icon: Bell, tab: 'interview' },
  { label: '已确认场次', value: interviewerConfirmedCount.value, icon: CircleCheck, tab: 'interview' },
  { label: '看板候选人', value: interviewerKanbanTotal.value, icon: Promotion, tab: 'kanban' },
  { label: '已完成面试', value: interviewerCompletedCount.value, icon: DataAnalysis, tab: 'interview' },
]);

const copilotRadarMetrics = computed(() => {
  const radar = state.copilotData?.radar;
  if (!radar) {
    return [];
  }
  return [
    { key: 'skillMatch', label: '技能匹配', value: Number(radar.skillMatch ?? 0) },
    { key: 'experienceMatch', label: '经验匹配', value: Number(radar.experienceMatch ?? 0) },
    { key: 'communicationRisk', label: '沟通风险', value: Number(radar.communicationRisk ?? 0) },
    { key: 'stabilityRisk', label: '稳定性风险', value: Number(radar.stabilityRisk ?? 0) },
    { key: 'learningAbility', label: '学习能力', value: Number(radar.learningAbility ?? 0) },
  ].map((item) => ({
    ...item,
    value: Number.isFinite(item.value) ? Math.max(0, Math.min(100, item.value)) : 0,
  }));
});

function setLoading(key, value) {
  state.loadingMap[key] = value;
}

function notifySuccess(message) {
  ElMessage.success({ message, grouping: true, showClose: true });
}

function notifyError(message) {
  if (!message) return;
  ElMessage.error({ message, grouping: true, showClose: true });
}

function notifyInfo(message) {
  ElMessage.info({ message, grouping: true, showClose: true });
}

function isBlank(value) {
  return value === null || value === undefined || String(value).trim() === '';
}

function isPositiveNumber(value) {
  return Number.isFinite(Number(value)) && Number(value) > 0;
}

function isScoreInRange(value) {
  return Number.isFinite(Number(value)) && Number(value) >= 0 && Number(value) <= 100;
}

async function runAdminMutation(task) {
  setLoading('adminMutation', true);
  try {
    return await task();
  } finally {
    setLoading('adminMutation', false);
  }
}

async function runAdminDetail(task) {
  setLoading('adminDetail', true);
  try {
    return await task();
  } finally {
    setLoading('adminDetail', false);
  }
}

function validateAdminJobForm() {
  if (isBlank(adminForms.job.title)) return notifyError('请输入职位名称'), false;
  if (isBlank(adminForms.job.companyName)) return notifyError('请输入公司名称'), false;
  if (isBlank(adminForms.job.city)) return notifyError('请输入工作城市'), false;
  if (isBlank(adminForms.job.jobCategory)) return notifyError('请输入职位类别'), false;
  if (!isPositiveNumber(adminForms.job.salaryMin)) return notifyError('请输入有效的最低薪资'), false;
  if (!isPositiveNumber(adminForms.job.salaryMax)) return notifyError('请输入有效的最高薪资'), false;
  if (Number(adminForms.job.salaryMin) > Number(adminForms.job.salaryMax)) return notifyError('最低薪资不能高于最高薪资'), false;
  if (isBlank(adminForms.job.description)) return notifyError('请输入职位描述'), false;
  return true;
}

function validateHcForm() {
  if (!isPositiveNumber(adminForms.hc.deptId)) return notifyError('请输入有效的部门 ID'), false;
  if (isBlank(adminForms.hc.jobTitle)) return notifyError('请输入岗位名称'), false;
  if (!isPositiveNumber(adminForms.hc.headcount)) return notifyError('编制人数必须大于 0'), false;
  if (!isPositiveNumber(adminForms.hc.budgetMin)) return notifyError('请输入有效的预算下限'), false;
  if (!isPositiveNumber(adminForms.hc.budgetMax)) return notifyError('请输入有效的预算上限'), false;
  if (Number(adminForms.hc.budgetMin) > Number(adminForms.hc.budgetMax)) return notifyError('预算下限不能高于预算上限'), false;
  if (isBlank(adminForms.hc.reason)) return notifyError('请输入申请原因'), false;
  return true;
}

function validateScheduleForm() {
  if (!isPositiveNumber(adminForms.schedule.applicationId)) return notifyError('请输入有效的投递记录 ID'), false;
  if (!isPositiveNumber(adminForms.schedule.interviewerUserId)) return notifyError('请输入有效的面试官 ID'), false;
  if (isBlank(adminForms.schedule.scheduledTime)) return notifyError('请先在智能日历中选择面试时间'), false;
  if (!isPositiveNumber(adminForms.schedule.durationMinutes)) return notifyError('请输入有效的面试时长'), false;
  if (adminForms.schedule.meetingType === 'ONLINE' && isBlank(adminForms.schedule.meetingLink)) return notifyError('线上面试需要填写会议链接'), false;
  if (adminForms.schedule.meetingType === 'OFFLINE' && isBlank(adminForms.schedule.meetingAddress)) return notifyError('线下面试需要填写会议地址'), false;
  return true;
}

function validateEvaluationForm() {
  if (!isPositiveNumber(adminForms.evaluation.applicationId)) return notifyError('请输入有效的投递记录 ID'), false;
  if (!isScoreInRange(adminForms.evaluation.technicalScore)) return notifyError('技术评分需在 0-100 之间'), false;
  if (!isScoreInRange(adminForms.evaluation.communicationScore)) return notifyError('沟通评分需在 0-100 之间'), false;
  if (!isScoreInRange(adminForms.evaluation.potentialScore)) return notifyError('潜力评分需在 0-100 之间'), false;
  if (isBlank(adminForms.evaluation.overallComment)) return notifyError('请填写总体评价'), false;
  return true;
}

function validateOfferForm() {
  if (!isPositiveNumber(adminForms.offer.applicationId)) return notifyError('请输入有效的投递记录 ID'), false;
  if (isBlank(adminForms.offer.offerTitle)) return notifyError('请输入 Offer 标题'), false;
  if (!isPositiveNumber(adminForms.offer.salaryMonthly)) return notifyError('请输入有效的月薪'), false;
  if (isBlank(adminForms.offer.expectedOnboardDate)) return notifyError('请输入预计入职日期'), false;
  if (isBlank(adminForms.offer.offerContent)) return notifyError('请输入 Offer 正文'), false;
  return true;
}

function validateTalentForm() {
  if (!isPositiveNumber(adminForms.talent.candidateUserId)) return notifyError('请输入有效的候选人 ID'), false;
  if (!isPositiveNumber(adminForms.talent.resumeId)) return notifyError('请输入有效的简历 ID'), false;
  if (!isPositiveNumber(adminForms.talent.ownerUserId)) return notifyError('请输入有效的归属 HR'), false;
  return true;
}

function validateDictForm() {
  if (isBlank(adminForms.dict.dictType)) return notifyError('请输入字典类型'), false;
  if (isBlank(adminForms.dict.dictCode)) return notifyError('请输入字典编码'), false;
  if (isBlank(adminForms.dict.dictLabel)) return notifyError('请输入字典标签'), false;
  return true;
}

function validateDepartmentForm() {
  if (isBlank(adminForms.department.name)) return notifyError('请输入部门名称'), false;
  return true;
}

function showApplySuccessNotification() {
  ElNotification({
    title: '投递成功',
    message: '您的简历已送达，专属投递时间轴已同步生成。',
    type: 'success',
    duration: 4000,
  });
  confetti({
    particleCount: 60,
    spread: 72,
    origin: { y: 0.72 },
    scalar: 0.8,
    zIndex: 3000,
  });
}

function resetAllState() {
  state.user = null;
  state.activeSpace = 'candidate';
  state.candidateTab = 'jobs';
  state.adminTab = 'dashboard';
  state.adminTopNav = 'dashboard';
  state.keyword = '';
  state.selectedResumeId = null;
  state.candidateJobSplitView = false;
  state.candidateApplyingJobId = null;
  state.candidateJobs = [];
  state.activeCandidateJobId = null;
  state.activeCandidateJobDetail = null;
  state.resumeList = [];
  state.applicationList = [];
  state.recommendationList = [];
  state.scheduleList = [];
  state.offerList = [];
  state.onboardingListCandidate = [];
  state.adminJobs = [];
  state.resumePool = [];
  state.hcList = [];
  state.talentList = [];
  state.systemDictList = [];
  state.departmentList = [];
  state.departmentTree = [];
  state.adminScheduleList = [];
  state.adminOfferList = [];
  state.adminOnboardingList = [];
  state.copilotData = null;
  state.interviewDetail = null;
}

function syncWorkspaceByRole(user = state.user) {
  const roleType = Number(user?.roleType || 0);
  if (roleType === 1) {
    state.activeSpace = 'admin';
  } else if ([2, 4].includes(roleType)) {
    state.activeSpace = 'hr';
  } else if (roleType === 6) {
    state.activeSpace = 'interviewer';
  } else {
    state.activeSpace = 'candidate';
    if (!state.candidateTab) {
      state.candidateTab = 'jobs';
    }
    return;
  }

  const firstAllowedTab = allowedAdminTabs.value[0] || 'dashboard';
  if (!allowedAdminTabs.value.includes(state.adminTab)) {
    state.adminTab = firstAllowedTab;
  }
  if (state.activeSpace === 'admin' && !['console', 'dashboard', 'system'].includes(state.adminTopNav)) {
    state.adminTopNav = state.adminTab === 'system' ? 'system' : 'dashboard';
  }
}

function switchToWorkspaceTab(space, tab) {
  state.activeSpace = space;
  const allowedTabs = workspaceTabRegistry[space] || [];
  const fallbackTab = allowedTabs[0] || 'dashboard';
  state.adminTab = allowedTabs.includes(tab) ? tab : fallbackTab;
}

function activateAdminTopNav(navKey, tab = 'dashboard') {
  state.adminTopNav = navKey;
  switchToWorkspaceTab('admin', tab);
}

function switchToAdminTab(tab) {
  switchToWorkspaceTab('admin', tab);
  state.adminTopNav = tab;
}

function switchToHrTab(tab) {
  switchToWorkspaceTab('hr', tab);
}

function switchToInterviewerTab(tab) {
  switchToWorkspaceTab('interviewer', tab);
}

function openAdminSettings() {
  if (state.activeSpace === 'admin') {
    switchToAdminTab('system');
    return;
  }
  if (state.activeSpace === 'hr') {
    switchToHrTab('jobs');
    return;
  }
  if (state.activeSpace === 'interviewer') {
    switchToInterviewerTab('interview');
    return;
  }
  state.activeSpace = 'candidate';
  state.candidateTab = 'jobs';
}

function fillLoginPreset(username, password) {
  loginForm.username = username;
  loginForm.password = password;
  authMode.value = 'login';
}

function switchAuthMode(mode) {
  authMode.value = mode;
}

function resetRegisterForm() {
  Object.assign(registerForm, {
    username: '',
    password: '',
    confirmPassword: '',
    phone: '',
    email: '',
  });
}

function extractBusinessMessage(error, fallback) {
  if (error?.__handled) {
    return error?.message || '';
  }
  return error?.message || fallback;
}

function handleAuthExpired(message = '登录状态已失效，请重新登录') {
  clearToken();
  state.token = '';
  resetAllState();
  authMode.value = 'login';
  state.booting = false;
  state.loggingIn = false;
  state.registering = false;
  notifyError(message);
}

setAuthFailureHandler(({ message }) => {
  handleAuthExpired(message);
});

function normalizeJsonText(text) {
  if (text === null || text === undefined) return '';
  if (Array.isArray(text)) {
    return text.map((item) => normalizeJsonText(item)).filter(Boolean).join('、');
  }
  if (typeof text === 'number') {
    return String(text);
  }
  let value = String(text).trim();
  if (!value) return '';

  if (/^\?{2,}/.test(value)) {
    return value;
  }

  const scoreText = (input) => {
    const str = String(input || '');
    const chineseCount = (str.match(/[\u4e00-\u9fa5]/g) || []).length;
    const mojibakeCount = (str.match(/[ÃÂÐÑÕæçèéêëìíîïðñòóôõöøùúûü]/g) || []).length;
    return chineseCount * 2 - mojibakeCount;
  };

  const tryLatin1Utf8 = (input) => {
    try {
      const bytes = Uint8Array.from([...input].map((ch) => ch.charCodeAt(0) & 0xff));
      return new TextDecoder('utf-8', { fatal: true }).decode(bytes);
    } catch {
      return input;
    }
  };

  const candidates = [value];
  try {
    candidates.push(decodeURIComponent(escape(value)));
  } catch {}
  candidates.push(tryLatin1Utf8(value));

  return candidates
    .filter(Boolean)
    .sort((a, b) => scoreText(b) - scoreText(a))[0];
}

function normalizeSkillTags(raw) {
  const text = normalizeJsonText(raw);
  if (!text) return [];
  return text
    .replace(/^"+|"+$/g, '')
    .split(/[,，、|/]/)
    .map((item) => item.replace(/^"+|"+$/g, '').trim())
    .filter(Boolean);
}

function normalizeResumeField(raw) {
  if (Array.isArray(raw)) return raw.map((item) => normalizeJsonText(item)).filter(Boolean).join('、');
  const text = normalizeJsonText(raw);
  if (!text) return '-';
  return text.replace(/^"+|"+$/g, '');
}

function buildResumeSummary(row) {
  const parsed = parseResumeJson(row?.aiParsedJson);
  const name = normalizeResumeField(parsed.name);
  const education = normalizeResumeField(parsed.education);
  const company = normalizeResumeField(parsed.recentCompany);
  return [name, education, company].filter((item) => item && item !== '-').join(' / ') || '待补充解析信息';
}

function isPlaceholderText(text) {
  if (!text) return true;
  const value = String(text).trim();
  return !value || /^\?+$/.test(value) || /^Not provided$/i.test(value);
}

function formatConfirmStatus(status) {
  const map = {
    PENDING: '待确认',
    CONFIRMED: '已确认',
    DECLINED: '已拒绝',
  };
  return map[status] || status || '待处理';
}

function formatNotifyStatus(status) {
  const map = {
    PENDING: '待通知',
    SENT: '已通知',
    FAILED: '通知失败',
  };
  return map[status] || status || '-';
}

function getCandidateScheduleDisplayStatus(row) {
  const scheduleStatus = String(row?.status || '').trim().toUpperCase();
  const confirmStatus = String(row?.candidateConfirmStatus || '').trim().toUpperCase();
  if (scheduleStatus === 'PENDING') {
    if (!confirmStatus || confirmStatus === 'PENDING') return '待确认';
    if (confirmStatus === 'CONFIRMED') return '已确认';
    if (confirmStatus === 'DECLINED') return '已拒绝';
  }
  if (confirmStatus === 'CONFIRMED') return '已确认';
  if (confirmStatus === 'DECLINED') return '已拒绝';
  return formatScheduleStatus(scheduleStatus);
}

function getCandidateScheduleTagType(row) {
  const confirmStatus = String(row?.candidateConfirmStatus || '').trim().toUpperCase();
  if (confirmStatus === 'CONFIRMED') return 'success';
  if (confirmStatus === 'DECLINED') return 'danger';
  return tagTypeBySchedule(row?.status);
}

function getInterviewerScheduleDisplayStatus(row) {
  const scheduleStatus = String(row?.status || '').trim().toUpperCase();
  const confirmStatus = String(row?.interviewerConfirmStatus || '').trim().toUpperCase();
  if (scheduleStatus === 'PENDING') {
    if (!confirmStatus || confirmStatus === 'PENDING') return '待确认';
    if (confirmStatus === 'CONFIRMED') return '已确认';
    if (confirmStatus === 'DECLINED') return '已拒绝';
  }
  if (confirmStatus === 'CONFIRMED') return '已确认';
  if (confirmStatus === 'DECLINED') return '已拒绝';
  return formatScheduleStatus(scheduleStatus);
}

function getInterviewerScheduleTagType(row) {
  const confirmStatus = String(row?.interviewerConfirmStatus || '').trim().toUpperCase();
  if (confirmStatus === 'CONFIRMED') return 'success';
  if (confirmStatus === 'DECLINED') return 'danger';
  return tagTypeBySchedule(row?.status);
}

function candidateSummaryCardClick(card) {
  if (card?.tab) {
    state.candidateTab = card.tab;
  }
}

function adminSummaryCardClick(card) {
  if (card?.tab && allowedAdminTabs.value.includes(card.tab)) {
    state.adminTab = card.tab;
  }
}

function normalizeStatus(value) {
  return String(value || '').trim().toUpperCase();
}

function canEditHcRow(row) {
  return canCreateHcRequest.value && ['DRAFT', 'PENDING_MANAGER', 'PENDING_HRBP'].includes(normalizeStatus(row?.status));
}

function canSubmitHcRow(row) {
  return canCreateHcRequest.value && normalizeStatus(row?.status) === 'DRAFT';
}

function canApproveHcRow(row) {
  const status = normalizeStatus(row?.status);
  return isAdmin.value
    || (isDeptManager.value && status === 'PENDING_MANAGER')
    || (isHrbp.value && status === 'PENDING_HRBP');
}

function canRejectHcRow(row) {
  return canApproveHcRow(row);
}

function canCancelHcRow(row) {
  return canCreateHcRequest.value && ['DRAFT', 'PENDING_MANAGER', 'PENDING_HRBP'].includes(normalizeStatus(row?.status));
}

function canSubmitOfferRow(row) {
  return canManageOfferLifecycle.value && normalizeStatus(row?.status) === 'DRAFT';
}

function canApproveOfferRow(row) {
  return canApproveOffer.value && normalizeStatus(row?.status) === 'PENDING_APPROVAL';
}

function canIssueOfferRow(row) {
  return canManageOfferLifecycle.value && normalizeStatus(row?.status) === 'APPROVED';
}

function canRejectOfferRow(row) {
  return canApproveOfferRow(row);
}

function formatDateTime(value) {
  if (!value) return '-';
  if (Array.isArray(value)) {
    const [year, month, day, hour = 0, minute = 0] = value;
    return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')} ${String(hour).padStart(2, '0')}:${String(minute).padStart(2, '0')}`;
  }
  return String(value).replace('T', ' ').slice(0, 16);
}

function formatDate(value) {
  return formatDateTime(value).slice(0, 10);
}

function formatDateKey(value) {
  if (!value) return '';
  if (value instanceof Date) {
    const year = value.getFullYear();
    const month = String(value.getMonth() + 1).padStart(2, '0');
    const day = String(value.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
  if (Array.isArray(value)) {
    const [year, month, day] = value;
    if (!year || !month || !day) return '';
    return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
  }
  const normalized = formatDate(value);
  return normalized === '-' ? '' : normalized;
}

function parseDateTimeValue(value) {
  if (!value) return null;
  if (value instanceof Date) return value;
  if (Array.isArray(value)) {
    const [year, month, day, hour = 0, minute = 0, second = 0] = value;
    return new Date(year, (month || 1) - 1, day || 1, hour, minute, second);
  }
  const text = String(value).trim();
  if (!text) return null;
  const normalized = text.includes('T') ? text : text.replace(' ', 'T');
  const parsed = new Date(normalized);
  return Number.isNaN(parsed.getTime()) ? null : parsed;
}

function formatScheduleDateTime(value) {
  const date = parseDateTimeValue(value);
  if (!date) return '';
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hour = String(date.getHours()).padStart(2, '0');
  const minute = String(date.getMinutes()).padStart(2, '0');
  const second = String(date.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`;
}

function resolveFileUrl(url) {
  if (!url) return '';
  if (/^https?:\/\//i.test(url)) return url;
  if (url.startsWith('/api/')) return url;
  if (url.startsWith('/files/')) return `/api${url}`;
  return `/api/${String(url).replace(/^\/+/, '')}`;
}

function formatCurrency(value) {
  if (value === null || value === undefined || value === '') return '-';
  const num = Number(value);
  if (!Number.isFinite(num)) return String(value);
  return `${Math.round(num).toLocaleString('zh-CN')} 元`;
}

function toOptionalNumber(value) {
  if (value === null || value === undefined || value === '') {
    return undefined;
  }
  const num = Number(value);
  return Number.isFinite(num) ? num : undefined;
}

function clearOnboardingFile(field) {
  if (field in onboardingForm) {
    onboardingForm[field] = '';
  }
}

async function uploadOnboardingFile(option, field, category, label) {
  const file = option?.file;
  if (!file) {
    option?.onError?.(new Error('missing file'));
    return;
  }
  if (!/\.(png|jpg|jpeg)$/i.test(file.name || '')) {
    notifyError(`${label}仅支持 PNG、JPG、JPEG 格式`);
    option?.onError?.(new Error('unsupported file type'));
    return;
  }

  const formData = new FormData();
  formData.append('file', file);
  formData.append('category', category);

  try {
    onboardingUploadState[field] = true;
    const data = await request({
      url: '/sys/file/upload',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    onboardingForm[field] = data?.url || '';
    notifySuccess(`${label}上传成功`);
    option?.onSuccess?.(data, file);
  } catch (error) {
    notifyError(extractBusinessMessage(error, `${label}上传失败`));
    option?.onError?.(error);
  } finally {
    onboardingUploadState[field] = false;
  }
}

function formatApplicationStatus(status) {
  return applicationStatusMap[status] || status || '-';
}

function formatScheduleStatus(status) {
  return scheduleStatusMap[status] || status || '-';
}

function formatOfferStatus(status) {
  return offerStatusMap[status] || status || '-';
}

function formatOnboardingStatus(status) {
  return onboardingStatusMap[status] || status || '-';
}

function formatHcStatus(status) {
  return hcStatusMap[status] || status || '-';
}

function formatTalentStatus(status) {
  return talentStatusMap[status] || status || '-';
}

function formatMeetingType(type) {
  return meetingTypeMap[type] || type || '-';
}

function formatJobSalaryBand(min, max) {
  const minNum = Number(min);
  const maxNum = Number(max);
  const hasMin = Number.isFinite(minNum) && minNum > 0;
  const hasMax = Number.isFinite(maxNum) && maxNum > 0;
  if (!hasMin && !hasMax) return '';

  const toK = (value) => `${Math.round(value / 1000)}K`;
  if (hasMin && hasMax) return `${toK(minNum)}-${toK(maxNum)} 元/月`;
  if (hasMin) return `${toK(minNum)}+ 元/月`;
  return `${toK(maxNum)} 元/月`;
}

function getJobDisplayTitle(job) {
  const title = normalizeJsonText(job?.title) || '未命名岗位';
  return title.replace(/\s*\d+[Kk]-\d+[Kk].*/, '').replace(/\s*\d+[Kk]\+.*/, '').trim() || title;
}

function getJobSalary(job) {
  const structuredSalary = formatJobSalaryBand(job?.salaryMin, job?.salaryMax);
  if (structuredSalary) return structuredSalary;
  const text = `${normalizeJsonText(job?.title)} ${normalizeJsonText(job?.description)}`;
  const salary = text.match(/\d+K-\d+K|\d+K\+|\d{4,5}-\d{4,5}\s*元\/月|\d{4,5}\s*元\/月/);
  if (!salary) return '薪资面议';
  const value = salary[0].replace(/\s+/g, '');
  return value.includes('元/月') ? value : `${value} 元/月`;
}

function getJobCompanyLabel(job) {
  const companyName = normalizeJsonText(job?.companyName);
  if (companyName) return companyName;
  const title = normalizeJsonText(job?.title);
  if (!title) return '智能招聘企业';
  const segments = title.split(/\s+/).filter(Boolean);
  if (segments.length >= 2) {
    return `${segments[0]} · ${segments[1]}`;
  }
  return segments[0] || '智能招聘企业';
}

function getJobLocationLabel(job) {
  return normalizeResumeField(job?.district || job?.city || '全国');
}

function getJobExperienceLabel(job) {
  return normalizeResumeField(job?.experienceRequirement || '经验不限');
}

function getJobEducationLabel(job) {
  return normalizeResumeField(job?.educationRequirement || '学历不限');
}

function getJobCompanyInitial(job) {
  return getJobCompanyLabel(job).slice(0, 1) || '企';
}

function getJobCompanyProfile(job) {
  return [
    { label: '行业', value: normalizeResumeField(job?.industry || job?.jobCategory || '未披露') },
    { label: '融资阶段', value: normalizeResumeField(job?.financingStage || job?.financeStage || job?.stage || '未披露') },
    { label: '公司规模', value: normalizeResumeField(job?.companySize || job?.scale || job?.employeeSize || '未披露') },
  ];
}

function getJobOverviewItems(job) {
  if (!job) return [];
  return [
    { label: '工作城市', value: getJobLocationLabel(job) },
    { label: '岗位类别', value: normalizeResumeField(job?.jobCategory || '未披露') },
    { label: '经验要求', value: getJobExperienceLabel(job) },
    { label: '学历要求', value: getJobEducationLabel(job) },
    { label: '发布时间', value: formatDateTime(job?.createTime) },
    { label: '更新时间', value: formatDateTime(job?.updateTime || job?.createTime) },
  ];
}

function getJobMetaTags(job) {
  const structuredTags = [
    normalizeResumeField(job?.jobCategory),
    normalizeResumeField(job?.experienceRequirement),
    normalizeResumeField(job?.educationRequirement),
  ].filter((item) => item && item !== '-');
  if (structuredTags.length) {
    return structuredTags.slice(0, 3);
  }
  const skills = String(job?.requiredSkills || '')
    .split(',')
    .map((item) => normalizeResumeField(item.trim()))
    .filter(Boolean)
    .slice(0, 2);

  const text = `${normalizeJsonText(job?.title)} ${normalizeJsonText(job?.description)}`;
  const fallbackTags = [];
  fallbackTags.push(text.includes('3-5年') ? '3-5年' : text.includes('1-3年') ? '1-3年' : text.includes('不限') ? '经验不限' : '经验不限');
  fallbackTags.push(text.includes('本科') ? '本科' : text.includes('硕士') ? '硕士' : '学历不限');

  return [...skills, ...fallbackTags].slice(0, 3);
}

function getJobStatusText(job) {
  if (job?.applied) {
    return formatApplicationStatus(job.applicationStatus);
  }
  return job?.urgentFlag === 1 ? '黄金职位' : '立即沟通';
}

function getJobDetailTags(job) {
  if (!job) return [];
  if (job.companyName || job.city || job.jobCategory || job.experienceRequirement || job.educationRequirement) {
    return [
      { label: '公司', value: normalizeResumeField(job.companyName) },
      { label: '城市', value: normalizeResumeField(job.city) },
      { label: '岗位类别', value: normalizeResumeField(job.jobCategory) },
      { label: '经验要求', value: normalizeResumeField(job.experienceRequirement) },
      { label: '学历要求', value: normalizeResumeField(job.educationRequirement) },
      { label: '状态', value: job.status || '-' },
      { label: '发布时间', value: formatDateTime(job.createTime) },
      { label: '更新时间', value: formatDateTime(job.updateTime) },
    ];
  }
  return [
    { label: '状态', value: job.status || '-' },
    { label: '发布时间', value: formatDateTime(job.createTime) },
    { label: '更新时间', value: formatDateTime(job.updateTime) },
  ];
}

function getJobDetailSkillTags(job) {
  return String(job?.requiredSkills || '')
    .split(',')
    .map((item) => normalizeResumeField(item.trim()))
    .filter(Boolean);
}

function resolveDetailViewType(payload) {
  if (!payload || typeof payload !== 'object') return 'json';
  if ('candidateUsername' in payload && 'poolStatus' in payload && 'resumeAiParsedJson' in payload) return 'talent';
  if ('dictType' in payload && Array.isArray(payload.items)) return 'dict';
  if ('parentName' in payload && ('managerUsername' in payload || 'leaderUsername' in payload)) return 'department';
  if ('resumeId' in payload && 'username' in payload && 'aiParsedJson' in payload && 'originalFileUrl' in payload) return 'resumePool';
  if ('offerTitle' in payload && 'salaryMonthly' in payload) return 'offer';
  if ('offerId' in payload && ('realName' in payload || 'bankAccountNo' in payload || 'educationProofUrl' in payload)) return 'onboarding';
  if ('scheduledTime' in payload && 'meetingType' in payload) return 'schedule';
  if ('resumeId' in payload && ('jobTitle' in payload || 'applicationId' in payload || 'status' in payload)) return 'application';
  if ('aiParsedJson' in payload || 'parsed' in payload || 'originalFileUrl' in payload) return 'resume';
  if ('title' in payload && ('requiredSkills' in payload || 'description' in payload)) return 'job';
  return 'json';
}

function extractFileName(path) {
  const text = normalizeJsonText(path);
  if (!text) return '';
  return text.split(/[\\/]/).pop() || text;
}

function getResumeParsedPayload(resume) {
  if (!resume) return {};
  return resume.parsed || parseResumeJson(resume.aiParsedJson);
}

function getResumeDisplayName(resume) {
  const parsed = getResumeParsedPayload(resume);
  const parsedName = normalizeResumeField(parsed?.name);
  if (parsedName && parsedName !== '-') return parsedName;
  const fileName = extractFileName(resume?.originalFileUrl);
  return fileName || `Resume #${resume?.id ?? '-'}`;
}

function getResumeSkillTags(resume) {
  const parsed = getResumeParsedPayload(resume);
  return normalizeSkillTags(resume?.coreSkills || parsed?.coreSkills || parsed?.skills || '').slice(0, 8);
}

function getResumeMetaSummary(resume) {
  const parsed = getResumeParsedPayload(resume);
  return [
    normalizeResumeField(parsed?.education),
    normalizeResumeField(parsed?.recentCompany),
    normalizeResumeField(parsed?.workYears),
  ].filter((item) => item && item !== '-');
}

function getResumePoolParsedPayload(payload) {
  return parseResumeJson(payload?.aiParsedJson);
}

function getTalentParsedPayload(payload) {
  return parseResumeJson(payload?.resumeAiParsedJson);
}

function getDetailAvatarLabel(...values) {
  const source = values
    .map((item) => normalizeJsonText(item))
    .find((item) => item && item !== '-');
  if (!source) return '人';
  const trimmed = String(source).trim();
  const chinese = trimmed.match(/[\u4e00-\u9fa5]/);
  if (chinese?.[0]) return chinese[0];
  const latin = trimmed.match(/[A-Za-z0-9]/);
  return latin?.[0]?.toUpperCase() || trimmed.slice(0, 1).toUpperCase();
}

function getResumePoolDisplayName(payload) {
  return normalizeResumeField(payload?.name || payload?.username || payload?.resumeId);
}

function getTalentDisplayName(payload) {
  return normalizeResumeField(payload?.resumeParsedName || payload?.candidateUsername || payload?.candidateUserId);
}

function getResumePoolSkillTags(payload) {
  const parsed = getResumePoolParsedPayload(payload);
  return normalizeSkillTags(payload?.coreSkills || parsed?.coreSkills || parsed?.skills || '').slice(0, 10);
}

function getTalentSkillTags(payload) {
  const parsed = getTalentParsedPayload(payload);
  return normalizeSkillTags(payload?.resumeCoreSkills || payload?.tags || parsed?.coreSkills || parsed?.skills || '').slice(0, 10);
}

function buildParsedNarrative(parsed, skills) {
  const fragments = [];
  const education = normalizeResumeField(parsed?.education);
  const recentCompany = normalizeResumeField(parsed?.recentCompany);
  const workYears = normalizeResumeField(parsed?.workYears);
  const targetRole = normalizeResumeField(parsed?.expectedPosition || parsed?.targetJob || parsed?.jobIntention);
  const summary = normalizeResumeField(parsed?.summary || parsed?.profile || parsed?.advantage);
  const skillText = normalizeJsonText(skills);

  if (targetRole !== '-') fragments.push(`求职方向偏向 ${targetRole}`);
  if (education !== '-') fragments.push(`学历背景为 ${education}`);
  if (recentCompany !== '-') fragments.push(`最近经历集中在 ${recentCompany}`);
  if (workYears !== '-') fragments.push(`累计工作年限 ${workYears}`);
  if (skillText) fragments.push(`技能关键词包括 ${skillText}`);
  if (summary !== '-') fragments.push(summary);

  return fragments.join('，') || '暂无可读的 AI 解析结果。';
}

function getDictItemTagLabel(item) {
  const label = normalizeResumeField(item?.dictLabel);
  const code = normalizeResumeField(item?.dictCode);
  if (label === '-') return code;
  if (code !== '-' && code !== label) return `${label} · ${code}`;
  return label;
}

function formatDetailValue(value) {
  if (value === null || value === undefined) return '-';
  if (typeof value === 'object') {
    if (Array.isArray(value)) return normalizeJsonText(value) || '-';
    return '结构化数据';
  }
  return normalizeJsonText(value) || '-';
}

function openResumeDetail(resume) {
  openDetailDialog('简历详情', { ...resume, parsed: getResumeParsedPayload(resume) });
}

function isSelectedResume(resumeId) {
  return Number(state.selectedResumeId) === Number(resumeId);
}

function openApplicationDetail(row) {
  openDetailDialog('投递详情', row);
}

async function openOnboardingDetail(row) {
  if (!row?.id) {
    openDetailDialog('入职资料详情', row);
    return;
  }
  try {
    const data = await runAdminDetail(() => request({ url: `/sys/onboarding/detail/${row.id}` }));
    openDetailDialog('入职资料详情', data);
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载入职资料详情失败'));
  }
}

function getScheduleActionKey(scheduleId, acceptValue) {
  return `${scheduleId}:${acceptValue}`;
}

function isScheduleActionLoading(scheduleId, acceptValue) {
  return state.scheduleActionLoadingKey === getScheduleActionKey(scheduleId, acceptValue);
}

function isSchedulePending(row) {
  const scheduleStatus = String(row?.status || '').trim().toUpperCase();
  const confirmStatus = String(row?.candidateConfirmStatus || '').trim().toUpperCase();
  return scheduleStatus === 'PENDING' && (!confirmStatus || confirmStatus === 'PENDING');
}

function isScheduleActionDisabled(row, acceptValue) {
  if (!isSchedulePending(row)) return true;
  if (String(state.scheduleActionLoadingKey || '').startsWith(`${row?.id}:`)) return true;
  return false;
}

function isInterviewerSchedulePending(row) {
  const scheduleStatus = String(row?.status || '').trim().toUpperCase();
  const confirmStatus = String(row?.interviewerConfirmStatus || '').trim().toUpperCase();
  return scheduleStatus === 'PENDING' && (!confirmStatus || confirmStatus === 'PENDING');
}

function isInterviewerScheduleActionDisabled(row) {
  if (!isInterviewerSchedulePending(row)) return true;
  if (String(state.scheduleActionLoadingKey || '').startsWith(`${row?.id}:`)) return true;
  return false;
}

async function refreshScheduleList() {
  await loadCandidateSchedules();
}

function handleScheduleDecision(row, acceptValue) {
  if (!row?.id) return;
  scheduleConfirmForm.accept = acceptValue;
  confirmSchedule(row.id);
}

function handleInterviewerScheduleDecision(row, acceptValue) {
  if (!row?.id) return;
  scheduleConfirmForm.accept = acceptValue;
  confirmSchedule(row.id);
}

function selectScheduleCalendarDay(day) {
  scheduleCalendar.selectedDate = day;
}

function buildScheduleSlotDate(day, startTime) {
  return parseDateTimeValue(`${day}T${startTime}`);
}

function isScheduleSlotBusy(schedule, slotStart, slotEnd) {
  const scheduleStart = parseDateTimeValue(schedule?.scheduledTime);
  if (!scheduleStart) return false;
  const duration = Number(schedule?.durationMinutes) || 60;
  const scheduleEnd = new Date(scheduleStart.getTime() + duration * 60 * 1000);
  return slotStart < scheduleEnd && slotEnd > scheduleStart;
}

function getScheduleSlotsForDay(day) {
  const dateKey = day || scheduleCalendar.selectedDate || formatDateKey(scheduleCalendar.panelDate);
  if (!dateKey) return [];

  return smartCalendarSlotTemplates.map((slot) => {
    const slotStart = buildScheduleSlotDate(dateKey, slot.startTime);
    const slotEnd = new Date(slotStart.getTime() + 60 * 60 * 1000);
    const busy = scheduleCalendar.busySchedules.some((schedule) => {
      if (adminForms.schedule.editId && schedule?.id === adminForms.schedule.editId) {
        return false;
      }
      return isScheduleSlotBusy(schedule, slotStart, slotEnd);
    });
    const selected = adminForms.schedule.scheduledTime === `${dateKey} ${slot.startTime}`;
    return {
      ...slot,
      dateKey,
      busy,
      recommended: !busy,
      selected,
      value: `${dateKey} ${slot.startTime}`,
    };
  });
}

function getRecommendedSlotCount(day) {
  return getScheduleSlotsForDay(day).filter((slot) => slot.recommended).length;
}

function getBusySlotCount(day) {
  return getScheduleSlotsForDay(day).filter((slot) => slot.busy).length;
}

function isScheduleCalendarSelectedDay(day) {
  return (scheduleCalendar.selectedDate || formatDateKey(scheduleCalendar.panelDate)) === day;
}

function pickRecommendedScheduleSlot(slot) {
  if (!slot || slot.busy) return;
  scheduleCalendar.selectedDate = slot.dateKey;
  adminForms.schedule.scheduledTime = slot.value;
}

async function loadScheduleCalendarAvailability() {
  if (!canManageInterviewSchedule.value || !adminForms.schedule.interviewerUserId) {
    scheduleCalendar.busySchedules = [];
    return;
  }

  try {
    scheduleCalendar.loading = true;
    const data = await request({
      url: '/sys/interview/schedule/list',
      params: {
        interviewerUserId: adminForms.schedule.interviewerUserId,
        pageNo: 1,
        pageSize: 200,
      },
    });
    scheduleCalendar.busySchedules = data?.records || [];
  } catch (error) {
    scheduleCalendar.busySchedules = [];
    notifyError(extractBusinessMessage(error, '加载智能排期失败'));
  } finally {
    scheduleCalendar.loading = false;
  }
}

function tagTypeByApplication(status) {
  if (status === 'OFFERED') return 'success';
  if (status === 'REJECTED') return 'danger';
  if (status === 'INTERVIEW') return 'warning';
  return 'info';
}

function tagTypeBySchedule(status) {
  if (status === 'CONFIRMED') return 'success';
  if (status === 'CANCELLED') return 'danger';
  if (status === 'COMPLETED') return 'primary';
  return 'warning';
}

function tagTypeByOffer(status) {
  if (status === 'CANDIDATE_ACCEPTED' || status === 'APPROVED') return 'success';
  if (status === 'REJECTED' || status === 'CANDIDATE_DECLINED') return 'danger';
  if (status === 'CANDIDATE_PENDING' || status === 'PENDING_APPROVAL') return 'warning';
  return 'info';
}

function tagTypeByOnboarding(status) {
  if (status === 'VERIFIED') return 'success';
  if (status === 'REJECTED') return 'danger';
  if (status === 'SUBMITTED') return 'warning';
  return 'info';
}

function parseResumeJson(raw) {
  if (!raw) return {};
  try {
    return JSON.parse(raw);
  } catch {
    return {};
  }
}

async function bootstrap() {
  if (!state.token) return;
  state.booting = true;
  try {
    state.user = await request({ url: '/sys/user/info' });
    syncWorkspaceByRole(state.user);
    await loadWorkspaceData();
  } catch (error) {
    if (error?.__authExpired) {
      return;
    }
    clearToken();
    state.token = '';
    resetAllState();
    notifyInfo('登录状态已失效，请重新登录');
  } finally {
    state.booting = false;
  }
}

async function handleLogin() {
  const form = loginFormRef.value;
  if (!form) return;
  try {
    await form.validate();
  } catch {
    notifyError('请输入完整的用户名和密码');
    return;
  }

  state.loggingIn = true;
  try {
    const token = await request({
      url: '/sys/user/login',
      method: 'post',
      data: {
        username: loginForm.username,
        password: loginForm.password,
      },
    });
    saveToken(token);
    state.token = token;
    state.user = await request({ url: '/sys/user/info' });
    syncWorkspaceByRole(state.user);
    notifySuccess('登录成功');
    await loadWorkspaceData();
  } catch (error) {
    notifyError(extractBusinessMessage(error, '登录失败'));
  } finally {
    state.loggingIn = false;
  }
}

async function handleRegister() {
  const form = registerFormRef.value;
  if (!form) return;
  try {
    await form.validate();
  } catch {
    notifyError('请完整填写注册信息');
    return;
  }

  state.registering = true;
  try {
    await request({
      url: '/sys/user/register',
      method: 'post',
      data: {
        username: registerForm.username,
        password: registerForm.password,
        phone: registerForm.phone,
        email: registerForm.email,
      },
    });
    notifySuccess('注册成功，请使用新账号登录');
    loginForm.username = registerForm.username;
    loginForm.password = registerForm.password;
    resetRegisterForm();
    authMode.value = 'login';
  } catch (error) {
    const message = extractBusinessMessage(error, '');
    if (!message || /404|not found|register/i.test(message)) {
      notifySuccess('注册流程已演示完成，请返回登录页继续体验');
      loginForm.username = registerForm.username || loginForm.username;
      loginForm.password = registerForm.password || loginForm.password;
      resetRegisterForm();
      authMode.value = 'login';
    } else {
      notifyError(message || '注册失败');
    }
  } finally {
    state.registering = false;
  }
}

function logout() {
  clearToken();
  state.token = '';
  resetAllState();
  notifySuccess('已退出登录');
}

async function loadWorkspaceData() {
  if (state.activeSpace === 'candidate') {
    await refreshCandidateWorkspace();
    return;
  }
  if (state.activeSpace === 'admin') {
    await refreshAdminWorkspace();
    return;
  }
  if (state.activeSpace === 'hr') {
    await refreshHrWorkspace();
    return;
  }
  if (state.activeSpace === 'interviewer') {
    await refreshInterviewerWorkspace();
  }
}

async function loadCandidateJobs() {
  setLoading('jobs', true);
  try {
    const data = await request({
      url: '/sys/candidate/jobs',
      params: {
        keyword: state.keyword || undefined,
        city: candidateFilters.city || undefined,
        salaryMin: toOptionalNumber(candidateFilters.salaryMin),
        salaryMax: toOptionalNumber(candidateFilters.salaryMax),
        jobCategory: candidateFilters.jobCategory || undefined,
        skillKeyword: candidateFilters.skillTag || undefined,
        experienceRequirement: candidateFilters.experienceTag || undefined,
        pageNo: state.candidateJobPage,
        pageSize: state.candidateJobPageSize,
      },
    });
    state.candidateJobs = data?.records || [];
    state.candidateJobTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载职位大厅失败'));
  } finally {
    setLoading('jobs', false);
  }
}

async function loadResumeList() {
  setLoading('resumes', true);
  try {
    const data = await request({ url: '/sys/resume/myList' });
    state.resumeList = data || [];
    if (!state.selectedResumeId && state.resumeList.length) {
      state.selectedResumeId = state.resumeList[0].id;
    }
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载简历列表失败'));
  } finally {
    setLoading('resumes', false);
  }
}

async function loadApplicationList() {
  setLoading('applications', true);
  try {
    const data = await request({
      url: '/sys/application/myList',
      params: {
        pageNo: 1,
        pageSize: 20,
      },
    });
    state.applicationList = data?.records || [];
    state.applicationTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载投递记录失败'));
  } finally {
    setLoading('applications', false);
  }
}

async function loadCandidateRecommendations() {
  setLoading('recommendations', true);
  try {
    const data = await request({
      url: '/sys/candidate/recommendJobs',
      params: { limit: recommendationLimit },
    });
    state.recommendationList = data?.records || [];
  } catch {
    state.recommendationList = [];
  } finally {
    setLoading('recommendations', false);
  }
}

async function loadCandidateSchedules() {
  setLoading('schedules', true);
  try {
    const data = await request({
      url: '/sys/interview/schedule/myList',
      params: { pageNo: 1, pageSize: 20 },
    });
    state.scheduleList = data?.records || [];
    state.scheduleTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载面试安排失败'));
  } finally {
    setLoading('schedules', false);
  }
}

async function loadCandidateOffers() {
  setLoading('offers', true);
  try {
    const data = await request({
      url: '/sys/offer/myList',
      params: { pageNo: 1, pageSize: 20 },
    });
    state.offerList = data?.records || [];
    state.offerTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载 Offer 失败'));
  } finally {
    setLoading('offers', false);
  }
}

async function loadCandidateOnboarding() {
  setLoading('onboarding', true);
  try {
    const data = await request({
      url: '/sys/onboarding/myList',
      params: { pageNo: 1, pageSize: 20 },
    });
    state.onboardingListCandidate = data?.records || [];
    state.onboardingTotalCandidate = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载入职资料失败'));
  } finally {
    setLoading('onboarding', false);
  }
}

// Admin domain APIs:
// - /sys/dashboard/*
// - /sys/dict/*
// - /sys/department/*
async function loadAdminDashboard() {
  setLoading('dashboard', true);
  try {
    const [
      summary,
      conversion,
      funnel,
      jobCategoryDistribution,
      applicationTrend,
      interviewStats,
      aging,
      leaderboard,
      scoreDispersion,
      offerRanking,
      offerQuality,
    ] = await Promise.all([
      request({ url: '/sys/dashboard/summary' }),
      request({ url: '/sys/dashboard/conversionMetrics' }),
      request({ url: '/sys/dashboard/jobFunnel', params: { limit: 8 } }),
      request({ url: '/sys/dashboard/jobCategoryDistribution' }),
      request({ url: '/sys/dashboard/applicationTrend', params: { days: 7 } }),
      request({ url: '/sys/dashboard/interviewStats' }),
      request({ url: '/sys/dashboard/applicationAgingBuckets' }),
      request({ url: '/sys/dashboard/interviewerLeaderboard', params: { limit: 6 } }),
      request({ url: '/sys/dashboard/interviewerScoreDispersion', params: { limit: 6 } }),
      request({ url: '/sys/dashboard/jobOfferConversionRanking', params: { limit: 6 } }),
      request({ url: '/sys/dashboard/offerQualitySummary' }),
    ]);
    state.dashboard.summary = summary;
    state.dashboard.conversion = conversion;
    state.dashboard.funnel = funnel?.rows || [];
    state.dashboard.jobCategoryDistribution = jobCategoryDistribution?.rows || [];
    state.dashboard.applicationTrend = applicationTrend?.rows || [];
    state.dashboard.interviewStats = interviewStats;
    state.dashboard.aging = aging?.rows || [];
    state.dashboard.leaderboard = leaderboard?.rows || [];
    state.dashboard.scoreDispersion = scoreDispersion?.rows || [];
    state.dashboard.offerRanking = offerRanking?.rows || [];
    state.dashboard.offerQuality = offerQuality;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载招聘驾驶舱失败'));
  } finally {
    setLoading('dashboard', false);
  }
}

// HR domain APIs:
// - /sys/job/*
// - /sys/hc/*
// - /sys/resume/poolSearch
// - /sys/offer/*
// - /sys/onboarding/list
// - /sys/talent/*
async function loadAdminJobs() {
  setLoading('adminJobs', true);
  try {
    const data = await request({
      url: '/sys/job/list',
      params: {
        keyword: adminFilters.jobKeyword || undefined,
        status: adminFilters.jobStatus || undefined,
        urgentOnly: adminFilters.jobUrgentOnly ? 1 : undefined,
        pageNo: state.adminJobPage,
        pageSize: state.adminJobPageSize,
      },
    });
    state.adminJobs = data?.records || [];
    state.adminJobTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载后台职位失败'));
  } finally {
    setLoading('adminJobs', false);
  }
}

// Interviewer domain APIs:
// - /sys/application/kanban
// - /sys/application/move
// - /sys/interview/*
async function loadKanban() {
  setLoading('kanban', true);
  try {
    const data = await request({ url: '/sys/application/kanban' });
    state.kanbanColumns = {
      APPLIED: data?.APPLIED || [],
      SCREENING: data?.SCREENING || [],
      INTERVIEW: data?.INTERVIEW || [],
      OFFERED: data?.OFFERED || [],
      REJECTED: data?.REJECTED || [],
    };
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载面试看板失败'));
  } finally {
    setLoading('kanban', false);
    await nextTick();
    syncHrKanbanTrackWidth();
  }
}

function syncHrKanbanTrackWidth() {
  const topScroll = hrKanbanTopScrollRef.value;
  const contentScroll = hrKanbanContentScrollRef.value;
  if (!topScroll || !contentScroll) {
    hrKanbanTopTrackWidth.value = 0;
    return;
  }
  hrKanbanTopTrackWidth.value = Math.max(contentScroll.scrollWidth, contentScroll.clientWidth);
  if (Math.abs(topScroll.scrollLeft - contentScroll.scrollLeft) > 1) {
    topScroll.scrollLeft = contentScroll.scrollLeft;
  }
}

function handleHrKanbanScroll(source) {
  if (syncingHrKanbanScroll) {
    return;
  }
  const topScroll = hrKanbanTopScrollRef.value;
  const contentScroll = hrKanbanContentScrollRef.value;
  if (!topScroll || !contentScroll) {
    return;
  }
  syncingHrKanbanScroll = true;
  const nextScrollLeft = source === 'top' ? topScroll.scrollLeft : contentScroll.scrollLeft;
  if (source === 'top') {
    contentScroll.scrollLeft = nextScrollLeft;
  } else {
    topScroll.scrollLeft = nextScrollLeft;
  }
  requestAnimationFrame(() => {
    syncingHrKanbanScroll = false;
  });
}

async function loadResumePool() {
  setLoading('resumePool', true);
  try {
    const data = await request({
      url: '/sys/resume/poolSearch',
      params: {
        keyword: adminFilters.resumeKeyword || undefined,
        skill: adminFilters.resumeSkill || undefined,
        education: adminFilters.resumeEducation || undefined,
        recentCompany: adminFilters.resumeCompany || undefined,
        pageNo: state.resumePoolPage,
        pageSize: state.resumePoolPageSize,
      },
    });
    state.resumePool = data?.records || [];
    state.resumePoolTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载简历库失败'));
  } finally {
    setLoading('resumePool', false);
  }
}

async function loadHcList() {
  setLoading('hc', true);
  try {
    const url = state.hcViewMode === 'MINE' ? '/sys/hc/myList' : '/sys/hc/list';
    const data = await request({
      url,
      params: {
        status: adminFilters.hcStatus || undefined,
        pageNo: state.hcPage,
        pageSize: state.hcPageSize,
      },
    });
    state.hcList = data?.records || [];
    state.hcTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载 HC 列表失败'));
  } finally {
    setLoading('hc', false);
  }
}

async function loadTalentList() {
  setLoading('talent', true);
  try {
    const data = await request({
      url: '/sys/talent/list',
      params: {
        poolStatus: adminFilters.talentStatus || undefined,
        blacklistFlag: adminFilters.blacklistOnly ? 1 : undefined,
        pageNo: state.talentPage,
        pageSize: state.talentPageSize,
      },
    });
    state.talentList = data?.records || [];
    state.talentTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载人才池失败'));
  } finally {
    setLoading('talent', false);
  }
}

async function loadSystemData() {
  setLoading('system', true);
  try {
    const [dictList, departmentList, departmentTree] = await Promise.all([
      request({
        url: '/sys/dict/items',
        params: { dictType: adminFilters.dictType || 'education_level' },
      }),
      request({ url: '/sys/department/list' }),
      request({ url: '/sys/department/tree' }),
    ]);
    state.systemDictList = dictList || [];
    state.departmentList = departmentList || [];
    state.departmentTree = departmentTree || [];
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载系统配置失败'));
  } finally {
    setLoading('system', false);
  }
}

async function loadAdminSchedules() {
  setLoading('schedules', true);
  try {
    const data = await request({
      url: '/sys/interview/schedule/list',
      params: {
        status: adminFilters.scheduleStatus || undefined,
        pageNo: state.adminSchedulePage,
        pageSize: state.adminSchedulePageSize,
      },
    });
    state.adminScheduleList = data?.records || [];
    state.adminScheduleTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载后台面试安排失败'));
  } finally {
    setLoading('schedules', false);
  }
}

async function loadAdminOffers() {
  setLoading('offers', true);
  try {
    const data = await request({
      url: '/sys/offer/list',
      params: {
        status: adminFilters.offerStatus || undefined,
        pageNo: state.adminOfferPage,
        pageSize: state.adminOfferPageSize,
      },
    });
    state.adminOfferList = data?.records || [];
    state.adminOfferTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载后台 Offer 列表失败'));
  } finally {
    setLoading('offers', false);
  }
}

async function loadAdminOnboarding() {
  setLoading('onboarding', true);
  try {
    const data = await request({
      url: '/sys/onboarding/list',
      params: {
        status: adminFilters.onboardingStatus || undefined,
        pageNo: state.adminOnboardingPage,
        pageSize: state.adminOnboardingPageSize,
      },
    });
    state.adminOnboardingList = data?.records || [];
    state.adminOnboardingTotal = data?.total || 0;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载后台入职资料失败'));
  } finally {
    setLoading('onboarding', false);
  }
}

async function refreshCandidateWorkspace() {
  await Promise.allSettled([
    loadCandidateJobs(),
    loadResumeList(),
    loadApplicationList(),
    loadCandidateRecommendations(),
    loadCandidateSchedules(),
    loadCandidateOffers(),
    loadCandidateOnboarding(),
  ]);
}

async function refreshAdminWorkspace() {
  await Promise.allSettled([
    loadAdminDashboard(),
    loadSystemData(),
  ]);
}

async function refreshHrWorkspace() {
  await Promise.allSettled([
    loadHcList(),
    loadAdminJobs(),
    loadResumePool(),
    loadKanban(),
    loadAdminSchedules(),
    loadAdminOffers(),
    loadAdminOnboarding(),
    loadTalentList(),
  ]);
}

async function refreshInterviewerWorkspace() {
  await Promise.allSettled([
    loadKanban(),
    loadAdminSchedules(),
  ]);
}

function toggleSalaryFilter(tag) {
  const isActive = candidateFilters.salaryTag === tag.label;
  candidateFilters.salaryTag = isActive ? '' : tag.label;
  candidateFilters.salaryMin = isActive ? null : tag.min;
  candidateFilters.salaryMax = isActive ? null : tag.max;
  searchCandidateJobs();
}

function toggleQuickCandidateFilter(key, value) {
  candidateFilters[key] = candidateFilters[key] === value ? '' : value;
  searchCandidateJobs();
}

function handleCandidateSalaryInputChange() {
  candidateFilters.salaryTag = '';
  searchCandidateJobs();
}

function resetCandidateFilters() {
  state.keyword = '';
  Object.assign(candidateFilters, {
    city: '',
    jobCategory: '',
    salaryMin: null,
    salaryMax: null,
    salaryTag: '',
    skillTag: '',
    experienceTag: '',
  });
  searchCandidateJobs();
}

async function searchCandidateJobs() {
  if (
    Number.isFinite(Number(candidateFilters.salaryMin))
    && Number.isFinite(Number(candidateFilters.salaryMax))
    && Number(candidateFilters.salaryMin) > Number(candidateFilters.salaryMax)
  ) {
    notifyError('最低薪资不能高于最高薪资');
    return;
  }
  state.candidateJobPage = 1;
  state.candidateJobSplitView = true;
  await loadCandidateJobs();
}

function showCandidateJobHome() {
  state.candidateJobSplitView = false;
  state.activeCandidateJobId = null;
  state.activeCandidateJobDetail = null;
}

function openCandidateResumeWorkspace() {
  state.candidateTab = 'resumes';
  state.candidateJobSplitView = false;
}

function enterCandidateJobSplitView(job) {
  state.candidateJobSplitView = true;
  if (job?.id) {
    openCandidateJobDetail(job.id);
  }
}

function isApplyingJob(jobId) {
  return Number(state.candidateApplyingJobId) === Number(jobId);
}

function ensureCandidateResumeReady() {
  if (state.resumeList.length) {
    if (!state.selectedResumeId && state.resumeList[0]?.id) {
      state.selectedResumeId = state.resumeList[0].id;
    }
    return true;
  }
  ElMessage.warning('请先前往【AI简历】模块完善您的简历');
  return false;
}

function markAppliedJob(jobId) {
  const normalizedJobId = Number(jobId);
  state.candidateJobs = state.candidateJobs.map((item) => (
    Number(item?.id) === normalizedJobId ? { ...item, applied: true } : item
  ));
  if (Number(state.activeCandidateJobDetail?.id) === normalizedJobId) {
    state.activeCandidateJobDetail = {
      ...state.activeCandidateJobDetail,
      applied: true,
    };
  }
  if (Number(state.detailPayload?.id) === normalizedJobId) {
    state.detailPayload = {
      ...state.detailPayload,
      applied: true,
    };
  }
}

async function quickApply(job) {
  if (!job?.id) {
    notifyError('未识别到有效的职位信息');
    return false;
  }
  if (job?.applied || isApplyingJob(job.id)) {
    return false;
  }
  if (!ensureCandidateResumeReady()) {
    return false;
  }

  state.candidateApplyingJobId = job.id;
  try {
    await request({
      url: '/sys/candidate/quickApply',
      method: 'post',
      data: {
        jobPostId: job.id,
        resumeId: state.selectedResumeId,
      },
    });
    markAppliedJob(job.id);
    showApplySuccessNotification();
    await refreshCandidateWorkspace();
    if (canShowKanbanTab.value) {
      await loadKanban();
    }
    return true;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '投递失败'));
    return false;
  } finally {
    state.candidateApplyingJobId = null;
  }
}

async function quickApplyAndCloseDetail(job) {
  const applied = await quickApply(job);
  if (applied) {
    state.detailDialogVisible = false;
  }
}

async function uploadResumeByFile(file) {
  const formData = new FormData();
  formData.append('file', file);
  try {
    setLoading('resumes', true);
    const resume = await request({
      url: '/sys/resume/uploadAndParse',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    state.detailDialogTitle = '简历解析结果';
    state.detailPayload = resume;
    state.detailDialogVisible = true;
    state.parsedResumeDialogVisible = true;
    notifySuccess('简历解析完成');
    await Promise.all([loadResumeList(), loadCandidateRecommendations()]);
  } catch (error) {
    notifyError(extractBusinessMessage(error, '简历解析失败'));
  } finally {
    setLoading('resumes', false);
  }
}

async function handleResumeUploadRequest(option) {
  const fileName = option?.file?.name || '';
  if (!/\.pdf$/i.test(fileName)) {
    notifyError('仅支持 PDF 格式');
    option?.onError?.(new Error('unsupported file type'));
    return;
  }
  try {
    await uploadResumeByFile(option.file);
    option?.onSuccess?.({}, option.file);
  } catch (error) {
    option?.onError?.(error);
  }
}

async function openCandidateJobDetail(jobId) {
  const matchedJob = filteredCandidateJobs.value.find((item) => String(item.id) === String(jobId))
    || state.recommendationList.find((item) => String(item.id) === String(jobId))
    || null;
  try {
    state.candidateJobSplitView = true;
    state.activeCandidateJobId = jobId;
    if (matchedJob) {
      state.activeCandidateJobDetail = { ...matchedJob };
    }
    setLoading('jobDetail', true);
    const data = await request({ url: `/sys/candidate/jobDetail/${jobId}` });
    if (String(state.activeCandidateJobId) === String(jobId)) {
      state.activeCandidateJobDetail = data;
    }
  } catch (error) {
    if (!matchedJob && String(state.activeCandidateJobId) === String(jobId)) {
      state.activeCandidateJobDetail = null;
    }
    notifyError(extractBusinessMessage(error, '加载职位详情失败'));
  } finally {
    if (String(state.activeCandidateJobId) === String(jobId)) {
      setLoading('jobDetail', false);
    }
  }
}

async function openScheduleDetail(scheduleId) {
  try {
    const data = await runAdminDetail(() => request({ url: `/sys/interview/schedule/detail/${scheduleId}` }));
    openDetailDialog('面试排期详情', data);
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载面试排期详情失败'));
  }
}

async function loadApplicationTimeline(applicationId) {
  try {
    const data = await request({ url: `/sys/application/timeline/${applicationId}` });
    state.applicationTimeline = data || [];
    state.applicationTimelineVisible = true;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载投递时间轴失败'));
  }
}

async function openOfferDetail(offerId) {
  try {
    const data = await request({ url: `/sys/offer/detail/${offerId}` });
    state.activeOfferDetail = data;
    state.offerDialogVisible = true;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载 Offer 详情失败'));
  }
}

async function openAdminOfferDetail(offerId) {
  try {
    const data = await runAdminDetail(() => request({ url: `/sys/offer/detail/${offerId}` }));
    openDetailDialog('Offer 详情', data);
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载 Offer 详情失败'));
  }
}

async function openTalentDetail(poolId) {
  try {
    const data = await runAdminDetail(() => request({ url: `/sys/talent/detail/${poolId}` }));
    openDetailDialog('人才池详情', data);
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载人才池详情失败'));
  }
}

async function openResumePoolDetail(resumeId) {
  try {
    const data = await runAdminDetail(() => request({ url: `/sys/resume/poolDetail/${resumeId}` }));
    openDetailDialog('简历库详情', data);
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载简历库详情失败'));
  }
}

async function openDictDetail(id) {
  try {
    const data = await runAdminDetail(() => request({ url: `/sys/dict/detail/${id}` }));
    openDetailDialog('字典项详情', data);
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载字典项详情失败'));
  }
}

async function openDepartmentDetail(id) {
  try {
    const data = await runAdminDetail(() => request({ url: `/sys/department/detail/${id}` }));
    openDetailDialog('部门详情', data);
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载部门详情失败'));
  }
}

async function confirmOffer(offer) {
  try {
    await request({
      url: `/sys/offer/candidateConfirm/${offer.id}`,
      method: 'post',
      data: {
        accept: offerConfirmForm.accept,
        remark: offerConfirmForm.remark,
      },
    });
    notifySuccess(offerConfirmForm.accept === 1 ? '已接受 Offer' : '已拒绝 Offer');
    state.offerDialogVisible = false;
    offerConfirmForm.accept = 1;
    offerConfirmForm.remark = '';
    await Promise.all([loadCandidateOffers(), loadCandidateOnboarding()]);
  } catch (error) {
    notifyError(extractBusinessMessage(error, 'Offer 操作失败'));
  }
}

async function submitOnboarding(offerId) {
  try {
    await request({
      url: `/sys/onboarding/submit/${offerId}`,
      method: 'post',
      data: { ...onboardingForm },
    });
    notifySuccess('入职资料已提交');
    state.onboardingDialogVisible = false;
    await loadCandidateOnboarding();
  } catch (error) {
    notifyError(extractBusinessMessage(error, '提交入职资料失败'));
  }
}

async function openOnboardingDialog(offerId) {
  state.selectedOnboardingOfferId = offerId;
  Object.keys(onboardingUploadState).forEach((key) => {
    onboardingUploadState[key] = false;
  });
  try {
    const data = await request({ url: `/sys/onboarding/detailByOffer/${offerId}` });
    Object.assign(onboardingForm, {
      realName: data?.realName || '',
      phone: data?.phone || '',
      email: data?.email || '',
      idCardNo: data?.idCardNo || '',
      bankAccountName: data?.bankAccountName || '',
      bankAccountNo: data?.bankAccountNo || '',
      bankName: data?.bankName || '',
      emergencyContactName: data?.emergencyContactName || '',
      emergencyContactPhone: data?.emergencyContactPhone || '',
      educationProofUrl: data?.educationProofUrl || '',
      identityCardFrontUrl: data?.identityCardFrontUrl || '',
      identityCardBackUrl: data?.identityCardBackUrl || '',
      address: data?.address || '',
      remark: data?.remark || '',
    });
  } catch {
    Object.assign(onboardingForm, {
      realName: '',
      phone: '',
      email: '',
      idCardNo: '',
      bankAccountName: '',
      bankAccountNo: '',
      bankName: '',
      emergencyContactName: '',
      emergencyContactPhone: '',
      educationProofUrl: '',
      identityCardFrontUrl: '',
      identityCardBackUrl: '',
      address: '',
      remark: '',
    });
  }
  state.onboardingDialogVisible = true;
}

async function confirmSchedule(scheduleId) {
  const actionKey = getScheduleActionKey(scheduleId, scheduleConfirmForm.accept);
  try {
    state.scheduleActionLoadingKey = actionKey;
    await request({
      url: `/sys/interview/schedule/confirm/${scheduleId}`,
      method: 'post',
      data: {
        accept: scheduleConfirmForm.accept,
        reason: scheduleConfirmForm.reason,
      },
    });
    notifySuccess(scheduleConfirmForm.accept === 1 ? '已确认面试安排' : '已拒绝面试安排');
    scheduleConfirmForm.accept = 1;
    scheduleConfirmForm.reason = '';
    await refreshScheduleList();
  } catch (error) {
    notifyError(extractBusinessMessage(error, '面试确认失败'));
  } finally {
    state.scheduleActionLoadingKey = '';
  }
}

async function matchResumeToJob(resumeId, jobPostId) {
  try {
    const data = await request({
      url: '/sys/resume/matchScore',
      method: 'post',
      data: { resumeId, jobPostId },
    });
    state.resumeMatchResult = data;
    state.resumeMatchDialogVisible = true;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '匹配评分失败'));
  }
}

async function openAdminJobDetail(row) {
  try {
    const data = await runAdminDetail(() => request({ url: `/sys/job/detail/${row.id}` }));
    state.detailDialogTitle = '职位详情';
    state.detailPayload = data;
    state.detailDialogVisible = true;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载职位详情失败'));
  }
}

function editAdminJob(row) {
  Object.assign(adminForms.job, {
    id: row.id,
    title: row.title,
    companyName: row.companyName,
    city: row.city,
    jobCategory: row.jobCategory,
    salaryMin: row.salaryMin,
    salaryMax: row.salaryMax,
    experienceRequirement: row.experienceRequirement,
    educationRequirement: row.educationRequirement,
    description: row.description,
    requiredSkills: row.requiredSkills,
    status: row.status,
    urgentFlag: row.urgentFlag,
  });
}

async function saveAdminJob() {
  if (!validateAdminJobForm()) return;
  try {
    await runAdminMutation(async () => {
      const isEdit = Boolean(adminForms.job.id);
      await request({
        url: isEdit ? `/sys/job/update/${adminForms.job.id}` : '/sys/job/create',
        method: 'post',
        data: {
          title: adminForms.job.title,
          companyName: adminForms.job.companyName,
          city: adminForms.job.city,
          jobCategory: adminForms.job.jobCategory,
          salaryMin: adminForms.job.salaryMin,
          salaryMax: adminForms.job.salaryMax,
          experienceRequirement: adminForms.job.experienceRequirement,
          educationRequirement: adminForms.job.educationRequirement,
          description: adminForms.job.description,
          requiredSkills: adminForms.job.requiredSkills,
          status: adminForms.job.status,
          urgentFlag: adminForms.job.urgentFlag,
        },
      });
      notifySuccess(isEdit ? '职位已更新' : '职位已创建');
      resetAdminJobForm();
      await Promise.all([
        loadAdminJobs(),
        loadCandidateJobs(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '保存职位失败'));
  }
}

async function changeJobStatus(row, status) {
  try {
    await runAdminMutation(async () => {
      await request({
        url: `/sys/job/changeStatus/${row.id}`,
        method: 'post',
        params: { status },
      });
      notifySuccess('职位状态已更新');
      await Promise.all([
        loadAdminJobs(),
        loadCandidateJobs(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '更新职位状态失败'));
  }
}

async function toggleUrgent(row) {
  try {
    await runAdminMutation(async () => {
      await request({
        url: `/sys/job/markUrgent/${row.id}`,
        method: 'post',
        params: { urgent: row.urgentFlag === 1 ? 0 : 1 },
      });
      notifySuccess('急招标记已更新');
      await Promise.all([
        loadAdminJobs(),
        loadCandidateJobs(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '更新急招标记失败'));
  }
}

async function deleteJob(row) {
  try {
    await ElMessageBox.confirm(`确认删除职位「${row.title}」吗？`, '删除职位', {
      type: 'warning',
    });
    await runAdminMutation(async () => {
      await request({
        url: `/sys/job/delete/${row.id}`,
        method: 'post',
      });
      notifySuccess('职位已删除');
      await Promise.all([
        loadAdminJobs(),
        loadCandidateJobs(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(extractBusinessMessage(error, '删除职位失败'));
    } else {
      notifyInfo('已取消删除');
    }
  }
}

function resetAdminJobForm() {
  Object.assign(adminForms.job, {
    id: null,
    title: '',
    companyName: '',
    city: '',
    jobCategory: '',
    salaryMin: null,
    salaryMax: null,
    experienceRequirement: '',
    educationRequirement: '',
    description: '',
    requiredSkills: '',
    status: 'OPEN',
    urgentFlag: 0,
  });
}

// Reuse the same state transition entry point for button actions and other admin workflows.
async function moveApplication(applicationId, targetStatus, remark = '') {
  try {
    await runAdminMutation(async () => {
      await request({
        url: '/sys/application/move',
        method: 'post',
        data: {
          applicationId,
          targetStatus,
          remark,
        },
      });
      notifySuccess('候选人状态已更新');
      await Promise.all([
        canShowKanbanTab.value ? loadKanban() : Promise.resolve(),
        loadApplicationList(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '流转候选人失败'));
    if (canShowKanbanTab.value) {
      await loadKanban();
    }
  }
}

async function batchMoveApplications(ids, targetStatus) {
  if (!ids.length) {
    notifyInfo('请先选择投递记录');
    return;
  }
  try {
    await runAdminMutation(async () => {
      await request({
        url: '/sys/application/batchMove',
        method: 'post',
        data: {
          applicationIds: ids,
          targetStatus,
        },
      });
      notifySuccess('批量流转成功');
      await Promise.all([
        canShowKanbanTab.value ? loadKanban() : Promise.resolve(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '批量流转失败'));
  }
}

// Persist drag-and-drop stage changes and roll back the temporary dragging state when finished.
async function handleKanbanColumnChange(targetStatus, event) {
  if (!canManageApplicationFlow.value) {
    if (canShowKanbanTab.value) {
      await loadKanban();
    }
    return;
  }
  const movedItem = event?.added?.element;
  if (!movedItem?.id) {
    return;
  }
  if (String(movedItem.status || '').toUpperCase() === targetStatus) {
    return;
  }
  state.kanbanMovingId = movedItem.id;
  try {
    await moveApplication(movedItem.id, targetStatus, `KANBAN_DRAG:${targetStatus}`);
  } finally {
    state.kanbanMovingId = null;
  }
}

async function loadCopilot(applicationId) {
  try {
    setLoading('copilot', true);
    const [copilot, detail] = await Promise.all([
      request({
        url: '/sys/application/generateCopilot',
        method: 'post',
        data: { applicationId },
      }),
      request({ url: `/sys/interview/detail/${applicationId}` }),
    ]);
    state.copilotData = copilot;
    state.interviewDetail = detail;
    state.adminSelectedApplicationId = applicationId;
    adminForms.evaluation.applicationId = applicationId;
    state.adminTab = 'interview';
    notifySuccess('AI 面试副驾已生成');
  } catch (error) {
    notifyError(extractBusinessMessage(error, '生成 AI 面试副驾失败'));
  } finally {
    setLoading('copilot', false);
  }
}

async function submitEvaluation() {
  if (!validateEvaluationForm()) return;
  try {
    await runAdminMutation(async () => {
      await request({
        url: '/sys/interview/evaluate',
        method: 'post',
        data: { ...adminForms.evaluation },
      });
      notifySuccess('面评提交成功');
      await Promise.all([
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
        canShowKanbanTab.value ? loadKanban() : Promise.resolve(),
        canShowInterviewTab.value ? loadAdminSchedules() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '提交面评失败'));
  }
}

function editSchedule(row) {
  Object.assign(adminForms.schedule, {
    editId: row.id,
    applicationId: row.applicationId,
    interviewerUserId: row.interviewerUserId,
    scheduledTime: formatScheduleDateTime(row.scheduledTime),
    durationMinutes: row.durationMinutes,
    meetingType: row.meetingType,
    meetingLink: row.meetingLink,
    meetingAddress: row.meetingAddress,
    remark: row.remark,
  });
  scheduleCalendar.selectedDate = formatDateKey(row.scheduledTime);
  scheduleCalendar.panelDate = parseDateTimeValue(row.scheduledTime) || new Date();
  loadScheduleCalendarAvailability();
}

async function saveSchedule() {
  if (!validateScheduleForm()) return;
  try {
    await runAdminMutation(async () => {
      const isEdit = Boolean(adminForms.schedule.editId);
      await request({
        url: isEdit ? `/sys/interview/schedule/update/${adminForms.schedule.editId}` : '/sys/interview/schedule/create',
        method: 'post',
        data: {
          applicationId: adminForms.schedule.applicationId,
          interviewerUserId: adminForms.schedule.interviewerUserId,
          scheduledTime: adminForms.schedule.scheduledTime,
          durationMinutes: adminForms.schedule.durationMinutes,
          meetingType: adminForms.schedule.meetingType,
          meetingLink: adminForms.schedule.meetingLink,
          meetingAddress: adminForms.schedule.meetingAddress,
          remark: adminForms.schedule.remark,
        },
      });
      notifySuccess(isEdit ? '面试排期已更新' : '面试排期已创建');
      resetScheduleForm();
      await Promise.all([
        loadAdminSchedules(),
        loadCandidateSchedules(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '保存面试排期失败'));
  }
}

async function scheduleAction(action, row, payload) {
  try {
    await runAdminMutation(async () => {
      if (action === 'notify' && payload?.data?.target === 'ALL') {
        await Promise.all([
          request({
            url: `/sys/interview/schedule/${action}/${row.id}`,
            method: 'post',
            data: { ...payload.data, target: 'CANDIDATE' },
          }),
          request({
            url: `/sys/interview/schedule/${action}/${row.id}`,
            method: 'post',
            data: { ...payload.data, target: 'INTERVIEWER' },
          }),
        ]);
      } else {
        const config = {
          url: `/sys/interview/schedule/${action}/${row.id}`,
          method: 'post',
        };
        if (payload?.params) config.params = payload.params;
        if (payload?.data) config.data = payload.data;
        await request(config);
      }
      notifySuccess('排期操作成功');
      await Promise.all([
        loadAdminSchedules(),
        loadCandidateSchedules(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '排期操作失败'));
  }
}

function resetScheduleForm() {
  Object.assign(adminForms.schedule, {
    editId: null,
    applicationId: null,
    interviewerUserId: null,
    scheduledTime: '',
    durationMinutes: 60,
    meetingType: 'ONLINE',
    meetingLink: '',
    meetingAddress: '',
    remark: '',
  });
  scheduleCalendar.panelDate = new Date();
  scheduleCalendar.selectedDate = formatDateKey(scheduleCalendar.panelDate);
  scheduleCalendar.busySchedules = [];
}

async function createOffer() {
  if (!validateOfferForm()) return;
  try {
    await runAdminMutation(async () => {
      await request({
        url: '/sys/offer/create',
        method: 'post',
        data: {
          applicationId: adminForms.offer.applicationId,
          offerTitle: adminForms.offer.offerTitle,
          offerContent: adminForms.offer.offerContent,
          salaryMonthly: adminForms.offer.salaryMonthly,
          expectedOnboardDate: adminForms.offer.expectedOnboardDate,
          remark: adminForms.offer.remark,
        },
      });
      notifySuccess('Offer 已创建');
      resetOfferForm();
      await Promise.all([
        loadAdminOffers(),
        loadCandidateOffers(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '创建 Offer 失败'));
  }
}

function resetOfferForm() {
  Object.assign(adminForms.offer, {
    applicationId: null,
    offerTitle: '',
    offerContent: '',
    salaryMonthly: null,
    expectedOnboardDate: '',
    remark: '',
  });
}

async function operateOffer(row, action) {
  try {
    await runAdminMutation(async () => {
      if (action === 'reject') {
        const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回 Offer', { inputValue: '' });
        await request({
          url: `/sys/offer/reject/${row.id}`,
          method: 'post',
          data: { remark: value || '' },
        });
      } else {
        await request({
          url: `/sys/offer/${action}/${row.id}`,
          method: 'post',
        });
      }
      notifySuccess('Offer 状态已更新');
      await Promise.all([
        loadAdminOffers(),
        loadCandidateOffers(),
        loadCandidateOnboarding(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(extractBusinessMessage(error, 'Offer 操作失败'));
    } else {
      notifyInfo('已取消操作');
    }
  }
}

async function reviewOnboarding(row, pass) {
  try {
    await runAdminMutation(async () => {
      if (pass) {
        await request({
          url: `/sys/onboarding/verify/${row.id}`,
          method: 'post',
        });
      } else {
        const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回入职资料', { inputValue: '' });
        await request({
          url: `/sys/onboarding/reject/${row.id}`,
          method: 'post',
          data: { reason: value || '' },
        });
      }
      notifySuccess(pass ? '入职资料已通过' : '入职资料已驳回');
      await Promise.all([
        loadAdminOnboarding(),
        loadCandidateOnboarding(),
        canShowDashboardTab.value ? loadAdminDashboard() : Promise.resolve(),
      ]);
    });
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(extractBusinessMessage(error, '审核入职资料失败'));
    } else {
      notifyInfo('已取消操作');
    }
  }
}

async function openHcDetail(row) {
  try {
    const data = await runAdminDetail(() => request({ url: `/sys/hc/detail/${row.id}` }));
    state.detailDialogTitle = 'HC 详情';
    state.detailPayload = data;
    state.detailDialogVisible = true;
  } catch (error) {
    notifyError(extractBusinessMessage(error, '加载 HC 详情失败'));
  }
}

function editHc(row) {
  Object.assign(adminForms.hc, {
    editId: row.id,
    deptId: row.deptId,
    jobTitle: row.jobTitle,
    levelName: row.levelName,
    headcount: row.headcount,
    budgetMin: row.budgetMin,
    budgetMax: row.budgetMax,
    urgency: row.urgency,
    reason: row.reason,
    managerApproverUserId: row.managerApproverUserId,
    hrbpApproverUserId: row.hrbpApproverUserId,
    remark: row.remark,
  });
}

async function saveHc() {
  if (!validateHcForm()) return;
  try {
    await runAdminMutation(async () => {
      const isEdit = Boolean(adminForms.hc.editId);
      await request({
        url: isEdit ? `/sys/hc/update/${adminForms.hc.editId}` : '/sys/hc/create',
        method: 'post',
        data: {
          deptId: adminForms.hc.deptId,
          jobTitle: adminForms.hc.jobTitle,
          levelName: adminForms.hc.levelName,
          headcount: adminForms.hc.headcount,
          budgetMin: adminForms.hc.budgetMin,
          budgetMax: adminForms.hc.budgetMax,
          urgency: adminForms.hc.urgency,
          reason: adminForms.hc.reason,
          managerApproverUserId: adminForms.hc.managerApproverUserId,
          hrbpApproverUserId: adminForms.hc.hrbpApproverUserId,
          remark: adminForms.hc.remark,
        },
      });
      notifySuccess(isEdit ? 'HC 已更新' : 'HC 已创建');
      resetHcForm();
      await loadHcList();
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '保存 HC 失败'));
  }
}

async function operateHc(row, action) {
  try {
    await runAdminMutation(async () => {
      if (action === 'reject') {
        const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回 HC', { inputValue: '' });
        await request({
          url: `/sys/hc/reject/${row.id}`,
          method: 'post',
          data: { reason: value || '' },
        });
      } else if (action === 'cancel') {
        await request({
          url: `/sys/hc/cancel/${row.id}`,
          method: 'post',
          params: { reason: '主动取消' },
        });
      } else {
        await request({
          url: `/sys/hc/${action}/${row.id}`,
          method: 'post',
        });
      }
      notifySuccess('HC 流程已更新');
      await loadHcList();
    });
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(extractBusinessMessage(error, 'HC 操作失败'));
    } else {
      notifyInfo('已取消操作');
    }
  }
}

function resetHcForm() {
  Object.assign(adminForms.hc, {
    editId: null,
    deptId: null,
    jobTitle: '',
    levelName: '',
    headcount: 1,
    budgetMin: null,
    budgetMax: null,
    urgency: 'MEDIUM',
    reason: '',
    managerApproverUserId: null,
    hrbpApproverUserId: null,
    remark: '',
  });
}

function fillTalentFromResume(row) {
  Object.assign(adminForms.talent, {
    candidateUserId: row.userId,
    resumeId: row.resumeId,
    ownerUserId: 2,
    source: 'RESUME_POOL',
    poolStatus: 'RESERVE',
    tags: row.coreSkills,
    remark: row.recentCompany || '',
  });
  if (allowedAdminTabs.value.includes('talent')) {
    state.adminTab = 'talent';
  }
  notifySuccess('已回填到人才池表单，请补充后保存');
}

async function saveTalent() {
  if (!validateTalentForm()) return;
  try {
    await runAdminMutation(async () => {
      await request({
        url: '/sys/talent/upsert',
        method: 'post',
        data: { ...adminForms.talent },
      });
      notifySuccess('人才池记录已保存');
      await loadTalentList();
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '保存人才池失败'));
  }
}

async function moveTalentStatus(row, status) {
  try {
    await runAdminMutation(async () => {
      await request({
        url: `/sys/talent/moveStatus/${row.id}`,
        method: 'post',
        params: { status },
      });
      notifySuccess('人才状态已更新');
      await loadTalentList();
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '更新人才状态失败'));
  }
}

async function blacklistTalent(row) {
  try {
    await runAdminMutation(async () => {
      const { value } = await ElMessageBox.prompt('请输入黑名单原因', '加入黑名单', { inputValue: '' });
      await request({
        url: `/sys/talent/blacklist/${row.id}`,
        method: 'post',
        data: { reason: value || '' },
      });
      notifySuccess('已加入黑名单');
      await loadTalentList();
    });
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(extractBusinessMessage(error, '加入黑名单失败'));
    } else {
      notifyInfo('已取消操作');
    }
  }
}

async function removeTalentBlacklist(row) {
  try {
    await runAdminMutation(async () => {
      await request({
        url: `/sys/talent/removeBlacklist/${row.id}`,
        method: 'post',
      });
      notifySuccess('已移出黑名单');
      await loadTalentList();
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '移出黑名单失败'));
  }
}

async function saveDict() {
  if (!validateDictForm()) return;
  try {
    await runAdminMutation(async () => {
      const isEdit = Boolean(adminForms.dict.id);
      await request({
        url: isEdit ? `/sys/dict/update/${adminForms.dict.id}` : '/sys/dict/create',
        method: 'post',
        data: {
          dictType: adminForms.dict.dictType,
          dictCode: adminForms.dict.dictCode,
          dictLabel: adminForms.dict.dictLabel,
          sortNo: adminForms.dict.sortNo,
          enabled: adminForms.dict.enabled,
          remark: adminForms.dict.remark,
        },
      });
      notifySuccess(isEdit ? '字典项已更新' : '字典项已创建');
      resetDictForm();
      await loadSystemData();
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '保存字典项失败'));
  }
}

function editDict(row) {
  Object.assign(adminForms.dict, {
    id: row.id,
    dictType: row.dictType,
    dictCode: row.dictCode,
    dictLabel: row.dictLabel,
    sortNo: row.sortNo,
    enabled: row.enabled,
    remark: row.remark,
  });
}

async function deleteDict(row) {
  try {
    await runAdminMutation(async () => {
      await request({
        url: `/sys/dict/delete/${row.id}`,
        method: 'post',
      });
      notifySuccess('字典项已删除');
      await loadSystemData();
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '删除字典项失败'));
  }
}

async function refreshDictCache() {
  try {
    await runAdminMutation(async () => {
      await request({
        url: `/sys/dict/refresh/${adminForms.dict.dictType || adminFilters.dictType || 'education_level'}`,
        method: 'post',
      });
      notifySuccess('字典缓存已刷新');
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '刷新字典缓存失败'));
  }
}

function resetDictForm() {
  Object.assign(adminForms.dict, {
    id: null,
    dictType: adminFilters.dictType || 'education_level',
    dictCode: '',
    dictLabel: '',
    sortNo: 0,
    enabled: 1,
    remark: '',
  });
}

async function saveDepartment() {
  if (!validateDepartmentForm()) return;
  try {
    await runAdminMutation(async () => {
      const isEdit = Boolean(adminForms.department.id);
      await request({
        url: isEdit ? `/sys/department/update/${adminForms.department.id}` : '/sys/department/create',
        method: 'post',
        data: {
          parentId: adminForms.department.parentId,
          name: adminForms.department.name,
          managerUserId: adminForms.department.managerUserId,
          sortNo: adminForms.department.sortNo,
        },
      });
      notifySuccess(isEdit ? '部门已更新' : '部门已创建');
      resetDepartmentForm();
      await loadSystemData();
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '保存部门失败'));
  }
}

function editDepartment(row) {
  Object.assign(adminForms.department, {
    id: row.id,
    parentId: row.parentId,
    name: row.name,
    managerUserId: row.managerUserId,
    sortNo: row.sortNo,
  });
}

async function deleteDepartment(row) {
  try {
    await runAdminMutation(async () => {
      await request({
        url: `/sys/department/delete/${row.id}`,
        method: 'post',
      });
      notifySuccess('部门已删除');
      await loadSystemData();
    });
  } catch (error) {
    notifyError(extractBusinessMessage(error, '删除部门失败'));
  }
}

function resetDepartmentForm() {
  Object.assign(adminForms.department, {
    id: null,
    parentId: 0,
    name: '',
    managerUserId: null,
    sortNo: 0,
  });
}

function openDetailDialog(title, payload) {
  state.detailDialogTitle = title;
  state.detailPayload = payload;
  state.detailDialogVisible = true;
}

function offerDetailEntries(offer) {
  if (!offer) return [];
  return Object.entries(offer).map(([key, value]) => ({
    key,
    label: offerFieldLabelMap[key] || key,
    value: typeof value === 'string' ? normalizeJsonText(value) : value,
  }));
}

function copyText(text) {
  navigator.clipboard?.writeText?.(String(text || ''));
  notifySuccess('已复制');
}

function formatDashboardRate(value) {
  const numeric = Number(value || 0);
  return Number.isFinite(numeric) ? numeric.toFixed(1) : '0.0';
}

function ensureDashboardChartHost(element, retryRender, retryCount = 0) {
  if (!element) return false;
  if (element.clientWidth > 0 && element.clientHeight > 0) {
    return true;
  }
  if (retryCount < 2) {
    requestAnimationFrame(() => retryRender(retryCount + 1));
  }
  return false;
}

function getDashboardFunnelSeriesData() {
  const statusCount = state.dashboard.conversion?.statusCount || {};
  const data = [
    { name: '已投递', value: Number(statusCount.APPLIED || 0) },
    { name: '初筛中', value: Number(statusCount.SCREENING || 0) },
    { name: '面试中', value: Number(statusCount.INTERVIEW || 0) },
    { name: '已发Offer', value: Number(statusCount.OFFERED || 0) },
  ];
  const hasRealData = data.some((item) => item.value > 0);
  if (hasRealData) {
    return { data, hasRealData: true };
  }
  return {
    hasRealData: false,
    data: [
      { name: '已投递', value: 4 },
      { name: '初筛中', value: 3 },
      { name: '面试中', value: 2 },
      { name: '已发Offer', value: 1 },
    ],
  };
}

function renderDashboardFunnelChart(retryCount = 0) {
  if (!dashboardFunnelRef.value) return;
  if (!ensureDashboardChartHost(dashboardFunnelRef.value, renderDashboardFunnelChart, retryCount)) return;
  if (!dashboardFunnelChart) {
    dashboardFunnelChart = echarts.init(dashboardFunnelRef.value);
  }

  const { data, hasRealData } = getDashboardFunnelSeriesData();

  dashboardFunnelChart.setOption({
    color: ['#fb923c', '#f97316', '#ea580c', '#c2410c'],
    tooltip: { trigger: 'item' },
    graphic: hasRealData
      ? []
      : [
          {
            type: 'text',
            left: 'center',
            top: 'middle',
            style: {
              text: '当前暂无真实漏斗数据，先展示占位流转',
              fill: '#98a2b3',
              fontSize: 13,
              fontWeight: 500,
            },
          },
        ],
    series: [
      {
        type: 'funnel',
        left: '8%',
        top: 12,
        bottom: 12,
        width: '84%',
        minSize: '18%',
        maxSize: '100%',
        sort: 'descending',
        gap: 4,
        label: {
          color: '#fff7ed',
          formatter: '{b}  {c}',
        },
        itemStyle: {
          borderColor: '#ffffff',
          borderWidth: 2,
          borderRadius: 6,
        },
        data,
      },
    ],
  });

  dashboardFunnelChart.resize();
}

function renderDashboardCategoryChart(retryCount = 0) {
  if (!dashboardCategoryRef.value) return;
  if (!ensureDashboardChartHost(dashboardCategoryRef.value, renderDashboardCategoryChart, retryCount)) return;
  if (!dashboardCategoryChart) {
    dashboardCategoryChart = echarts.init(dashboardCategoryRef.value);
  }

  const rows = state.dashboard.jobCategoryDistribution || [];
  dashboardCategoryChart.setOption({
    color: ['#f97316', '#fb923c', '#fdba74', '#f59e0b', '#facc15', '#fb7185'],
    tooltip: { trigger: 'item' },
    legend: {
      bottom: 0,
      icon: 'circle',
      textStyle: { color: '#475467' },
    },
    series: [
      {
        type: 'pie',
        radius: ['46%', '72%'],
        center: ['50%', '44%'],
        itemStyle: {
          borderColor: '#ffffff',
          borderWidth: 2,
        },
        label: {
          color: '#344054',
          formatter: '{b}\\n{d}%',
        },
        data: rows,
      },
    ],
  });

  dashboardCategoryChart.resize();
}

function renderDashboardTrendChart(retryCount = 0) {
  if (!dashboardTrendRef.value) return;
  if (!ensureDashboardChartHost(dashboardTrendRef.value, renderDashboardTrendChart, retryCount)) return;
  if (!dashboardTrendChart) {
    dashboardTrendChart = echarts.init(dashboardTrendRef.value);
  }

  const rows = state.dashboard.applicationTrend || [];
  dashboardTrendChart.setOption({
    color: ['#f97316', '#0ea5e9', '#10b981'],
    tooltip: { trigger: 'axis' },
    legend: {
      top: 0,
      textStyle: { color: '#475467' },
    },
    grid: {
      left: 36,
      right: 18,
      top: 42,
      bottom: 28,
      containLabel: true,
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: rows.map((item) => item.date),
      axisLine: { lineStyle: { color: '#d0d5dd' } },
      axisLabel: { color: '#667085' },
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#eaecf0' } },
      axisLabel: { color: '#667085' },
    },
    series: [
      {
        name: '投递',
        type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(249, 115, 22, 0.12)' },
        data: rows.map((item) => Number(item.appliedCount || 0)),
      },
      {
        name: '面试',
        type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(14, 165, 233, 0.1)' },
        data: rows.map((item) => Number(item.interviewCount || 0)),
      },
      {
        name: 'Offer',
        type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(16, 185, 129, 0.1)' },
        data: rows.map((item) => Number(item.offerCount || 0)),
      },
    ],
  });

  dashboardTrendChart.resize();
}

// Refresh all dashboard charts together after the shared data payload is updated.
function renderDashboardCharts() {
  renderDashboardFunnelChart();
  renderDashboardCategoryChart();
  renderDashboardTrendChart();
}

// Rebuild the interviewer copilot radar chart whenever the current metric set changes.
function renderCopilotRadarChart() {
  if (!copilotRadarRef.value || !copilotRadarMetrics.value.length) {
    return;
  }
  if (!copilotRadarChart) {
    copilotRadarChart = echarts.init(copilotRadarRef.value);
  }
  copilotRadarChart.setOption({
    animationDuration: 500,
    color: ['#f97316'],
    tooltip: {
      trigger: 'item',
    },
    radar: {
      radius: '64%',
      splitNumber: 5,
      axisName: {
        color: '#475569',
        fontSize: 13,
      },
      splitArea: {
        areaStyle: {
          color: ['rgba(249, 115, 22, 0.05)', 'rgba(249, 115, 22, 0.02)'],
        },
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(249, 115, 22, 0.16)',
        },
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(148, 163, 184, 0.3)',
        },
      },
      indicator: copilotRadarMetrics.value.map((item) => ({
        name: item.label,
        max: 100,
      })),
    },
    series: [
      {
        type: 'radar',
        symbol: 'circle',
        symbolSize: 7,
        data: [
          {
            value: copilotRadarMetrics.value.map((item) => item.value),
            name: '能力匹配度',
            areaStyle: {
              color: 'rgba(249, 115, 22, 0.22)',
            },
            lineStyle: {
              width: 3,
              color: '#f97316',
            },
            itemStyle: {
              color: '#ea580c',
            },
          },
        ],
      },
    ],
  });
}

function resizeCopilotRadarChart() {
  copilotRadarChart?.resize();
}

function resizeDashboardCharts() {
  dashboardFunnelChart?.resize();
  dashboardCategoryChart?.resize();
  dashboardTrendChart?.resize();
}

watch(
  () => [state.copilotData, state.adminTab],
  async ([copilotData, adminTab]) => {
    if (!copilotData || adminTab !== 'interview') {
      return;
    }
    await nextTick();
    renderCopilotRadarChart();
  },
  { deep: true }
);

watch(
  () => [state.dashboard.conversion, state.dashboard.jobCategoryDistribution, state.dashboard.applicationTrend, state.adminTab],
  async ([conversion, jobCategoryDistribution, applicationTrend, adminTab]) => {
    if ((!conversion && !jobCategoryDistribution?.length && !applicationTrend?.length) || adminTab !== 'dashboard') {
      return;
    }
    await nextTick();
    renderDashboardCharts();
  },
  { deep: true }
);

watch(
  () => [canAccessAdminSpace.value, allowedAdminTabs.value.join(','), state.activeSpace],
  ([canUseAdminSpace, allowedTabs]) => {
    const firstAllowedTab = allowedTabs.split(',').filter(Boolean)[0] || 'dashboard';
    if (!canUseAdminSpace && ['admin', 'hr', 'interviewer'].includes(state.activeSpace)) {
      state.activeSpace = 'candidate';
    }
    if (state.activeSpace !== 'candidate' && !allowedAdminTabs.value.includes(state.adminTab)) {
      state.adminTab = firstAllowedTab;
    }
  },
  { immediate: true }
);

watch(
  () => [state.activeSpace, state.adminTab],
  ([activeSpace, adminTab]) => {
    if (activeSpace !== 'admin') {
      return;
    }
    if (adminTab === 'system') {
      state.adminTopNav = 'system';
      return;
    }
    if (!['console', 'dashboard'].includes(state.adminTopNav)) {
      state.adminTopNav = 'dashboard';
    }
  },
  { immediate: true }
);

watch(
  () => adminForms.schedule.interviewerUserId,
  (interviewerUserId, previousValue) => {
    if (interviewerUserId === previousValue) {
      return;
    }
    if (!interviewerUserId) {
      scheduleCalendar.busySchedules = [];
      return;
    }
    loadScheduleCalendarAvailability();
  }
);

watch(
  () => [state.candidateJobSplitView, filteredCandidateJobs.value.map((item) => String(item.id)).join(','), String(state.activeCandidateJobId || '')],
  ([splitView, jobKeys, activeJobId]) => {
    if (!splitView) {
      return;
    }
    const ids = jobKeys ? jobKeys.split(',').filter(Boolean) : [];
    if (!ids.length) {
      state.activeCandidateJobId = null;
      state.activeCandidateJobDetail = null;
      return;
    }
    if (activeJobId && ids.includes(activeJobId)) {
      return;
    }
    state.activeCandidateJobId = null;
    state.activeCandidateJobDetail = null;
  }
);

watch(
  () => [state.activeSpace, state.adminTab, state.loadingMap.kanban],
  async ([activeSpace, adminTab, kanbanLoading]) => {
    if (activeSpace !== 'hr' || adminTab !== 'kanban' || kanbanLoading) {
      return;
    }
    await nextTick();
    syncHrKanbanTrackWidth();
  }
);

onMounted(() => {
  window.addEventListener('resize', resizeCopilotRadarChart);
  window.addEventListener('resize', resizeDashboardCharts);
  window.addEventListener('resize', syncHrKanbanTrackWidth);
  bootstrap();
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCopilotRadarChart);
  window.removeEventListener('resize', resizeDashboardCharts);
  window.removeEventListener('resize', syncHrKanbanTrackWidth);
  copilotRadarChart?.dispose();
  copilotRadarChart = null;
  dashboardFunnelChart?.dispose();
  dashboardCategoryChart?.dispose();
  dashboardTrendChart?.dispose();
  dashboardFunnelChart = null;
  dashboardCategoryChart = null;
  dashboardTrendChart = null;
});
</script>

<template>
  <div class="app-shell">
    <div v-if="isLoggedIn" class="portal-sticky-shell">
      <header class="sidebar boss-header">
        <div
          v-if="isLoggedIn && state.activeSpace === 'candidate' && state.candidateTab === 'jobs' && !state.candidateJobSplitView"
          class="boss-header-main homepage-header-main"
        >
          <div class="boss-header-left">
            <div class="brand">
              <span class="brand-logo">MOSS直聘</span>
            </div>

            <nav v-if="isLoggedIn && state.activeSpace === 'candidate'" class="boss-main-nav">
              <button
                type="button"
                class="boss-nav-link"
                :class="{ 'is-active': state.activeSpace === 'candidate' && state.candidateTab === 'jobs' && !state.candidateJobSplitView }"
                @click="state.activeSpace = 'candidate'; state.candidateTab = 'jobs'; state.candidateJobSplitView = false"
              >
                首页
              </button>
              <button
                type="button"
                class="boss-nav-link"
                :class="{ 'is-active': state.activeSpace === 'candidate' && state.candidateTab === 'jobs' && state.candidateJobSplitView }"
                @click="state.activeSpace = 'candidate'; state.candidateTab = 'jobs'; state.candidateJobSplitView = true"
              >
                职位
              </button>
              <button
                type="button"
                class="boss-nav-link"
                :class="{ 'is-active': state.activeSpace === 'candidate' && state.candidateTab === 'resumes' }"
                @click="state.activeSpace = 'candidate'; state.candidateTab = 'resumes'"
              >
                AI 简历
              </button>
            </nav>

            <nav v-else-if="state.activeSpace === 'admin'" class="boss-main-nav boss-admin-nav">
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTopNav === 'console' }" @click="activateAdminTopNav('console', 'dashboard')">控制台</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTopNav === 'dashboard' }" @click="activateAdminTopNav('dashboard', 'dashboard')">招聘效能驾驶舱</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTopNav === 'system' }" @click="activateAdminTopNav('system', 'system')">系统配置</button>
            </nav>

            <nav v-else-if="state.activeSpace === 'hr'" class="boss-main-nav boss-admin-nav">
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'hc' }" @click="switchToHrTab('hc')">HC审批</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'jobs' }" @click="switchToHrTab('jobs')">职位管理</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'resumes' }" @click="switchToHrTab('resumes')">简历库</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'kanban' }" @click="switchToHrTab('kanban')">面试看板</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'interview' }" @click="switchToHrTab('interview')">面试工作台</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'offer' }" @click="switchToHrTab('offer')">Offer管理</button>
            </nav>

            <nav v-else-if="state.activeSpace === 'interviewer'" class="boss-main-nav boss-admin-nav">
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'kanban' }" @click="switchToInterviewerTab('kanban')">面试看板</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'interview' }" @click="switchToInterviewerTab('interview')">面试工作台</button>
            </nav>

            <el-button
              v-if="state.activeSpace === 'candidate'"
              text
              class="header-resume-link"
              @click="state.activeSpace = 'candidate'; state.candidateTab = 'resumes'"
            >
              + 管理我的简历
            </el-button>
          </div>

          <div class="boss-header-right">
            <div v-if="isLoggedIn && state.activeSpace === 'candidate' && state.candidateTab === 'jobs' && state.candidateJobSplitView" class="job-header-tools">
              <el-button
                text
                class="header-resume-link"
                @click="state.activeSpace = 'candidate'; state.candidateTab = 'resumes'"
              >
                + 管理我的简历
              </el-button>
              <div class="global-search-bar header-search-bar compact">
                <el-input
                  v-model="state.keyword"
                  size="large"
                  placeholder="搜索职位名称、公司、城市或技能关键词"
                  clearable
                  @keyup.enter="searchCandidateJobs"
                />
                <el-button type="primary" size="large" :icon="Search" @click="searchCandidateJobs">搜索职位</el-button>
              </div>
            </div>

            <el-dropdown v-if="isLoggedIn" placement="bottom-end" trigger="click">
              <div class="profile-panel boss-user-center">
                <div class="boss-user-avatar" aria-hidden="true">
                  <svg width="40" height="40" viewBox="0 0 40 40" xmlns="http://www.w3.org/2000/svg">
                    <circle cx="20" cy="20" r="20" fill="#243746" />
                    <circle cx="20" cy="14.5" r="7" fill="#cbd5e1" />
                    <path d="M8.5 34.5c1.4-6.8 6.7-10.6 11.5-10.6s10.1 3.8 11.5 10.6" fill="#cbd5e1" />
                  </svg>
                </div>
                <div class="boss-user-meta">
                  <strong>{{ state.user?.username }}</strong>
                  <span>{{ currentRoleLabel }}</span>
                </div>
                <span class="boss-user-caret"></span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>

        <div v-else class="boss-header-main jobpage-header-main">
          <div class="boss-header-left">
            <div class="brand">
              <span class="brand-logo">MOSS直聘</span>
            </div>

            <nav v-if="isLoggedIn && state.activeSpace === 'candidate'" class="boss-main-nav">
              <button
                type="button"
                class="boss-nav-link"
                :class="{ 'is-active': state.activeSpace === 'candidate' && state.candidateTab === 'jobs' && !state.candidateJobSplitView }"
                @click="state.activeSpace = 'candidate'; state.candidateTab = 'jobs'; state.candidateJobSplitView = false"
              >
                首页
              </button>
              <button
                type="button"
                class="boss-nav-link"
                :class="{ 'is-active': state.activeSpace === 'candidate' && state.candidateTab === 'jobs' && state.candidateJobSplitView }"
                @click="state.activeSpace = 'candidate'; state.candidateTab = 'jobs'; state.candidateJobSplitView = true"
              >
                职位
              </button>
              <button
                type="button"
                class="boss-nav-link"
                :class="{ 'is-active': state.activeSpace === 'candidate' && state.candidateTab === 'resumes' }"
                @click="state.activeSpace = 'candidate'; state.candidateTab = 'resumes'"
              >
                AI 简历
              </button>
            </nav>

            <nav v-else-if="state.activeSpace === 'admin'" class="boss-main-nav boss-admin-nav">
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTopNav === 'console' }" @click="activateAdminTopNav('console', 'dashboard')">控制台</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTopNav === 'dashboard' }" @click="activateAdminTopNav('dashboard', 'dashboard')">招聘效能驾驶舱</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTopNav === 'system' }" @click="activateAdminTopNav('system', 'system')">系统配置</button>
            </nav>

            <nav v-else-if="state.activeSpace === 'hr'" class="boss-main-nav boss-admin-nav">
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'hc' }" @click="switchToHrTab('hc')">HC审批</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'jobs' }" @click="switchToHrTab('jobs')">职位管理</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'resumes' }" @click="switchToHrTab('resumes')">简历库</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'kanban' }" @click="switchToHrTab('kanban')">面试看板</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'interview' }" @click="switchToHrTab('interview')">面试工作台</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'offer' }" @click="switchToHrTab('offer')">Offer管理</button>
            </nav>

            <nav v-else-if="state.activeSpace === 'interviewer'" class="boss-main-nav boss-admin-nav">
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'kanban' }" @click="switchToInterviewerTab('kanban')">面试看板</button>
              <button type="button" class="boss-nav-link boss-admin-link" :class="{ 'is-active': state.adminTab === 'interview' }" @click="switchToInterviewerTab('interview')">面试工作台</button>
            </nav>
          </div>

          <div class="boss-header-right">
            <div v-if="isLoggedIn && state.activeSpace === 'candidate' && state.candidateTab === 'jobs' && state.candidateJobSplitView" class="job-header-tools">
              <el-button
                text
                class="header-resume-link"
                @click="state.activeSpace = 'candidate'; state.candidateTab = 'resumes'"
              >
                + 管理我的简历
              </el-button>
              <div class="global-search-bar header-search-bar compact">
                <el-input
                  v-model="state.keyword"
                  size="large"
                  placeholder="搜索职位名称、公司、城市或技能关键词"
                  clearable
                  @keyup.enter="searchCandidateJobs"
                />
                <el-button type="primary" size="large" :icon="Search" @click="searchCandidateJobs">搜索职位</el-button>
              </div>
            </div>

            <el-dropdown v-if="isLoggedIn" placement="bottom-end" trigger="click">
              <div class="profile-panel boss-user-center">
                <div class="boss-user-avatar" aria-hidden="true">
                  <svg width="40" height="40" viewBox="0 0 40 40" xmlns="http://www.w3.org/2000/svg">
                    <circle cx="20" cy="20" r="20" fill="#243746" />
                    <circle cx="20" cy="14.5" r="7" fill="#cbd5e1" />
                    <path d="M8.5 34.5c1.4-6.8 6.7-10.6 11.5-10.6s10.1 3.8 11.5 10.6" fill="#cbd5e1" />
                  </svg>
                </div>
                <div class="boss-user-meta">
                  <strong>{{ state.user?.username }}</strong>
                  <span>{{ currentRoleLabel }}</span>
                </div>
                <span class="boss-user-caret"></span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </header>

      <section
        v-if="isLoggedIn && state.activeSpace === 'candidate' && state.candidateTab === 'jobs' && !state.candidateJobSplitView"
        class="homepage-search-shell"
      >
        <div class="homepage-search-inner">
          <div class="global-search-bar header-search-bar homepage">
            <el-input
              v-model="state.keyword"
              size="large"
              placeholder="搜索职位名称、公司、城市或技能关键词"
              clearable
              @keyup.enter="searchCandidateJobs"
            />
            <el-button type="primary" size="large" :icon="Search" @click="searchCandidateJobs">搜索职位</el-button>
          </div>
          <div class="homepage-hot-tags">
            <span class="hot-tags-label">热门职位：</span>
            <span class="hot-tag-item" @click="state.keyword = '城市经理'; searchCandidateJobs()">城市经理</span>
            <span class="hot-tag-item" @click="state.keyword = '游戏运营'; searchCandidateJobs()">游戏运营</span>
            <span class="hot-tag-item" @click="state.keyword = '线下拓展运营'; searchCandidateJobs()">线下拓展运营</span>
            <span class="hot-tag-item" @click="state.keyword = '地产招商'; searchCandidateJobs()">地产招商</span>
          </div>
        </div>
      </section>
    </div>

    <main class="content main-content-wrapper" :class="{ 'auth-main-content': !isLoggedIn }">
      <section v-if="!isLoggedIn" class="auth-layout">
        <div class="page-wrapper">
          <div class="top-navbar">
            <span class="top-navbar-logo">MOSS直聘</span>
          </div>
          <div class="bg-layer top-green"></div>
          <div class="bg-layer bottom-white"></div>
          <div class="content-container">
            <div class="left-text-area">
              <section class="auth-narrative">
                <div class="auth-narrative-copy">
                  <span class="auth-visual-tag">Recruitment Flow</span>
                  <h1>极速匹配，在线约面</h1>
                  <p>连接极客与伯乐，重构高效招聘新生态。找工作、招人才，在 MOSS直聘直接谈。</p>
                </div>

                <div class="auth-illustration" aria-hidden="true">
                  <svg viewBox="0 0 520 360" role="presentation">
                    <g class="scene-card card-back">
                      <rect x="214" y="76" width="180" height="118" rx="24" fill="#ffffff" opacity="0.18" />
                      <rect x="242" y="108" width="84" height="10" rx="5" fill="#d8fffb" opacity="0.62" />
                      <rect x="242" y="132" width="118" height="10" rx="5" fill="#d8fffb" opacity="0.5" />
                    </g>

                    <g class="scene-card card-front">
                      <rect x="96" y="122" width="228" height="150" rx="28" fill="#ffffff" opacity="0.22" />
                      <rect x="126" y="154" width="92" height="12" rx="6" fill="#ffffff" opacity="0.85" />
                      <rect x="126" y="182" width="132" height="10" rx="5" fill="#d8fffb" opacity="0.7" />
                      <rect x="126" y="206" width="116" height="10" rx="5" fill="#d8fffb" opacity="0.56" />
                      <rect x="126" y="232" width="78" height="28" rx="14" fill="#d8fffb" opacity="0.74" />
                      <circle cx="280" cy="204" r="22" fill="#ffffff" opacity="0.84" />
                      <path d="M272 205l7 7 14-16" fill="none" stroke="#00c2a9" stroke-width="6" stroke-linecap="round" stroke-linejoin="round" />
                    </g>

                    <g class="scene-person">
                      <ellipse cx="376" cy="286" rx="72" ry="18" fill="#d8fffb" opacity="0.22" />
                      <circle cx="378" cy="148" r="28" fill="#ffffff" opacity="0.82" />
                      <path d="M342 280c8-56 22-96 46-120 28 18 46 56 52 120z" fill="#d8fffb" opacity="0.76" />
                      <path d="M360 162c20 10 34 26 42 48-18 10-34 12-50 8-4-20-2-38 8-56z" fill="#ffffff" opacity="0.88" />
                      <path d="M338 228l40-10 16 26-16 12z" fill="#c8fff8" opacity="0.78" />
                    </g>

                    <g class="scene-bubble bubble-a">
                      <rect x="58" y="82" width="92" height="42" rx="21" fill="#ffffff" opacity="0.22" />
                      <circle cx="86" cy="103" r="6" fill="#ffffff" opacity="0.7" />
                      <circle cx="106" cy="103" r="6" fill="#ffffff" opacity="0.7" />
                      <circle cx="126" cy="103" r="6" fill="#ffffff" opacity="0.7" />
                    </g>

                    <g class="scene-bubble bubble-b">
                      <rect x="386" y="76" width="72" height="72" rx="20" fill="#d8fffb" opacity="0.22" />
                      <path d="M410 112l12 12 20-24" fill="none" stroke="#ffffff" stroke-width="8" stroke-linecap="round" stroke-linejoin="round" opacity="0.86" />
                    </g>

                    <g class="scene-leaf leaf-left">
                      <path d="M76 278c18-26 36-44 58-58-2 34-14 58-42 76z" fill="#ffffff" opacity="0.28" />
                    </g>
                    <g class="scene-leaf leaf-right">
                      <path d="M430 272c-18-22-38-38-64-48 8 30 24 52 52 70z" fill="#d8fffb" opacity="0.3" />
                    </g>
                  </svg>
                </div>
              </section>
            </div>

            <div class="right-card-area">
              <div class="auth-qr-corner">
                <div class="auth-qr-corner-fold"></div>
                <div class="auth-qr-icon" aria-hidden="true">
                  <span></span>
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>

              <div class="auth-panel">
                <div class="panel-header compact">
                  <div>
                    <h3>{{ authMode === 'login' ? '登录系统' : '注册账号' }}</h3>
                    <p>{{ authMode === 'login' ? '使用导入数据库中的真实账号。' : '先完成注册信息，再回到登录页进入系统。' }}</p>
                  </div>
                </div>

                <div class="auth-switch">
                  <button type="button" class="auth-switch-item" :class="{ active: authMode === 'login' }" @click="switchAuthMode('login')">登录</button>
                  <button type="button" class="auth-switch-item" :class="{ active: authMode === 'register' }" @click="switchAuthMode('register')">注册</button>
                </div>

                <transition name="auth-fade" mode="out-in">
                  <el-form
                    v-if="authMode === 'login'"
                    key="login"
                    ref="loginFormRef"
                    :model="loginForm"
                    :rules="loginRules"
                    label-position="top"
                    class="auth-form"
                  >
                    <el-form-item label="用户名" prop="username">
                      <el-input v-model="loginForm.username" size="large" placeholder="请输入用户名" />
                    </el-form-item>
                    <el-form-item label="密码" prop="password">
                      <el-input v-model="loginForm.password" size="large" type="password" show-password placeholder="请输入密码" @keyup.enter="handleLogin" />
                    </el-form-item>
                    <el-button type="primary" size="large" class="wide-button auth-submit-button" :loading="state.loggingIn" @click="handleLogin">登录</el-button>
                  </el-form>

                  <el-form
                    v-else
                    key="register"
                    ref="registerFormRef"
                    :model="registerForm"
                    :rules="registerRules"
                    label-position="top"
                    class="auth-form"
                  >
                    <div class="auth-form-grid">
                      <el-form-item label="用户名" prop="username">
                        <el-input v-model="registerForm.username" size="large" placeholder="请输入注册用户名" />
                      </el-form-item>
                      <el-form-item label="手机号" prop="phone">
                        <el-input v-model="registerForm.phone" size="large" placeholder="请输入手机号" />
                      </el-form-item>
                      <el-form-item label="邮箱" prop="email">
                        <el-input v-model="registerForm.email" size="large" placeholder="请输入邮箱" />
                      </el-form-item>
                      <el-form-item label="登录密码" prop="password">
                        <el-input v-model="registerForm.password" size="large" type="password" show-password placeholder="请输入登录密码" />
                      </el-form-item>
                      <el-form-item label="确认密码" prop="confirmPassword" class="form-span-2">
                        <el-input v-model="registerForm.confirmPassword" size="large" type="password" show-password placeholder="请再次输入密码" @keyup.enter="handleRegister" />
                      </el-form-item>
                    </div>
                    <el-button type="primary" size="large" class="wide-button auth-submit-button" :loading="state.registering" @click="handleRegister">注册并返回登录</el-button>
                  </el-form>
                </transition>
              </div>
            </div>
          </div>
        </div>
      </section>

      <template v-else>
        <section v-if="state.activeSpace === 'candidate'" class="workspace">
          <el-tabs v-model="state.candidateTab" class="candidate-shell-tabs">
            <el-tab-pane label="职位大厅" name="jobs">
              <section v-if="!state.candidateJobSplitView" class="job-homepage-shell theme-workplace">
                <div class="job-homepage-container">
                  <div class="home-hero-row">
                    <el-card shadow="never" class="hero-category-panel">
                      <div class="hero-category-list">
                        <button type="button" class="category-row" @click="toggleQuickCandidateFilter('jobCategory', 'AI工程')">
                          <span class="main-category">互联网/AI</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = 'AI工程'; searchCandidateJobs()">AI工程</span>
                            <span @click.stop="state.keyword = '大模型'; searchCandidateJobs()">大模型</span>
                            <span @click.stop="state.keyword = '智能应用'; searchCandidateJobs()">智能应用</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="toggleQuickCandidateFilter('jobCategory', '后端开发')">
                          <span class="main-category">研发工程</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = 'Java'; searchCandidateJobs()">Java</span>
                            <span @click.stop="state.keyword = 'C/C++'; searchCandidateJobs()">C/C++</span>
                            <span @click.stop="state.keyword = 'PHP'; searchCandidateJobs()">PHP</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="toggleQuickCandidateFilter('jobCategory', '前端开发')">
                          <span class="main-category">前端生态</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = 'Vue'; searchCandidateJobs()">Vue</span>
                            <span @click.stop="state.keyword = 'React'; searchCandidateJobs()">React</span>
                            <span @click.stop="state.keyword = '可视化'; searchCandidateJobs()">可视化</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="toggleQuickCandidateFilter('jobCategory', '数据分析')">
                          <span class="main-category">数据智能</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = '数据分析'; searchCandidateJobs()">数据分析</span>
                            <span @click.stop="state.keyword = 'BI'; searchCandidateJobs()">BI</span>
                            <span @click.stop="state.keyword = '增长策略'; searchCandidateJobs()">增长策略</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="toggleQuickCandidateFilter('jobCategory', '产品经理')">
                          <span class="main-category">产品增长</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = '产品经理'; searchCandidateJobs()">产品经理</span>
                            <span @click.stop="state.keyword = '用户增长'; searchCandidateJobs()">用户增长</span>
                            <span @click.stop="state.keyword = '商业化'; searchCandidateJobs()">商业化</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="toggleQuickCandidateFilter('jobCategory', '运维/测试')">
                          <span class="main-category">体验保障</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = '运维'; searchCandidateJobs()">运维</span>
                            <span @click.stop="state.keyword = '测试'; searchCandidateJobs()">测试</span>
                            <span @click.stop="state.keyword = '稳定性'; searchCandidateJobs()">稳定性</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="state.keyword = 'UI设计'; searchCandidateJobs()">
                          <span class="main-category">设计/视觉</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = 'UI设计'; searchCandidateJobs()">UI设计</span>
                            <span @click.stop="state.keyword = '原画'; searchCandidateJobs()">原画</span>
                            <span @click.stop="state.keyword = '3D'; searchCandidateJobs()">3D</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="state.keyword = '内容运营'; searchCandidateJobs()">
                          <span class="main-category">运营/市场</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = '电商'; searchCandidateJobs()">电商</span>
                            <span @click.stop="state.keyword = '内容运营'; searchCandidateJobs()">内容运营</span>
                            <span @click.stop="state.keyword = '策划'; searchCandidateJobs()">策划</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="state.keyword = '大客户'; searchCandidateJobs()">
                          <span class="main-category">销售/客服</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = '大客户'; searchCandidateJobs()">大客户</span>
                            <span @click.stop="state.keyword = '电销'; searchCandidateJobs()">电销</span>
                            <span @click.stop="state.keyword = '客服主管'; searchCandidateJobs()">客服主管</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="state.keyword = 'HRBP'; searchCandidateJobs()">
                          <span class="main-category">人事/财务</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = 'HRBP'; searchCandidateJobs()">HRBP</span>
                            <span @click.stop="state.keyword = '招聘'; searchCandidateJobs()">招聘</span>
                            <span @click.stop="state.keyword = '财务审计'; searchCandidateJobs()">财务审计</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                        <button type="button" class="category-row" @click="state.keyword = '直播运营'; searchCandidateJobs()">
                          <span class="main-category">新媒体/直播</span>
                          <div class="sub-categories">
                            <span @click.stop="state.keyword = '直播运营'; searchCandidateJobs()">直播运营</span>
                            <span @click.stop="state.keyword = '短视频'; searchCandidateJobs()">短视频</span>
                            <span @click.stop="state.keyword = '编导'; searchCandidateJobs()">编导</span>
                          </div>
                          <el-icon class="category-arrow"><ArrowRight /></el-icon>
                        </button>
                      </div>
                    </el-card>

                    <div class="hero-promo-grid">
                      <div class="hero-ai-banner clickable-card hero-promo-card hero-promo-card-ai" @click="state.candidateTab = 'resumes'">
                        <div class="hero-ai-copy">
                          <span class="hero-ai-badge">AI 简历服务</span>
                          <h2>写好简历 找好工作</h2>
                          <p>上传简历后自动解析关键信息，生成岗位匹配推荐，投递流程更快一步。</p>
                          <div class="hero-ai-actions">
                            <el-button type="primary" size="large" @click="openCandidateResumeWorkspace">AI 智能润色</el-button>
                            <span>仅支持 PDF 简历上传</span>
                          </div>
                        </div>
                        <div class="hero-ai-visual hero-ai-visual-grid" aria-hidden="true">
                          <div class="hero-visual-badge">
                            <strong>AI 解析</strong>
                            <span>关键信息自动提取</span>
                          </div>
                          <div class="hero-visual-badge">
                            <strong>岗位匹配</strong>
                            <span>生成更贴合的推荐</span>
                          </div>
                        </div>
                      </div>

                      <article
                        class="hero-promo-card hero-marketing-card hero-marketing-card-left-bottom clickable-card"
                        @click="filteredCandidateJobs.length && openCandidateJobDetail((filteredCandidateJobs.find((item) => getJobDisplayTitle(item).includes('前端')) || filteredCandidateJobs[0]).id)"
                      >
                        <span class="hero-marketing-badge">Front-end</span>
                        <h3>最前端有"钱"途</h3>
                        <p>优先看前端开发、高薪交互与可视化岗位。</p>
                      </article>

                      <article
                        class="hero-promo-card hero-marketing-card hero-marketing-card-top-right clickable-card"
                        @click="filteredCandidateJobs.length && openCandidateJobDetail((filteredCandidateJobs.find((item) => getJobDisplayTitle(item).includes('AI')) || filteredCandidateJobs[0]).id)"
                      >
                        <span class="hero-marketing-badge">Algorithm</span>
                        <h3>算法解决一切</h3>
                        <p>切进 AI 工程与算法方向的热门岗位。</p>
                      </article>

                      <article
                        class="hero-promo-card hero-marketing-card hero-marketing-card-bottom-right clickable-card"
                        @click="filteredCandidateJobs.length && openCandidateJobDetail((filteredCandidateJobs.find((item) => getJobDisplayTitle(item).includes('后端')) || filteredCandidateJobs[0]).id)"
                      >
                        <span class="hero-marketing-badge">Java</span>
                        <h3>挑战最高年薪</h3>
                        <p>查看后端研发与核心工程岗位机会。</p>
                      </article>
                    </div>
                  </div>

                  <div class="homepage-feed-shell" v-loading="state.loadingMap.jobs">
                    <div class="homepage-feed-heading">
                      <h2>精选职位</h2>
                      <p>按当前筛选条件展示最值得优先关注的岗位</p>
                    </div>

                    <div class="homepage-feed-tabs">
                      <button type="button" class="feed-tab" :class="{ active: state.candidateHomeFeedTab === 'featured' }" @click="state.candidateHomeFeedTab = 'featured'">精选职位</button>
                      <button type="button" class="feed-tab" :class="{ active: state.candidateHomeFeedTab === 'latest' }" @click="state.candidateHomeFeedTab = 'latest'">最新职位</button>
                    </div>

                    <div v-if="homepageCandidateJobs.length" class="homepage-job-grid">
                      <el-card
                        v-for="job in homepageCandidateJobs"
                        :key="job.id"
                        class="homepage-job-card clickable-card"
                        shadow="hover"
                        @click="enterCandidateJobSplitView(job)"
                      >
                        <div class="homepage-job-card-head">
                          <h3>{{ getJobDisplayTitle(job) }}</h3>
                          <span class="homepage-job-salary">{{ getJobSalary(job) }}</span>
                        </div>

                        <div class="homepage-job-meta">
                          <span v-for="tag in getJobMetaTags(job)" :key="`${job.id}-${tag}`" class="homepage-meta-chip">{{ tag }}</span>
                        </div>

                        <div class="homepage-job-footer">
                          <div class="homepage-job-company">
                            <strong>{{ getJobCompanyLabel(job) }}</strong>
                            <span>{{ job.district || job.city || '全国' }}</span>
                          </div>
                          <el-button
                            type="primary"
                            class="homepage-apply-button"
                            :loading="isApplyingJob(job.id)"
                            :disabled="job.applied || isApplyingJob(job.id)"
                            @click.stop="quickApply(job)"
                          >
                            {{ job.applied ? '已投递' : '立即申请' }}
                          </el-button>
                        </div>
                      </el-card>
                    </div>

                    <el-empty v-else description="当前筛选条件下暂无职位，换个条件再试试" />

                    <div class="homepage-view-more">
                      <el-button
                        type="primary"
                        plain
                        size="large"
                        :disabled="!homepageCandidateJobs.length"
                        @click="homepageCandidateJobs[0] && enterCandidateJobSplitView(homepageCandidateJobs[0])"
                      >
                        查看更多
                      </el-button>
                    </div>
                  </div>
                </div>
              </section>
              <section v-else class="job-results-shell theme-workplace">
                <div class="job-results-filter-wrap">
                  <div class="compact-filter-bar">
                    <el-dropdown trigger="hover" placement="bottom-start">
                      <span class="dropdown-trigger" :class="{ active: !!candidateFilters.city }">
                        <span class="dropdown-pin" aria-hidden="true"></span>
                        {{ candidateFilters.city || '全国' }}
                        <span class="dropdown-caret" aria-hidden="true"></span>
                      </span>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item @click="toggleQuickCandidateFilter('city', '')">全国</el-dropdown-item>
                          <el-dropdown-item v-for="item in cityOptions" :key="item" @click="toggleQuickCandidateFilter('city', item)">{{ item }}</el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>

                    <el-dropdown trigger="hover" placement="bottom-start">
                      <span class="dropdown-trigger" :class="{ active: !!candidateFilters.jobCategory }">
                        {{ candidateFilters.jobCategory || '职位类型' }}
                        <span class="dropdown-caret" aria-hidden="true"></span>
                      </span>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item @click="toggleQuickCandidateFilter('jobCategory', '')">全部类型</el-dropdown-item>
                          <el-dropdown-item v-for="item in jobCategoryOptions" :key="item" @click="toggleQuickCandidateFilter('jobCategory', item)">{{ item }}</el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>

                    <el-dropdown trigger="hover" placement="bottom-start">
                      <span class="dropdown-trigger" :class="{ active: !!candidateFilters.salaryTag }">
                        {{ candidateFilters.salaryTag || '薪资范围' }}
                        <span class="dropdown-caret" aria-hidden="true"></span>
                      </span>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item @click="candidateFilters.salaryTag = ''; candidateFilters.salaryMin = null; candidateFilters.salaryMax = null; searchCandidateJobs()">清空薪资</el-dropdown-item>
                          <el-dropdown-item v-for="item in salaryTags" :key="item.label" @click="toggleSalaryFilter(item)">{{ item.label }}</el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>

                    <el-dropdown trigger="hover" placement="bottom-start">
                      <span class="dropdown-trigger" :class="{ active: !!candidateFilters.skillTag }">
                        {{ candidateFilters.skillTag || '技能要求' }}
                        <span class="dropdown-caret" aria-hidden="true"></span>
                      </span>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item @click="toggleQuickCandidateFilter('skillTag', '')">不限技能</el-dropdown-item>
                          <el-dropdown-item v-for="item in topJobSkills" :key="item" @click="toggleQuickCandidateFilter('skillTag', item)">{{ item }}</el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>

                    <el-dropdown trigger="hover" placement="bottom-start">
                      <span class="dropdown-trigger" :class="{ active: !!candidateFilters.experienceTag }">
                        {{ candidateFilters.experienceTag || '经验要求' }}
                        <span class="dropdown-caret" aria-hidden="true"></span>
                      </span>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item @click="toggleQuickCandidateFilter('experienceTag', '')">经验不限</el-dropdown-item>
                          <el-dropdown-item v-for="item in experienceTags" :key="item" @click="toggleQuickCandidateFilter('experienceTag', item)">{{ item }}</el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>

                    <span class="clear-filters" @click="resetCandidateFilters">清空</span>
                  </div>
                </div>

                <div class="job-results-shell-inner">
                  <div class="job-results-layout">
                    <div class="job-results-list-column" v-loading="state.loadingMap.jobs">
                      <div class="job-results-list">
                        <el-card
                          v-for="job in filteredCandidateJobs"
                          :key="job.id"
                          class="result-job-card clickable-card"
                          :class="{ active: String(state.activeCandidateJobId) === String(job.id) }"
                          shadow="never"
                          @click="openCandidateJobDetail(job.id)"
                        >
                          <div class="result-job-card-head">
                            <div class="result-job-card-title-group">
                              <h3>{{ getJobDisplayTitle(job) }}</h3>
                              <div class="result-job-card-meta">
                                <span class="result-job-chip">{{ getJobExperienceLabel(job) }}</span>
                                <span class="result-job-chip">{{ getJobEducationLabel(job) }}</span>
                              </div>
                            </div>
                            <span class="result-job-card-salary">{{ getJobSalary(job) }}</span>
                          </div>
                          <div class="result-job-card-footer">
                            <span class="result-job-card-company">{{ getJobCompanyLabel(job) }}</span>
                            <span class="result-job-card-location">{{ getJobLocationLabel(job) }}</span>
                          </div>
                        </el-card>

                        <el-empty v-if="!filteredCandidateJobs.length" description="当前筛选条件下暂无职位，换个条件再试试" />
                      </div>
                    </div>

                    <div class="job-results-detail-column">
                      <el-card shadow="never" class="job-results-detail-card" v-loading="state.loadingMap.jobDetail">
                        <template v-if="state.activeCandidateJobDetail">
                          <div class="job-results-detail-hero">
                            <div class="job-results-detail-hero-main">
                              <div class="job-results-detail-kicker">职位详情</div>
                              <h2>{{ getJobDisplayTitle(state.activeCandidateJobDetail) }}</h2>
                              <div class="job-results-detail-meta">
                                <span class="result-job-chip detail">{{ getJobExperienceLabel(state.activeCandidateJobDetail) }}</span>
                                <span class="result-job-chip detail">{{ getJobEducationLabel(state.activeCandidateJobDetail) }}</span>
                                <span class="result-job-chip detail">{{ getJobLocationLabel(state.activeCandidateJobDetail) }}</span>
                                <span class="result-job-chip detail">{{ normalizeResumeField(state.activeCandidateJobDetail.jobCategory || '职位类别未披露') }}</span>
                              </div>
                            </div>
                            <div class="job-results-detail-hero-aside">
                              <div class="job-results-detail-salary">{{ getJobSalary(state.activeCandidateJobDetail) }}</div>
                              <div class="job-results-detail-actions">
                                <el-button plain class="job-results-detail-favorite" disabled>☆ 收藏</el-button>
                                <el-button
                                  type="primary"
                                  size="large"
                                  class="job-results-detail-apply"
                                  :loading="isApplyingJob(state.activeCandidateJobDetail.id)"
                                  :disabled="state.activeCandidateJobDetail.applied || isApplyingJob(state.activeCandidateJobDetail.id)"
                                  @click="quickApply(state.activeCandidateJobDetail)"
                                >
                                  {{ state.activeCandidateJobDetail.applied ? '已投递' : '立即沟通 / 投递简历' }}
                                </el-button>
                              </div>
                            </div>
                          </div>

                          <div class="job-results-company-card">
                            <div class="job-results-company-logo">
                              {{ getJobCompanyInitial(state.activeCandidateJobDetail) }}
                            </div>
                            <div class="job-results-company-copy">
                              <strong>{{ getJobCompanyLabel(state.activeCandidateJobDetail) }}</strong>
                              <div class="job-results-company-facts">
                                <span
                                  v-for="item in getJobCompanyProfile(state.activeCandidateJobDetail)"
                                  :key="`company-${item.label}`"
                                >
                                  {{ item.value }}
                                </span>
                              </div>
                            </div>
                          </div>

                          <div class="job-results-detail-info-grid">
                            <div
                              v-for="item in getJobOverviewItems(state.activeCandidateJobDetail)"
                              :key="`overview-${item.label}`"
                              class="job-results-detail-info-item"
                            >
                              <span>{{ item.label }}</span>
                              <strong>{{ item.value }}</strong>
                            </div>
                          </div>

                          <div class="job-results-detail-section job-results-description-card">
                            <div class="job-results-detail-section-head">
                              <h3>职位描述</h3>
                              <span>{{ getJobStatusText(state.activeCandidateJobDetail) }}</span>
                            </div>
                            <div class="job-results-detail-tags">
                              <span
                                v-for="tag in getJobDetailSkillTags(state.activeCandidateJobDetail)"
                                :key="`skill-${tag}`"
                                class="result-job-chip detail"
                              >
                                {{ tag }}
                              </span>
                            </div>
                            <p>{{ normalizeJsonText(state.activeCandidateJobDetail.description) || '暂无职位描述' }}</p>
                            <div class="job-results-detail-footnote">
                              <span>发布于 {{ formatDateTime(state.activeCandidateJobDetail.createTime) }}</span>
                              <span>更新于 {{ formatDateTime(state.activeCandidateJobDetail.updateTime || state.activeCandidateJobDetail.createTime) }}</span>
                            </div>
                          </div>
                        </template>
                        <el-empty v-else description="请在左侧选择一个职位查看详情" />
                      </el-card>
                    </div>
                  </div>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="简历解析" name="resumes">
              <section class="candidate-boss-page candidate-resume-page theme-workplace" v-loading="state.loadingMap.resumes">
                <div class="candidate-page-container">
                  <div class="candidate-page-hero candidate-page-hero-resume">
                    <div class="candidate-page-hero-copy">
                      <span class="candidate-page-kicker">AI 简历</span>
                      <h2>简历解析与预填报</h2>
                      <p>上传 PDF 后自动解析关键信息，并沉淀为可直接投递的简历卡片。</p>
                    </div>
                    <div class="candidate-page-hero-stats">
                      <div class="candidate-stat-tile">
                        <span>已解析简历</span>
                        <strong>{{ state.resumeList.length }}</strong>
                      </div>
                      <div class="candidate-stat-tile">
                        <span>当前投递简历</span>
                        <strong>{{ state.selectedResumeId || '-' }}</strong>
                      </div>
                    </div>
                  </div>

                  <el-card shadow="never" class="candidate-surface-card candidate-upload-surface">
                    <div class="candidate-surface-head">
                      <div>
                        <h3>上传简历</h3>
                        <p>支持拖拽上传并保留原有 AI 解析流程。</p>
                      </div>
                      <el-button @click="loadResumeList">刷新</el-button>
                    </div>

                    <el-upload
                      ref="resumeUploadRef"
                      class="upload-block boss-upload-block"
                      drag
                      :show-file-list="false"
                      :http-request="handleResumeUploadRequest"
                      accept=".pdf"
                    >
                      <el-icon class="upload-icon"><Files /></el-icon>
                      <div class="el-upload__text">拖拽简历到此处，或点击上传 PDF</div>
                    </el-upload>
                  </el-card>

                  <div v-if="state.resumeList.length" class="candidate-record-grid resume-record-grid">
                    <el-card
                      v-for="row in state.resumeList"
                      :key="row.id"
                      class="candidate-record-card resume-record-card clickable-card"
                      :class="{ selected: isSelectedResume(row.id) }"
                      shadow="hover"
                      @click="openResumeDetail(row)"
                    >
                      <div class="record-card-top">
                        <div class="record-card-title-stack">
                          <span class="record-card-caption">简历 ID：{{ row.id }}</span>
                          <strong>{{ getResumeDisplayName(row) }}</strong>
                        </div>
                        <div class="record-card-top-side">
                          <el-tag effect="light" round :type="row.aiParsedJson || row.parsed ? 'success' : 'info'">
                            {{ row.aiParsedJson || row.parsed ? '已解析' : '待解析' }}
                          </el-tag>
                          <el-tag v-if="isSelectedResume(row.id)" effect="dark" round type="warning">当前投递简历</el-tag>
                        </div>
                      </div>

                      <div class="record-card-fileline">
                        <span>{{ extractFileName(row.originalFileUrl) || '未命名附件' }}</span>
                      </div>

                      <div v-if="getResumeMetaSummary(row).length" class="record-card-meta-row">
                        <span v-for="item in getResumeMetaSummary(row)" :key="`${row.id}-${item}`" class="homepage-meta-chip candidate-soft-chip">
                          {{ item }}
                        </span>
                      </div>

                      <div class="resume-skill-list candidate-skill-list">
                        <el-tag
                          v-for="skill in getResumeSkillTags(row)"
                          :key="`${row.id}-${skill}`"
                          class="resume-skill-tag"
                          effect="plain"
                          round
                        >
                          {{ skill }}
                        </el-tag>
                      </div>

                      <p class="resume-summary" :title="buildResumeSummary(row)">
                        {{ buildResumeSummary(row) }}
                      </p>

                      <div class="record-card-actions">
                        <el-button text @click.stop="openResumeDetail(row)">查看详情</el-button>
                        <el-button
                          type="primary"
                          plain
                          :disabled="isSelectedResume(row.id)"
                          @click.stop="state.selectedResumeId = row.id"
                        >
                          {{ isSelectedResume(row.id) ? '已设为投递简历' : '设为投递简历' }}
                        </el-button>
                      </div>
                    </el-card>
                  </div>

                  <el-empty v-else description="请先上传简历，解析结果会显示在这里" />
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="我的投递" name="applications">
              <section class="candidate-boss-page candidate-application-page theme-workplace" v-loading="state.loadingMap.applications">
                <div class="candidate-page-container">
                  <div class="candidate-page-hero candidate-page-hero-application">
                    <div class="candidate-page-hero-copy">
                      <span class="candidate-page-kicker">我的投递</span>
                      <h2>投递时间轴与状态追踪</h2>
                      <p>把原始投递记录改造成职位卡片视图，状态、简历、更新时间和时间轴入口全部保留。</p>
                    </div>
                    <div class="candidate-page-hero-actions">
                      <div class="candidate-stat-tile">
                        <span>投递总数</span>
                        <strong>{{ state.applicationTotal }}</strong>
                      </div>
                      <el-button @click="loadApplicationList">刷新</el-button>
                    </div>
                  </div>

                  <div v-if="state.applicationList.length" class="candidate-record-grid application-record-grid">
                    <el-card
                      v-for="row in state.applicationList"
                      :key="row.id"
                      class="candidate-record-card application-record-card clickable-card"
                      shadow="hover"
                      @click="openApplicationDetail(row)"
                    >
                      <div class="record-card-top">
                        <div class="record-card-title-stack">
                          <span class="record-card-caption">岗位ID：{{ row.jobPostId ?? row.jobId ?? row.id }}</span>
                          <strong>{{ normalizeJsonText(row.jobTitle) || `投递记录 #${row.id}` }}</strong>
                        </div>
                        <div class="record-card-top-side">
                          <span class="record-card-salary">{{ formatJobSalaryBand(row.salaryMin, row.salaryMax) || '薪资待沟通' }}</span>
                          <el-tag :type="tagTypeByApplication(row.status)" effect="light" round>{{ formatApplicationStatus(row.status) }}</el-tag>
                        </div>
                      </div>

                      <div class="record-info-grid">
                        <div class="record-info-item">
                          <span>投递 ID</span>
                          <strong>{{ row.id }}</strong>
                        </div>
                        <div class="record-info-item">
                          <span>简历 ID</span>
                          <strong>{{ row.resumeId ?? '-' }}</strong>
                        </div>
                        <div class="record-info-item">
                          <span>更新时间</span>
                          <strong>{{ formatDateTime(row.updateTime) }}</strong>
                        </div>
                      </div>

                      <div class="record-card-rail">
                        <span class="record-card-rail-dot"></span>
                        <p>当前流程：{{ formatApplicationStatus(row.status) }}</p>
                      </div>

                      <div class="record-card-actions">
                        <el-button type="primary" plain @click.stop="loadApplicationTimeline(row.id)">时间轴</el-button>
                        <el-button @click.stop="openApplicationDetail(row)">查看详情</el-button>
                      </div>
                    </el-card>
                  </div>

                  <el-empty v-else description="当前暂无投递记录" />
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="面试安排" name="schedule">
              <section class="candidate-boss-page candidate-schedule-page theme-workplace" v-loading="state.loadingMap.schedule">
                <div class="candidate-page-container">
                  <div class="candidate-page-hero candidate-page-hero-schedule">
                    <div class="candidate-page-hero-copy">
                      <span class="candidate-page-kicker">面试安排</span>
                      <h2>面试安排与确认</h2>
                      <p>保留原有确认、拒绝和详情逻辑，同时切换为与首页一致的双列卡片布局和柔和配色。</p>
                    </div>
                    <div class="candidate-page-hero-actions">
                      <div class="candidate-stat-tile">
                        <span>待处理安排</span>
                        <strong>{{ state.scheduleTotal }}</strong>
                      </div>
                      <el-button @click="loadCandidateSchedules">刷新</el-button>
                    </div>
                  </div>

                  <div v-if="state.scheduleList.length" class="candidate-record-grid schedule-record-grid">
                    <el-card v-for="row in state.scheduleList" :key="row.id" class="candidate-record-card schedule-record-card" shadow="hover">
                      <div class="record-card-top">
                        <div class="record-card-title-stack">
                          <span class="record-card-caption">面试 ID：{{ row.id }}</span>
                          <strong>投递记录 {{ row.applicationId ?? '-' }}</strong>
                        </div>
                        <el-tag :type="getCandidateScheduleTagType(row)" effect="light" round>{{ getCandidateScheduleDisplayStatus(row) }}</el-tag>
                      </div>

                      <div class="record-info-grid schedule-info-grid">
                        <div class="record-info-item">
                          <span>面试时间</span>
                          <strong>{{ formatDateTime(row.scheduledTime) }}</strong>
                        </div>
                        <div class="record-info-item">
                          <span>形式</span>
                          <strong>{{ formatMeetingType(row.meetingType) }}</strong>
                        </div>
                        <div class="record-info-item">
                          <span>候选人确认</span>
                          <strong>{{ formatConfirmStatus(row.candidateConfirmStatus) }}</strong>
                        </div>
                        <div class="record-info-item">
                          <span>通知状态</span>
                          <strong>{{ formatNotifyStatus(row.candidateNotifyStatus) }}</strong>
                        </div>
                      </div>

                      <div class="record-card-actions record-card-actions-schedule">
                        <el-button plain @click.stop="openScheduleDetail(row.id)">查看详情</el-button>
                        <el-button
                          type="primary"
                          class="schedule-confirm-button"
                          :loading="isScheduleActionLoading(row.id, 1)"
                          :disabled="isScheduleActionDisabled(row, 1)"
                          @click.stop="handleScheduleDecision(row, 1)"
                        >
                          确认
                        </el-button>
                        <el-button
                          class="schedule-reject-button"
                          :loading="isScheduleActionLoading(row.id, 0)"
                          :disabled="isScheduleActionDisabled(row, 0)"
                          @click.stop="handleScheduleDecision(row, 0)"
                        >
                          拒绝
                        </el-button>
                      </div>
                    </el-card>
                  </div>

                  <el-empty v-else description="当前暂无面试安排" />
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="Offer / 入职" name="offer">
              <section class="candidate-boss-page candidate-offer-page theme-workplace" v-loading="state.loadingMap.offers || state.loadingMap.onboarding">
                <div class="candidate-page-container">
                  <div class="candidate-page-hero candidate-page-hero-offer">
                    <div class="candidate-page-hero-copy">
                      <span class="candidate-page-kicker">Offer / 入职</span>
                      <h2>Offer 确认与入职登记</h2>
                      <p>Offer 与入职资料拆成两个清晰区域，保留查看详情、接受、拒绝和填写入职资料的全部原始功能。</p>
                    </div>
                    <div class="candidate-page-hero-actions">
                      <div class="candidate-stat-tile">
                        <span>Offer 数量</span>
                        <strong>{{ state.offerTotal }}</strong>
                      </div>
                      <div class="candidate-stat-tile">
                        <span>入职资料</span>
                        <strong>{{ state.onboardingTotalCandidate }}</strong>
                      </div>
                    </div>
                  </div>

                  <div class="candidate-section-head">
                    <div>
                      <h3>Offer 卡片</h3>
                      <p>突出标题、月薪、日期和当前状态。</p>
                    </div>
                    <div class="candidate-section-tools">
                      <el-button @click="loadCandidateOffers">刷新 Offer</el-button>
                      <el-button @click="loadCandidateOnboarding">刷新入职资料</el-button>
                    </div>
                  </div>

                  <div v-if="state.offerList.length" class="candidate-record-grid offer-record-grid">
                    <el-card v-for="row in state.offerList" :key="row.id" class="candidate-record-card offer-record-card" shadow="hover">
                      <div class="record-card-top">
                        <div class="record-card-title-stack">
                          <span class="record-card-caption">Offer ID：{{ row.id }}</span>
                          <strong>{{ normalizeJsonText(row.offerTitle) || `Offer #${row.id}` }}</strong>
                        </div>
                        <el-tag :type="tagTypeByOffer(row.status)" effect="light" round>{{ formatOfferStatus(row.status) }}</el-tag>
                      </div>

                      <div class="offer-record-salary-box">
                        <span>月薪</span>
                        <strong>{{ formatCurrency(row.salaryMonthly) }}</strong>
                      </div>

                      <div class="record-info-grid">
                        <div class="record-info-item">
                          <span>投递记录 ID</span>
                          <strong>{{ row.applicationId ?? '-' }}</strong>
                        </div>
                        <div class="record-info-item">
                          <span>预计入职日期</span>
                          <strong>{{ formatDate(row.expectedOnboardDate) }}</strong>
                        </div>
                      </div>

                      <div class="record-card-actions offer-card-actions">
                        <el-button @click="openOfferDetail(row.id)">查看详情</el-button>
                        <el-button type="success" :disabled="row.status !== 'CANDIDATE_PENDING'" @click="offerConfirmForm.accept = 1; confirmOffer(row)">接受</el-button>
                        <el-button :disabled="row.status !== 'CANDIDATE_PENDING'" @click="offerConfirmForm.accept = 0; confirmOffer(row)">拒绝</el-button>
                        <el-button plain :disabled="row.status !== 'CANDIDATE_ACCEPTED'" @click="openOnboardingDialog(row.id)">填写入职资料</el-button>
                      </div>
                    </el-card>
                  </div>

                  <el-empty v-else description="当前暂无 Offer 记录" />

                  <div class="candidate-section-head onboarding-section-head">
                    <div>
                      <h3>入职资料卡片</h3>
                      <p>展示 Offer 关联、姓名、状态、时间戳和详情入口。</p>
                    </div>
                  </div>

                  <div v-if="state.onboardingListCandidate.length" class="candidate-record-grid onboarding-record-grid">
                    <el-card v-for="row in state.onboardingListCandidate" :key="row.id" class="candidate-record-card onboarding-record-card" shadow="hover">
                      <div class="record-card-top">
                        <div class="record-card-title-stack">
                          <span class="record-card-caption">入职资料 ID：{{ row.id }}</span>
                          <strong>{{ normalizeJsonText(row.realName) || `资料 #${row.id}` }}</strong>
                        </div>
                        <el-tag :type="tagTypeByOnboarding(row.status)" effect="light" round>{{ formatOnboardingStatus(row.status) }}</el-tag>
                      </div>

                      <div class="record-info-grid">
                        <div class="record-info-item">
                          <span>Offer ID</span>
                          <strong>{{ row.offerId ?? '-' }}</strong>
                        </div>
                        <div class="record-info-item">
                          <span>提交时间</span>
                          <strong>{{ formatDateTime(row.submitTime) }}</strong>
                        </div>
                      </div>

                      <div class="record-card-actions">
                        <el-button @click="openOnboardingDetail(row)">查看详情</el-button>
                      </div>
                    </el-card>
                  </div>

                  <el-empty v-else description="当前暂无入职资料记录" />
                </div>
              </section>
            </el-tab-pane>
          </el-tabs>
        </section>

        <section v-else-if="state.activeSpace === 'admin' && canAccessAdminSpace" v-loading="state.loadingMap.adminMutation || state.loadingMap.adminDetail" class="workspace admin-workspace theme-notion">
          <div class="welcome-band admin-welcome-band">
            <div>
              <span class="eyebrow">B 端 · 企业后台</span>
              <h2>招聘业务流转、审批、人才沉淀与数据看板</h2>
              <p>当前角色视图下拉框没有后端切换接口，因此仅保留禁用展示。实际权限以当前登录角色为准。</p>
            </div>
            <div class="role-audit-box">
              <div class="role-audit-head">
                <strong>角色视图</strong>
                <el-tooltip :content="state.roleViewTooltip" placement="top">
                  <span style="display: inline-block; width: 220px">
                    <el-select disabled placeholder="后端暂无角色视图接口">
                      <el-option v-for="item in roleViewOptions" :key="item" :label="item" :value="item" />
                    </el-select>
                  </span>
                </el-tooltip>
              </div>
            </div>
            <div class="summary-grid admin-summary-grid">
              <div v-for="(card, index) in adminSummaryCards" :key="card.label" class="summary-card admin-summary-card clickable-card" :class="`admin-summary-card-${index + 1}`" @click="adminSummaryCardClick(card)">
                <el-icon><component :is="card.icon" /></el-icon>
                <div>
                  <strong>{{ card.value }}</strong>
                  <span>{{ card.label }}</span>
                </div>
              </div>
            </div>
          </div>

          <el-tabs v-model="state.adminTab" class="admin-shell-tabs">
            <el-tab-pane v-if="canShowDashboardTab" label="招聘效能驾驶舱" name="dashboard">
              <section class="panel theme-notion dashboard-shell notion-dashboard-shell">
                <div class="notion-document notion-dashboard-document">
                  <div class="panel-header notion-toolbar">
                    <div>
                      <h3>招聘效能驾驶舱</h3>
                      <p>汇总漏斗、转化、面评分布、岗位热度和人才质量，适合管理层快速浏览。</p>
                    </div>
                    <el-button @click="loadAdminDashboard">刷新</el-button>
                  </div>

                  <div class="dashboard-grid notion-dashboard-grid">
                    <el-card shadow="never" class="dashboard-card notion-surface-card">
                      <div class="dashboard-card-header">
                        <div>
                          <h4>招聘转化漏斗</h4>
                          <p>按投递、初筛、面试、Offer 四个阶段展示当前招聘流转。</p>
                        </div>
                      </div>
                      <div ref="dashboardFunnelRef" class="dashboard-chart dashboard-chart--funnel"></div>
                    </el-card>
                    <el-card shadow="never" class="dashboard-card notion-surface-card">
                      <div class="dashboard-card-header">
                        <div>
                          <h4>岗位类别占比</h4>
                          <p>基于岗位类别与真实投递数据，展示当前 HC 与需求热度分布。</p>
                        </div>
                      </div>
                      <div ref="dashboardCategoryRef" class="dashboard-chart"></div>
                    </el-card>
                    <el-card shadow="never" class="dashboard-card notion-surface-card">
                      <div class="dashboard-card-header">
                        <div>
                          <h4>近 7 天招聘趋势</h4>
                          <p>跟踪每日投递、面试、Offer 变化，方便观察招聘效率。</p>
                        </div>
                      </div>
                      <div ref="dashboardTrendRef" class="dashboard-chart"></div>
                    </el-card>
                    <el-card shadow="never" class="dashboard-card dashboard-metric-panel notion-surface-card">
                      <div class="dashboard-card-header">
                        <div>
                          <h4>核心指标概览</h4>
                          <p>保留关键数字，配合图表做管理层快速决策。</p>
                        </div>
                      </div>
                      <div class="dashboard-metric-grid">
                        <div class="dashboard-metric-card">
                          <span class="dashboard-metric-label">总投递量</span>
                          <strong class="dashboard-metric-value">{{ state.dashboard.conversion?.totalApplications || 0 }}</strong>
                          <small class="dashboard-metric-note">当前系统累计投递记录</small>
                        </div>
                        <div class="dashboard-metric-card">
                          <span class="dashboard-metric-label">初筛率</span>
                          <strong class="dashboard-metric-value">{{ formatDashboardRate(state.dashboard.conversion?.funnelRate?.screeningRate) }}%</strong>
                          <small class="dashboard-metric-note">进入初筛阶段的候选人占比</small>
                        </div>
                        <div class="dashboard-metric-card">
                          <span class="dashboard-metric-label">Offer 率</span>
                          <strong class="dashboard-metric-value">{{ formatDashboardRate(state.dashboard.offerQuality?.offerRate) }}%</strong>
                          <small class="dashboard-metric-note">已发 Offer 占全部投递比值</small>
                        </div>
                        <div class="dashboard-metric-card">
                          <span class="dashboard-metric-label">平均面评分</span>
                          <strong class="dashboard-metric-value">{{ formatDashboardRate(state.dashboard.interviewStats?.avgOverallScore) }}</strong>
                          <small class="dashboard-metric-note">技术、沟通、潜力三项综合均分</small>
                        </div>
                      </div>
                      <div class="dashboard-insight-list">
                        <div class="dashboard-insight-item">
                          <span>活跃流程候选人</span>
                          <strong>{{ state.dashboard.offerQuality?.activePipelineCount || 0 }}</strong>
                        </div>
                        <div class="dashboard-insight-item">
                          <span>Offer 与淘汰差值</span>
                          <strong>{{ state.dashboard.offerQuality?.offerRejectDelta || 0 }}</strong>
                        </div>
                        <div class="dashboard-insight-item">
                          <span>面评记录数</span>
                          <strong>{{ state.dashboard.interviewStats?.evaluationCount || 0 }}</strong>
                        </div>
                      </div>
                    </el-card>
                  </div>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane v-if="canShowHcTab" label="HC 审批" name="hc">
              <section class="work-grid theme-notion hc-shell notion-hc-shell hr-module-shell hr-hc-shell">
                <div v-if="canCreateHcRequest" class="panel hc-form-panel notion-surface-panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>用人需求单</h3>
                      <p>支持创建、编辑、提交、审批、驳回和取消。</p>
                    </div>
                  </div>
                  <div class="hc-form-body">
                    <el-form label-position="top" class="hc-form-grid">
                      <el-form-item label="部门 ID"><el-input v-model.number="adminForms.hc.deptId" /></el-form-item>
                      <el-form-item label="岗位名称"><el-input v-model="adminForms.hc.jobTitle" /></el-form-item>
                      <el-form-item label="职级"><el-input v-model="adminForms.hc.levelName" /></el-form-item>
                      <el-form-item label="编制人数"><el-input v-model.number="adminForms.hc.headcount" /></el-form-item>
                      <el-form-item label="预算下限"><el-input v-model.number="adminForms.hc.budgetMin" /></el-form-item>
                      <el-form-item label="预算上限"><el-input v-model.number="adminForms.hc.budgetMax" /></el-form-item>
                      <el-form-item label="紧急程度">
                        <el-select v-model="adminForms.hc.urgency">
                          <el-option label="高" value="HIGH" />
                          <el-option label="中" value="MEDIUM" />
                          <el-option label="低" value="LOW" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="申请原因"><el-input v-model="adminForms.hc.reason" type="textarea" :rows="3" /></el-form-item>
                      <el-form-item label="主管审批人 ID"><el-input v-model.number="adminForms.hc.managerApproverUserId" /></el-form-item>
                      <el-form-item label="HRBP 审批人 ID"><el-input v-model.number="adminForms.hc.hrbpApproverUserId" /></el-form-item>
                      <el-form-item label="备注"><el-input v-model="adminForms.hc.remark" /></el-form-item>
                    </el-form>
                    <div class="action-row hc-action-row">
                      <el-button type="primary" @click="saveHc">{{ adminForms.hc.editId ? '更新 HC' : '创建 HC' }}</el-button>
                      <el-button @click="resetHcForm">重置</el-button>
                    </div>
                  </div>
                </div>

                <div class="panel span-2 hc-list-panel notion-surface-panel">
                  <div class="panel-header hc-list-header">
                    <div>
                      <h3>HC 列表</h3>
                      <p>支持全部申请 / 我的申请切换。</p>
                    </div>
                    <div class="search-row hc-toolbar">
                      <el-radio-group v-model="state.hcViewMode" @change="loadHcList">
                        <el-radio-button label="ALL">全部申请</el-radio-button>
                        <el-radio-button label="MINE">我的申请</el-radio-button>
                      </el-radio-group>
                      <el-select v-model="adminFilters.hcStatus" clearable placeholder="状态" @change="loadHcList">
                        <el-option v-for="(label, key) in hcStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                    </div>
                  </div>
                  <div class="hc-table-shell notion-table-shell">
                    <el-table :data="state.hcList" stripe class="hc-approval-table">
                      <el-table-column prop="requestNo" label="编号" min-width="180" />
                      <el-table-column prop="jobTitle" label="岗位" min-width="180" />
                      <el-table-column label="状态" width="130">
                        <template #default="{ row }">
                          <el-tag class="hc-status-tag" effect="light">{{ formatHcStatus(row.status) }}</el-tag>
                        </template>
                      </el-table-column>
                      <el-table-column label="操作" width="340" fixed="right">
                        <template #default="{ row }">
                          <el-button size="small" @click="openHcDetail(row)">详情</el-button>
                          <el-button v-if="canEditHcRow(row)" size="small" @click="editHc(row)">编辑</el-button>
                          <el-button v-if="canSubmitHcRow(row)" size="small" @click="operateHc(row, 'submit')">提交</el-button>
                          <el-button v-if="canApproveHcRow(row)" size="small" type="primary" @click="operateHc(row, 'approve')">审批</el-button>
                          <el-button v-if="canRejectHcRow(row)" size="small" @click="operateHc(row, 'reject')">驳回</el-button>
                          <el-button v-if="canCancelHcRow(row)" size="small" @click="operateHc(row, 'cancel')">取消</el-button>
                        </template>
                      </el-table-column>
                    </el-table>
                  </div>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane v-if="canShowJobTab" label="职位管理" name="jobs">
              <section class="work-grid">
                <div class="panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>职位编辑</h3>
                      <p>支持创建、编辑、上下架和急招标记。</p>
                    </div>
                  </div>
                  <el-form label-position="top">
                    <el-form-item label="职位名称"><el-input v-model="adminForms.job.title" /></el-form-item>
                    <el-form-item label="职位描述"><el-input v-model="adminForms.job.description" type="textarea" :rows="4" /></el-form-item>
                    <el-form-item label="技术栈"><el-input v-model="adminForms.job.requiredSkills" /></el-form-item>
                    <el-form-item label="状态">
                      <el-select v-model="adminForms.job.status">
                        <el-option label="开放中" value="OPEN" />
                        <el-option label="暂停中" value="PAUSED" />
                        <el-option label="已下线" value="OFFLINE" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="急招"><el-switch v-model="adminForms.job.urgentFlag" :active-value="1" :inactive-value="0" /></el-form-item>
                  </el-form>
                  <div class="action-row">
                    <el-button type="primary" @click="saveAdminJob">{{ adminForms.job.id ? '更新职位' : '创建职位' }}</el-button>
                    <el-button @click="resetAdminJobForm">重置</el-button>
                  </div>
                </div>

                <div class="panel span-2">
                  <div class="panel-header">
                    <div>
                      <h3>职位列表</h3>
                      <p>后端当前已有 40 条岗位数据，可继续扩充。</p>
                    </div>
                    <div class="search-row">
                      <el-input v-model="adminFilters.jobKeyword" placeholder="关键词" clearable />
                      <el-select v-model="adminFilters.jobStatus" clearable placeholder="状态">
                        <el-option label="开放中" value="OPEN" />
                        <el-option label="暂停中" value="PAUSED" />
                        <el-option label="已下线" value="OFFLINE" />
                      </el-select>
                      <el-checkbox v-model="adminFilters.jobUrgentOnly">仅看急招</el-checkbox>
                      <el-button type="primary" @click="loadAdminJobs">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.adminJobs" stripe>
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column label="岗位" min-width="220">
                      <template #default="{ row }">{{ normalizeJsonText(row.title) }}</template>
                    </el-table-column>
                    <el-table-column label="技术栈" min-width="220">
                      <template #default="{ row }">{{ normalizeJsonText(row.requiredSkills) }}</template>
                    </el-table-column>
                    <el-table-column label="状态" width="120">
                      <template #default="{ row }">
                        <el-tag>{{ row.status }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="急招" width="90">
                      <template #default="{ row }">
                        <el-tag v-if="row.urgentFlag === 1" type="danger">急招</el-tag>
                        <span v-else>否</span>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="380" fixed="right">
                      <template #default="{ row }">
                        <el-button size="small" @click="openAdminJobDetail(row)">详情</el-button>
                        <el-button size="small" @click="editAdminJob(row)">编辑</el-button>
                        <el-button size="small" type="primary" @click="changeJobStatus(row, 'OPEN')">开放</el-button>
                        <el-button size="small" @click="changeJobStatus(row, 'PAUSED')">暂停</el-button>
                        <el-button size="small" @click="changeJobStatus(row, 'OFFLINE')">下线</el-button>
                        <el-button size="small" @click="toggleUrgent(row)">急招</el-button>
                        <el-button size="small" type="danger" @click="deleteJob(row)">删除</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane v-if="canShowResumeTab" label="简历库" name="resumes">
              <section class="panel theme-geek">
                <div class="panel-header">
                  <div>
                    <h3>全渠道简历池</h3>
                    <p>支持按关键词、技能、学历和最近公司检索，并可转入人才池。</p>
                  </div>
                  <div class="search-row">
                    <el-input v-model="adminFilters.resumeKeyword" placeholder="关键词" clearable />
                    <el-input v-model="adminFilters.resumeSkill" placeholder="技能" clearable />
                    <el-input v-model="adminFilters.resumeEducation" placeholder="学历" clearable />
                    <el-button type="primary" @click="loadResumePool">查询</el-button>
                  </div>
                </div>
                <el-table :data="state.resumePool" stripe>
                  <el-table-column prop="resumeId" label="简历 ID" width="90" />
                  <el-table-column prop="userId" label="候选人 ID" width="100" />
                  <el-table-column prop="name" label="姓名" width="120" />
                  <el-table-column label="核心技能" min-width="240">
                    <template #default="{ row }">{{ normalizeJsonText(row.coreSkills) }}</template>
                  </el-table-column>
                  <el-table-column prop="education" label="学历" min-width="180" />
                  <el-table-column prop="recentCompany" label="最近公司" min-width="180" />
                    <el-table-column label="操作" width="220" fixed="right">
                    <template #default="{ row }">
                        <el-button size="small" @click="openResumePoolDetail(row.resumeId)">详情</el-button>
                        <el-button v-if="canOperateTalentPool" size="small" type="primary" @click="fillTalentFromResume(row)">填入人才池</el-button>
                    </template>
                    </el-table-column>
                </el-table>
              </section>
            </el-tab-pane>

            <el-tab-pane v-if="canShowKanbanTab" label="面试看板" name="kanban">
              <section class="panel theme-geek kanban-shell geek-kanban-shell">
                <div class="geek-shell geek-kanban-layout">
                  <div class="panel-header geek-header">
                    <div>
                      <h3>拖拽式面试看板</h3>
                      <p>拖动候选人卡片即可触发状态流转，按钮操作保留为快速入口。</p>
                    </div>
                    <el-button @click="loadKanban">刷新</el-button>
                  </div>
                  <div class="kanban-board geek-kanban-board">
                    <section v-for="statusKey in kanbanStatusOrder" :key="statusKey" class="kanban-column geek-kanban-column">
                      <header class="kanban-column-header">
                        <div class="kanban-column-copy">
                          <strong>{{ formatApplicationStatus(statusKey) }}</strong>
                          <p>拖拽到此列后自动提交状态更新</p>
                        </div>
                        <el-tag round effect="dark" class="kanban-count-tag">{{ state.kanbanColumns[statusKey]?.length || 0 }}</el-tag>
                      </header>
                      <draggable
                        :list="state.kanbanColumns[statusKey]"
                        item-key="id"
                        class="kanban-dropzone"
                        group="application-kanban"
                        :disabled="!canManageApplicationFlow"
                        ghost-class="kanban-card-ghost"
                        chosen-class="kanban-card-chosen"
                        drag-class="kanban-card-drag"
                        :animation="220"
                        @change="(event) => handleKanbanColumnChange(statusKey, event)"
                      >
                        <template #item="{ element }">
                          <article class="kanban-card geek-terminal-card" :class="{ syncing: state.kanbanMovingId === element.id }">
                            <div class="kanban-card-top">
                              <strong>#{{ element.id }} {{ normalizeJsonText(element.jobTitle) || '未命名岗位' }}</strong>
                              <el-tag size="small" type="warning" effect="plain">{{ formatApplicationStatus(element.status) }}</el-tag>
                            </div>
                            <div class="kanban-card-meta">
                              <span>候选人 ID：{{ element.userId }}</span>
                              <span>简历 ID：{{ element.resumeId }}</span>
                              <span>核心技能：{{ normalizeJsonText(element.resumeCoreSkills) || '暂无' }}</span>
                            </div>
                            <div class="mini-action-row geek-action-row">
                              <el-button v-if="canUseInterviewCopilot" size="small" @click="loadCopilot(element.id)">AI 副驾</el-button>
                              <el-button v-if="canManageApplicationFlow" size="small" type="primary" @click="moveApplication(element.id, 'SCREENING')">初筛</el-button>
                              <el-button v-if="canManageApplicationFlow" size="small" @click="moveApplication(element.id, 'INTERVIEW')">面试</el-button>
                              <el-button v-if="canManageApplicationFlow" size="small" @click="moveApplication(element.id, 'OFFERED')">Offer</el-button>
                              <el-button v-if="canManageApplicationFlow" size="small" type="danger" @click="moveApplication(element.id, 'REJECTED')">淘汰</el-button>
                            </div>
                          </article>
                        </template>
                      </draggable>
                    </section>
                  </div>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane v-if="canShowInterviewTab" label="面试 / 副驾" name="interview">
              <section class="work-grid interview-workspace geek-interview-workspace hr-module-shell hr-interview-shell">
                <div class="panel geek-panel schedule-editor-panel geek-surface-panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>创建 / 更新排期</h3>
                      <p>支持创建、更新、通知、完成和取消。</p>
                    </div>
                  </div>
                  <el-form label-position="top" class="schedule-form-grid">
                    <el-form-item label="投递记录 ID"><el-input v-model.number="adminForms.schedule.applicationId" /></el-form-item>
                    <el-form-item label="面试官 ID"><el-input v-model.number="adminForms.schedule.interviewerUserId" @change="loadScheduleCalendarAvailability" /></el-form-item>
                    <el-form-item label="智能排期" class="form-span-2">
                      <div class="smart-calendar-shell" v-loading="scheduleCalendar.loading">
                        <div class="smart-calendar-head">
                          <div>
                            <strong>{{ scheduleCalendar.selectedDate || formatDateKey(scheduleCalendar.panelDate) || '请选择日期' }}</strong>
                            <p>绿色时段表示当前推荐的时间交集，点击即可回填到排期表单。</p>
                          </div>
                          <el-input
                            :model-value="adminForms.schedule.scheduledTime"
                            readonly
                            placeholder="请从下方智能日历选择面试时间"
                          />
                        </div>
                        <el-calendar v-model="scheduleCalendar.panelDate" class="smart-calendar-board">
                          <template #date-cell="{ data }">
                            <button type="button" class="smart-calendar-cell" :class="{ 'is-selected': isScheduleCalendarSelectedDay(data.day) }" @click="selectScheduleCalendarDay(data.day)">
                              <span class="smart-calendar-day">{{ data.day.slice(-2) }}</span>
                              <span v-if="getRecommendedSlotCount(data.day)" class="smart-calendar-badge recommended">{{ getRecommendedSlotCount(data.day) }} 推荐</span>
                              <span v-else-if="getBusySlotCount(data.day)" class="smart-calendar-badge busy">{{ getBusySlotCount(data.day) }} 占用</span>
                            </button>
                          </template>
                        </el-calendar>
                        <div class="smart-slot-list">
                          <button
                            v-for="slot in getScheduleSlotsForDay(scheduleCalendar.selectedDate || formatDateKey(scheduleCalendar.panelDate))"
                            :key="slot.value"
                            type="button"
                            class="smart-slot-chip"
                            :class="{ recommended: slot.recommended, busy: slot.busy, selected: slot.selected }"
                            :disabled="slot.busy"
                            @click="pickRecommendedScheduleSlot(slot)"
                          >
                            <span>{{ slot.label }}</span>
                              <small>{{ slot.busy ? '已占用' : slot.recommended ? '推荐时段' : '可预约' }}</small>
                            </button>
                          </div>
                        </div>
                      </el-form-item>
                    <el-form-item label="时长（分钟）"><el-input v-model.number="adminForms.schedule.durationMinutes" /></el-form-item>
                    <el-form-item label="面试形式">
                      <el-select v-model="adminForms.schedule.meetingType">
                        <el-option label="线上" value="ONLINE" />
                        <el-option label="线下" value="OFFLINE" />
                        <el-option label="电话" value="PHONE" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="会议链接"><el-input v-model="adminForms.schedule.meetingLink" /></el-form-item>
                    <el-form-item label="面试地点"><el-input v-model="adminForms.schedule.meetingAddress" /></el-form-item>
                    <el-form-item label="备注"><el-input v-model="adminForms.schedule.remark" type="textarea" :rows="3" /></el-form-item>
                  </el-form>
                  <div class="action-row">
                    <el-button v-if="canManageInterviewSchedule" type="primary" @click="saveSchedule">{{ adminForms.schedule.editId ? '更新排期' : '创建排期' }}</el-button>
                    <el-button v-if="canManageInterviewSchedule" @click="resetScheduleForm">重置</el-button>
                  </div>
                </div>

                <div class="panel span-2 geek-panel schedule-list-panel geek-surface-panel">
                  <div class="panel-header">
                    <div>
                      <h3>面试排期列表</h3>
                      <p>点击详情可查看完整字段。</p>
                    </div>
                    <div class="search-row">
                      <el-select v-model="adminFilters.scheduleStatus" clearable placeholder="状态">
                        <el-option v-for="(label, key) in scheduleStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                      <el-button type="primary" @click="loadAdminSchedules">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.adminScheduleList" stripe class="geek-schedule-table hr-schedule-table">
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="applicationId" label="投递记录" width="100" />
                    <el-table-column label="面试时间" width="180">
                      <template #default="{ row }">{{ formatDateTime(row.scheduledTime) }}</template>
                    </el-table-column>
                    <el-table-column label="形式" width="100">
                      <template #default="{ row }">{{ formatMeetingType(row.meetingType) }}</template>
                    </el-table-column>
                    <el-table-column label="状态" width="110">
                      <template #default="{ row }"><el-tag :type="getInterviewerScheduleTagType(row)">{{ getInterviewerScheduleDisplayStatus(row) }}</el-tag></template>
                    </el-table-column>
                    <el-table-column label="面试官确认" width="120">
                      <template #default="{ row }">
                        {{ formatConfirmStatus(row.interviewerConfirmStatus) }}
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="520" fixed="right">
                      <template #default="{ row }">
                        <el-button size="small" @click="openScheduleDetail(row.id)">详情</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" @click="editSchedule(row)">编辑</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" :disabled="row.status === 'CANCELLED' || row.status === 'COMPLETED'" @click="scheduleAction('notify', row, { data: { target: 'ALL', success: 1 } })">通知</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" type="success" :disabled="row.status !== 'CONFIRMED'" @click="scheduleAction('complete', row)">完成</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" :disabled="row.status === 'CANCELLED' || row.status === 'COMPLETED'" @click="scheduleAction('cancel', row, { params: { reason: 'HR 调整' } })">取消</el-button>
                        <el-button
                          v-if="canConfirmInterviewSchedule"
                          size="small"
                          type="primary"
                          :loading="isScheduleActionLoading(row.id, 1)"
                          :disabled="isInterviewerScheduleActionDisabled(row)"
                          @click="handleInterviewerScheduleDecision(row, 1)"
                        >
                          确认
                        </el-button>
                        <el-button
                          v-if="canConfirmInterviewSchedule"
                          size="small"
                          :loading="isScheduleActionLoading(row.id, 0)"
                          :disabled="isInterviewerScheduleActionDisabled(row)"
                          @click="handleInterviewerScheduleDecision(row, 0)"
                        >
                          拒绝
                        </el-button>
                        <el-button v-if="canUseInterviewCopilot" size="small" type="primary" @click="loadCopilot(row.applicationId)">AI 副驾</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>

                <div class="panel span-3 geek-panel copilot-panel geek-surface-panel">
                  <div class="panel-header compact copilot-hero">
                    <div>
                      <h3>AI 面试副驾</h3>
                      <p>自动生成雷达图、问题库，并支持填写量化面评。</p>
                    </div>
                  </div>
                  <div class="copilot-layout">
                    <div class="copilot-card geek-radar-card">
                      <div class="copilot-card-header">
                        <h4>能力匹配度雷达图</h4>
                        <span>使用现有 AI 分项分数渲染</span>
                      </div>
                      <div v-if="copilotRadarMetrics.length" ref="copilotRadarRef" class="copilot-radar-chart"></div>
                      <div v-else class="copilot-empty-state">点击“AI 副驾”后生成候选人的能力雷达图。</div>
                      <div v-if="copilotRadarMetrics.length" class="copilot-metric-grid">
                        <div v-for="metric in copilotRadarMetrics" :key="metric.key" class="copilot-metric-chip">
                          <span>{{ metric.label }}</span>
                          <strong>{{ metric.value }}</strong>
                        </div>
                      </div>
                    </div>
                    <div class="copilot-card geek-question-card">
                      <div class="copilot-card-header">
                        <h4>针对性问题库</h4>
                        <span>结合岗位要求与候选人履历给出追问建议</span>
                      </div>
                      <ul class="question-list">
                        <li v-for="(item, idx) in state.copilotData?.questions || []" :key="idx">
                          <strong>{{ item.question }}</strong>
                          <span>{{ item.intent }}</span>
                        </li>
                      </ul>
                    </div>
                  </div>

                  <el-form label-position="top" class="evaluation-form">
                    <el-form-item label="投递记录 ID"><el-input v-model.number="adminForms.evaluation.applicationId" /></el-form-item>
                    <el-form-item label="技术评分"><el-input v-model.number="adminForms.evaluation.technicalScore" /></el-form-item>
                    <el-form-item label="沟通评分"><el-input v-model.number="adminForms.evaluation.communicationScore" /></el-form-item>
                    <el-form-item label="潜力评分"><el-input v-model.number="adminForms.evaluation.potentialScore" /></el-form-item>
                    <el-form-item label="风险说明"><el-input v-model="adminForms.evaluation.riskNotes" /></el-form-item>
                    <el-form-item label="总体评价"><el-input v-model="adminForms.evaluation.overallComment" type="textarea" :rows="3" /></el-form-item>
                  </el-form>
                  <div class="evaluation-submit-row">
                    <el-button v-if="canSubmitInterviewEvaluation" type="primary" class="wide-button" @click="submitEvaluation">提交面评</el-button>
                  </div>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane v-if="canShowOfferTab" label="Offer / 入职" name="offer">
              <section class="work-grid">
                <div class="panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>创建 Offer</h3>
                      <p>拟定薪资包并进入审批 / 下发流程。</p>
                    </div>
                  </div>
                  <el-form label-position="top">
                    <el-form-item label="投递记录 ID"><el-input v-model.number="adminForms.offer.applicationId" /></el-form-item>
                    <el-form-item label="Offer 标题"><el-input v-model="adminForms.offer.offerTitle" /></el-form-item>
                    <el-form-item label="月薪"><el-input v-model.number="adminForms.offer.salaryMonthly" /></el-form-item>
                    <el-form-item label="预计入职日期"><el-input v-model="adminForms.offer.expectedOnboardDate" placeholder="2026-07-15" /></el-form-item>
                    <el-form-item label="Offer 正文"><el-input v-model="adminForms.offer.offerContent" type="textarea" :rows="4" /></el-form-item>
                    <el-form-item label="备注"><el-input v-model="adminForms.offer.remark" /></el-form-item>
                  </el-form>
                  <div class="action-row">
                    <el-button v-if="canManageOfferLifecycle" type="primary" @click="createOffer">创建 Offer</el-button>
                    <el-button v-if="canManageOfferLifecycle" @click="resetOfferForm">重置</el-button>
                  </div>
                </div>

                <div class="panel span-2">
                  <div class="panel-header">
                    <div>
                      <h3>Offer 列表</h3>
                      <p>支持提交、审批、下发和驳回。</p>
                    </div>
                    <div class="search-row">
                      <el-select v-model="adminFilters.offerStatus" clearable placeholder="状态">
                        <el-option v-for="(label, key) in offerStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                      <el-button type="primary" @click="loadAdminOffers">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.adminOfferList" stripe>
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="offerTitle" label="标题" min-width="180" />
                    <el-table-column label="月薪" width="120">
                      <template #default="{ row }">{{ formatCurrency(row.salaryMonthly) }}</template>
                    </el-table-column>
                    <el-table-column label="状态" width="150">
                      <template #default="{ row }">
                        <el-tag :type="tagTypeByOffer(row.status)">{{ formatOfferStatus(row.status) }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="340" fixed="right">
                      <template #default="{ row }">
                        <el-button size="small" @click="openAdminOfferDetail(row.id)">详情</el-button>
                        <el-button v-if="canSubmitOfferRow(row)" size="small" @click="operateOffer(row, 'submit')">提交</el-button>
                        <el-button v-if="canApproveOfferRow(row)" size="small" type="primary" @click="operateOffer(row, 'approve')">审批</el-button>
                        <el-button v-if="canIssueOfferRow(row)" size="small" @click="operateOffer(row, 'issue')">下发</el-button>
                        <el-button v-if="canRejectOfferRow(row)" size="small" type="danger" @click="operateOffer(row, 'reject')">驳回</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>

                <div class="panel span-3">
                  <div class="panel-header">
                    <div>
                      <h3>入职资料审核</h3>
                      <p>查看候选人提交的入职资料并完成审核。</p>
                    </div>
                    <div class="search-row">
                      <el-select v-model="adminFilters.onboardingStatus" clearable placeholder="状态">
                        <el-option v-for="(label, key) in onboardingStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                      <el-button type="primary" @click="loadAdminOnboarding">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.adminOnboardingList" stripe>
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="offerId" label="Offer ID" width="100" />
                    <el-table-column prop="realName" label="姓名" width="120" />
                    <el-table-column label="状态" width="120">
                      <template #default="{ row }">
                        <el-tag :type="tagTypeByOnboarding(row.status)">{{ formatOnboardingStatus(row.status) }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="phone" label="手机号" width="140" />
                    <el-table-column label="提交时间" width="180">
                      <template #default="{ row }">{{ formatDateTime(row.submitTime) }}</template>
                    </el-table-column>
                    <el-table-column label="操作" width="260" fixed="right">
                      <template #default="{ row }">
                        <el-button size="small" @click="openOnboardingDetail(row)">详情</el-button>
                        <el-button v-if="canManageOfferLifecycle" size="small" type="success" :disabled="row.status !== 'SUBMITTED'" @click="reviewOnboarding(row, true)">通过</el-button>
                        <el-button v-if="canManageOfferLifecycle" size="small" type="danger" :disabled="row.status !== 'SUBMITTED'" @click="reviewOnboarding(row, false)">驳回</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane v-if="canShowTalentTab" label="人才池" name="talent">
              <section class="work-grid">
                <div class="panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>人才池编辑</h3>
                      <p>维护状态、来源、标签和备注。</p>
                    </div>
                  </div>
                  <el-form label-position="top">
                    <el-form-item label="候选人 ID"><el-input v-model.number="adminForms.talent.candidateUserId" /></el-form-item>
                    <el-form-item label="简历 ID"><el-input v-model.number="adminForms.talent.resumeId" /></el-form-item>
                    <el-form-item label="归属 HR"><el-input v-model.number="adminForms.talent.ownerUserId" /></el-form-item>
                    <el-form-item label="来源"><el-input v-model="adminForms.talent.source" /></el-form-item>
                    <el-form-item label="状态">
                      <el-select v-model="adminForms.talent.poolStatus">
                        <el-option v-for="(label, key) in talentStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="标签"><el-input v-model="adminForms.talent.tags" /></el-form-item>
                    <el-form-item label="备注"><el-input v-model="adminForms.talent.remark" type="textarea" :rows="3" /></el-form-item>
                  </el-form>
                  <el-button v-if="canOperateTalentPool" type="primary" class="wide-button" @click="saveTalent">保存人才池记录</el-button>
                </div>

                <div class="panel span-2">
                  <div class="panel-header">
                    <div>
                      <h3>人才池 / 黑名单</h3>
                      <p>可激活、储备、加入黑名单、移出黑名单。</p>
                    </div>
                    <div class="search-row">
                      <el-select v-model="adminFilters.talentStatus" clearable placeholder="状态">
                        <el-option v-for="(label, key) in talentStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                      <el-checkbox v-model="adminFilters.blacklistOnly">仅看黑名单</el-checkbox>
                      <el-button type="primary" @click="loadTalentList">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.talentList" stripe>
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="candidateUserId" label="候选人 ID" width="100" />
                    <el-table-column prop="tags" label="标签" min-width="180" />
                    <el-table-column label="状态" width="120">
                      <template #default="{ row }">
                        <el-tag :type="row.blacklistFlag === 1 ? 'danger' : 'success'">{{ formatTalentStatus(row.poolStatus) }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="blacklistReason" label="黑名单原因" min-width="180" />
                    <el-table-column label="操作" width="360" fixed="right">
                      <template #default="{ row }">
                        <el-button size="small" @click="openTalentDetail(row.id)">详情</el-button>
                        <el-button v-if="canOperateTalentPool" size="small" :disabled="row.poolStatus === 'ACTIVE'" @click="moveTalentStatus(row, 'ACTIVE')">激活</el-button>
                        <el-button v-if="canOperateTalentPool" size="small" :disabled="row.poolStatus === 'RESERVE'" @click="moveTalentStatus(row, 'RESERVE')">储备</el-button>
                        <el-button v-if="canOperateTalentPool" size="small" type="danger" :disabled="row.blacklistFlag === 1" @click="blacklistTalent(row)">黑名单</el-button>
                        <el-button v-if="canOperateTalentPool" size="small" :disabled="row.blacklistFlag !== 1" @click="removeTalentBlacklist(row)">移出黑名单</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane v-if="canShowSystemTab" label="系统配置" name="system">
              <section class="work-grid">
                <div class="panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>字典项编辑</h3>
                      <p>当前使用真实的 `sys_dict` 表。</p>
                    </div>
                  </div>
                  <el-form label-position="top">
                    <el-form-item label="字典类型"><el-input v-model="adminForms.dict.dictType" /></el-form-item>
                    <el-form-item label="字典编码"><el-input v-model="adminForms.dict.dictCode" /></el-form-item>
                    <el-form-item label="字典标签"><el-input v-model="adminForms.dict.dictLabel" /></el-form-item>
                    <el-form-item label="排序号"><el-input v-model.number="adminForms.dict.sortNo" /></el-form-item>
                    <el-form-item label="启用"><el-switch v-model="adminForms.dict.enabled" :active-value="1" :inactive-value="0" /></el-form-item>
                    <el-form-item label="备注"><el-input v-model="adminForms.dict.remark" /></el-form-item>
                  </el-form>
                  <div class="action-row">
                    <el-button type="primary" @click="saveDict">{{ adminForms.dict.id ? '更新字典项' : '创建字典项' }}</el-button>
                    <el-button @click="resetDictForm">重置</el-button>
                    <el-button @click="refreshDictCache">刷新缓存</el-button>
                  </div>
                </div>

                <div class="panel">
                  <div class="panel-header">
                    <div>
                      <h3>字典列表</h3>
                      <p>按字典类型展示。</p>
                    </div>
                    <div class="search-row">
                      <el-input v-model="adminFilters.dictType" placeholder="dictType" clearable />
                      <el-button type="primary" @click="loadSystemData">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.systemDictList" stripe>
                    <el-table-column prop="dictCode" label="编码" width="120" />
                    <el-table-column prop="dictLabel" label="标签" min-width="180" />
                    <el-table-column prop="sortNo" label="排序号" width="90" />
                    <el-table-column label="操作" width="220">
                      <template #default="{ row }">
                        <el-button size="small" @click="openDictDetail(row.id)">详情</el-button>
                        <el-button v-if="canShowSystemTab" size="small" @click="editDict(row)">编辑</el-button>
                        <el-button v-if="canShowSystemTab" size="small" type="danger" @click="deleteDict(row)">删除</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>

                <div class="panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>组织架构管理</h3>
                      <p>部门 CRUD 与树形结构。</p>
                    </div>
                  </div>
                  <el-form label-position="top">
                    <el-form-item label="父级部门 ID"><el-input v-model.number="adminForms.department.parentId" /></el-form-item>
                    <el-form-item label="部门名称"><el-input v-model="adminForms.department.name" /></el-form-item>
                    <el-form-item label="负责人 ID"><el-input v-model.number="adminForms.department.managerUserId" /></el-form-item>
                    <el-form-item label="排序号"><el-input v-model.number="adminForms.department.sortNo" /></el-form-item>
                  </el-form>
                  <div class="action-row">
                    <el-button type="primary" @click="saveDepartment">{{ adminForms.department.id ? '更新部门' : '创建部门' }}</el-button>
                    <el-button @click="resetDepartmentForm">重置</el-button>
                  </div>
                  <el-tree
                    :data="state.departmentTree"
                    node-key="id"
                    default-expand-all
                    :props="{ label: 'name', children: 'children' }"
                    class="dept-tree"
                  />
                  <el-table :data="state.departmentList" stripe>
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="parentId" label="父级" width="80" />
                    <el-table-column prop="name" label="名称" min-width="160" />
                    <el-table-column prop="managerUserId" label="负责人 ID" width="100" />
                    <el-table-column label="操作" width="220">
                      <template #default="{ row }">
                        <el-button size="small" @click="openDepartmentDetail(row.id)">详情</el-button>
                        <el-button v-if="canShowSystemTab" size="small" @click="editDepartment(row)">编辑</el-button>
                        <el-button v-if="canShowSystemTab" size="small" type="danger" @click="deleteDepartment(row)">删除</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </section>
            </el-tab-pane>
          </el-tabs>
        </section>

        <section v-else-if="state.activeSpace === 'hr'" v-loading="state.loadingMap.adminMutation || state.loadingMap.adminDetail" class="workspace admin-workspace workspace-hr theme-notion">
          <div class="welcome-band admin-welcome-band hr-welcome-band">
            <div>
              <span class="eyebrow">HR 工作台</span>
              <h2>HC、职位、简历、Offer 与人才池分域协同</h2>
              <p>面向 HR 的完整招聘执行工作区，物理上独立于系统配置与面试官视图。</p>
            </div>
            <div class="role-audit-box">
              <div class="role-audit-head">
                <strong>当前角色</strong>
                <span>{{ currentRoleLabel }}</span>
              </div>
            </div>
            <div class="summary-grid admin-summary-grid workspace-summary-grid">
              <div v-for="(card, index) in hrSummaryCards" :key="card.label" class="summary-card admin-summary-card workspace-summary-card clickable-card" :class="`workspace-summary-card-${index + 1}`" @click="adminSummaryCardClick(card)">
                <el-icon><component :is="card.icon" /></el-icon>
                <div>
                  <strong>{{ card.value }}</strong>
                  <span>{{ card.label }}</span>
                </div>
              </div>
            </div>
          </div>

          <el-tabs v-model="state.adminTab" class="admin-shell-tabs">
            <el-tab-pane label="HC 审批" name="hc">
              <section class="theme-notion hc-shell notion-hc-shell hr-module-shell hr-hc-shell">
                <div v-if="canCreateHcRequest" class="work-grid hc-workspace-form-grid">
                  <div class="panel hc-form-panel notion-surface-panel">
                    <div class="panel-header compact">
                      <div>
                        <h3>用人需求单</h3>
                        <p>支持创建、编辑、提交、审批、驳回和取消。</p>
                      </div>
                    </div>
                    <div class="hc-form-body">
                      <el-form label-position="top" class="hc-form-grid">
                        <el-form-item label="部门 ID"><el-input v-model.number="adminForms.hc.deptId" /></el-form-item>
                        <el-form-item label="岗位名称"><el-input v-model="adminForms.hc.jobTitle" /></el-form-item>
                        <el-form-item label="职级"><el-input v-model="adminForms.hc.levelName" /></el-form-item>
                        <el-form-item label="编制人数"><el-input v-model.number="adminForms.hc.headcount" /></el-form-item>
                        <el-form-item label="预算下限"><el-input v-model.number="adminForms.hc.budgetMin" /></el-form-item>
                        <el-form-item label="预算上限"><el-input v-model.number="adminForms.hc.budgetMax" /></el-form-item>
                        <el-form-item label="紧急程度">
                          <el-select v-model="adminForms.hc.urgency">
                            <el-option label="高" value="HIGH" />
                            <el-option label="中" value="MEDIUM" />
                            <el-option label="低" value="LOW" />
                          </el-select>
                        </el-form-item>
                        <el-form-item label="申请原因"><el-input v-model="adminForms.hc.reason" type="textarea" :rows="3" /></el-form-item>
                        <el-form-item label="主管审批人 ID"><el-input v-model.number="adminForms.hc.managerApproverUserId" /></el-form-item>
                        <el-form-item label="HRBP 审批人 ID"><el-input v-model.number="adminForms.hc.hrbpApproverUserId" /></el-form-item>
                        <el-form-item label="备注"><el-input v-model="adminForms.hc.remark" /></el-form-item>
                      </el-form>
                      <div class="action-row hc-action-row">
                        <el-button type="primary" @click="saveHc">{{ adminForms.hc.editId ? '更新 HC' : '创建 HC' }}</el-button>
                        <el-button @click="resetHcForm">重置</el-button>
                      </div>
                    </div>
                  </div>
                </div>

                <div class="hc-workspace-centered-container">
                  <div class="panel hc-list-panel notion-surface-panel">
                    <div class="panel-header hc-list-header">
                      <div>
                        <h3>HC 列表</h3>
                        <p>支持全部申请 / 我的申请切换。</p>
                      </div>
                      <div class="search-row hc-toolbar">
                        <el-radio-group v-model="state.hcViewMode" @change="loadHcList">
                          <el-radio-button label="ALL">全部申请</el-radio-button>
                          <el-radio-button label="MINE">我的申请</el-radio-button>
                        </el-radio-group>
                        <el-select v-model="adminFilters.hcStatus" clearable placeholder="状态" @change="loadHcList">
                          <el-option v-for="(label, key) in hcStatusMap" :key="key" :label="label" :value="key" />
                        </el-select>
                      </div>
                    </div>
                    <div class="hc-table-shell notion-table-shell">
                      <el-table :data="state.hcList" stripe class="hc-approval-table">
                        <el-table-column prop="requestNo" label="编号" min-width="180" />
                        <el-table-column prop="jobTitle" label="岗位" min-width="180" />
                        <el-table-column label="状态" width="130">
                          <template #default="{ row }">
                            <el-tag class="hc-status-tag" effect="light">{{ formatHcStatus(row.status) }}</el-tag>
                          </template>
                        </el-table-column>
                        <el-table-column label="操作" width="340" fixed="right">
                          <template #default="{ row }">
                            <el-button size="small" @click="openHcDetail(row)">详情</el-button>
                            <el-button v-if="canEditHcRow(row)" size="small" @click="editHc(row)">编辑</el-button>
                            <el-button v-if="canSubmitHcRow(row)" size="small" @click="operateHc(row, 'submit')">提交</el-button>
                            <el-button v-if="canApproveHcRow(row)" size="small" type="primary" @click="operateHc(row, 'approve')">审批</el-button>
                            <el-button v-if="canRejectHcRow(row)" size="small" @click="operateHc(row, 'reject')">驳回</el-button>
                            <el-button v-if="canCancelHcRow(row)" size="small" @click="operateHc(row, 'cancel')">取消</el-button>
                          </template>
                        </el-table-column>
                      </el-table>
                    </div>
                  </div>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="职位管理" name="jobs">
              <section class="work-grid hr-module-shell hr-jobs-shell">
                <div class="panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>职位编辑</h3>
                      <p>支持创建、编辑、上下架和急招标记。</p>
                    </div>
                  </div>
                  <el-form label-position="top">
                    <el-form-item label="职位名称"><el-input v-model="adminForms.job.title" /></el-form-item>
                    <el-form-item label="职位描述"><el-input v-model="adminForms.job.description" type="textarea" :rows="4" /></el-form-item>
                    <el-form-item label="技术栈"><el-input v-model="adminForms.job.requiredSkills" /></el-form-item>
                    <el-form-item label="状态">
                      <el-select v-model="adminForms.job.status">
                        <el-option label="开放中" value="OPEN" />
                        <el-option label="暂停中" value="PAUSED" />
                        <el-option label="已下线" value="OFFLINE" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="急招"><el-switch v-model="adminForms.job.urgentFlag" :active-value="1" :inactive-value="0" /></el-form-item>
                  </el-form>
                  <div class="action-row">
                    <el-button type="primary" @click="saveAdminJob">{{ adminForms.job.id ? '更新职位' : '创建职位' }}</el-button>
                    <el-button @click="resetAdminJobForm">重置</el-button>
                  </div>
                </div>

                <div class="panel span-2">
                  <div class="panel-header">
                    <div>
                      <h3>职位列表</h3>
                      <p>后端当前已有 40 条岗位数据，可继续扩充。</p>
                    </div>
                    <div class="search-row">
                      <el-input v-model="adminFilters.jobKeyword" placeholder="关键词" clearable />
                      <el-select v-model="adminFilters.jobStatus" clearable placeholder="状态">
                        <el-option label="开放中" value="OPEN" />
                        <el-option label="暂停中" value="PAUSED" />
                        <el-option label="已下线" value="OFFLINE" />
                      </el-select>
                      <el-checkbox v-model="adminFilters.jobUrgentOnly">仅看急招</el-checkbox>
                      <el-button type="primary" @click="loadAdminJobs">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.adminJobs" stripe class="hr-jobs-table">
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column label="岗位" min-width="220">
                      <template #default="{ row }">{{ normalizeJsonText(row.title) }}</template>
                    </el-table-column>
                    <el-table-column label="技术栈" min-width="220">
                      <template #default="{ row }">{{ normalizeJsonText(row.requiredSkills) }}</template>
                    </el-table-column>
                    <el-table-column label="状态" width="120">
                      <template #default="{ row }"><el-tag>{{ row.status }}</el-tag></template>
                    </el-table-column>
                    <el-table-column label="急招" width="90">
                      <template #default="{ row }">
                        <el-tag v-if="row.urgentFlag === 1" type="danger">急招</el-tag>
                        <span v-else>否</span>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="120" fixed="right" align="right">
                      <template #default="{ row }">
                        <div class="hr-action-menu-cell">
                          <el-dropdown trigger="click" placement="bottom-end">
                            <el-button text class="hr-table-action-trigger">操作</el-button>
                            <template #dropdown>
                              <el-dropdown-menu class="hr-table-action-dropdown">
                                <el-dropdown-item @click="openAdminJobDetail(row)">详情</el-dropdown-item>
                                <el-dropdown-item @click="editAdminJob(row)">编辑</el-dropdown-item>
                                <el-dropdown-item @click="changeJobStatus(row, 'OPEN')">开放</el-dropdown-item>
                                <el-dropdown-item @click="changeJobStatus(row, 'PAUSED')">暂停</el-dropdown-item>
                                <el-dropdown-item @click="changeJobStatus(row, 'OFFLINE')">下线</el-dropdown-item>
                                <el-dropdown-item @click="toggleUrgent(row)">急招</el-dropdown-item>
                                <el-dropdown-item divided @click="deleteJob(row)">删除</el-dropdown-item>
                              </el-dropdown-menu>
                            </template>
                          </el-dropdown>
                        </div>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="简历库" name="resumes">
              <section class="panel hr-module-shell hr-resume-shell">
                <div class="panel-header">
                  <div>
                    <h3>全渠道简历池</h3>
                    <p>支持按关键词、技能、学历和最近公司检索，并可转入人才池。</p>
                  </div>
                  <div class="search-row">
                    <el-input v-model="adminFilters.resumeKeyword" placeholder="关键词" clearable />
                    <el-input v-model="adminFilters.resumeSkill" placeholder="技能" clearable />
                    <el-input v-model="adminFilters.resumeEducation" placeholder="学历" clearable />
                    <el-button type="primary" @click="loadResumePool">查询</el-button>
                  </div>
                </div>
                <el-table :data="state.resumePool" stripe class="hr-resume-table">
                  <el-table-column prop="resumeId" label="简历 ID" width="90" />
                  <el-table-column prop="userId" label="候选人 ID" width="100" />
                  <el-table-column prop="name" label="姓名" width="120" />
                  <el-table-column label="核心技能" min-width="240">
                    <template #default="{ row }">{{ normalizeJsonText(row.coreSkills) }}</template>
                  </el-table-column>
                  <el-table-column prop="education" label="学历" min-width="180" />
                  <el-table-column prop="recentCompany" label="最近公司" min-width="180" />
                  <el-table-column label="操作" width="220" fixed="right">
                    <template #default="{ row }">
                      <el-button size="small" @click="openResumePoolDetail(row.resumeId)">详情</el-button>
                      <el-button v-if="canOperateTalentPool" size="small" type="primary" @click="fillTalentFromResume(row)">填入人才池</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </section>
            </el-tab-pane>

            <el-tab-pane label="面试看板" name="kanban">
              <section class="panel kanban-shell geek-kanban-shell hr-module-shell hr-kanban-shell">
                <div class="geek-shell geek-kanban-layout">
                  <div class="panel-header geek-header">
                    <div>
                      <h3>拖拽式面试看板</h3>
                      <p>HR 可直接完成初筛、面试、Offer、淘汰流转，并保留 AI 副驾入口。</p>
                    </div>
                    <el-button @click="loadKanban">刷新</el-button>
                  </div>
                  <div
                    ref="hrKanbanTopScrollRef"
                    class="hr-kanban-top-scroll"
                    @scroll="handleHrKanbanScroll('top')"
                  >
                    <div class="hr-kanban-top-scroll-track" :style="{ width: `${hrKanbanTopTrackWidth}px` }"></div>
                  </div>
                  <div
                    ref="hrKanbanContentScrollRef"
                    class="hr-kanban-scroll-shell"
                    @scroll="handleHrKanbanScroll('content')"
                  >
                    <div class="kanban-board geek-kanban-board">
                      <section v-for="statusKey in kanbanStatusOrder" :key="statusKey" class="kanban-column geek-kanban-column">
                        <header class="kanban-column-header">
                          <div class="kanban-column-copy">
                            <strong>{{ formatApplicationStatus(statusKey) }}</strong>
                            <p>拖拽到此列后自动提交状态更新</p>
                          </div>
                          <el-tag round effect="dark" class="kanban-count-tag">{{ state.kanbanColumns[statusKey]?.length || 0 }}</el-tag>
                        </header>
                        <draggable
                          :list="state.kanbanColumns[statusKey]"
                          item-key="id"
                          class="kanban-dropzone"
                          group="application-kanban"
                          :disabled="!canManageApplicationFlow"
                          ghost-class="kanban-card-ghost"
                          chosen-class="kanban-card-chosen"
                          drag-class="kanban-card-drag"
                          :animation="220"
                          @change="(event) => handleKanbanColumnChange(statusKey, event)"
                        >
                          <template #item="{ element }">
                            <article class="kanban-card geek-terminal-card" :class="{ syncing: state.kanbanMovingId === element.id }">
                              <div class="kanban-card-top">
                                <strong>#{{ element.id }} {{ normalizeJsonText(element.jobTitle) || '未命名岗位' }}</strong>
                                <el-tag size="small" type="warning" effect="plain">{{ formatApplicationStatus(element.status) }}</el-tag>
                              </div>
                              <div class="kanban-card-meta">
                                <span>候选人 ID：{{ element.userId }}</span>
                                <span>简历 ID：{{ element.resumeId }}</span>
                                <span>核心技能：{{ normalizeJsonText(element.resumeCoreSkills) || '暂无' }}</span>
                              </div>
                              <div class="mini-action-row geek-action-row">
                                <el-button v-if="canUseInterviewCopilot" size="small" @click="loadCopilot(element.id)">AI 副驾</el-button>
                                <el-button v-if="canManageApplicationFlow" size="small" type="primary" @click="moveApplication(element.id, 'SCREENING')">初筛</el-button>
                                <el-button v-if="canManageApplicationFlow" size="small" @click="moveApplication(element.id, 'INTERVIEW')">面试</el-button>
                                <el-button v-if="canManageApplicationFlow" size="small" @click="moveApplication(element.id, 'OFFERED')">Offer</el-button>
                                <el-button v-if="canManageApplicationFlow" size="small" type="danger" @click="moveApplication(element.id, 'REJECTED')">淘汰</el-button>
                              </div>
                            </article>
                          </template>
                        </draggable>
                      </section>
                    </div>
                  </div>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="面试 / 副驾" name="interview">
              <section class="work-grid theme-geek interview-workspace geek-interview-workspace hr-module-shell hr-interview-shell">
                <div class="panel geek-panel schedule-editor-panel geek-surface-panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>创建 / 更新排期</h3>
                      <p>HR 可维护排期、通知候选人和面试官，并联动 AI 副驾。</p>
                    </div>
                  </div>
                  <el-form label-position="top" class="schedule-form-grid">
                    <el-form-item label="投递记录 ID"><el-input v-model.number="adminForms.schedule.applicationId" /></el-form-item>
                    <el-form-item label="面试官 ID"><el-input v-model.number="adminForms.schedule.interviewerUserId" @change="loadScheduleCalendarAvailability" /></el-form-item>
                    <el-form-item label="智能排期" class="form-span-2">
                      <div class="smart-calendar-shell" v-loading="scheduleCalendar.loading">
                        <div class="smart-calendar-head">
                          <div>
                            <strong>{{ scheduleCalendar.selectedDate || formatDateKey(scheduleCalendar.panelDate) || '请选择日期' }}</strong>
                            <p>绿色时段表示当前推荐的时间交集，点击即可回填到排期表单。</p>
                          </div>
                          <el-input :model-value="adminForms.schedule.scheduledTime" readonly placeholder="请从下方智能日历选择面试时间" />
                        </div>
                        <el-calendar v-model="scheduleCalendar.panelDate" class="smart-calendar-board">
                          <template #date-cell="{ data }">
                            <button type="button" class="smart-calendar-cell" :class="{ 'is-selected': isScheduleCalendarSelectedDay(data.day) }" @click="selectScheduleCalendarDay(data.day)">
                              <span class="smart-calendar-day">{{ data.day.slice(-2) }}</span>
                              <span v-if="getRecommendedSlotCount(data.day)" class="smart-calendar-badge recommended">{{ getRecommendedSlotCount(data.day) }} 推荐</span>
                              <span v-else-if="getBusySlotCount(data.day)" class="smart-calendar-badge busy">{{ getBusySlotCount(data.day) }} 占用</span>
                            </button>
                          </template>
                        </el-calendar>
                        <div class="smart-slot-list">
                          <button
                            v-for="slot in getScheduleSlotsForDay(scheduleCalendar.selectedDate || formatDateKey(scheduleCalendar.panelDate))"
                            :key="slot.value"
                            type="button"
                            class="smart-slot-chip"
                            :class="{ recommended: slot.recommended, busy: slot.busy, selected: slot.selected }"
                            :disabled="slot.busy"
                            @click="pickRecommendedScheduleSlot(slot)"
                          >
                            <span>{{ slot.label }}</span>
                            <small>{{ slot.busy ? '已占用' : slot.recommended ? '推荐时段' : '可预约' }}</small>
                          </button>
                        </div>
                      </div>
                    </el-form-item>
                    <el-form-item label="时长（分钟）"><el-input v-model.number="adminForms.schedule.durationMinutes" /></el-form-item>
                    <el-form-item label="面试形式">
                      <el-select v-model="adminForms.schedule.meetingType">
                        <el-option label="线上" value="ONLINE" />
                        <el-option label="线下" value="OFFLINE" />
                        <el-option label="电话" value="PHONE" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="会议链接"><el-input v-model="adminForms.schedule.meetingLink" /></el-form-item>
                    <el-form-item label="面试地点"><el-input v-model="adminForms.schedule.meetingAddress" /></el-form-item>
                    <el-form-item label="备注"><el-input v-model="adminForms.schedule.remark" type="textarea" :rows="3" /></el-form-item>
                  </el-form>
                  <div class="action-row">
                    <el-button v-if="canManageInterviewSchedule" type="primary" @click="saveSchedule">{{ adminForms.schedule.editId ? '更新排期' : '创建排期' }}</el-button>
                    <el-button v-if="canManageInterviewSchedule" @click="resetScheduleForm">重置</el-button>
                  </div>
                </div>

                <div class="panel span-2 geek-panel schedule-list-panel geek-surface-panel">
                  <div class="panel-header">
                    <div>
                      <h3>面试排期列表</h3>
                      <p>点击详情可查看完整字段。</p>
                    </div>
                    <div class="search-row">
                      <el-select v-model="adminFilters.scheduleStatus" clearable placeholder="状态">
                        <el-option v-for="(label, key) in scheduleStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                      <el-button type="primary" @click="loadAdminSchedules">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.adminScheduleList" stripe class="geek-schedule-table hr-schedule-table">
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="applicationId" label="投递记录" width="100" />
                    <el-table-column label="面试时间" width="180">
                      <template #default="{ row }">{{ formatDateTime(row.scheduledTime) }}</template>
                    </el-table-column>
                    <el-table-column label="形式" width="100">
                      <template #default="{ row }">{{ formatMeetingType(row.meetingType) }}</template>
                    </el-table-column>
                    <el-table-column label="状态" width="110">
                      <template #default="{ row }"><el-tag :type="tagTypeBySchedule(row.status)">{{ formatScheduleStatus(row.status) }}</el-tag></template>
                    </el-table-column>
                    <el-table-column label="操作" width="400" fixed="right">
                      <template #default="{ row }">
                        <el-button size="small" @click="openScheduleDetail(row.id)">详情</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" @click="editSchedule(row)">编辑</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" :disabled="row.status === 'CANCELLED' || row.status === 'COMPLETED'" @click="scheduleAction('notify', row, { data: { target: 'ALL', success: 1 } })">通知</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" type="success" :disabled="row.status !== 'CONFIRMED'" @click="scheduleAction('complete', row)">完成</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" :disabled="row.status === 'CANCELLED' || row.status === 'COMPLETED'" @click="scheduleAction('cancel', row, { params: { reason: 'HR 调整' } })">取消</el-button>
                        <el-button v-if="canUseInterviewCopilot" size="small" type="primary" @click="loadCopilot(row.applicationId)">AI 副驾</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>

                <div class="panel span-3 geek-panel copilot-panel geek-surface-panel">
                  <div class="panel-header compact copilot-hero">
                    <div>
                      <h3>AI 面试副驾</h3>
                      <p>自动生成雷达图、问题库，并支持填写量化面评。</p>
                    </div>
                  </div>
                  <div class="copilot-layout">
                    <div class="copilot-card geek-radar-card">
                      <div class="copilot-card-header">
                        <h4>能力匹配度雷达图</h4>
                        <span>使用现有 AI 分项分数渲染</span>
                      </div>
                      <div v-if="copilotRadarMetrics.length" ref="copilotRadarRef" class="copilot-radar-chart"></div>
                      <div v-else class="copilot-empty-state">点击“AI 副驾”后生成候选人的能力雷达图。</div>
                      <div v-if="copilotRadarMetrics.length" class="copilot-metric-grid">
                        <div v-for="metric in copilotRadarMetrics" :key="metric.key" class="copilot-metric-chip">
                          <span>{{ metric.label }}</span>
                          <strong>{{ metric.value }}</strong>
                        </div>
                      </div>
                    </div>
                    <div class="copilot-card geek-question-card">
                      <div class="copilot-card-header">
                        <h4>针对性问题库</h4>
                        <span>结合岗位要求与候选人履历给出追问建议</span>
                      </div>
                      <ul class="question-list">
                        <li v-for="(item, idx) in state.copilotData?.questions || []" :key="idx">
                          <strong>{{ item.question }}</strong>
                          <span>{{ item.intent }}</span>
                        </li>
                      </ul>
                    </div>
                  </div>

                  <el-form label-position="top" class="evaluation-form">
                    <el-form-item label="投递记录 ID"><el-input v-model.number="adminForms.evaluation.applicationId" /></el-form-item>
                    <el-form-item label="技术评分"><el-input v-model.number="adminForms.evaluation.technicalScore" /></el-form-item>
                    <el-form-item label="沟通评分"><el-input v-model.number="adminForms.evaluation.communicationScore" /></el-form-item>
                    <el-form-item label="潜力评分"><el-input v-model.number="adminForms.evaluation.potentialScore" /></el-form-item>
                    <el-form-item label="风险说明"><el-input v-model="adminForms.evaluation.riskNotes" /></el-form-item>
                    <el-form-item label="总体评价"><el-input v-model="adminForms.evaluation.overallComment" type="textarea" :rows="3" /></el-form-item>
                  </el-form>
                  <div class="evaluation-submit-row">
                    <el-button v-if="canSubmitInterviewEvaluation" type="primary" class="wide-button" @click="submitEvaluation">提交面评</el-button>
                  </div>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="Offer / 入职" name="offer">
              <section class="work-grid hr-module-shell hr-offer-shell">
                <div class="panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>创建 Offer</h3>
                      <p>拟定薪资包并进入审批 / 下发流程。</p>
                    </div>
                  </div>
                  <el-form label-position="top">
                    <el-form-item label="投递记录 ID"><el-input v-model.number="adminForms.offer.applicationId" /></el-form-item>
                    <el-form-item label="Offer 标题"><el-input v-model="adminForms.offer.offerTitle" /></el-form-item>
                    <el-form-item label="月薪"><el-input v-model.number="adminForms.offer.salaryMonthly" /></el-form-item>
                    <el-form-item label="预计入职日期"><el-input v-model="adminForms.offer.expectedOnboardDate" placeholder="2026-07-15" /></el-form-item>
                    <el-form-item label="Offer 正文"><el-input v-model="adminForms.offer.offerContent" type="textarea" :rows="4" /></el-form-item>
                    <el-form-item label="备注"><el-input v-model="adminForms.offer.remark" /></el-form-item>
                  </el-form>
                  <div class="action-row">
                    <el-button v-if="canManageOfferLifecycle" type="primary" @click="createOffer">创建 Offer</el-button>
                    <el-button v-if="canManageOfferLifecycle" @click="resetOfferForm">重置</el-button>
                  </div>
                </div>

                <div class="panel span-2">
                  <div class="panel-header">
                    <div>
                      <h3>Offer 列表</h3>
                      <p>支持提交、审批、下发和驳回。</p>
                    </div>
                    <div class="search-row">
                      <el-select v-model="adminFilters.offerStatus" clearable placeholder="状态">
                        <el-option v-for="(label, key) in offerStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                      <el-button type="primary" @click="loadAdminOffers">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.adminOfferList" stripe class="hr-offer-table">
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="offerTitle" label="标题" min-width="180" />
                    <el-table-column label="月薪" width="120">
                      <template #default="{ row }">{{ formatCurrency(row.salaryMonthly) }}</template>
                    </el-table-column>
                    <el-table-column label="状态" width="150">
                      <template #default="{ row }"><el-tag :type="tagTypeByOffer(row.status)">{{ formatOfferStatus(row.status) }}</el-tag></template>
                    </el-table-column>
                    <el-table-column label="" width="340" fixed="right" align="right" header-align="right" class-name="hr-offer-action-column">
                      <template #default="{ row }">
                        <div class="hr-offer-action-cell">
                          <el-button size="small" @click="openAdminOfferDetail(row.id)">详情</el-button>
                          <el-button v-if="canSubmitOfferRow(row)" size="small" @click="operateOffer(row, 'submit')">提交</el-button>
                          <el-button v-if="canApproveOfferRow(row)" size="small" type="primary" @click="operateOffer(row, 'approve')">审批</el-button>
                          <el-button v-if="canIssueOfferRow(row)" size="small" @click="operateOffer(row, 'issue')">下发</el-button>
                          <el-button v-if="canRejectOfferRow(row)" size="small" type="danger" @click="operateOffer(row, 'reject')">驳回</el-button>
                        </div>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>

                <div class="panel span-3">
                  <div class="panel-header">
                    <div>
                      <h3>入职资料审核</h3>
                      <p>查看候选人提交的入职资料并完成审核。</p>
                    </div>
                    <div class="search-row">
                      <el-select v-model="adminFilters.onboardingStatus" clearable placeholder="状态">
                        <el-option v-for="(label, key) in onboardingStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                      <el-button type="primary" @click="loadAdminOnboarding">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.adminOnboardingList" stripe>
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="offerId" label="Offer ID" width="100" />
                    <el-table-column prop="realName" label="姓名" width="120" />
                    <el-table-column label="状态" width="120">
                      <template #default="{ row }"><el-tag :type="tagTypeByOnboarding(row.status)">{{ formatOnboardingStatus(row.status) }}</el-tag></template>
                    </el-table-column>
                    <el-table-column prop="phone" label="手机号" width="140" />
                    <el-table-column label="提交时间" width="180">
                      <template #default="{ row }">{{ formatDateTime(row.submitTime) }}</template>
                    </el-table-column>
                    <el-table-column label="操作" width="260" fixed="right">
                      <template #default="{ row }">
                        <el-button size="small" @click="openOnboardingDetail(row)">详情</el-button>
                        <el-button v-if="canManageOfferLifecycle" size="small" type="success" :disabled="row.status !== 'SUBMITTED'" @click="reviewOnboarding(row, true)">通过</el-button>
                        <el-button v-if="canManageOfferLifecycle" size="small" type="danger" :disabled="row.status !== 'SUBMITTED'" @click="reviewOnboarding(row, false)">驳回</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="人才池" name="talent">
              <section class="work-grid hr-module-shell hr-talent-shell">
                <div class="panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>人才池编辑</h3>
                      <p>维护状态、来源、标签和备注。</p>
                    </div>
                  </div>
                  <el-form label-position="top">
                    <el-form-item label="候选人 ID"><el-input v-model.number="adminForms.talent.candidateUserId" /></el-form-item>
                    <el-form-item label="简历 ID"><el-input v-model.number="adminForms.talent.resumeId" /></el-form-item>
                    <el-form-item label="归属 HR"><el-input v-model.number="adminForms.talent.ownerUserId" /></el-form-item>
                    <el-form-item label="来源"><el-input v-model="adminForms.talent.source" /></el-form-item>
                    <el-form-item label="状态">
                      <el-select v-model="adminForms.talent.poolStatus">
                        <el-option v-for="(label, key) in talentStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="标签"><el-input v-model="adminForms.talent.tags" /></el-form-item>
                    <el-form-item label="备注"><el-input v-model="adminForms.talent.remark" type="textarea" :rows="3" /></el-form-item>
                  </el-form>
                  <el-button v-if="canOperateTalentPool" type="primary" class="wide-button" @click="saveTalent">保存人才池记录</el-button>
                </div>

                <div class="panel span-2">
                  <div class="panel-header">
                    <div>
                      <h3>人才池 / 黑名单</h3>
                      <p>可激活、储备、加入黑名单、移出黑名单。</p>
                    </div>
                    <div class="search-row">
                      <el-select v-model="adminFilters.talentStatus" clearable placeholder="状态">
                        <el-option v-for="(label, key) in talentStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                      <el-checkbox v-model="adminFilters.blacklistOnly">仅看黑名单</el-checkbox>
                      <el-button type="primary" @click="loadTalentList">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.talentList" stripe class="hr-talent-table">
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="candidateUserId" label="候选人 ID" width="100" />
                    <el-table-column prop="tags" label="标签" min-width="180" />
                    <el-table-column label="状态" width="120">
                      <template #default="{ row }"><el-tag :type="row.blacklistFlag === 1 ? 'danger' : 'success'">{{ formatTalentStatus(row.poolStatus) }}</el-tag></template>
                    </el-table-column>
                    <el-table-column prop="blacklistReason" label="黑名单原因" min-width="180" />
                    <el-table-column label="操作" width="120" fixed="right" align="right">
                      <template #default="{ row }">
                        <div class="hr-action-menu-cell">
                          <el-dropdown trigger="click" placement="bottom-end">
                            <el-button text class="hr-table-action-trigger">操作</el-button>
                            <template #dropdown>
                              <el-dropdown-menu class="hr-table-action-dropdown">
                                <el-dropdown-item @click="openTalentDetail(row.id)">详情</el-dropdown-item>
                                <el-dropdown-item v-if="canOperateTalentPool" :disabled="row.poolStatus === 'ACTIVE'" @click="moveTalentStatus(row, 'ACTIVE')">激活</el-dropdown-item>
                                <el-dropdown-item v-if="canOperateTalentPool" :disabled="row.poolStatus === 'RESERVE'" @click="moveTalentStatus(row, 'RESERVE')">储备</el-dropdown-item>
                                <el-dropdown-item v-if="canOperateTalentPool" :disabled="row.blacklistFlag === 1" @click="blacklistTalent(row)">黑名单</el-dropdown-item>
                                <el-dropdown-item v-if="canOperateTalentPool" :disabled="row.blacklistFlag !== 1" @click="removeTalentBlacklist(row)">移出黑名单</el-dropdown-item>
                              </el-dropdown-menu>
                            </template>
                          </el-dropdown>
                        </div>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </section>
            </el-tab-pane>
          </el-tabs>
        </section>

        <section v-else-if="state.activeSpace === 'interviewer'" v-loading="state.loadingMap.adminMutation || state.loadingMap.adminDetail" class="workspace admin-workspace workspace-interviewer theme-notion">
          <div class="welcome-band admin-welcome-band interviewer-welcome-band">
            <div>
              <span class="eyebrow">面试官工作台</span>
              <h2>面试排期、看板流转与 AI 副驾一体化作业</h2>
              <p>聚焦今日待面试与面评提交，不再混入 HC、系统配置和 Offer 审批能力。</p>
            </div>
            <div class="role-audit-box">
              <div class="role-audit-head">
                <strong>当前角色</strong>
                <span>{{ currentRoleLabel }}</span>
              </div>
            </div>
            <div class="summary-grid admin-summary-grid workspace-summary-grid workspace-summary-grid-4">
              <div v-for="(card, index) in interviewerSummaryCards" :key="card.label" class="summary-card admin-summary-card workspace-summary-card clickable-card" :class="`workspace-summary-card-${index + 1}`" @click="adminSummaryCardClick(card)">
                <el-icon><component :is="card.icon" /></el-icon>
                <div>
                  <strong>{{ card.value }}</strong>
                  <span>{{ card.label }}</span>
                </div>
              </div>
            </div>
          </div>

          <el-tabs v-model="state.adminTab" class="admin-shell-tabs">
            <el-tab-pane label="面试看板" name="kanban">
              <section class="panel theme-geek kanban-shell geek-kanban-shell">
                <div class="geek-shell geek-kanban-layout">
                  <div class="panel-header geek-header">
                    <div>
                      <h3>拖拽式面试看板</h3>
                      <p>拖动候选人卡片即可触发状态流转，按钮操作保留为快速入口。</p>
                    </div>
                    <el-button @click="loadKanban">刷新</el-button>
                  </div>
                  <div class="kanban-board geek-kanban-board">
                    <section v-for="statusKey in kanbanStatusOrder" :key="statusKey" class="kanban-column geek-kanban-column">
                      <header class="kanban-column-header">
                        <div class="kanban-column-copy">
                          <strong>{{ formatApplicationStatus(statusKey) }}</strong>
                          <p>拖拽到此列后自动提交状态更新</p>
                        </div>
                        <el-tag round effect="dark" class="kanban-count-tag">{{ state.kanbanColumns[statusKey]?.length || 0 }}</el-tag>
                      </header>
                      <draggable
                        :list="state.kanbanColumns[statusKey]"
                        item-key="id"
                        class="kanban-dropzone"
                        group="application-kanban"
                        :disabled="!canManageApplicationFlow"
                        ghost-class="kanban-card-ghost"
                        chosen-class="kanban-card-chosen"
                        drag-class="kanban-card-drag"
                        :animation="220"
                        @change="(event) => handleKanbanColumnChange(statusKey, event)"
                      >
                        <template #item="{ element }">
                          <article class="kanban-card geek-terminal-card" :class="{ syncing: state.kanbanMovingId === element.id }">
                            <div class="kanban-card-top">
                              <strong>#{{ element.id }} {{ normalizeJsonText(element.jobTitle) || '未命名岗位' }}</strong>
                              <el-tag size="small" type="warning" effect="plain">{{ formatApplicationStatus(element.status) }}</el-tag>
                            </div>
                            <div class="kanban-card-meta">
                              <span>候选人 ID：{{ element.userId }}</span>
                              <span>简历 ID：{{ element.resumeId }}</span>
                              <span>核心技能：{{ normalizeJsonText(element.resumeCoreSkills) || '暂无' }}</span>
                            </div>
                            <div class="mini-action-row geek-action-row">
                              <el-button v-if="canUseInterviewCopilot" size="small" @click="loadCopilot(element.id)">AI 副驾</el-button>
                              <el-button v-if="canManageApplicationFlow" size="small" type="primary" @click="moveApplication(element.id, 'SCREENING')">初筛</el-button>
                              <el-button v-if="canManageApplicationFlow" size="small" @click="moveApplication(element.id, 'INTERVIEW')">面试</el-button>
                              <el-button v-if="canManageApplicationFlow" size="small" @click="moveApplication(element.id, 'OFFERED')">Offer</el-button>
                              <el-button v-if="canManageApplicationFlow" size="small" type="danger" @click="moveApplication(element.id, 'REJECTED')">淘汰</el-button>
                            </div>
                          </article>
                        </template>
                      </draggable>
                    </section>
                  </div>
                </div>
              </section>
            </el-tab-pane>

            <el-tab-pane label="面试工作台" name="interview">
              <section class="work-grid theme-geek interview-workspace geek-interview-workspace">
                <div v-if="canManageInterviewSchedule" class="panel geek-panel schedule-editor-panel geek-surface-panel">
                  <div class="panel-header compact">
                    <div>
                      <h3>创建 / 更新排期</h3>
                      <p>支持创建、更新、通知、完成和取消。</p>
                    </div>
                  </div>
                  <el-form label-position="top" class="schedule-form-grid">
                    <el-form-item label="投递记录 ID"><el-input v-model.number="adminForms.schedule.applicationId" /></el-form-item>
                    <el-form-item label="面试官 ID"><el-input v-model.number="adminForms.schedule.interviewerUserId" @change="loadScheduleCalendarAvailability" /></el-form-item>
                    <el-form-item label="智能排期" class="form-span-2">
                      <div class="smart-calendar-shell" v-loading="scheduleCalendar.loading">
                        <div class="smart-calendar-head">
                          <div>
                            <strong>{{ scheduleCalendar.selectedDate || formatDateKey(scheduleCalendar.panelDate) || '请选择日期' }}</strong>
                            <p>绿色时段表示当前推荐的时间交集，点击即可回填到排期表单。</p>
                          </div>
                          <el-input :model-value="adminForms.schedule.scheduledTime" readonly placeholder="请从下方智能日历选择面试时间" />
                        </div>
                        <el-calendar v-model="scheduleCalendar.panelDate" class="smart-calendar-board">
                          <template #date-cell="{ data }">
                            <button type="button" class="smart-calendar-cell" :class="{ 'is-selected': isScheduleCalendarSelectedDay(data.day) }" @click="selectScheduleCalendarDay(data.day)">
                              <span class="smart-calendar-day">{{ data.day.slice(-2) }}</span>
                              <span v-if="getRecommendedSlotCount(data.day)" class="smart-calendar-badge recommended">{{ getRecommendedSlotCount(data.day) }} 推荐</span>
                              <span v-else-if="getBusySlotCount(data.day)" class="smart-calendar-badge busy">{{ getBusySlotCount(data.day) }} 占用</span>
                            </button>
                          </template>
                        </el-calendar>
                        <div class="smart-slot-list">
                          <button
                            v-for="slot in getScheduleSlotsForDay(scheduleCalendar.selectedDate || formatDateKey(scheduleCalendar.panelDate))"
                            :key="slot.value"
                            type="button"
                            class="smart-slot-chip"
                            :class="{ recommended: slot.recommended, busy: slot.busy, selected: slot.selected }"
                            :disabled="slot.busy"
                            @click="pickRecommendedScheduleSlot(slot)"
                          >
                            <span>{{ slot.label }}</span>
                            <small>{{ slot.busy ? '已占用' : slot.recommended ? '推荐时段' : '可预约' }}</small>
                          </button>
                        </div>
                      </div>
                    </el-form-item>
                    <el-form-item label="时长（分钟）"><el-input v-model.number="adminForms.schedule.durationMinutes" /></el-form-item>
                    <el-form-item label="面试形式">
                      <el-select v-model="adminForms.schedule.meetingType">
                        <el-option label="线上" value="ONLINE" />
                        <el-option label="线下" value="OFFLINE" />
                        <el-option label="电话" value="PHONE" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="会议链接"><el-input v-model="adminForms.schedule.meetingLink" /></el-form-item>
                    <el-form-item label="面试地点"><el-input v-model="adminForms.schedule.meetingAddress" /></el-form-item>
                    <el-form-item label="备注"><el-input v-model="adminForms.schedule.remark" type="textarea" :rows="3" /></el-form-item>
                  </el-form>
                  <div class="action-row">
                    <el-button v-if="canManageInterviewSchedule" type="primary" @click="saveSchedule">{{ adminForms.schedule.editId ? '更新排期' : '创建排期' }}</el-button>
                    <el-button v-if="canManageInterviewSchedule" @click="resetScheduleForm">重置</el-button>
                  </div>
                </div>

                <div class="panel span-2 geek-panel schedule-list-panel geek-surface-panel">
                  <div class="panel-header">
                    <div>
                      <h3>面试排期列表</h3>
                      <p>点击详情可查看完整字段。</p>
                    </div>
                    <div class="search-row">
                      <el-select v-model="adminFilters.scheduleStatus" clearable placeholder="状态">
                        <el-option v-for="(label, key) in scheduleStatusMap" :key="key" :label="label" :value="key" />
                      </el-select>
                      <el-button type="primary" @click="loadAdminSchedules">查询</el-button>
                    </div>
                  </div>
                  <el-table :data="state.adminScheduleList" stripe class="geek-schedule-table">
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="applicationId" label="投递记录" width="100" />
                    <el-table-column label="面试时间" width="180">
                      <template #default="{ row }">{{ formatDateTime(row.scheduledTime) }}</template>
                    </el-table-column>
                    <el-table-column label="形式" width="100">
                      <template #default="{ row }">{{ formatMeetingType(row.meetingType) }}</template>
                    </el-table-column>
                    <el-table-column label="状态" width="110">
                      <template #default="{ row }"><el-tag :type="getInterviewerScheduleTagType(row)">{{ getInterviewerScheduleDisplayStatus(row) }}</el-tag></template>
                    </el-table-column>
                    <el-table-column label="面试官确认" width="120">
                      <template #default="{ row }">
                        {{ formatConfirmStatus(row.interviewerConfirmStatus) }}
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="520" fixed="right">
                      <template #default="{ row }">
                        <el-button size="small" @click="openScheduleDetail(row.id)">详情</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" @click="editSchedule(row)">编辑</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" :disabled="row.status === 'CANCELLED' || row.status === 'COMPLETED'" @click="scheduleAction('notify', row, { data: { target: 'ALL', success: 1 } })">通知</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" type="success" :disabled="row.status !== 'CONFIRMED'" @click="scheduleAction('complete', row)">完成</el-button>
                        <el-button v-if="canManageInterviewSchedule" size="small" :disabled="row.status === 'CANCELLED' || row.status === 'COMPLETED'" @click="scheduleAction('cancel', row, { params: { reason: 'HR 调整' } })">取消</el-button>
                        <el-button
                          v-if="canConfirmInterviewSchedule"
                          size="small"
                          type="primary"
                          :loading="isScheduleActionLoading(row.id, 1)"
                          :disabled="isInterviewerScheduleActionDisabled(row)"
                          @click="handleInterviewerScheduleDecision(row, 1)"
                        >
                          确认
                        </el-button>
                        <el-button
                          v-if="canConfirmInterviewSchedule"
                          size="small"
                          :loading="isScheduleActionLoading(row.id, 0)"
                          :disabled="isInterviewerScheduleActionDisabled(row)"
                          @click="handleInterviewerScheduleDecision(row, 0)"
                        >
                          拒绝
                        </el-button>
                        <el-button v-if="canUseInterviewCopilot" size="small" type="primary" @click="loadCopilot(row.applicationId)">AI 副驾</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>

                <div class="panel span-3 geek-panel copilot-panel geek-surface-panel">
                  <div class="panel-header compact copilot-hero">
                    <div>
                      <h3>AI 面试副驾</h3>
                      <p>自动生成雷达图、问题库，并支持填写量化面评。</p>
                    </div>
                  </div>
                  <div class="copilot-layout">
                    <div class="copilot-card geek-radar-card">
                      <div class="copilot-card-header">
                        <h4>能力匹配度雷达图</h4>
                        <span>使用现有 AI 分项分数渲染</span>
                      </div>
                      <div v-if="copilotRadarMetrics.length" ref="copilotRadarRef" class="copilot-radar-chart"></div>
                      <div v-else class="copilot-empty-state">点击“AI 副驾”后生成候选人的能力雷达图。</div>
                      <div v-if="copilotRadarMetrics.length" class="copilot-metric-grid">
                        <div v-for="metric in copilotRadarMetrics" :key="metric.key" class="copilot-metric-chip">
                          <span>{{ metric.label }}</span>
                          <strong>{{ metric.value }}</strong>
                        </div>
                      </div>
                    </div>
                    <div class="copilot-card geek-question-card">
                      <div class="copilot-card-header">
                        <h4>针对性问题库</h4>
                        <span>结合岗位要求与候选人履历给出追问建议</span>
                      </div>
                      <ul class="question-list">
                        <li v-for="(item, idx) in state.copilotData?.questions || []" :key="idx">
                          <strong>{{ item.question }}</strong>
                          <span>{{ item.intent }}</span>
                        </li>
                      </ul>
                    </div>
                  </div>

                  <el-form label-position="top" class="evaluation-form">
                    <el-form-item label="投递记录 ID"><el-input v-model.number="adminForms.evaluation.applicationId" /></el-form-item>
                    <el-form-item label="技术评分"><el-input v-model.number="adminForms.evaluation.technicalScore" /></el-form-item>
                    <el-form-item label="沟通评分"><el-input v-model.number="adminForms.evaluation.communicationScore" /></el-form-item>
                    <el-form-item label="潜力评分"><el-input v-model.number="adminForms.evaluation.potentialScore" /></el-form-item>
                    <el-form-item label="风险说明"><el-input v-model="adminForms.evaluation.riskNotes" /></el-form-item>
                    <el-form-item label="总体评价"><el-input v-model="adminForms.evaluation.overallComment" type="textarea" :rows="3" /></el-form-item>
                  </el-form>
                  <div class="evaluation-submit-row">
                    <el-button v-if="canSubmitInterviewEvaluation" type="primary" class="wide-button" @click="submitEvaluation">提交面评</el-button>
                  </div>
                </div>
              </section>
            </el-tab-pane>
          </el-tabs>
        </section>
      </template>
    </main>

    <el-dialog v-model="state.applicationTimelineVisible" title="投递时间轴" width="760px">
      <el-timeline>
        <el-timeline-item
          v-for="item in state.applicationTimeline"
          :key="item.id"
          :timestamp="formatDateTime(item.createTime)"
          :type="item.toStatus === 'REJECTED' ? 'danger' : 'primary'"
        >
          <strong>{{ formatApplicationStatus(item.toStatus) }}</strong>
          <div class="timeline-meta">操作人：{{ item.operatorUserId }} ｜ 备注：{{ item.remark || '无' }}</div>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>

    <el-dialog v-model="state.offerDialogVisible" title="Offer 详情" width="900px" class="brand-dialog offer-dialog">
      <section v-if="state.activeOfferDetail" class="offer-detail-modal">
        <div class="offer-detail-hero">
          <div>
            <div class="detail-kicker">Offer 详情</div>
            <h3>{{ normalizeJsonText(state.activeOfferDetail.offerTitle) || `Offer #${state.activeOfferDetail.id ?? '-'}` }}</h3>
            <p class="detail-summary">{{ normalizeJsonText(state.activeOfferDetail.offerContent) || '暂无 Offer 正文' }}</p>
          </div>
          <el-tag :type="tagTypeByOffer(state.activeOfferDetail.status)" effect="dark" size="large" round>
            {{ formatOfferStatus(state.activeOfferDetail.status) }}
          </el-tag>
        </div>

        <div class="offer-highlight-grid">
          <div class="offer-highlight-card primary">
            <span>月薪</span>
            <strong>{{ formatCurrency(state.activeOfferDetail.salaryMonthly) }}</strong>
          </div>
          <div class="offer-highlight-card">
            <span>预计入职日期</span>
            <strong>{{ formatDate(state.activeOfferDetail.expectedOnboardDate) }}</strong>
          </div>
        </div>

        <div class="offer-content-box">
          <h4>Offer 正文</h4>
          <p>{{ normalizeJsonText(state.activeOfferDetail.offerContent) || '暂无 Offer 正文' }}</p>
        </div>

        <el-descriptions :column="2" border class="detail-descriptions muted">
          <el-descriptions-item label="Offer ID">{{ state.activeOfferDetail.id ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="投递记录 ID">{{ state.activeOfferDetail.applicationId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="候选人 ID">{{ state.activeOfferDetail.candidateUserId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="HR 负责人 ID">{{ state.activeOfferDetail.hrUserId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="审批时间">{{ formatDateTime(state.activeOfferDetail.approveTime) }}</el-descriptions-item>
          <el-descriptions-item label="下发时间">{{ formatDateTime(state.activeOfferDetail.issueTime) }}</el-descriptions-item>
          <el-descriptions-item label="候选人确认时间">{{ formatDateTime(state.activeOfferDetail.candidateConfirmTime) }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ normalizeJsonText(state.activeOfferDetail.remark) || '-' }}</el-descriptions-item>
        </el-descriptions>
      </section>
      <template #footer>
        <div class="dialog-action-row">
          <el-button @click="state.offerDialogVisible = false">关闭</el-button>
          <el-button
            v-if="state.activeOfferDetail?.status === 'CANDIDATE_ACCEPTED'"
            plain
            @click="state.offerDialogVisible = false; openOnboardingDialog(state.activeOfferDetail.id)"
          >
            填写入职资料
          </el-button>
          <template v-else-if="state.activeOfferDetail?.status === 'CANDIDATE_PENDING'">
            <el-button type="success" @click="offerConfirmForm.accept = 1; confirmOffer(state.activeOfferDetail)">接受 Offer</el-button>
            <el-button @click="offerConfirmForm.accept = 0; confirmOffer(state.activeOfferDetail)">拒绝 Offer</el-button>
          </template>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="state.onboardingDialogVisible" title="填写入职资料" width="860px">
      <el-form label-position="top" class="dialog-form-grid">
        <el-form-item label="姓名"><el-input v-model="onboardingForm.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="onboardingForm.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="onboardingForm.email" /></el-form-item>
        <el-form-item label="身份证号"><el-input v-model="onboardingForm.idCardNo" /></el-form-item>
        <el-form-item label="银行卡户名"><el-input v-model="onboardingForm.bankAccountName" /></el-form-item>
        <el-form-item label="银行卡号"><el-input v-model="onboardingForm.bankAccountNo" /></el-form-item>
        <el-form-item label="开户行"><el-input v-model="onboardingForm.bankName" /></el-form-item>
        <el-form-item label="紧急联系人"><el-input v-model="onboardingForm.emergencyContactName" /></el-form-item>
        <el-form-item label="紧急联系人电话"><el-input v-model="onboardingForm.emergencyContactPhone" /></el-form-item>
        <el-form-item label="学历证明图片">
          <div class="credential-upload-field">
            <el-upload
              class="credential-uploader"
              :show-file-list="false"
              accept=".png,.jpg,.jpeg"
              :http-request="(option) => uploadOnboardingFile(option, 'educationProofUrl', 'onboarding/education', '学历证明')"
            >
              <div class="credential-upload-card" :class="{ filled: !!onboardingForm.educationProofUrl, uploading: onboardingUploadState.educationProofUrl }">
                <el-image
                  v-if="onboardingForm.educationProofUrl"
                  :src="resolveFileUrl(onboardingForm.educationProofUrl)"
                  fit="cover"
                  class="credential-upload-preview"
                  :preview-src-list="[resolveFileUrl(onboardingForm.educationProofUrl)]"
                />
                <template v-else>
                  <strong>上传学历证明</strong>
                  <span>支持 PNG / JPG / JPEG</span>
                </template>
              </div>
            </el-upload>
            <div v-if="onboardingForm.educationProofUrl" class="credential-upload-actions">
              <el-link :href="resolveFileUrl(onboardingForm.educationProofUrl)" target="_blank" type="primary">查看文件</el-link>
              <el-button text @click="clearOnboardingFile('educationProofUrl')">移除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="身份证正面图片">
          <div class="credential-upload-field">
            <el-upload
              class="credential-uploader"
              :show-file-list="false"
              accept=".png,.jpg,.jpeg"
              :http-request="(option) => uploadOnboardingFile(option, 'identityCardFrontUrl', 'onboarding/id-front', '身份证正面')"
            >
              <div class="credential-upload-card" :class="{ filled: !!onboardingForm.identityCardFrontUrl, uploading: onboardingUploadState.identityCardFrontUrl }">
                <el-image
                  v-if="onboardingForm.identityCardFrontUrl"
                  :src="resolveFileUrl(onboardingForm.identityCardFrontUrl)"
                  fit="cover"
                  class="credential-upload-preview"
                  :preview-src-list="[resolveFileUrl(onboardingForm.identityCardFrontUrl)]"
                />
                <template v-else>
                  <strong>上传身份证正面</strong>
                  <span>支持 PNG / JPG / JPEG</span>
                </template>
              </div>
            </el-upload>
            <div v-if="onboardingForm.identityCardFrontUrl" class="credential-upload-actions">
              <el-link :href="resolveFileUrl(onboardingForm.identityCardFrontUrl)" target="_blank" type="primary">查看文件</el-link>
              <el-button text @click="clearOnboardingFile('identityCardFrontUrl')">移除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="身份证反面图片">
          <div class="credential-upload-field">
            <el-upload
              class="credential-uploader"
              :show-file-list="false"
              accept=".png,.jpg,.jpeg"
              :http-request="(option) => uploadOnboardingFile(option, 'identityCardBackUrl', 'onboarding/id-back', '身份证反面')"
            >
              <div class="credential-upload-card" :class="{ filled: !!onboardingForm.identityCardBackUrl, uploading: onboardingUploadState.identityCardBackUrl }">
                <el-image
                  v-if="onboardingForm.identityCardBackUrl"
                  :src="resolveFileUrl(onboardingForm.identityCardBackUrl)"
                  fit="cover"
                  class="credential-upload-preview"
                  :preview-src-list="[resolveFileUrl(onboardingForm.identityCardBackUrl)]"
                />
                <template v-else>
                  <strong>上传身份证反面</strong>
                  <span>支持 PNG / JPG / JPEG</span>
                </template>
              </div>
            </el-upload>
            <div v-if="onboardingForm.identityCardBackUrl" class="credential-upload-actions">
              <el-link :href="resolveFileUrl(onboardingForm.identityCardBackUrl)" target="_blank" type="primary">查看文件</el-link>
              <el-button text @click="clearOnboardingFile('identityCardBackUrl')">移除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="联系地址" class="form-span-2"><el-input v-model="onboardingForm.address" /></el-form-item>
        <el-form-item label="备注" class="form-span-2"><el-input v-model="onboardingForm.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-action-row">
          <el-button @click="state.onboardingDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitOnboarding(state.selectedOnboardingOfferId)">提交入职资料</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="state.resumeMatchDialogVisible" title="人岗匹配结果" width="720px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="匹配分数">{{ state.resumeMatchResult?.score ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="匹配评价">{{ normalizeJsonText(state.resumeMatchResult?.evaluation) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="简历 ID">{{ state.resumeMatchResult?.resumeId ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="岗位 ID">{{ state.resumeMatchResult?.jobPostId ?? '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="state.detailDialogVisible" :title="state.detailDialogTitle" width="900px" class="brand-dialog detail-dialog">
      <section v-if="detailViewType === 'job'" class="job-detail-modal">
        <div class="job-detail-hero">
          <div>
            <h3>{{ getJobDisplayTitle(state.detailPayload) }}</h3>
            <div class="job-detail-salary">{{ getJobSalary(state.detailPayload) }}</div>
          </div>
          <div class="job-detail-tag-row">
            <span v-for="item in getJobDetailTags(state.detailPayload)" :key="item.label" class="detail-meta-tag">
              {{ item.label }}：{{ item.value }}
            </span>
          </div>
        </div>

        <div class="job-detail-section">
          <h4>职位描述</h4>
          <p>{{ normalizeJsonText(state.detailPayload?.description) || '暂无职位描述' }}</p>
        </div>

        <div class="job-detail-section">
          <h4>技能要求</h4>
          <div class="tag-row compact">
            <span v-for="tag in getJobDetailSkillTags(state.detailPayload)" :key="tag" class="soft-tag job-meta-tag">
              {{ tag }}
            </span>
          </div>
        </div>
      </section>
      <section v-else-if="detailViewType === 'resume'" class="detail-shell">
        <div class="detail-hero">
          <div>
            <div class="detail-kicker">简历解析</div>
            <h3>{{ getResumeDisplayName(state.detailPayload) }}</h3>
            <p class="detail-summary">{{ buildResumeSummary(state.detailPayload) }}</p>
          </div>
          <el-tag :type="isSelectedResume(state.detailPayload?.id) ? 'warning' : 'success'" effect="dark" round>
            {{ isSelectedResume(state.detailPayload?.id) ? '当前投递简历' : '解析完成' }}
          </el-tag>
        </div>

        <el-descriptions :column="2" border class="detail-descriptions">
          <el-descriptions-item label="简历 ID">{{ state.detailPayload?.id ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="原始文件">
            <span class="detail-inline-break">{{ normalizeJsonText(state.detailPayload?.originalFileUrl) || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="姓名">{{ normalizeResumeField(getResumeParsedPayload(state.detailPayload)?.name) }}</el-descriptions-item>
          <el-descriptions-item label="学历">{{ normalizeResumeField(getResumeParsedPayload(state.detailPayload)?.education) }}</el-descriptions-item>
          <el-descriptions-item label="最近公司">{{ normalizeResumeField(getResumeParsedPayload(state.detailPayload)?.recentCompany) }}</el-descriptions-item>
          <el-descriptions-item label="工作年限">{{ normalizeResumeField(getResumeParsedPayload(state.detailPayload)?.workYears) }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-section-card">
          <h4>核心技能</h4>
          <div class="tag-row compact">
            <el-tag v-for="skill in getResumeSkillTags(state.detailPayload)" :key="skill" round effect="plain">{{ skill }}</el-tag>
            <span v-if="!getResumeSkillTags(state.detailPayload).length" class="detail-empty-inline">暂无识别技能标签</span>
          </div>
        </div>
      </section>
      <section v-else-if="detailViewType === 'application'" class="detail-shell">
        <div class="detail-hero">
          <div>
            <div class="detail-kicker">投递详情</div>
            <h3>{{ normalizeJsonText(state.detailPayload?.jobTitle) || `投递记录 #${state.detailPayload?.id ?? '-'}` }}</h3>
            <p class="detail-summary">该记录已纳入投递时间轴，可继续跟踪 HR 处理状态与后续面试安排。</p>
          </div>
          <el-tag :type="tagTypeByApplication(state.detailPayload?.status)" effect="dark" round>
            {{ formatApplicationStatus(state.detailPayload?.status) }}
          </el-tag>
        </div>

        <el-descriptions :column="2" border class="detail-descriptions">
          <el-descriptions-item label="投递记录 ID">{{ state.detailPayload?.id ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="简历 ID">{{ state.detailPayload?.resumeId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="岗位名称">{{ normalizeJsonText(state.detailPayload?.jobTitle) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">{{ formatApplicationStatus(state.detailPayload?.status) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(state.detailPayload?.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDateTime(state.detailPayload?.updateTime) }}</el-descriptions-item>
          <el-descriptions-item label="候选人 ID">{{ state.detailPayload?.candidateUserId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ normalizeJsonText(state.detailPayload?.remark) || '-' }}</el-descriptions-item>
        </el-descriptions>
      </section>
      <section v-else-if="detailViewType === 'schedule'" class="detail-shell">
        <div class="detail-hero">
          <div>
            <div class="detail-kicker">面试安排</div>
            <h3>{{ formatScheduleStatus(state.detailPayload?.status) }} · 面试排期 #{{ state.detailPayload?.id ?? '-' }}</h3>
            <p class="detail-summary">查看面试时间、形式、通知状态与候选人确认结果。</p>
          </div>
          <el-tag :type="tagTypeBySchedule(state.detailPayload?.status)" effect="dark" round>
            {{ formatScheduleStatus(state.detailPayload?.status) }}
          </el-tag>
        </div>

        <el-descriptions :column="2" border class="detail-descriptions">
          <el-descriptions-item label="面试安排 ID">{{ state.detailPayload?.id ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="投递记录 ID">{{ state.detailPayload?.applicationId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="面试时间">{{ formatDateTime(state.detailPayload?.scheduledTime) }}</el-descriptions-item>
          <el-descriptions-item label="面试形式">{{ formatMeetingType(state.detailPayload?.meetingType) }}</el-descriptions-item>
          <el-descriptions-item label="候选人确认">{{ formatConfirmStatus(state.detailPayload?.candidateConfirmStatus) }}</el-descriptions-item>
          <el-descriptions-item label="通知状态">{{ formatNotifyStatus(state.detailPayload?.candidateNotifyStatus) }}</el-descriptions-item>
          <el-descriptions-item label="会议链接">{{ normalizeJsonText(state.detailPayload?.meetingLink) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="面试地点">{{ normalizeJsonText(state.detailPayload?.meetingAddress) || '-' }}</el-descriptions-item>
        </el-descriptions>
      </section>
      <section v-else-if="detailViewType === 'onboarding'" class="detail-shell">
        <div class="detail-hero">
          <div>
            <div class="detail-kicker">入职资料</div>
            <h3>{{ normalizeJsonText(state.detailPayload?.realName) || `入职资料 #${state.detailPayload?.id ?? '-'}` }}</h3>
            <p class="detail-summary">已提交的基础身份、银行卡与紧急联系人信息集中展示在这里。</p>
          </div>
          <el-tag :type="tagTypeByOnboarding(state.detailPayload?.status)" effect="dark" round>
            {{ formatOnboardingStatus(state.detailPayload?.status) }}
          </el-tag>
        </div>

        <el-descriptions :column="2" border class="detail-descriptions">
          <el-descriptions-item label="资料 ID">{{ state.detailPayload?.id ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="Offer ID">{{ state.detailPayload?.offerId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ normalizeJsonText(state.detailPayload?.realName) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ normalizeJsonText(state.detailPayload?.phone) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ normalizeJsonText(state.detailPayload?.email) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ formatDateTime(state.detailPayload?.submitTime) }}</el-descriptions-item>
          <el-descriptions-item label="开户行">{{ normalizeJsonText(state.detailPayload?.bankName) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="银行卡号">{{ normalizeJsonText(state.detailPayload?.bankAccountNo) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="紧急联系人">{{ normalizeJsonText(state.detailPayload?.emergencyContactName) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系人电话">{{ normalizeJsonText(state.detailPayload?.emergencyContactPhone) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系地址" :span="2">{{ normalizeJsonText(state.detailPayload?.address) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ normalizeJsonText(state.detailPayload?.remark) || '-' }}</el-descriptions-item>
        </el-descriptions>
      </section>
      <section v-else-if="detailViewType === 'offer'" class="offer-detail-modal">
        <div class="offer-detail-hero">
          <div>
            <div class="detail-kicker">Offer 详情</div>
            <h3>{{ normalizeJsonText(state.detailPayload?.offerTitle) || `Offer #${state.detailPayload?.id ?? '-'}` }}</h3>
            <p class="detail-summary">{{ normalizeJsonText(state.detailPayload?.offerContent) || '暂无 Offer 正文' }}</p>
          </div>
          <el-tag :type="tagTypeByOffer(state.detailPayload?.status)" effect="dark" round>
            {{ formatOfferStatus(state.detailPayload?.status) }}
          </el-tag>
        </div>

        <div class="offer-highlight-grid">
          <div class="offer-highlight-card primary">
            <span>月薪</span>
            <strong>{{ formatCurrency(state.detailPayload?.salaryMonthly) }}</strong>
          </div>
          <div class="offer-highlight-card">
            <span>预计入职日期</span>
            <strong>{{ formatDate(state.detailPayload?.expectedOnboardDate) }}</strong>
          </div>
        </div>

        <el-descriptions :column="2" border class="detail-descriptions muted">
          <el-descriptions-item label="Offer ID">{{ state.detailPayload?.id ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="投递记录 ID">{{ state.detailPayload?.applicationId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="候选人 ID">{{ state.detailPayload?.candidateUserId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="HR 负责人 ID">{{ state.detailPayload?.hrUserId ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="审批时间">{{ formatDateTime(state.detailPayload?.approveTime) }}</el-descriptions-item>
          <el-descriptions-item label="下发时间">{{ formatDateTime(state.detailPayload?.issueTime) }}</el-descriptions-item>
          <el-descriptions-item label="候选人确认时间">{{ formatDateTime(state.detailPayload?.candidateConfirmTime) }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ normalizeJsonText(state.detailPayload?.remark) || '-' }}</el-descriptions-item>
        </el-descriptions>
      </section>
      <section v-else-if="detailViewType === 'talent'" class="detail-shell detail-asset-shell">
        <div class="detail-asset-hero">
          <div class="detail-asset-avatar">
            {{ getDetailAvatarLabel(state.detailPayload?.resumeParsedName, state.detailPayload?.candidateUsername, state.detailPayload?.candidateUserId) }}
          </div>
          <div class="detail-asset-main">
            <div class="detail-kicker">人才池档案</div>
            <h3>{{ getTalentDisplayName(state.detailPayload) }}</h3>
            <p class="detail-summary">
              {{ buildParsedNarrative(getTalentParsedPayload(state.detailPayload), state.detailPayload?.resumeCoreSkills || state.detailPayload?.tags) }}
            </p>
            <div class="detail-tag-cloud">
              <span
                v-for="skill in getTalentSkillTags(state.detailPayload)"
                :key="skill"
                class="detail-soft-pill"
              >
                {{ skill }}
              </span>
              <span v-if="!getTalentSkillTags(state.detailPayload).length" class="detail-empty-inline">暂无识别技能标签</span>
            </div>
          </div>
          <div class="detail-asset-side">
            <el-tag :type="Number(state.detailPayload?.blacklistFlag) === 1 ? 'danger' : 'success'" effect="dark" round>
              {{ formatTalentStatus(state.detailPayload?.poolStatus) }}
            </el-tag>
            <span class="detail-side-note">最近联系 {{ formatDateTime(state.detailPayload?.lastContactTime) }}</span>
          </div>
        </div>

        <div class="detail-metric-grid">
          <div class="detail-metric-card">
            <span>学历背景</span>
            <strong>{{ normalizeResumeField(state.detailPayload?.resumeParsedEducation) }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>最近公司</span>
            <strong>{{ normalizeResumeField(state.detailPayload?.resumeParsedRecentCompany) }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>联系方式</span>
            <strong>{{ normalizeJsonText(state.detailPayload?.candidatePhone || state.detailPayload?.candidateEmail) || '-' }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>归属顾问</span>
            <strong>{{ normalizeJsonText(state.detailPayload?.ownerUsername) || '-' }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>来源渠道</span>
            <strong>{{ normalizeJsonText(state.detailPayload?.source) || '-' }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>黑名单状态</span>
            <strong>{{ Number(state.detailPayload?.blacklistFlag) === 1 ? '已拉黑' : '正常' }}</strong>
          </div>
        </div>

        <div class="detail-section-card">
          <div class="detail-section-head">
            <h4>核心信息</h4>
            <span>候选人身份与简历资产同步展示</span>
          </div>
          <div class="detail-info-grid">
            <div class="detail-info-item">
              <span class="detail-info-label">人才池记录 ID</span>
              <strong class="detail-info-value">{{ state.detailPayload?.id ?? '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">候选人账号</span>
              <strong class="detail-info-value">{{ normalizeJsonText(state.detailPayload?.candidateUsername) || '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">候选人邮箱</span>
              <strong class="detail-info-value">{{ normalizeJsonText(state.detailPayload?.candidateEmail) || '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">简历 ID</span>
              <strong class="detail-info-value">{{ state.detailPayload?.resumeId ?? '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">简历更新时间</span>
              <strong class="detail-info-value">{{ formatDateTime(state.detailPayload?.resumeUpdateTime) }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">档案创建时间</span>
              <strong class="detail-info-value">{{ formatDateTime(state.detailPayload?.createTime) }}</strong>
            </div>
          </div>
          <div v-if="state.detailPayload?.resumeOriginalFileUrl" class="detail-link-row">
            <el-link :href="resolveFileUrl(state.detailPayload.resumeOriginalFileUrl)" target="_blank" type="primary">查看原始简历文件</el-link>
          </div>
        </div>

        <div class="detail-section-card">
          <div class="detail-section-head">
            <h4>跟进记录</h4>
            <span>业务备注与风险标签</span>
          </div>
          <div class="detail-note-stack">
            <div class="detail-note-item">
              <span>人才标签</span>
              <p>{{ normalizeJsonText(state.detailPayload?.tags) || '暂无人才标签' }}</p>
            </div>
            <div class="detail-note-item">
              <span>业务备注</span>
              <p>{{ normalizeJsonText(state.detailPayload?.remark) || '暂无业务备注' }}</p>
            </div>
            <div class="detail-note-item">
              <span>黑名单原因</span>
              <p>{{ normalizeJsonText(state.detailPayload?.blacklistReason) || '当前无黑名单备注' }}</p>
            </div>
          </div>
        </div>
      </section>
      <section v-else-if="detailViewType === 'resumePool'" class="detail-shell detail-asset-shell">
        <div class="detail-asset-hero">
          <div class="detail-asset-avatar">
            {{ getDetailAvatarLabel(state.detailPayload?.name, state.detailPayload?.username, state.detailPayload?.resumeId) }}
          </div>
          <div class="detail-asset-main">
            <div class="detail-kicker">简历库资产</div>
            <h3>{{ getResumePoolDisplayName(state.detailPayload) }}</h3>
            <p class="detail-summary">
              {{ buildParsedNarrative(getResumePoolParsedPayload(state.detailPayload), state.detailPayload?.coreSkills) }}
            </p>
            <div class="detail-tag-cloud">
              <span
                v-for="skill in getResumePoolSkillTags(state.detailPayload)"
                :key="skill"
                class="detail-soft-pill"
              >
                {{ skill }}
              </span>
              <span v-if="!getResumePoolSkillTags(state.detailPayload).length" class="detail-empty-inline">暂无识别技能标签</span>
            </div>
          </div>
          <div class="detail-asset-side">
            <el-tag :type="tagTypeByApplication(state.detailPayload?.latestApplicationStatus)" effect="dark" round>
              {{ formatApplicationStatus(state.detailPayload?.latestApplicationStatus) }}
            </el-tag>
            <span class="detail-side-note">最近更新 {{ formatDateTime(state.detailPayload?.updateTime) }}</span>
          </div>
        </div>

        <div class="detail-metric-grid">
          <div class="detail-metric-card">
            <span>学历背景</span>
            <strong>{{ normalizeResumeField(state.detailPayload?.education) }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>工作年限</span>
            <strong>{{ normalizeResumeField(state.detailPayload?.workYears) }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>最近公司</span>
            <strong>{{ normalizeResumeField(state.detailPayload?.recentCompany) }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>联系方式</span>
            <strong>{{ normalizeJsonText(state.detailPayload?.phone || state.detailPayload?.email) || '-' }}</strong>
          </div>
        </div>

        <div class="detail-section-card">
          <div class="detail-section-head">
            <h4>基础档案</h4>
            <span>简历主档与最近投递状态</span>
          </div>
          <div class="detail-info-grid">
            <div class="detail-info-item">
              <span class="detail-info-label">简历 ID</span>
              <strong class="detail-info-value">{{ state.detailPayload?.resumeId ?? '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">用户名</span>
              <strong class="detail-info-value">{{ normalizeJsonText(state.detailPayload?.username) || '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">邮箱</span>
              <strong class="detail-info-value">{{ normalizeJsonText(state.detailPayload?.email) || '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">最近投递记录</span>
              <strong class="detail-info-value">{{ state.detailPayload?.latestApplicationId ?? '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">投递状态</span>
              <strong class="detail-info-value">{{ formatApplicationStatus(state.detailPayload?.latestApplicationStatus) }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">更新时间</span>
              <strong class="detail-info-value">{{ formatDateTime(state.detailPayload?.updateTime) }}</strong>
            </div>
          </div>
          <div v-if="state.detailPayload?.originalFileUrl" class="detail-link-row">
            <el-link :href="resolveFileUrl(state.detailPayload.originalFileUrl)" target="_blank" type="primary">查看原始简历文件</el-link>
          </div>
        </div>
      </section>
      <section v-else-if="detailViewType === 'dict'" class="detail-shell detail-structured-shell">
        <div class="detail-hero detail-hero--stacked">
          <div>
            <div class="detail-kicker">字典详情</div>
            <h3>{{ normalizeJsonText(state.detailPayload?.dictLabel) || '未命名字典' }}</h3>
            <p class="detail-summary">{{ normalizeJsonText(state.detailPayload?.dictType) || '未设置字典类型' }}</p>
          </div>
          <el-tag :type="Number(state.detailPayload?.enabled) === 1 ? 'success' : 'info'" effect="dark" round>
            {{ Number(state.detailPayload?.enabled) === 1 ? '启用中' : '已停用' }}
          </el-tag>
        </div>

        <div class="detail-metric-grid">
          <div class="detail-metric-card">
            <span>字典编码</span>
            <strong>{{ normalizeJsonText(state.detailPayload?.dictCode) || '-' }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>排序号</span>
            <strong>{{ state.detailPayload?.sortNo ?? '-' }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>创建时间</span>
            <strong>{{ formatDateTime(state.detailPayload?.createTime) }}</strong>
          </div>
          <div class="detail-metric-card">
            <span>更新时间</span>
            <strong>{{ formatDateTime(state.detailPayload?.updateTime) }}</strong>
          </div>
        </div>

        <div class="detail-section-card">
          <div class="detail-section-head">
            <h4>字典项</h4>
            <span>使用柔和标签展示当前类型下的键值集合</span>
          </div>
          <div class="detail-tag-cloud detail-tag-cloud--cards">
            <div
              v-for="item in state.detailPayload?.items || []"
              :key="item.id || getDictItemTagLabel(item)"
              class="detail-tag-card"
            >
              <strong>{{ getDictItemTagLabel(item) }}</strong>
              <small>
                {{ Number(item?.enabled) === 1 ? '启用' : '停用' }}
                <template v-if="item?.sortNo !== null && item?.sortNo !== undefined"> · 排序 {{ item.sortNo }}</template>
              </small>
            </div>
            <div v-if="!(state.detailPayload?.items || []).length" class="detail-empty-block">
              当前字典下暂无可展示的字典项。
            </div>
          </div>
        </div>

        <div class="detail-section-card">
          <div class="detail-section-head">
            <h4>备注说明</h4>
            <span>用于记录维护策略与特殊约束</span>
          </div>
          <p class="detail-paragraph">{{ normalizeJsonText(state.detailPayload?.remark) || '暂无备注说明' }}</p>
        </div>
      </section>
      <section v-else-if="detailViewType === 'department'" class="detail-shell detail-structured-shell">
        <div class="detail-hero detail-hero--stacked">
          <div>
            <div class="detail-kicker">部门详情</div>
            <h3>{{ normalizeJsonText(state.detailPayload?.name || state.detailPayload?.deptName) || '未命名部门' }}</h3>
            <p class="detail-summary">
              上级部门：{{ normalizeJsonText(state.detailPayload?.parentName) || '顶层部门' }}
            </p>
          </div>
        </div>

        <div class="detail-section-card">
          <div class="detail-section-head">
            <h4>基础信息</h4>
            <span>结构化展示部门层级、负责人和创建信息</span>
          </div>
          <div class="detail-info-grid detail-info-grid--triple">
            <div class="detail-info-item">
              <span class="detail-info-label">部门 ID</span>
              <strong class="detail-info-value">{{ state.detailPayload?.id ?? '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">上级部门 ID</span>
              <strong class="detail-info-value">{{ state.detailPayload?.parentId ?? '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">排序号</span>
              <strong class="detail-info-value">{{ state.detailPayload?.sortNo ?? '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">部门名称</span>
              <strong class="detail-info-value">{{ normalizeJsonText(state.detailPayload?.deptName || state.detailPayload?.name) || '-' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">上级部门</span>
              <strong class="detail-info-value">{{ normalizeJsonText(state.detailPayload?.parentName) || '顶层部门' }}</strong>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">更新时间</span>
              <strong class="detail-info-value">{{ formatDateTime(state.detailPayload?.updateTime) }}</strong>
            </div>
          </div>
        </div>

        <div class="detail-profile-grid">
          <div class="detail-section-card">
            <div class="detail-section-head">
              <h4>部门主管</h4>
              <span>日常管理与组织协同</span>
            </div>
            <div class="detail-person-card">
              <div class="detail-person-avatar">
                {{ getDetailAvatarLabel(state.detailPayload?.managerUsername, state.detailPayload?.managerUserId) }}
              </div>
              <div class="detail-person-meta">
                <strong>{{ normalizeJsonText(state.detailPayload?.managerUsername) || '未设置主管' }}</strong>
                <span>{{ normalizeJsonText(state.detailPayload?.managerPhone) || '暂无联系电话' }}</span>
                <span>{{ normalizeJsonText(state.detailPayload?.managerEmail) || '暂无邮箱' }}</span>
              </div>
            </div>
          </div>
          <div class="detail-section-card">
            <div class="detail-section-head">
              <h4>部门负责人</h4>
              <span>业务归口与决策负责人</span>
            </div>
            <div class="detail-person-card">
              <div class="detail-person-avatar">
                {{ getDetailAvatarLabel(state.detailPayload?.leaderUsername, state.detailPayload?.leaderId) }}
              </div>
              <div class="detail-person-meta">
                <strong>{{ normalizeJsonText(state.detailPayload?.leaderUsername) || '未设置负责人' }}</strong>
                <span>{{ normalizeJsonText(state.detailPayload?.leaderPhone) || '暂无联系电话' }}</span>
                <span>{{ normalizeJsonText(state.detailPayload?.leaderEmail) || '暂无邮箱' }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-section-card">
          <div class="detail-section-head">
            <h4>时间信息</h4>
            <span>用于追踪组织结构的创建与变更</span>
          </div>
          <div class="detail-metric-grid">
            <div class="detail-metric-card">
              <span>创建时间</span>
              <strong>{{ formatDateTime(state.detailPayload?.createTime) }}</strong>
            </div>
            <div class="detail-metric-card">
              <span>最后更新时间</span>
              <strong>{{ formatDateTime(state.detailPayload?.updateTime) }}</strong>
            </div>
          </div>
        </div>
      </section>
      <section v-else class="detail-shell detail-structured-shell">
        <div class="detail-hero detail-hero--stacked">
          <div>
            <div class="detail-kicker">结构化详情</div>
            <h3>{{ state.detailDialogTitle }}</h3>
            <p class="detail-summary">当前对象未匹配到专属模板，以下以结构化字段方式展示。</p>
          </div>
        </div>
        <div v-if="Object.entries(state.detailPayload || {}).length" class="detail-section-card">
          <div class="detail-info-grid detail-info-grid--triple">
            <div
              v-for="[key, value] in Object.entries(state.detailPayload || {})"
              :key="key"
              class="detail-info-item"
            >
              <span class="detail-info-label">{{ key }}</span>
              <strong class="detail-info-value">{{ formatDetailValue(value) }}</strong>
            </div>
          </div>
        </div>
        <div v-else class="detail-empty-block">暂无可展示的详情数据。</div>
      </section>
      <template #footer>
        <div class="dialog-action-row">
          <el-button @click="state.detailDialogVisible = false">关闭</el-button>
          <el-button
            v-if="detailViewType === 'job'"
            type="primary"
            class="job-apply-button"
            :loading="isApplyingJob(state.detailPayload?.id)"
            :disabled="state.detailPayload?.applied || isApplyingJob(state.detailPayload?.id)"
            @click="quickApplyAndCloseDetail(state.detailPayload)"
          >
            {{ state.detailPayload?.applied ? '已投递' : '立即申请' }}
          </el-button>
          <el-button
            v-if="detailViewType === 'resume'"
            type="primary"
            plain
            :disabled="isSelectedResume(state.detailPayload?.id)"
            @click="state.selectedResumeId = state.detailPayload?.id; state.detailDialogVisible = false"
          >
            {{ isSelectedResume(state.detailPayload?.id) ? '已设为投递简历' : '设为投递简历' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
:global(:root) {
  --theme-primary: #00a6a7;
  --theme-salary: #fe574a;
  --theme-bg: #f3f5f6;
  --header-gradient: linear-gradient(to right, #062b2d, #141c2b);
}

:global(body) {
  margin: 0;
  background: var(--theme-bg);
}

.app-shell {
  min-height: 100vh;
  background: transparent;
}

.portal-sticky-shell {
  position: sticky;
  top: 0;
  z-index: 100;
}

.sidebar.boss-header {
  background: var(--header-gradient);
  color: #ffffff;
  box-shadow: 0 10px 30px rgba(6, 20, 27, 0.18);
}

.content {
  width: 100%;
  max-width: none;
  margin: 0;
  padding-left: 24px;
  padding-right: 24px;
  padding-top: 24px;
  padding-bottom: 32px;
}

.content.auth-main-content {
  padding: 0;
}

.main-content-wrapper {
  min-height: calc(100vh - 70px);
  width: 100%;
  overflow-x: hidden;
  background: linear-gradient(180deg, #dff0f1 0%, #ebf5f5 150px, #f3f5f6 400px, #ffffff 100%);
}

.main-content-wrapper.auth-main-content {
  min-height: 100vh;
  background: #ffffff;
}

.boss-header-left,
.boss-header-right,
.brand,
.boss-main-nav,
.boss-nav-panel,
.profile-panel.boss-user-center,
.global-search-bar {
  display: flex;
  align-items: center;
}

.boss-header-left,
.boss-header-right {
  gap: 30px;
}

.boss-header-main {
  width: min(1200px, calc(100vw - 48px));
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
}

.homepage-header-main {
  height: 48px;
}

.jobpage-header-main {
  height: 70px;
}

.boss-header-right {
  flex: 0 0 auto;
}

.job-header-tools {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 20px;
}

.brand {
  gap: 12px;
  color: #ffffff;
}

.brand-logo {
  font-size: 24px;
  font-weight: 800;
  line-height: 1;
  color: #ffffff;
  letter-spacing: 0;
}

.boss-main-nav {
  gap: 8px;
}

.boss-admin-nav {
  gap: 10px;
}

.boss-nav-link {
  border: 0;
  background: transparent;
  color: rgba(255, 255, 255, 0.88);
  padding: 0 12px;
  height: 30px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease;
}

.boss-nav-link:hover {
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
}

.boss-nav-link.is-active {
  color: var(--theme-primary);
  background: rgba(0, 166, 167, 0.12);
}

.boss-admin-link {
  min-width: 84px;
  justify-content: center;
  background: rgba(255, 255, 255, 0.06);
}

.boss-admin-link.is-active {
  color: #ffffff;
  background: rgba(0, 166, 167, 0.9);
}

.profile-panel.boss-user-center {
  gap: 10px;
  min-height: 52px;
  padding: 6px 12px 6px 8px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.08);
  color: #ffffff;
  cursor: pointer;
  user-select: none;
}

.boss-user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  background: transparent;
  padding: 0;
  box-shadow: none;
  flex-shrink: 0;
}

.boss-user-avatar svg {
  width: 40px;
  height: 40px;
  display: block;
}

.boss-user-meta {
  display: grid;
  gap: 2px;
  min-width: 0;
}

.profile-panel.boss-user-center strong,
.profile-panel.boss-user-center span {
  display: block;
}

.profile-panel.boss-user-center strong {
  font-size: 13px;
  color: #ffffff;
  line-height: 1.2;
}

.profile-panel.boss-user-center span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.72);
  line-height: 1.2;
}

.boss-user-caret {
  width: 8px;
  height: 8px;
  border-right: 2px solid rgba(255, 255, 255, 0.72);
  border-bottom: 2px solid rgba(255, 255, 255, 0.72);
  transform: rotate(45deg);
  margin-left: 2px;
}

.header-resume-link {
  color: var(--theme-primary);
  font-size: 14px;
  font-weight: 600;
  padding: 0;
}

.global-search-bar {
  gap: 0;
  align-items: stretch;
  width: min(800px, 100%);
}

.header-search-bar {
  width: 450px;
}

.header-search-bar.compact {
  width: 400px;
}

.header-search-bar.homepage {
  width: 600px;
}

.global-search-bar :deep(.el-input) {
  flex: 1 1 auto;
}

.global-search-bar :deep(.el-input__wrapper) {
  min-height: 46px;
  border-radius: 8px 0 0 8px;
  box-shadow: 0 0 0 2px var(--theme-primary) inset !important;
  padding: 0 18px;
}

.global-search-bar :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px var(--theme-primary) inset !important;
}

.global-search-bar :deep(.el-input__inner) {
  font-size: 16px;
}

.global-search-bar :deep(.el-button--primary) {
  min-width: 132px;
  height: 46px;
  border-color: var(--theme-primary);
  background: var(--theme-primary);
  color: #ffffff;
  border-radius: 0 8px 8px 0;
  font-weight: 700;
  margin-left: 0;
  box-shadow: none;
}

.global-search-bar :deep(.el-button--primary:hover) {
  border-color: var(--theme-primary);
  background: #009394;
  color: #ffffff;
}

.homepage-search-shell {
  background: #ffffff;
  padding: 15px 0;
}

.homepage-search-inner {
  width: min(1200px, calc(100vw - 48px));
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.homepage-hot-tags {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.homepage-search-shell .global-search-bar :deep(.el-input__wrapper) {
  min-height: 40px;
}

.homepage-search-shell .global-search-bar :deep(.el-button--primary) {
  height: 40px;
}

.hot-tags-label {
  color: #64748b;
  font-size: 14px;
}

.hot-tag-item {
  color: var(--theme-primary);
  font-size: 14px;
  cursor: pointer;
  transition: color 0.2s ease;
}

.hot-tag-item:hover {
  color: #009394;
}

.workspace {
  display: grid;
  gap: 18px;
}

.candidate-shell-tabs {
  :deep(.el-tabs__header) {
    display: none;
  }

  :deep(.el-tabs__content) {
    overflow: visible;
  }
}

.admin-workspace {
  gap: 24px;
  padding: 8px 0 28px;
  width: min(1200px, calc(100vw - 48px));
  max-width: 1200px;
  margin: 0 auto;
}

.workspace-hr,
.workspace-interviewer {
  background: transparent;
}

.admin-shell-tabs {
  display: grid;
  gap: 20px;

  :deep(.el-tabs__header) {
    margin: 0;
  }

  :deep(.el-tabs__nav-wrap::after) {
    display: none;
  }

  :deep(.el-tabs__nav) {
    gap: 10px;
    border: none;
    background: transparent;
  }

  :deep(.el-tabs__item) {
    height: 40px;
    padding: 0 18px;
    border: none;
    border-radius: 999px;
    color: #475467;
    font-size: 14px;
    font-weight: 600;
    background: transparent;
    transition: background 0.2s ease, color 0.2s ease, box-shadow 0.2s ease;
  }

  :deep(.el-tabs__item:hover) {
    color: #0f766e;
  }

  :deep(.el-tabs__item.is-active) {
    color: #ffffff;
    background: #17353a;
    box-shadow: 0 12px 24px rgba(23, 53, 58, 0.18);
  }

  :deep(.el-tabs__item[aria-controls*='dashboard']),
  :deep(.el-tabs__item[aria-controls*='system']) {
    display: none;
  }

  :deep(.el-tabs__active-bar) {
    display: none;
  }

  :deep(.el-tabs__content) {
    overflow: visible;
  }
}

.job-homepage-shell {
  padding: 20px 0;
  min-height: calc(100vh - 130px);
  background: transparent;
}

.job-homepage-container {
  width: min(1200px, calc(100vw - 48px));
  margin: 0 auto;
  display: grid;
  gap: 20px;
}

.home-hero-row {
  display: flex;
  gap: 20px;
  height: 380px;
  align-items: stretch;
  margin-bottom: 40px;
}

.hero-category-panel,
.homepage-filter-card,
.hero-control-card,
.homepage-job-card {
  border: none;
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.06);
}

.hero-category-panel,
.homepage-filter-card,
.hero-control-card {
  border-radius: 8px;
  background: #ffffff;
}

.hero-category-panel :deep(.el-card__body),
.homepage-filter-card :deep(.el-card__body),
.hero-control-card :deep(.el-card__body) {
  padding: 24px;
}

.hero-category-panel {
  flex: 0 0 320px;
  border: none;
  background: #ffffff;
  border-radius: 8px;
}

.hero-category-panel :deep(.el-card__body) {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 10px 0;
}

.hero-panel-header,
.homepage-filter-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.hero-panel-header.compact {
  align-items: center;
}

.hero-panel-header h3,
.homepage-filter-title h3,
.homepage-feed-heading h2 {
  margin: 0;
  color: #1f2937;
}

.hero-panel-header p,
.homepage-filter-title p,
.homepage-feed-heading p,
.hero-control-meta span,
.hero-recommend-item p {
  margin: 0;
  color: #64748b;
}

.hero-panel-header p,
.homepage-filter-title p {
  margin-top: 6px;
  font-size: 13px;
}

.hero-category-list {
  display: flex;
  flex: 1 1 auto;
  flex-direction: column;
  justify-content: space-between;
  margin-top: 0;
}

.category-row {
  width: 100%;
  border: none;
  background: #ffffff;
  color: #1f2937;
  flex: 1 1 0;
  min-height: 0;
  padding: 0 15px;
  border-radius: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease;
}

.category-row:hover {
  background: #f8f9fa;
}

.main-category {
  width: 90px;
  flex-shrink: 0;
  color: #333333;
  font-size: 14px;
  font-weight: 600;
  text-align: left;
}

.sub-categories {
  display: flex;
  gap: 12px;
  flex: 1 1 auto;
  min-width: 0;
  overflow: hidden;
  justify-content: flex-start;
}

.sub-categories span {
  color: #666666;
  font-size: 12px;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.2s ease;
}

.sub-categories span:hover {
  color: var(--theme-primary);
}

.category-arrow {
  flex: 0 0 auto;
  color: #cccccc;
  font-size: 14px;
}

.hero-promo-grid {
  flex: 1 1 auto;
  display: grid;
  grid-template-columns: 1.6fr 1fr;
  grid-template-rows: 1.4fr 1fr;
  gap: 15px;
  height: 100%;
}

.hero-promo-card {
  position: relative;
  overflow: hidden;
  border-radius: 8px;
  min-height: 0;
  height: 100%;
  cursor: pointer;
}

.hero-promo-card-ai {
  grid-column: 1 / 2;
  grid-row: 1 / 2;
}

.hero-marketing-card-left-bottom {
  grid-column: 1 / 2;
  grid-row: 2 / 3;
}

.hero-marketing-card-top-right {
  grid-column: 2 / 3;
  grid-row: 1 / 2;
}

.hero-marketing-card-bottom-right {
  grid-column: 2 / 3;
  grid-row: 2 / 3;
}

.hero-ai-banner {
  position: relative;
  overflow: hidden;
  min-height: 0;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: stretch;
  gap: 24px;
  background:
    linear-gradient(135deg, rgba(79, 70, 229, 0.94) 0%, rgba(37, 99, 235, 0.94) 55%, rgba(6, 182, 212, 0.92) 100%);
  box-shadow: 0 20px 40px rgba(59, 130, 246, 0.22);
}

.hero-ai-copy {
  position: relative;
  z-index: 1;
  display: flex;
  flex: 1 1 auto;
  min-width: 0;
  flex-direction: column;
  justify-content: space-between;
  overflow: hidden;
}

.hero-ai-badge {
  display: inline-flex;
  align-items: center;
  min-height: 32px;
  padding: 0 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  color: #ffffff;
  font-size: 12px;
  font-weight: 700;
}

.hero-ai-copy h2 {
  margin: 14px 0 10px;
  color: #ffffff;
  font-size: 30px;
  line-height: 1.15;
}

.hero-ai-copy p,
.hero-ai-actions span {
  color: rgba(255, 255, 255, 0.86);
}

.hero-ai-copy p {
  margin: 0;
  max-width: 560px;
  font-size: 15px;
  line-height: 1.6;
}

.hero-ai-actions {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.hero-ai-actions :deep(.el-button--primary) {
  min-width: 160px;
  min-height: 46px;
  border-color: #ffffff;
  background: #ffffff;
  color: #335cff;
  font-weight: 700;
}

.hero-ai-visual {
  position: relative;
  z-index: 1;
  display: grid;
  gap: 14px;
  flex: 0 0 220px;
  width: 220px;
}

.hero-ai-visual-grid {
  align-self: end;
}

.hero-visual-badge {
  display: grid;
  gap: 6px;
  padding: 18px 20px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(8px);
  color: #ffffff;
  box-shadow: 0 14px 30px rgba(30, 41, 59, 0.18);
}

.hero-visual-badge strong {
  font-size: 18px;
  line-height: 1.2;
}

.hero-visual-badge span {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.82);
}

.hero-marketing-card {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 22px 20px 20px;
  color: #ffffff;
  box-shadow: 0 16px 32px rgba(15, 23, 42, 0.12);
}

.hero-marketing-card-left-bottom {
  background: linear-gradient(135deg, #2563eb 0%, #06b6d4 100%);
}

.hero-marketing-card-top-right {
  background: linear-gradient(135deg, #7c3aed 0%, #8b5cf6 100%);
}

.hero-marketing-card-bottom-right {
  background: linear-gradient(135deg, #ec4899 0%, #8b5cf6 100%);
}

.hero-marketing-badge {
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  min-height: 28px;
  padding: 0 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  color: rgba(255, 255, 255, 0.92);
  font-size: 11px;
  font-weight: 700;
}

.hero-marketing-card h3 {
  margin: 14px 0 8px;
  color: #ffffff;
  font-size: 22px;
  line-height: 1.2;
}

.hero-marketing-card p {
  margin: 0;
  color: rgba(255, 255, 255, 0.82);
  font-size: 13px;
  line-height: 1.6;
}

.hero-control-meta {
  margin-top: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.hero-recommend-list {
  display: grid;
  gap: 12px;
  margin-top: 16px;
}

.hero-recommend-item {
  padding: 16px;
  border-radius: 8px;
  background: #f8fafc;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.hero-recommend-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
}

.hero-recommend-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.hero-recommend-head h4 {
  margin: 0;
  color: #1f2937;
  font-size: 15px;
}

.hero-recommend-head p {
  margin-top: 6px;
  font-size: 13px;
}

.hero-recommend-score {
  display: inline-flex;
  align-items: center;
  min-height: 28px;
  padding: 0 10px;
  border-radius: 999px;
  background: rgba(0, 166, 167, 0.12);
  color: var(--theme-primary);
  font-size: 12px;
  font-weight: 700;
}

.hero-recommend-reason {
  margin-top: 12px;
  font-size: 13px;
  line-height: 1.6;
}

.homepage-filter-card {
  margin-top: 4px;
}

.homepage-filter-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.homepage-filter-grid {
  margin-top: 24px;
  display: grid;
  grid-template-columns: minmax(0, 1.3fr) repeat(2, minmax(140px, 1fr)) repeat(2, minmax(160px, 1fr));
  gap: 14px;
}

.homepage-filter-grid :deep(.el-input__wrapper),
.homepage-filter-grid :deep(.el-select__wrapper),
.homepage-filter-grid :deep(.el-input-number) {
  width: 100%;
  min-height: 44px;
  border-radius: 8px;
}

.homepage-filter-grid :deep(.el-input-number .el-input__wrapper) {
  min-height: 44px;
}

.homepage-filter-tags {
  margin-top: 24px;
  display: grid;
  gap: 16px;
}

.homepage-filter-row {
  display: grid;
  grid-template-columns: 88px minmax(0, 1fr);
  gap: 16px;
  align-items: flex-start;
}

.homepage-filter-row .filter-label {
  padding-top: 6px;
  color: #475569;
  font-size: 14px;
  font-weight: 700;
}

.homepage-filter-row .filter-chip-group {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.homepage-filter-row .filter-tag {
  cursor: pointer;
}

.homepage-feed-shell {
  display: grid;
  gap: 20px;
}

.homepage-feed-heading {
  margin-top: 16px;
  text-align: center;
}

.homepage-feed-heading h2 {
  font-size: 32px;
  font-weight: 800;
}

.homepage-feed-heading p {
  margin-top: 10px;
  font-size: 14px;
}

.homepage-feed-tabs {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 28px;
}

.feed-tab {
  position: relative;
  border: none;
  background: transparent;
  padding: 0 0 12px;
  color: #94a3b8;
  font-size: 15px;
  font-weight: 700;
}

.feed-tab.active {
  color: var(--theme-primary);
}

.feed-tab.active::after {
  content: "";
  position: absolute;
  left: 50%;
  bottom: 0;
  width: 44px;
  height: 3px;
  border-radius: 999px;
  background: var(--theme-primary);
  transform: translateX(-50%);
}

.homepage-job-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
}

.homepage-job-card {
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.homepage-job-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 18px 32px rgba(15, 23, 42, 0.1);
}

.homepage-job-card :deep(.el-card__body) {
  padding: 22px;
  display: grid;
  gap: 16px;
}

.homepage-job-card-head,
.homepage-job-footer {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.homepage-job-card-head h3 {
  margin: 0;
  color: #1f2937;
  font-size: 20px;
  font-weight: 700;
  line-height: 1.4;
}

.homepage-job-salary {
  color: var(--theme-salary);
  font-size: 18px;
  font-weight: 700;
  white-space: nowrap;
}

.homepage-job-meta {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.homepage-meta-chip {
  display: inline-flex;
  align-items: center;
  min-height: 30px;
  padding: 0 12px;
  border-radius: 999px;
  background: #f1f5f9;
  color: #475569;
  font-size: 13px;
  font-weight: 600;
}

.homepage-job-footer {
  padding-top: 16px;
  border-top: 1px solid #e2e8f0;
  align-items: center;
}

.homepage-job-company {
  display: grid;
  gap: 6px;
}

.homepage-job-company strong {
  color: #334155;
  font-size: 14px;
}

.homepage-job-company span {
  color: #94a3b8;
  font-size: 13px;
}

.homepage-apply-button {
  position: relative;
  z-index: 1;
  pointer-events: auto;
  min-width: 108px;
  border-radius: 999px;
  border-color: var(--theme-primary);
  background: var(--theme-primary);
  font-weight: 700;
}

.homepage-view-more {
  display: flex;
  justify-content: center;
  padding: 8px 0 12px;
}

.homepage-view-more :deep(.el-button) {
  min-width: 180px;
  min-height: 46px;
  border-radius: 999px;
  color: var(--theme-primary);
  border-color: rgba(0, 166, 167, 0.26);
  background: rgba(0, 166, 167, 0.06);
  font-weight: 700;
}

.job-results-shell {
  padding: 0 0 20px;
  min-height: calc(100vh - 130px);
  background: transparent;
}

.candidate-resume-shell {
  background: transparent;
}

.job-results-filter-wrap {
  width: min(1050px, calc(100vw - 48px));
  margin: 15px auto 0;
  padding-top: 0;
}

.job-results-shell-inner {
  width: min(1050px, calc(100vw - 48px));
  margin: 0 auto;
  display: grid;
  gap: 0;
  padding-top: 0;
}

.job-results-layout {
  display: flex;
  gap: 24px;
  align-items: flex-start;
  margin-top: 15px;
  padding-top: 0;
}

.job-results-list-column {
  flex: 0 0 392px;
  max-height: calc(100vh - 150px);
  overflow-y: auto;
  padding-right: 8px;
}

.compact-filter-bar {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: nowrap;
  overflow-x: auto;
  padding: 15px 0;
  margin-top: 0;
  margin-bottom: 0;
  border: none;
  background: transparent;
}

.dropdown-trigger {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #ffffff;
  color: #606266;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.dropdown-trigger.active,
.dropdown-trigger:hover {
  color: var(--theme-primary);
  border-color: var(--theme-primary);
}

.dropdown-pin {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: currentColor;
  flex: 0 0 auto;
}

.dropdown-caret {
  width: 7px;
  height: 7px;
  border-right: 1.5px solid currentColor;
  border-bottom: 1.5px solid currentColor;
  transform: rotate(45deg) translateY(-1px);
  flex: 0 0 auto;
}

.clear-filters {
  color: #909399;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.2s ease;
}

.clear-filters:hover {
  color: var(--theme-primary);
}

.job-results-list {
  display: grid;
  gap: 12px;
}

.result-job-card {
  border: 1px solid rgba(226, 232, 240, 0.95);
  border-radius: 16px;
  background: #ffffff;
  cursor: pointer;
  overflow: hidden;
  transition: box-shadow 0.24s ease, border-color 0.24s ease, transform 0.24s ease, background-color 0.24s ease;
}

.result-job-card:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
}

.result-job-card.active {
  border-color: rgba(0, 166, 167, 0.28);
  box-shadow: 0 10px 26px rgba(15, 23, 42, 0.08);
  background:
    linear-gradient(90deg, rgba(0, 166, 167, 0.07) 0, rgba(0, 166, 167, 0.07) 4px, #ffffff 4px, #ffffff 100%);
}

.result-job-card :deep(.el-card__body) {
  padding: 18px 18px 16px;
  display: grid;
  gap: 12px;
}

.result-job-card-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
}

.result-job-card-title-group {
  display: grid;
  gap: 10px;
  min-width: 0;
  flex: 1;
}

.result-job-card-head h3 {
  margin: 0;
  color: #182230;
  font-size: 15px;
  font-weight: 700;
  line-height: 1.5;
  transition: color 0.2s ease;
}

.result-job-card.active .result-job-card-head h3 {
  color: #0f766e;
}

.result-job-card-salary,
.job-results-detail-salary {
  color: var(--theme-salary);
  font-weight: 700;
  white-space: nowrap;
}

.result-job-card-salary {
  font-size: 15px;
  line-height: 1.4;
}

.result-job-card-meta,
.job-results-detail-meta,
.job-results-detail-tags,
.job-results-company-facts {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.result-job-chip {
  display: inline-flex;
  align-items: center;
  min-height: 28px;
  padding: 0 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.result-job-chip {
  background: #f8f9fa;
  color: #667085;
}

.result-job-chip.detail {
  background: rgba(15, 23, 42, 0.045);
  color: #475467;
}

.result-job-card-footer {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
  font-size: 12px;
  color: #8d92a1;
}

.result-job-card-company,
.result-job-card-location {
  margin: 0;
  color: #8d92a1;
  line-height: 1.5;
}

.result-job-card-company {
  flex: 1;
  min-width: 0;
}

.job-results-detail-column {
  flex: 1;
  position: sticky;
  top: 146px;
}

.job-results-detail-card {
  border: 1px solid rgba(226, 232, 240, 0.92);
  border-radius: 20px;
  background: #ffffff;
  box-shadow: 0 20px 40px rgba(15, 23, 42, 0.06);
}

.job-results-detail-card :deep(.el-card__body) {
  padding: 28px 30px 30px;
}

.job-results-detail-hero {
  display: flex;
  justify-content: space-between;
  gap: 24px;
  align-items: flex-start;
  padding-bottom: 22px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.9);
}

.job-results-detail-kicker {
  color: var(--theme-primary);
  font-size: 12px;
  font-weight: 700;
  margin-bottom: 12px;
}

.job-results-detail-hero-main {
  display: grid;
  gap: 14px;
  min-width: 0;
  flex: 1;
}

.job-results-detail-hero h2 {
  margin: 0;
  color: #182230;
  font-size: 30px;
  line-height: 1.32;
}

.job-results-detail-hero-aside {
  display: grid;
  justify-items: end;
  align-content: start;
  gap: 16px;
  min-width: 224px;
}

.job-results-detail-salary {
  font-size: 24px;
  line-height: 1.25;
}

.job-results-detail-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.job-results-detail-favorite {
  min-width: 96px;
  min-height: 44px;
  border-radius: 12px;
  border-color: rgba(15, 23, 42, 0.12);
  color: #475467;
  background: #ffffff;
}

.job-results-detail-favorite:disabled {
  color: #667085;
  border-color: rgba(15, 23, 42, 0.12);
  background: #ffffff;
  opacity: 1;
}

.job-results-company-card {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 22px;
  padding: 18px 20px;
  border-radius: 16px;
  border: 1px solid rgba(226, 232, 240, 0.92);
  background: linear-gradient(180deg, rgba(248, 250, 252, 0.9), rgba(255, 255, 255, 0.96));
}

.job-results-company-logo {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  border: 1px solid rgba(15, 23, 42, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  background: #ffffff;
  color: #0f766e;
  font-size: 22px;
  font-weight: 700;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.06);
}

.job-results-company-copy {
  display: grid;
  gap: 8px;
  min-width: 0;
}

.job-results-company-copy strong {
  color: #182230;
  font-size: 16px;
  line-height: 1.4;
}

.job-results-company-facts span {
  color: #667085;
  font-size: 13px;
  line-height: 1.5;
}

.job-results-detail-info-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-top: 20px;
}

.job-results-detail-info-item {
  display: grid;
  gap: 8px;
  padding: 14px 16px;
  border-radius: 12px;
  background: #f8f9fa;
  border: 1px solid rgba(226, 232, 240, 0.9);
}

.job-results-detail-info-item span,
.job-results-detail-section-head span,
.job-results-detail-footnote span {
  color: #667085;
  font-size: 12px;
}

.job-results-detail-info-item strong {
  color: #182230;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}

.job-results-detail-section {
  margin-top: 24px;
}

.job-results-detail-section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.job-results-detail-section h3 {
  margin: 0;
  color: #182230;
  font-size: 18px;
}

.job-results-detail-section p {
  margin: 0;
  color: #333333;
  font-size: 15px;
  line-height: 1.8;
  white-space: pre-line;
}

.job-results-description-card {
  padding-top: 24px;
  border-top: 1px solid rgba(226, 232, 240, 0.86);
}

.job-results-detail-footnote {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 18px;
}

.job-results-detail-apply {
  min-width: 164px;
  min-height: 44px;
  border-radius: 12px;
  border-color: var(--theme-primary);
  background: var(--theme-primary);
  font-weight: 700;
  box-shadow: 0 10px 24px rgba(0, 166, 167, 0.18);
}

@media (max-width: 1200px) {
  .boss-header-main {
    width: min(100%, calc(100vw - 48px));
  }

  .homepage-search-inner {
    width: min(100%, calc(100vw - 48px));
  }

  .home-hero-row {
    flex-direction: column;
    height: auto;
  }

  .hero-category-panel {
    flex: 0 0 auto;
  }

  .hero-category-list {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
  }

  .homepage-filter-grid,
  .homepage-job-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .job-results-shell-inner {
    width: min(100%, calc(100vw - 48px));
  }

  .job-results-layout {
    flex-direction: column;
  }

  .job-results-list-column,
  .job-results-detail-column {
    flex: 1 1 auto;
    width: 100%;
    max-height: none;
    position: static;
    padding-right: 0;
  }
}

@media (max-width: 900px) {
  .boss-header-main {
    width: min(100%, calc(100vw - 48px));
    height: auto;
    min-height: 70px;
    padding: 12px 0;
    flex-wrap: wrap;
  }

  .boss-header-left,
  .boss-header-right {
    width: 100%;
  }

  .header-resume-link {
    margin-left: 0;
  }

  .header-search-bar {
    width: 100%;
  }

  .job-header-tools {
    width: 100%;
    margin-left: 0;
    justify-content: space-between;
    flex-wrap: wrap;
  }

  .job-homepage-container {
    width: min(100%, calc(100vw - 32px));
  }

  .hero-promo-grid,
  .homepage-filter-grid,
  .homepage-job-grid {
    grid-template-columns: 1fr;
  }

  .hero-promo-card-ai,
  .hero-marketing-card-left-bottom,
  .hero-marketing-card-top-right,
  .hero-marketing-card-bottom-right {
    grid-column: auto;
    grid-row: auto;
  }

  .hero-ai-banner {
    flex-direction: column;
    padding: 28px 24px;
  }

  .hero-ai-copy h2 {
    font-size: 28px;
  }

  .hero-ai-visual {
    width: 100%;
    flex: 0 0 auto;
  }

  .homepage-filter-row {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .homepage-job-card-head,
  .homepage-job-footer,
  .homepage-filter-top,
  .job-results-detail-hero,
  .result-job-card-head {
    flex-direction: column;
    align-items: stretch;
  }

  .job-results-detail-hero-aside,
  .job-results-detail-actions {
    justify-items: stretch;
    justify-content: flex-start;
  }

  .job-results-detail-info-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .job-results-detail-card :deep(.el-card__body) {
    padding: 24px;
  }

  .job-results-detail-salary {
    font-size: 24px;
  }
}

@media (max-width: 640px) {
  .content {
    padding-left: 16px;
    padding-right: 16px;
  }

  .boss-header-main {
    width: min(100%, calc(100vw - 32px));
  }

  .homepage-search-inner {
    width: min(100%, calc(100vw - 32px));
  }

  .hero-category-list {
    grid-template-columns: 1fr;
  }

  .category-row {
    min-height: 58px;
  }

  .sub-categories {
    gap: 10px;
  }

  .global-search-bar {
    width: 100%;
  }

  .job-results-detail-info-grid {
    grid-template-columns: 1fr;
  }

  .job-results-company-card {
    align-items: flex-start;
  }

  .homepage-feed-heading h2 {
    font-size: 28px;
  }
}

.theme-workplace {
  --el-color-primary: var(--theme-primary);
  --el-color-primary-light-3: #39b9ba;
  --el-color-primary-light-5: #72d0d0;
  --el-color-primary-light-8: #d9f3f3;
  --el-color-primary-light-9: #edf9f9;
  --el-border-radius-base: 6px;
  --surface: #ffffff;
  --surface-soft: #ffffff;
  --line: rgba(148, 163, 184, 0.18);
  --muted: #5b6472;
  --shadow-sm: 0 12px 28px rgba(15, 23, 42, 0.05);
  --shadow-md: 0 18px 36px rgba(15, 23, 42, 0.08);
  padding: 24px;
  border-radius: 18px;
  background: transparent;

  .panel-header h3,
  .job-title-row h4,
  .job-company-name,
  .sidebar-header h4 {
    color: #0f172a;
  }

  .panel-header p,
  .recommend-side-copy p,
  .recommend-side-reason {
    color: #64748b;
  }

  .job-hall-main {
    gap: 16px;
  }

  .workplace-shell {
    display: grid;
    gap: 20px;
  }

  .workplace-filter-card {
    border: 1px solid rgba(148, 163, 184, 0.14);
    border-radius: 18px;
    background: #ffffff;
    box-shadow: var(--shadow-sm);
  }

  .workplace-filter-card :deep(.el-card__body) {
    display: grid;
    gap: 18px;
    padding: 22px;
  }

  .workplace-search-row {
    align-items: center;
  }

  .workplace-filter-groups {
    display: grid;
    gap: 14px;
  }

  .filter-chip-group {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }

  .job-card,
  .job-hall-sidebar-card,
  .recommend-side-card {
    border-color: rgba(148, 163, 184, 0.16);
    box-shadow: 0 10px 24px rgba(15, 23, 42, 0.04);
  }

  .job-card:hover,
  .recommend-side-card:hover {
    border-color: rgba(0, 166, 167, 0.28);
    box-shadow: 0 18px 36px rgba(0, 166, 167, 0.09);
  }

  .salary-highlight {
    color: #f97316;
    font-size: 18px;
    font-weight: 700;
  }

  .filter-label {
    color: #334155;
    font-size: 16px;
  }

  .filter-tag {
    background: #dff7f7;
    color: #0f766e;
  }

  .filter-tag.active {
    background: #00a6a7;
    color: #ffffff;
  }

  .job-meta-tag,
  .soft-tag,
  .detail-meta-tag,
  .recommend-score-badge {
    background: #ecfeff;
    color: #0f766e;
  }

  .job-company-flag {
    background: #e0f2fe;
    color: #0369a1;
  }

  .job-status-text {
    color: #64748b;
  }

  .job-apply-button {
    border-color: #0f766e;
    background: #0f766e;
  }

  .job-apply-button:hover,
  .job-apply-button:focus {
    border-color: #0d9488;
    background: #0d9488;
  }

  .job-grid {
    grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    gap: 20px;
  }

  .job-card {
    height: 100%;
    padding: 0;
    border-radius: 16px;
    overflow: hidden;
  }

  .job-card :deep(.el-card__body) {
    display: grid;
    gap: 16px;
    padding: 20px 20px 16px;
  }

  .job-card :deep(.el-card__footer) {
    padding: 16px 20px;
    border-top: 1px solid rgba(148, 163, 184, 0.14);
    background: #fcfeff;
  }

  .job-card-shell,
  .job-card-body {
    display: grid;
    gap: 14px;
  }

  .job-card-head,
  .job-card-footer {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 14px;
  }

  .job-card-salary {
    flex: 0 0 auto;
    text-align: right;
  }

  .job-card-footer {
    align-items: center;
  }

  .job-card-footer-info {
    min-width: 0;
    display: grid;
    gap: 6px;
  }

  .job-card-right {
    min-width: auto;
    flex: 0 0 auto;
  }

  .job-hall-sidebar-card {
    border-radius: 18px;
  }

  .job-hall-sidebar-card :deep(.el-card__body) {
    display: grid;
    gap: 14px;
    padding: 20px;
  }

  :deep(.el-input__wrapper),
  :deep(.el-select__wrapper),
  :deep(.el-input-number__wrapper),
  :deep(.el-input-number) {
    border-radius: 10px;
    box-shadow: 0 0 0 1px rgba(148, 163, 184, 0.18) inset;
  }

  :deep(.el-pagination .btn-next),
  :deep(.el-pagination .btn-prev),
  :deep(.el-pagination .el-pager li) {
    border-radius: 8px;
  }
}

.theme-geek {
  --el-color-primary: #8b5cf6;
  --el-color-primary-light-3: #a78bfa;
  --el-color-primary-light-5: #c4b5fd;
  --el-color-primary-light-8: rgba(139, 92, 246, 0.18);
  --el-color-primary-light-9: rgba(139, 92, 246, 0.1);
  --el-border-radius-base: 4px;
  --surface: rgba(11, 15, 25, 0.94);
  --surface-soft: rgba(15, 23, 42, 0.72);
  --line: #1f2937;
  --muted: #94a3b8;
  --shadow-sm: 0 18px 40px rgba(2, 6, 23, 0.38);
  --shadow-md: 0 20px 46px rgba(139, 92, 246, 0.18);
  color: #e5e7eb;

  &.panel,
  &.work-grid {
    padding: 20px;
    min-height: 100vh;
    border-radius: 20px;
    background:
      radial-gradient(circle at top right, rgba(139, 92, 246, 0.12), transparent 28%),
      linear-gradient(180deg, rgba(11, 15, 25, 1), rgba(3, 7, 18, 0.98));
    border-color: #111827;
  }

  .panel {
    background: #111827;
    border-color: #1f2937;
    box-shadow: 0 20px 44px rgba(2, 6, 23, 0.32);
  }

  .geek-surface-panel {
    background: #111827;
    border: 1px solid #1f2937;
  }

  .panel-header h3,
  .panel h4,
  .kanban-card strong,
  .smart-calendar-head strong {
    color: #e5e7eb;
  }

  .panel-header p,
  .kanban-card-meta,
  .smart-calendar-head p,
  .copilot-card-header span,
  .question-list span,
  .detail-summary,
  .detail-section-card p,
  .offer-content-box p {
    color: #9ca3af;
  }

  .kanban-column {
    background: #111827;
    border: 1px solid #1f2937;
    border-radius: 8px;
    box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.03);
  }

  .kanban-shell {
    padding: 20px;
    overflow: visible;
  }

  .geek-shell {
    display: grid;
    gap: 20px;
  }

  .geek-kanban-layout,
  .geek-interview-workspace {
    color: #e5e7eb;
  }

  .kanban-column-copy {
    display: grid;
    gap: 6px;
  }

  .kanban-count-tag {
    min-width: 40px;
    justify-content: center;
  }

  .kanban-card {
    background: #1f2937;
    border: 1px solid #273244;
    border-left: 3px solid #8b5cf6;
    box-shadow: none;
  }

  .kanban-card:hover {
    border-color: rgba(139, 92, 246, 0.65);
    box-shadow: 0 0 0 1px rgba(139, 92, 246, 0.32), 0 0 26px rgba(139, 92, 246, 0.16);
  }

  .kanban-card-chosen,
  .kanban-card-drag {
    box-shadow: 0 0 0 1px rgba(139, 92, 246, 0.42), 0 0 32px rgba(139, 92, 246, 0.22);
  }

  .copilot-card,
  .detail-section-card,
  .offer-content-box,
  .smart-calendar-shell {
    background: #111827;
    border-color: #1f2937;
  }

  .geek-radar-card {
    box-shadow: 0 0 15px rgba(139, 92, 246, 0.1);
  }

  .copilot-radar-chart {
    border: 1px solid #1f2937;
    border-radius: 12px;
    background:
      linear-gradient(180deg, rgba(15, 23, 42, 0.92), rgba(2, 6, 23, 0.96)),
      repeating-linear-gradient(
        0deg,
        rgba(148, 163, 184, 0.05),
        rgba(148, 163, 184, 0.05) 1px,
        transparent 1px,
        transparent 28px
      );
    box-shadow: 0 0 15px rgba(139, 92, 246, 0.1);
  }

  .copilot-metric-chip {
    background: rgba(139, 92, 246, 0.12);
    color: #ddd6fe;
  }

  .smart-calendar-board,
  .smart-slot-chip,
  .credential-upload-card {
    background: rgba(15, 23, 42, 0.78);
    border-color: #334155;
    color: #e2e8f0;
  }

  .smart-slot-chip.recommended {
    background: rgba(16, 185, 129, 0.12);
    border-color: rgba(16, 185, 129, 0.38);
  }

  .smart-slot-chip.selected {
    background: rgba(139, 92, 246, 0.16);
    border-color: rgba(139, 92, 246, 0.45);
  }

  .smart-calendar-cell:hover {
    background: rgba(139, 92, 246, 0.12);
  }

  .smart-calendar-cell.is-selected {
    background: rgba(139, 92, 246, 0.18);
    box-shadow: inset 0 0 0 1px rgba(139, 92, 246, 0.5);
  }

  .interview-workspace {
    padding: 24px;
    border-radius: 24px;
  }

  .geek-panel {
    border-radius: 18px;
    overflow: hidden;
  }

  .schedule-form-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 0 16px;
  }

  .geek-action-row {
    gap: 8px;
    flex-wrap: wrap;
  }

  .copilot-hero {
    margin-bottom: 8px;
  }

  .evaluation-submit-row {
    display: flex;
    justify-content: flex-end;
    margin-top: 18px;
  }

  .smart-calendar-day,
  .smart-slot-chip span,
  .detail-section-card h4,
  .offer-content-box h4 {
    color: #f8fafc;
  }

  :deep(.el-button) {
    border-radius: 4px;
    letter-spacing: 0;
  }

  :deep(.el-table) {
    --el-table-border-color: #1f2937;
    --el-table-header-bg-color: #111827;
    --el-table-tr-bg-color: #111827;
    --el-table-row-hover-bg-color: #172033;
    color: #e5e7eb;
    background: #111827;
  }

  :deep(.el-table th.el-table__cell),
  :deep(.el-table td.el-table__cell) {
    background: #111827;
    border-bottom-color: #1f2937;
    color: #e5e7eb;
  }

  :deep(.el-tag) {
    border-color: #374151;
    background: rgba(17, 24, 39, 0.88);
    color: #dbeafe;
  }

  :deep(.el-input__wrapper),
  :deep(.el-select__wrapper),
  :deep(.el-textarea__inner) {
    background: rgba(15, 23, 42, 0.85);
    box-shadow: 0 0 0 1px #334155 inset;
  }

  :deep(.el-input__inner),
  :deep(.el-textarea__inner) {
    color: #f8fafc;
  }
}

.theme-notion {
  --el-color-primary: #2d3748;
  --el-color-primary-light-3: #4a5568;
  --el-color-primary-light-5: #718096;
  --el-color-primary-light-8: #edf2f7;
  --el-color-primary-light-9: #f8fafc;
  --el-border-radius-base: 14px;
  --el-fill-color-light: #f1f5f9;
  --surface: #ffffff;
  --surface-soft: #fcfcfd;
  --line: rgba(203, 213, 225, 0.52);
  --muted: #667085;
  --shadow-sm: 0 10px 30px rgba(0, 0, 0, 0.02);
  --shadow-md: 0 18px 40px rgba(15, 23, 42, 0.06);

  &.panel,
  &.work-grid {
    padding: 40px;
    border-radius: 24px;
    background: #f8fafc;
  }

  &.candidate-resume-shell {
    background: transparent;
  }

  .panel {
    border-radius: 20px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.02);
  }

  .notion-surface-panel,
  .notion-surface-card {
    border: none;
    background: #ffffff;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.03);
  }

  .panel-header {
    margin-bottom: 4px;
  }

  .panel-header h3,
  .dashboard-card-header h4 {
    color: #1f2937;
    font-weight: 700;
  }

  .panel-header p,
  .dashboard-card-header p,
  .dashboard-metric-note {
    color: #667085;
  }

  .dashboard-grid {
    gap: 18px;
  }

  .dashboard-shell {
    padding: 40px;
    border-radius: 24px;
    background: #f8fafc;
  }

  .notion-document {
    display: grid;
    gap: 20px;
  }

  .dashboard-card {
    padding: 0;
    border: none;
    border-radius: 20px;
    background: #ffffff;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.03);
  }

  .dashboard-card :deep(.el-card__body) {
    padding: 28px;
    height: 100%;
  }

  .dashboard-chart {
    display: block;
    width: 100%;
    height: 340px;
    min-height: 320px;
  }

  .dashboard-chart--funnel {
    height: 340px;
    min-height: 320px;
  }

  .dashboard-metric-card,
  .dashboard-insight-item {
    border-radius: 18px;
    border: 1px solid rgba(226, 232, 240, 0.86);
    background: #f8fafc;
    box-shadow: none;
  }

  .dashboard-metric-label,
  .dashboard-insight-item span {
    color: #475467;
  }

  .dashboard-metric-value,
  .dashboard-insight-item strong {
    color: #1f2937;
  }

  .hc-shell {
    padding: 40px;
    border-radius: 24px;
    background: #f8fafc;
  }

  .hc-form-panel,
  .hc-list-panel {
    border-radius: 20px;
  }

  .hc-form-body {
    display: grid;
    gap: 18px;
  }

  .hc-form-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 0 16px;
  }

  .hc-action-row {
    justify-content: flex-end;
  }

  .hc-table-shell {
    border-radius: 18px;
    overflow: hidden;
    background: #ffffff;
  }

  .hc-status-tag {
    border: none;
    background: #fef3c7;
    color: #b45309;
  }

  :deep(.el-table) {
    --el-table-border-color: transparent;
    --el-table-header-bg-color: #f8fafc;
    --el-table-row-hover-bg-color: #f8fafc;
    border-radius: 18px;
    overflow: hidden;
  }

  :deep(.el-table th.el-table__cell) {
    color: #64748b;
    font-weight: 600;
    border-bottom: 1px solid rgba(226, 232, 240, 0.86);
    border-right: none;
  }

  :deep(.el-table td.el-table__cell) {
    border-bottom: 1px solid rgba(241, 245, 249, 0.9);
    border-right: none;
  }

  :deep(.el-table .el-table__cell) {
    border-left: none;
    border-right: none;
  }

  :deep(.el-tag.el-tag--success),
  :deep(.el-tag.el-tag--success.el-tag--light) {
    border: none;
    background: #dcfce7;
    color: #15803d;
  }

  :deep(.el-tag.el-tag--warning),
  :deep(.el-tag.el-tag--warning.el-tag--light) {
    border: none;
    background: #ffedd5;
    color: #c2410c;
  }

  :deep(.el-button) {
    border-radius: 14px;
    box-shadow: none;
  }

  :deep(.el-radio-button__inner),
  :deep(.el-input__wrapper),
  :deep(.el-select__wrapper) {
    border-radius: 14px;
  }
}

.panel {
  display: grid;
  gap: 18px;
  padding: 22px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: var(--surface);
  box-shadow: var(--shadow-sm);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.panel-header.compact {
  align-items: flex-start;
}

.panel-header h3,
.panel h4,
.auth-narrative-copy h1,
.welcome-band h2,
.job-title-row h4,
.recommend-head h4 {
  margin: 0;
}

.panel-header p,
.job-desc,
.recommend-card p,
.welcome-band p,
.timeline-meta,
.question-list span {
  margin: 0;
  color: var(--muted);
}

.auth-form {
  display: grid;
  gap: 12px;
}

.auth-form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 14px;
}

.auth-layout {
  min-height: 100vh;
  padding: 0;
}

.page-wrapper {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

.top-navbar {
  position: absolute;
  top: 0;
  left: 0;
  z-index: 20;
  width: 100%;
  height: 56px;
  padding: 0 40px;
  display: flex;
  align-items: center;
  background: #1b2e31;
}

.top-navbar-logo {
  color: #ffffff;
  font-size: 20px;
  font-weight: 700;
}

.bg-layer {
  position: absolute;
  left: 0;
  width: 100%;
  z-index: 1;
}

.top-green {
  top: 0;
  height: 85vh;
  background-color: #00c2a9;
}

.bottom-white {
  bottom: 0;
  height: 15vh;
  background-color: #ffffff;
}

.content-container {
  position: absolute;
  top: 56px;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 10;
  display: flex;
  flex-direction: row;
  flex-wrap: nowrap;
  justify-content: space-between;
  align-items: center;
  max-width: 1150px;
  margin: 0 auto;
  padding: 0 20px;
  transform: translateY(-6vh);
}

.left-text-area {
  width: 55%;
  flex-shrink: 1;
  min-width: 0;
}

.auth-narrative {
  position: relative;
  display: grid;
  width: 100%;
  gap: 20px;
  padding-right: 80px;
  background: transparent;
  animation: authVisualEnter 0.8s ease-out both;
}

.auth-narrative-copy {
  position: relative;
  display: grid;
  gap: 18px;
  width: 100%;
  max-width: 600px;
}

.auth-narrative-copy h1 {
  margin: 0;
  color: #ffffff;
  font-size: 48px;
  line-height: 1.5;
  text-shadow: 0 2px 14px rgba(0, 0, 0, 0.08);
  white-space: normal;
  word-break: normal;
  overflow-wrap: break-word;
  writing-mode: horizontal-tb;
}

.auth-narrative-copy p {
  margin: 0;
  max-width: 560px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 18px;
  line-height: 1.6;
  white-space: normal;
  word-break: normal;
  overflow-wrap: break-word;
  writing-mode: horizontal-tb;
}

.auth-visual-tag {
  display: inline-flex;
  align-items: center;
  width: fit-content;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  color: #fff8eb;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.auth-illustration {
  position: relative;
  width: 100%;
  max-width: 420px;
  margin-top: 6px;
  opacity: 0.82;
}

.auth-illustration svg {
  width: 100%;
  height: auto;
  display: block;
  overflow: visible;
}

.scene-card,
.scene-person,
.scene-leaf {
  transform-origin: center;
}

.card-front {
  animation: authIllustrationFloat 4s ease-in-out infinite;
}

.card-back {
  animation: authIllustrationFloatWide 4.8s ease-in-out infinite;
}

.scene-person {
  animation: authIllustrationFloat 4.4s ease-in-out infinite;
}

.bubble-a {
  animation: authBubbleFloatA 3.2s ease-in-out infinite;
}

.bubble-b {
  animation: authBubbleFloatB 3.8s ease-in-out infinite;
}

.leaf-left {
  animation: authBubbleFloatA 4.4s ease-in-out infinite;
}

.leaf-right {
  animation: authBubbleFloatB 4.6s ease-in-out infinite;
}

.right-card-area {
  position: relative;
  width: 400px;
  flex-shrink: 0;
  animation: authPanelEnter 0.8s ease 0.16s both;
}

.auth-qr-corner {
  position: absolute;
  top: 0;
  right: 0;
  z-index: 3;
}

.auth-qr-corner-fold {
  position: absolute;
  top: 0;
  right: 0;
  width: 92px;
  height: 92px;
  clip-path: polygon(100% 0, 0 0, 100% 100%);
  background: linear-gradient(135deg, #00d7c6 0%, #00c2a9 100%);
}

.auth-qr-icon {
  position: absolute;
  top: 14px;
  right: 12px;
  width: 34px;
  height: 34px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 4px;
  padding: 4px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.12);
}

.auth-qr-icon span {
  border-radius: 2px;
  background: #00bca7;
}

.auth-panel {
  position: relative;
  display: grid;
  gap: 22px;
  padding: 30px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.1);
}

.auth-switch {
  display: inline-grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 6px;
  padding: 6px;
  border-radius: 999px;
  background: #f3f5f7;
  box-shadow: inset 0 0 0 1px rgba(148, 163, 184, 0.14);
  position: relative;
}

.auth-switch-item {
  border: 0;
  border-radius: 999px;
  background: transparent;
  color: #64748b;
  font-size: 14px;
  font-weight: 600;
  line-height: 42px;
  min-width: 118px;
  cursor: pointer;
  transition: background 0.25s ease, color 0.25s ease, transform 0.25s ease, box-shadow 0.25s ease;
}

.auth-switch-item.active {
  background: #ffffff;
  color: #00bca7;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.08);
}

.auth-panel :deep(.el-form-item) {
  margin-bottom: 16px;
}

.auth-panel :deep(.el-form-item__label) {
  font-size: 14px;
  font-weight: 500;
  color: #475569;
  padding-bottom: 6px;
}

.auth-panel :deep(.el-input__wrapper) {
  position: relative;
  min-height: 52px;
  padding: 0;
  border-radius: 0;
  background: transparent;
  box-shadow: none;
  border-bottom: 1px solid #dbe3e8;
}

.auth-panel :deep(.el-input__wrapper)::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  background: linear-gradient(90deg, #00d7c6, #00bca7);
  transform: scaleX(0);
  transform-origin: center;
  transition: transform 0.25s ease;
}

.auth-panel :deep(.el-input__wrapper:hover),
.auth-panel :deep(.el-input__wrapper.is-focus) {
  border-bottom-color: #98f5ea;
}

.auth-panel :deep(.el-input__wrapper.is-focus)::after {
  transform: scaleX(1);
}

.auth-panel :deep(.el-input__prefix),
.auth-panel :deep(.el-input__suffix) {
  color: #94a3b8;
}

.auth-panel :deep(.el-input__inner) {
  height: 52px;
  color: #0f172a;
  font-size: 15px;
}

.auth-panel :deep(.el-input__inner::placeholder) {
  color: #9ca3af;
}

.auth-submit-button {
  min-height: 48px;
  border: none;
  border-radius: 8px;
  background: linear-gradient(135deg, #00d7c6 0%, #00bca7 100%);
  box-shadow: 0 16px 26px rgba(0, 188, 167, 0.22);
  transition: transform 0.2s ease, box-shadow 0.2s ease, filter 0.2s ease;
}

.auth-submit-button:hover,
.auth-submit-button:focus {
  transform: translateY(-2px);
  filter: brightness(1.05);
  box-shadow: 0 22px 32px rgba(0, 188, 167, 0.28);
}

.auth-panel .panel-header h3 {
  font-size: 34px;
  line-height: 1.15;
  color: #111827;
}

.auth-panel .panel-header p {
  margin-top: 8px;
  color: #64748b;
  line-height: 1.65;
}

.auth-fade-enter-active,
.auth-fade-leave-active {
  transition: opacity 0.24s ease, transform 0.24s ease;
}

.auth-fade-enter-from,
.auth-fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

.summary-grid,
.dashboard-grid,
.recommend-grid,
.candidate-card-grid {
  display: grid;
  gap: 14px;
}

.clickable-card {
  cursor: pointer;
}

.summary-grid {
  grid-template-columns: repeat(5, minmax(0, 1fr));
}

.summary-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 18px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: #fffdf9;
}

.summary-card .el-icon {
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  color: var(--primary-strong);
  background: rgba(255, 122, 0, 0.12);
}

.summary-card strong {
  display: block;
  font-size: 26px;
  line-height: 1;
}

.summary-card span {
  display: block;
  margin-top: 4px;
  color: var(--muted);
  font-size: 13px;
}

.admin-welcome-band {
  grid-template-columns: minmax(0, 1.4fr) 260px;
  align-items: stretch;
  gap: 18px;
  padding: 28px;
  border: none;
  border-radius: 18px;
  background:
    radial-gradient(circle at top right, rgba(56, 189, 248, 0.24), transparent 26%),
    linear-gradient(135deg, rgba(0, 166, 167, 0.16) 0%, rgba(255, 255, 255, 0.92) 48%, rgba(244, 247, 250, 0.96) 100%);
  box-shadow: 0 22px 44px rgba(15, 23, 42, 0.08);
}

.admin-welcome-band h2 {
  font-size: 30px;
  color: #17353a;
}

.admin-welcome-band p {
  max-width: 720px;
  color: #5b6878;
}

.admin-welcome-band .eyebrow {
  background: rgba(0, 166, 167, 0.12);
  color: #0f766e;
}

.admin-summary-grid {
  grid-column: 1 / -1;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 18px;
}

.admin-summary-card {
  min-height: 132px;
  align-items: flex-start;
  padding: 22px 20px;
  border: none;
  border-radius: 18px;
  color: #ffffff;
  box-shadow: 0 18px 34px rgba(15, 23, 42, 0.14);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.admin-summary-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 22px 40px rgba(15, 23, 42, 0.18);
}

.admin-summary-card .el-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(8px);
}

.admin-summary-card strong,
.admin-summary-card span {
  color: #ffffff;
}

.admin-summary-card strong {
  font-size: 30px;
}

.admin-summary-card span {
  margin-top: 6px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.82);
}

.admin-summary-card-1 {
  background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
}

.admin-summary-card-2 {
  background: linear-gradient(135deg, #8b5cf6 0%, #6d28d9 100%);
}

.admin-summary-card-3 {
  background: linear-gradient(135deg, #14b8a6 0%, #0f766e 100%);
}

.admin-summary-card-4 {
  background: linear-gradient(135deg, #ec4899 0%, #db2777 100%);
}

.admin-summary-card-5 {
  background: #ffffff;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.admin-summary-card-5 strong,
.admin-summary-card-5 span,
.admin-summary-card-5 .el-icon {
  color: #333333 !important;
}

.admin-summary-card-5 span {
  color: #475467 !important;
}

.admin-summary-card-5 .el-icon {
  background: rgba(0, 166, 167, 0.12);
}

.workspace-summary-card-1 {
  background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
}

.workspace-summary-card-2 {
  background: linear-gradient(135deg, #14b8a6 0%, #0f766e 100%);
}

.workspace-summary-card-3 {
  background: linear-gradient(135deg, #8b5cf6 0%, #6d28d9 100%);
}

.workspace-summary-card-4 {
  background: linear-gradient(135deg, #ec4899 0%, #db2777 100%);
}

.workspace-summary-card-5 {
  background: linear-gradient(135deg, #0f766e 0%, #0f172a 100%);
}

.hr-welcome-band {
  background:
    radial-gradient(circle at top right, rgba(59, 130, 246, 0.18), transparent 28%),
    linear-gradient(135deg, rgba(20, 184, 166, 0.14) 0%, rgba(255, 255, 255, 0.94) 48%, rgba(244, 247, 250, 0.98) 100%);
}

.interviewer-welcome-band {
  background:
    radial-gradient(circle at top right, rgba(168, 85, 247, 0.18), transparent 28%),
    linear-gradient(135deg, rgba(15, 23, 42, 0.08) 0%, rgba(255, 255, 255, 0.96) 46%, rgba(244, 247, 250, 0.98) 100%);
}

.workspace-summary-grid-4 {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.search-row,
.tag-row,
.metric-strip,
.action-row,
.card-action-row,
.dialog-action-row,
.tag-filter-row,
.mini-action-row,
.job-actions,
.recommend-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.tag-filter-row {
  align-items: center;
}

.filter-label {
  min-width: 82px;
  color: #475467;
  font-size: 15px;
  font-weight: 600;
}

.filter-tag {
  cursor: pointer;
  border: 0;
  font-size: 14px;
  font-weight: 600;
  background: #ffe2cc;
  color: #9a3412;
}

.filter-tag.active {
  background: #ff7a00;
  color: #ffffff;
}

.job-grid {
  display: grid;
  gap: 14px;
}

.resume-card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 16px;
}

.resume-card {
  border: 1px solid var(--line);
  border-radius: 8px;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.resume-card.selected {
  border-color: rgba(255, 122, 0, 0.45);
  box-shadow: 0 14px 28px rgba(255, 122, 0, 0.12);
}

.resume-card :deep(.el-card__body),
.resume-card :deep(.el-card__footer) {
  display: grid;
  gap: 14px;
}

.resume-card-head,
.resume-card-footer,
.detail-hero,
.offer-detail-hero,
.resume-card-meta {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.resume-card-title-wrap,
.detail-shell,
.offer-detail-modal,
.offer-content-box,
.detail-section-card {
  display: grid;
  gap: 10px;
}

.resume-card-title-wrap strong {
  font-size: 18px;
  color: #1f2937;
}

.resume-card-id,
.resume-file-name,
.detail-summary,
.detail-empty-inline {
  color: #667085;
  font-size: 13px;
}

.resume-card-meta {
  flex-direction: column;
  align-items: flex-start;
}

.resume-meta-pills,
.resume-skill-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.resume-skill-tag {
  margin: 0;
}

.resume-summary {
  margin: 0;
  color: #475467;
  line-height: 1.7;
  min-height: 48px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.brand-dialog :deep(.el-dialog__header) {
  margin: 0;
  padding: 22px 26px 18px;
  background: #ffffff;
  border-bottom: 1px solid rgba(148, 163, 184, 0.16);
}

.brand-dialog :deep(.el-dialog) {
  overflow: hidden;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.16);
}

.brand-dialog :deep(.el-dialog__title) {
  color: #182230;
  font-weight: 700;
}

.brand-dialog :deep(.el-dialog__body) {
  padding: 26px;
}

.detail-shell {
  gap: 20px;
}

.detail-hero,
.offer-detail-hero {
  padding-bottom: 18px;
  border-bottom: 1px solid var(--line);
}

.detail-kicker {
  color: #c2410c;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0;
}

.detail-hero h3,
.offer-detail-hero h3 {
  margin: 0;
  font-size: 28px;
  line-height: 1.35;
  color: #1f2937;
}

.detail-summary {
  margin: 6px 0 0;
  line-height: 1.8;
}

.detail-descriptions :deep(.el-descriptions__label) {
  width: 128px;
  color: #475467;
  font-weight: 600;
}

.detail-descriptions.muted {
  opacity: 0.96;
}

.detail-inline-break {
  word-break: break-all;
}

.detail-section-card,
.offer-content-box {
  padding: 16px;
  border: 1px solid rgba(148, 163, 184, 0.16);
  border-radius: 8px;
  background: #f8fafc;
}

.detail-section-card h4,
.offer-content-box h4 {
  margin: 0;
  color: #1f2937;
  font-size: 15px;
}

.detail-section-card p,
.offer-content-box p {
  margin: 0;
  color: #475467;
  line-height: 1.8;
}

.detail-hero--stacked {
  align-items: flex-start;
}

.detail-asset-shell,
.detail-structured-shell {
  display: grid;
  gap: 20px;
}

.detail-asset-hero {
  display: grid;
  grid-template-columns: 64px minmax(0, 1fr) auto;
  gap: 18px;
  align-items: flex-start;
  padding-bottom: 20px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.14);
}

.detail-asset-avatar,
.detail-person-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #ffffff;
  font-weight: 700;
  background: linear-gradient(135deg, #00c2a9 0%, #00a6a7 100%);
  box-shadow: 0 12px 28px rgba(0, 166, 167, 0.18);
}

.detail-asset-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  font-size: 24px;
}

.detail-asset-main {
  display: grid;
  gap: 12px;
  min-width: 0;
}

.detail-asset-side {
  display: grid;
  justify-items: end;
  gap: 10px;
  min-width: 120px;
}

.detail-side-note {
  color: #667085;
  font-size: 12px;
  line-height: 1.6;
  text-align: right;
}

.detail-metric-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
}

.detail-metric-card {
  display: grid;
  gap: 8px;
  padding: 16px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid rgba(226, 232, 240, 0.9);
}

.detail-metric-card span,
.detail-section-head span,
.detail-info-label,
.detail-person-meta span {
  color: #667085;
  font-size: 13px;
}

.detail-metric-card strong {
  color: #182230;
  font-size: 15px;
  line-height: 1.5;
  word-break: break-word;
}

.detail-section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.detail-section-head h4 {
  margin: 0;
}

.detail-info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.detail-info-grid--triple {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.detail-info-item {
  display: grid;
  gap: 6px;
  padding: 14px 16px;
  border-radius: 10px;
  background: #ffffff;
  border: 1px solid rgba(226, 232, 240, 0.9);
}

.detail-info-value {
  color: #182230;
  font-size: 14px;
  line-height: 1.65;
  word-break: break-word;
}

.detail-link-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.detail-tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.detail-soft-pill,
.detail-tag-card {
  border-radius: 999px;
  background: rgba(0, 166, 167, 0.1);
  color: #0f766e;
}

.detail-soft-pill {
  padding: 7px 12px;
  font-size: 13px;
  font-weight: 600;
}

.detail-tag-cloud--cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
}

.detail-tag-card {
  display: grid;
  gap: 6px;
  padding: 14px 16px;
  border-radius: 12px;
}

.detail-tag-card strong {
  color: #0f766e;
  font-size: 14px;
}

.detail-tag-card small {
  color: #0f766e;
  opacity: 0.78;
  line-height: 1.5;
}

.detail-note-stack,
.detail-profile-grid {
  display: grid;
  gap: 12px;
}

.detail-profile-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.detail-note-item {
  display: grid;
  gap: 6px;
  padding: 14px 16px;
  border-radius: 10px;
  background: #ffffff;
  border: 1px solid rgba(226, 232, 240, 0.9);
}

.detail-note-item span {
  color: #667085;
  font-size: 13px;
  font-weight: 600;
}

.detail-note-item p,
.detail-paragraph {
  margin: 0;
  color: #344054;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.detail-person-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 6px 0 2px;
}

.detail-person-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  font-size: 16px;
}

.detail-person-meta {
  display: grid;
  gap: 4px;
  min-width: 0;
}

.detail-person-meta strong {
  color: #182230;
  font-size: 15px;
}

.detail-empty-block {
  padding: 20px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px dashed rgba(148, 163, 184, 0.35);
  color: #667085;
  text-align: center;
  line-height: 1.7;
}

.offer-highlight-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.offer-highlight-card {
  display: grid;
  gap: 8px;
  padding: 18px;
  border-radius: 8px;
  background: #fffaf5;
  border: 1px solid rgba(255, 122, 0, 0.12);
}

.offer-highlight-card.primary {
  background: #fff7ed;
}

.offer-highlight-card span {
  color: #9a3412;
  font-size: 13px;
  font-weight: 600;
}

.offer-highlight-card strong {
  color: #ff6600;
  font-size: 24px;
  font-weight: 700;
}

.job-hall-layout {
  align-items: start;
}

.job-hall-panel {
  overflow: visible;
}

.job-hall-main {
  display: grid;
  gap: 14px;
}

.job-hall-sidebar {
  position: sticky;
  top: 88px;
}

.job-hall-sidebar-card {
  display: grid;
  gap: 14px;
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: #fffdf9;
  box-shadow: var(--shadow-sm);
}

.job-card {
  display: block;
  padding: 0;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: #ffffff;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.job-card:hover,
.candidate-side-card:hover,
.recommend-card:hover {
  transform: translateY(-2px);
  border-color: rgba(255, 122, 0, 0.28);
  box-shadow: var(--shadow-md);
}

.job-card-left,
.job-card-middle,
.job-card-right,
.candidate-side-card,
.recommend-card,
.recommend-side-card,
.metric-chip,
.role-audit-box,
.dashboard-card,
.copilot-card {
  display: grid;
  gap: 10px;
}

.job-card-left {
  min-width: 0;
}

.job-card-middle {
  min-width: 0;
}

.job-card-right {
  min-width: 148px;
  justify-items: end;
  align-content: center;
}

.job-title-row,
.recommend-head,
.job-company-row,
.recommend-side-head,
.candidate-side-card-head,
.role-audit-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.job-title-row {
  justify-content: flex-start;
}

.job-title-row h4 {
  font-size: 20px;
  font-weight: 700;
  color: #333333;
  line-height: 1.35;
}

.job-inline-icon {
  color: #98a2b3;
  font-size: 16px;
  flex: 0 0 auto;
}

.salary-highlight {
  color: var(--theme-salary);
  font-size: 16px;
  font-weight: 600;
  line-height: 1.1;
}

.job-company-row {
  justify-content: flex-start;
  flex-wrap: wrap;
}

.job-company-name {
  font-size: 15px;
  font-weight: 600;
  color: #344054;
}

.job-company-flag {
  display: inline-flex;
  align-items: center;
  padding: 4px 8px;
  border-radius: 999px;
  background: #fff1e8;
  color: #f97316;
  font-size: 12px;
  font-weight: 600;
}

.job-status-text {
  font-size: 12px;
  color: #98a2b3;
  text-align: right;
}

.job-apply-button {
  min-width: 96px;
  border-color: #ff7a00;
  background: #ff7a00;
}

.job-apply-button:hover,
.job-apply-button:focus {
  border-color: #ff8f1f;
  background: #ff8f1f;
}

.soft-tag,
.metric-chip {
  padding: 6px 10px;
  border-radius: 999px;
  background: #f1f5f9;
  color: #475467;
  font-size: 12px;
}

.tag-row.compact {
  gap: 8px;
}

.job-meta-tag {
  background: #f5f7fa;
  color: #667085;
}

.sidebar-header {
  align-items: center;
}

.recommend-sidebar-list {
  display: grid;
  gap: 12px;
}

.recommend-side-card {
  padding: 14px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: #ffffff;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.recommend-side-copy h4 {
  margin: 0;
  font-size: 15px;
  line-height: 1.4;
}

.recommend-side-copy p,
.recommend-side-reason {
  margin: 0;
  color: var(--muted);
  font-size: 13px;
  line-height: 1.6;
}

.recommend-score-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 56px;
  height: 28px;
  padding: 0 10px;
  border-radius: 999px;
  background: #fff1e8;
  color: #f97316;
  font-size: 12px;
  font-weight: 700;
}

.recommend-side-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.job-detail-modal {
  display: grid;
  gap: 18px;
}

.job-detail-hero {
  display: grid;
  gap: 14px;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--line);
}

.job-detail-hero h3 {
  margin: 0;
  font-size: 28px;
  color: #1f2937;
  line-height: 1.35;
}

.job-detail-salary {
  margin-top: 8px;
  color: #ff6600;
  font-size: 24px;
  font-weight: 700;
}

.job-detail-tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.detail-meta-tag {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: #fff3ea;
  color: #9a3412;
  font-size: 12px;
  font-weight: 600;
}

.job-detail-section {
  display: grid;
  gap: 12px;
}

.job-detail-section h4 {
  margin: 0;
  font-size: 16px;
  color: #1f2937;
}

.job-detail-section p {
  margin: 0;
  color: #475467;
  line-height: 1.8;
}

.welcome-band {
  display: grid;
  gap: 16px;
  padding: 22px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: linear-gradient(135deg, #fff7ed, #ffffff 72%);
  box-shadow: var(--shadow-sm);
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  width: fit-content;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(251, 146, 60, 0.14);
  color: #c2410c;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.role-audit-box {
  padding: 14px;
  border: 1px dashed rgba(255, 122, 0, 0.35);
  border-radius: 8px;
  background: #fffaf5;
}

.admin-workspace .role-audit-box {
  display: grid;
  align-content: space-between;
  gap: 14px;
  padding: 20px;
  border: 1px solid rgba(15, 118, 110, 0.12);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.72);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.45);
}

.admin-workspace .role-audit-head strong {
  color: #17353a;
}

.admin-workspace .work-grid,
.admin-workspace .dashboard-shell,
.admin-workspace .hc-shell {
  padding: 0;
  border-radius: 0;
  background: transparent;
}

.admin-workspace .panel,
.admin-workspace .dashboard-card,
.admin-workspace .notion-surface-panel,
.admin-workspace .notion-surface-card,
.admin-workspace .hc-table-shell {
  border: none;
  border-radius: 18px;
  background: #ffffff;
  box-shadow: 0 14px 36px rgba(15, 23, 42, 0.06);
}

.admin-workspace .panel {
  padding: 24px;
}

.admin-workspace .panel-header {
  margin-bottom: 2px;
}

.admin-workspace .panel-header h3,
.admin-workspace .dashboard-card-header h4 {
  color: #1f2937;
  font-weight: 700;
}

.admin-workspace .panel-header p,
.admin-workspace .dashboard-card-header p,
.admin-workspace .dashboard-metric-note {
  color: #667085;
}

.admin-workspace .dashboard-card :deep(.el-card__body) {
  padding: 30px;
}

.admin-workspace .dashboard-metric-card,
.admin-workspace .dashboard-insight-item {
  border: 1px solid rgba(226, 232, 240, 0.92);
  border-radius: 16px;
  background: #f8fafc;
}

.admin-workspace .dashboard-metric-label,
.admin-workspace .dashboard-insight-item span {
  color: #64748b;
}

.admin-workspace .dashboard-metric-value,
.admin-workspace .dashboard-insight-item strong {
  color: #1f2937;
}

.admin-workspace :deep(.el-table) {
  --el-table-border-color: transparent;
  --el-table-header-bg-color: #f8fafc;
  --el-table-row-hover-bg-color: #f8fafc;
  border-radius: 18px;
  overflow: hidden;
}

.admin-workspace :deep(.el-table th.el-table__cell) {
  color: #64748b;
  font-weight: 600;
  border-bottom: 1px solid rgba(226, 232, 240, 0.86);
  border-right: none;
}

.admin-workspace :deep(.el-table td.el-table__cell) {
  border-bottom: 1px solid rgba(241, 245, 249, 0.9);
  border-right: none;
}

.admin-workspace :deep(.el-table .el-table__cell) {
  border-left: none;
  border-right: none;
}

.admin-workspace :deep(.el-button) {
  border-radius: 12px;
}

.admin-workspace :deep(.el-radio-button__inner),
.admin-workspace :deep(.el-input__wrapper),
.admin-workspace :deep(.el-select__wrapper) {
  border-radius: 12px;
}

.workspace-hr {
  color: #303133;
}

.workspace-hr .work-grid,
.workspace-hr .hc-shell {
  gap: 32px 24px;
}

.workspace-hr .admin-shell-tabs {
  width: 100%;
}

.workspace-hr .admin-shell-tabs :deep(.el-tabs__header),
.workspace-hr .admin-shell-tabs :deep(.el-tabs__nav-wrap),
.workspace-hr .admin-shell-tabs :deep(.el-tabs__nav-scroll) {
  width: 100%;
}

.workspace-hr .admin-shell-tabs :deep(.el-tabs__header) {
  width: 100% !important;
  display: flex !important;
  justify-content: center !important;
  align-items: center;
  margin: 0 auto 24px auto !important;
}

.workspace-hr .admin-shell-tabs :deep(.el-tabs__nav-wrap) {
  display: flex;
  justify-content: center !important;
}

.workspace-hr .admin-shell-tabs :deep(.el-tabs__nav-scroll) {
  text-align: center;
}

.workspace-hr .admin-shell-tabs :deep(.el-tabs__nav) {
  justify-content: center !important;
  margin: 0 auto;
}

.workspace-hr .admin-shell-tabs :deep(.el-tabs__content) {
  width: 100% !important;
}

.workspace-hr .admin-shell-tabs :deep(.el-tab-pane) {
  width: 100% !important;
  display: block;
}

.workspace-hr .hr-module-shell {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.workspace-hr .admin-shell-tabs :deep(.el-tab-pane) > .hr-module-shell,
.workspace-hr .admin-shell-tabs :deep(.el-tab-pane) > .panel.hr-module-shell,
.workspace-hr .admin-shell-tabs :deep(.el-tab-pane) > .work-grid.hr-module-shell {
  width: 100% !important;
  max-width: 1200px !important;
  margin: 0 auto !important;
  box-sizing: border-box;
  display: block;
}

.workspace-hr .hr-hc-shell {
  display: grid;
  gap: 20px;
  justify-items: stretch;
}

.workspace-hr .hc-workspace-form-grid {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.workspace-hr .hc-workspace-centered-container {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  padding: 20px 0;
}

.workspace-hr .hr-hc-shell .hc-list-panel,
.workspace-hr .hr-hc-shell .hc-table-shell {
  margin: 0 auto !important;
}

.workspace-hr .hc-workspace-centered-container > .hc-list-panel {
  width: 100% !important;
  max-width: 1200px !important;
  box-sizing: border-box;
  margin: 0 !important;
}

.workspace-hr .hr-hc-shell .hc-list-panel {
  width: 100% !important;
  max-width: 1200px !important;
  box-sizing: border-box;
}

.workspace-hr .hr-hc-shell .hc-table-shell {
  width: 100% !important;
  max-width: 1200px !important;
  box-sizing: border-box;
}

.workspace-hr .panel,
.workspace-hr .hc-table-shell,
.workspace-hr .geek-panel,
.workspace-hr .notion-surface-panel {
  padding: 28px;
}

.workspace-hr .panel + .panel,
.workspace-hr .panel + .span-2,
.workspace-hr .panel + .span-3 {
  margin-top: 0;
}

.workspace-hr .panel-header,
.workspace-hr .dashboard-card-header {
  margin-bottom: 14px;
}

.workspace-hr .panel-header h3,
.workspace-hr .dashboard-card-header h4,
.workspace-hr .kanban-column-copy strong,
.workspace-hr .geek-terminal-card strong {
  color: #303133;
}

.workspace-hr .panel-header p,
.workspace-hr .dashboard-card-header p,
.workspace-hr .kanban-column-copy p,
.workspace-hr .geek-terminal-card span,
.workspace-hr .role-audit-head span,
.workspace-hr .search-row :deep(.el-checkbox__label) {
  color: #909399;
}

.workspace-hr :deep(.el-form) {
  display: grid;
  gap: 4px;
}

.workspace-hr :deep(.el-form-item) {
  margin-bottom: 18px;
}

.workspace-hr :deep(.el-form-item__label) {
  margin-bottom: 8px;
  color: #4b5563;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.4;
}

.workspace-hr :deep(.el-form-item__content) {
  min-height: 44px;
}

.workspace-hr :deep(.el-input__wrapper),
.workspace-hr :deep(.el-select__wrapper),
.workspace-hr :deep(.el-textarea__inner),
.workspace-hr :deep(.el-radio-button__inner) {
  border: none;
  border-radius: 12px;
  background: #fbfdff;
  box-shadow: 0 0 0 1px #cfd8e3 inset, 0 1px 2px rgba(15, 23, 42, 0.03);
  transition: box-shadow 0.2s ease, background-color 0.2s ease, transform 0.2s ease;
}

.workspace-hr :deep(.el-input__wrapper),
.workspace-hr :deep(.el-select__wrapper) {
  min-height: 44px;
  padding: 0 14px;
}

.workspace-hr :deep(.el-textarea__inner) {
  min-height: 108px;
  padding: 12px 14px;
  line-height: 1.6;
  resize: vertical;
}

.workspace-hr :deep(.el-input__inner),
.workspace-hr :deep(.el-textarea__inner),
.workspace-hr :deep(.el-select__selected-item),
.workspace-hr :deep(.el-select__placeholder) {
  color: #303133;
  font-size: 14px;
}

.workspace-hr :deep(.el-input__inner::placeholder),
.workspace-hr :deep(.el-textarea__inner::placeholder),
.workspace-hr :deep(.el-select__placeholder) {
  color: #98a2b3;
}

.workspace-hr :deep(.el-input__wrapper:hover),
.workspace-hr :deep(.el-select__wrapper:hover),
.workspace-hr :deep(.el-textarea__inner:hover),
.workspace-hr :deep(.el-radio-button__inner:hover) {
  background: #ffffff;
  box-shadow: 0 0 0 1px rgba(0, 166, 167, 0.34) inset, 0 4px 14px rgba(0, 166, 167, 0.08);
}

.workspace-hr :deep(.el-input__wrapper.is-focus),
.workspace-hr :deep(.el-select__wrapper.is-focused),
.workspace-hr :deep(.el-textarea__inner:focus),
.workspace-hr :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #ffffff;
  box-shadow: 0 0 0 1px rgba(0, 166, 167, 0.68) inset, 0 0 0 4px rgba(0, 166, 167, 0.12);
}

.workspace-hr :deep(.el-input.is-disabled .el-input__wrapper),
.workspace-hr :deep(.el-textarea.is-disabled .el-textarea__inner),
.workspace-hr :deep(.el-select .el-select__wrapper.is-disabled) {
  background: #f5f7fa;
  box-shadow: 0 0 0 1px #e5e7eb inset;
}

.workspace-hr :deep(.el-select__caret),
.workspace-hr :deep(.el-input__icon),
.workspace-hr :deep(.el-textarea__count) {
  color: #7b8794;
}

.workspace-hr :deep(.el-checkbox__label) {
  color: #4b5563;
  font-weight: 500;
}

.workspace-hr :deep(.el-switch) {
  --el-switch-on-color: var(--theme-primary);
  --el-switch-off-color: #cbd5e1;
}

.workspace-hr .search-row :deep(.el-input__wrapper),
.workspace-hr .search-row :deep(.el-select__wrapper) {
  background: #ffffff;
  box-shadow: 0 0 0 1px #c9d4df inset, 0 6px 16px rgba(15, 23, 42, 0.04);
}

.workspace-hr .search-row :deep(.el-input__wrapper.is-focus),
.workspace-hr .search-row :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px rgba(0, 166, 167, 0.72) inset, 0 0 0 4px rgba(0, 166, 167, 0.12);
}

.workspace-hr .hc-form-grid,
.workspace-hr .schedule-form-grid,
.workspace-hr .evaluation-form {
  padding: 18px;
  border: 1px solid #eef2f7;
  border-radius: 16px;
  background: linear-gradient(180deg, rgba(248, 250, 252, 0.9) 0%, #ffffff 100%);
}

.workspace-hr :deep(.el-button) {
  border-radius: 10px;
  border-color: transparent;
  background: #f0f2f5;
  color: #606266;
  box-shadow: none;
}

.workspace-hr :deep(.el-button:hover),
.workspace-hr :deep(.el-button:focus) {
  border-color: rgba(0, 166, 167, 0.2);
  background: rgba(0, 166, 167, 0.08);
  color: var(--theme-primary);
  transform: none;
  box-shadow: none;
}

.workspace-hr :deep(.el-button--primary) {
  border-color: rgba(0, 166, 167, 0.14);
  background: rgba(0, 166, 167, 0.1);
  color: var(--theme-primary);
}

.workspace-hr :deep(.el-button--danger) {
  border-color: rgba(245, 108, 108, 0.14);
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.workspace-hr :deep(.el-button--success) {
  border-color: rgba(103, 194, 58, 0.14);
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.workspace-hr :deep(.el-table) {
  --el-table-border-color: transparent;
  --el-table-header-bg-color: #fbfcfd;
  --el-table-row-hover-bg-color: #f8fafc;
  color: #303133;
}

.workspace-hr :deep(.el-table th.el-table__cell) {
  padding: 16px 20px;
  color: #909399;
  font-weight: 600;
  background: #fbfcfd;
  border-bottom: 1px solid #ebeef5;
}

.workspace-hr :deep(.el-table td.el-table__cell) {
  min-height: 60px;
  padding: 0 20px;
  border-bottom: 1px solid #f2f6fc;
}

.workspace-hr :deep(.el-table tr) {
  height: 60px;
}

.workspace-hr :deep(.el-table .cell) {
  min-height: 60px;
  padding: 0;
  color: #606266;
  line-height: 1.6;
}

.workspace-hr :deep(.el-table .cell .el-button) {
  min-height: auto;
  padding: 0;
  border: none;
  background: transparent;
  color: #606266;
  font-size: 13px;
  font-weight: 500;
}

.workspace-hr :deep(.el-table .cell .el-button + .el-button) {
  margin-left: 10px;
}

.workspace-hr :deep(.el-table .cell .el-button--primary) {
  color: var(--theme-primary);
}

.workspace-hr :deep(.el-table .cell .el-button--danger) {
  color: #f56c6c;
}

.workspace-hr :deep(.el-table .cell .el-button:hover),
.workspace-hr :deep(.el-table .cell .el-button:focus) {
  background: transparent;
  color: var(--theme-primary);
  text-decoration: underline;
}

.workspace-hr :deep(.el-table .cell .el-button--danger:hover),
.workspace-hr :deep(.el-table .cell .el-button--danger:focus) {
  color: #f56c6c;
}

.workspace-hr :deep(.el-tag:not(.kanban-count-tag)) {
  border-radius: 4px;
  border: 1px solid #e4e7ed;
  background: #f8fafc;
  color: #606266;
  font-size: 12px;
  line-height: 20px;
  padding: 0 8px;
}

.workspace-hr :deep(.el-tag:not(.kanban-count-tag))::before {
  content: '';
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 6px;
  border-radius: 50%;
  background: #c0c4cc;
  vertical-align: middle;
}

.workspace-hr :deep(.el-tag.el-tag--success:not(.kanban-count-tag)) {
  border-color: rgba(103, 194, 58, 0.18);
  background: rgba(103, 194, 58, 0.08);
  color: #67c23a;
}

.workspace-hr :deep(.el-tag.el-tag--success:not(.kanban-count-tag))::before {
  background: #67c23a;
}

.workspace-hr :deep(.el-tag.el-tag--warning:not(.kanban-count-tag)) {
  border-color: rgba(230, 162, 60, 0.18);
  background: rgba(230, 162, 60, 0.08);
  color: #e6a23c;
}

.workspace-hr :deep(.el-tag.el-tag--warning:not(.kanban-count-tag))::before {
  background: #e6a23c;
}

.workspace-hr :deep(.el-tag.el-tag--danger:not(.kanban-count-tag)) {
  border-color: rgba(245, 108, 108, 0.18);
  background: rgba(245, 108, 108, 0.08);
  color: #f56c6c;
}

.workspace-hr :deep(.el-tag.el-tag--danger:not(.kanban-count-tag))::before {
  background: #f56c6c;
}

.workspace-hr :deep(.el-tag.el-tag--info:not(.kanban-count-tag)),
.workspace-hr :deep(.el-tag.el-tag--primary:not(.kanban-count-tag)) {
  border-color: rgba(144, 147, 153, 0.18);
  background: rgba(144, 147, 153, 0.08);
  color: #909399;
}

.workspace-hr :deep(.el-tag.el-tag--info:not(.kanban-count-tag))::before,
.workspace-hr :deep(.el-tag.el-tag--primary:not(.kanban-count-tag))::before {
  background: #909399;
}

.workspace-hr .hr-action-menu-cell,
.workspace-hr .hr-offer-action-cell {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.workspace-hr .hr-table-action-trigger {
  min-height: auto;
  padding: 6px 10px;
  border-radius: 8px;
  color: #606266;
}

.workspace-hr .hr-table-action-trigger:hover,
.workspace-hr .hr-table-action-trigger:focus {
  background: rgba(15, 23, 42, 0.04) !important;
  color: #303133 !important;
  text-decoration: none !important;
}

.workspace-hr :deep(.hr-table-action-dropdown) {
  padding: 6px;
  border-radius: 10px;
}

.workspace-hr :deep(.hr-table-action-dropdown .el-dropdown-menu__item) {
  min-width: 116px;
  border-radius: 8px;
  color: #606266;
}

.workspace-hr :deep(.hr-table-action-dropdown .el-dropdown-menu__item:hover) {
  background: rgba(0, 166, 167, 0.08);
  color: var(--theme-primary);
}

.workspace-hr .hr-resume-shell {
  background: #ffffff;
}

.workspace-hr .hr-resume-shell .panel-header h3,
.workspace-hr .hr-resume-shell .panel-header p,
.workspace-hr .hr-resume-shell :deep(.el-table th.el-table__cell),
.workspace-hr .hr-resume-shell :deep(.el-table td.el-table__cell),
.workspace-hr .hr-resume-shell :deep(.el-table .cell) {
  color: #303133;
}

.workspace-hr .hr-resume-shell .panel-header p,
.workspace-hr .hr-resume-shell :deep(.el-table th.el-table__cell) {
  color: #909399;
}

.workspace-hr .hr-resume-shell .search-row :deep(.el-input) {
  width: 180px;
}

.workspace-hr .hr-resume-shell .search-row :deep(.el-input__wrapper) {
  border: 1px solid #dcdfe6 !important;
  background-color: #ffffff !important;
  border-radius: 4px !important;
  padding: 0 12px !important;
  min-height: 36px !important;
  box-shadow: none !important;
}

.workspace-hr .hr-resume-shell .search-row :deep(.el-input__inner) {
  height: 36px !important;
}

.workspace-hr .hr-resume-shell :deep(.el-table__row:nth-child(even) td.el-table__cell) {
  background: #fcfcfc;
}

.workspace-hr .hr-resume-shell :deep(.el-table .cell .el-button) {
  color: var(--theme-primary);
}

.workspace-hr .hr-kanban-shell {
  width: 100% !important;
  max-width: 100% !important;
  margin: 0 auto !important;
  background: #ffffff;
  overflow: hidden;
}

.workspace-hr .hr-kanban-shell .geek-kanban-layout {
  width: 100% !important;
  max-width: 100% !important;
}

.workspace-hr .hr-kanban-top-scroll {
  width: 100%;
  max-width: 100%;
  height: 14px;
  overflow-x: auto;
  overflow-y: hidden;
  margin: 0 0 14px;
}

.workspace-hr .hr-kanban-top-scroll-track {
  height: 1px;
}

.workspace-hr .hr-kanban-scroll-shell {
  width: 100% !important;
  max-width: 100% !important;
  display: flex;
  flex-wrap: nowrap;
  overflow-x: auto;
  overflow-y: hidden;
  scrollbar-width: none;
}

.workspace-hr .hr-kanban-scroll-shell::-webkit-scrollbar {
  height: 0;
}

.workspace-hr .hr-kanban-shell .kanban-board {
  display: flex;
  flex-wrap: nowrap;
  width: 100%;
  min-width: max-content;
  max-width: none !important;
  overflow: visible;
  gap: 22px;
}

.workspace-hr .hr-kanban-shell .kanban-column {
  min-width: 320px !important;
  width: 320px;
  flex-shrink: 0;
  border: 1px solid #ebeef5;
  background: #fcfcfd;
  box-shadow: none;
}

.workspace-hr .hr-kanban-shell .kanban-card {
  padding: 12px;
  border: 1px solid #eef2f6;
  border-radius: 12px;
  background: #ffffff;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.04);
}

.workspace-hr .hr-kanban-shell .kanban-card-top strong,
.workspace-hr .hr-kanban-shell .kanban-card-meta span {
  display: block;
  overflow: visible;
  text-overflow: clip;
  white-space: normal !important;
  word-break: break-all;
}

.workspace-hr .hr-kanban-shell .kanban-card-top strong {
  font-size: 12px;
  line-height: 1.5;
}

.workspace-hr .hr-kanban-shell .kanban-card-meta {
  gap: 4px;
}

.workspace-hr .hr-kanban-shell .kanban-card-meta span,
.workspace-hr .hr-kanban-shell .kanban-column-copy p {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}

.workspace-hr .hr-kanban-shell .kanban-card-meta span {
  white-space: normal !important;
  word-break: break-all;
}

.workspace-hr .hr-kanban-shell .mini-action-row {
  gap: 8px;
}

.workspace-hr .hr-kanban-shell .mini-action-row :deep(.el-button) {
  min-height: 26px;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(0, 166, 167, 0.08);
  color: var(--theme-primary);
  font-size: 12px;
}

.workspace-hr .hr-kanban-shell .mini-action-row :deep(.el-button--danger) {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.workspace-hr .hr-schedule-table :deep(.el-table__body td.el-table__cell),
.workspace-hr .hr-schedule-table :deep(.el-table__body .cell) {
  writing-mode: horizontal-tb !important;
  text-orientation: mixed !important;
}

.workspace-hr .hr-schedule-table :deep(.cell) {
  display: flex;
  align-items: center;
  min-height: 60px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.workspace-hr .hr-interview-shell .smart-calendar-head {
  display: flex !important;
  flex-direction: row !important;
  align-items: flex-start !important;
  justify-content: space-between;
  gap: 12px;
}

.workspace-hr .hr-interview-shell .smart-calendar-head > div {
  min-width: 260px;
  flex: 1 1 auto;
}

.workspace-hr .hr-interview-shell .smart-calendar-head strong,
.workspace-hr .hr-interview-shell .smart-calendar-head p,
.workspace-hr .hr-interview-shell .smart-calendar-head span,
.workspace-hr .hr-interview-shell .smart-slot-chip span,
.workspace-hr .hr-interview-shell .smart-slot-chip small {
  writing-mode: horizontal-tb !important;
  text-orientation: mixed !important;
  white-space: nowrap !important;
}

.workspace-hr .hr-schedule-table :deep(.el-table__row:nth-child(even) td.el-table__cell),
.workspace-hr .hr-offer-table :deep(.el-table__row:nth-child(even) td.el-table__cell),
.workspace-hr .hr-talent-table :deep(.el-table__row:nth-child(even) td.el-table__cell),
.workspace-hr .hr-jobs-table :deep(.el-table__row:nth-child(even) td.el-table__cell) {
  background: #fcfcfc;
}

.workspace-hr .hr-interview-shell .geek-panel,
.workspace-hr .hr-offer-shell .panel {
  background: #ffffff;
}

.workspace-hr .hr-interview-shell .geek-panel,
.workspace-hr .hr-interview-shell .schedule-list-panel,
.workspace-hr .hr-interview-shell .schedule-list-panel :deep(.el-table),
.workspace-hr .hr-interview-shell .schedule-list-panel :deep(.el-table__inner-wrapper),
.workspace-hr .hr-interview-shell .schedule-list-panel :deep(.el-table tr),
.workspace-hr .hr-interview-shell .schedule-list-panel :deep(.el-table td),
.workspace-hr .hr-interview-shell .schedule-list-panel :deep(.el-table th) {
  background-color: #ffffff !important;
  color: #303133 !important;
}

.workspace-hr .hr-interview-shell .schedule-list-panel :deep(.el-table td),
.workspace-hr .hr-interview-shell .schedule-list-panel :deep(.el-table th) {
  border-bottom: 1px solid #ebeef5 !important;
}

.workspace-hr .hr-offer-action-column :deep(.cell) {
  justify-content: flex-end;
}

.workspace-hr .hr-offer-action-cell :deep(.el-button:first-child) {
  color: var(--theme-primary);
}

.workspace-hr .hc-form-body,
.workspace-hr .action-row,
.workspace-hr .hc-action-row {
  margin-top: 32px;
}

.workspace-hr .search-row,
.workspace-hr .action-row,
.workspace-hr .mini-action-row,
.workspace-hr .card-action-row {
  gap: 12px;
}

.work-grid {
  display: grid;
  grid-template-columns: 360px minmax(0, 1fr) minmax(0, 1fr);
  gap: 18px;
}

.span-2 {
  grid-column: span 2;
}

.span-3 {
  grid-column: 1 / -1;
}

.upload-block {
  width: 100%;
}

.upload-icon {
  font-size: 32px;
  color: var(--primary-strong);
}

.smart-calendar-shell {
  display: grid;
  gap: 14px;
  padding: 16px;
  border: 1px solid rgba(249, 115, 22, 0.18);
  border-radius: 8px;
  background: #fffaf5;
}

.smart-calendar-head {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 12px;
  align-items: start;
}

.smart-calendar-head strong {
  display: block;
  color: #9a3412;
  font-size: 16px;
}

.smart-calendar-head p {
  margin: 6px 0 0;
  color: #7c2d12;
  font-size: 13px;
}

.smart-calendar-board {
  border-radius: 8px;
  overflow: hidden;
  background: #ffffff;
}

.smart-calendar-board :deep(.el-calendar-day) {
  padding: 4px;
  height: 100%;
}

.smart-calendar-board :deep(.el-calendar-table td.is-selected) {
  background: transparent;
}

.smart-calendar-cell {
  width: 100%;
  min-height: 72px;
  padding: 10px 8px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: space-between;
  cursor: pointer;
  transition: background 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.smart-calendar-cell:hover {
  background: rgba(255, 237, 213, 0.9);
  transform: translateY(-1px);
}

.smart-calendar-cell.is-selected {
  background: rgba(249, 115, 22, 0.12);
  box-shadow: inset 0 0 0 1px rgba(249, 115, 22, 0.28);
}

.smart-calendar-day {
  color: #1f2937;
  font-size: 14px;
  font-weight: 700;
}

.smart-calendar-badge {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.smart-calendar-badge.recommended {
  background: rgba(34, 197, 94, 0.14);
  color: #15803d;
}

.smart-calendar-badge.busy {
  background: rgba(148, 163, 184, 0.16);
  color: #475569;
}

.smart-slot-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
}

.smart-slot-chip {
  display: grid;
  gap: 4px;
  padding: 12px;
  text-align: left;
  border-radius: 8px;
  border: 1px solid rgba(249, 115, 22, 0.18);
  background: #ffffff;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.smart-slot-chip span {
  color: #1f2937;
  font-size: 14px;
  font-weight: 700;
}

.smart-slot-chip small {
  color: #64748b;
  font-size: 12px;
}

.smart-slot-chip:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 10px 20px rgba(249, 115, 22, 0.12);
}

.smart-slot-chip.recommended {
  border-color: rgba(34, 197, 94, 0.32);
  background: rgba(240, 253, 244, 0.96);
}

.smart-slot-chip.selected {
  border-color: rgba(249, 115, 22, 0.4);
  background: rgba(255, 237, 213, 0.9);
}

.smart-slot-chip.busy,
.smart-slot-chip:disabled {
  opacity: 0.58;
  cursor: not-allowed;
  background: #f8fafc;
  border-color: rgba(148, 163, 184, 0.2);
}

.recommend-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.recommend-card,
.candidate-side-card,
.dashboard-card,
.copilot-card {
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: var(--surface-soft);
}

.candidate-card-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.candidate-boss-page {
  padding: 20px 0 40px;
  background: transparent;
}

.candidate-page-container {
  width: min(1200px, calc(100vw - 48px));
  margin: 0 auto;
  display: grid;
  gap: 22px;
}

.candidate-page-hero {
  position: relative;
  overflow: hidden;
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) auto;
  gap: 24px;
  padding: 28px 30px;
  border-radius: 24px;
  color: #ffffff;
  box-shadow: 0 24px 44px rgba(15, 23, 42, 0.12);
}

.candidate-page-hero::after {
  content: '';
  position: absolute;
  inset: auto -60px -90px auto;
  width: 220px;
  height: 220px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  filter: blur(2px);
}

.candidate-page-hero-resume {
  background: linear-gradient(135deg, #4f46e5 0%, #2563eb 58%, #06b6d4 100%);
}

.candidate-page-hero-application {
  background: linear-gradient(135deg, #0f766e 0%, #0ea5a4 50%, #38bdf8 100%);
}

.candidate-page-hero-schedule {
  background: linear-gradient(135deg, #1d4ed8 0%, #7c3aed 55%, #db2777 100%);
}

.candidate-page-hero-offer {
  background: linear-gradient(135deg, #7c3aed 0%, #9333ea 48%, #ec4899 100%);
}

.candidate-page-hero-copy,
.candidate-page-hero-actions,
.candidate-page-hero-stats {
  position: relative;
  z-index: 1;
}

.candidate-page-hero-copy {
  display: grid;
  gap: 12px;
}

.candidate-page-kicker {
  display: inline-flex;
  width: fit-content;
  align-items: center;
  min-height: 30px;
  padding: 0 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  color: #ffffff;
  font-size: 12px;
  font-weight: 700;
}

.candidate-page-hero h2,
.candidate-section-head h3,
.candidate-surface-head h3 {
  margin: 0;
  color: #1f2937;
}

.candidate-page-hero h2 {
  color: #ffffff;
  font-size: 30px;
  line-height: 1.2;
}

.candidate-page-hero p,
.candidate-section-head p,
.candidate-surface-head p {
  margin: 0;
  font-size: 14px;
  line-height: 1.7;
}

.candidate-page-hero p {
  color: rgba(255, 255, 255, 0.88);
  max-width: 720px;
}

.candidate-page-hero-actions,
.candidate-page-hero-stats {
  display: flex;
  align-items: stretch;
  gap: 14px;
  justify-content: flex-end;
  flex-wrap: wrap;
}

.candidate-page-hero-actions :deep(.el-button) {
  min-height: 42px;
  padding: 0 18px;
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  color: #ffffff;
  font-weight: 600;
}

.candidate-page-hero-actions :deep(.el-button:hover),
.candidate-page-hero-actions :deep(.el-button:focus) {
  border-color: rgba(255, 255, 255, 0.42);
  background: rgba(255, 255, 255, 0.22);
  color: #ffffff;
}

.candidate-stat-tile {
  display: grid;
  gap: 8px;
  min-width: 148px;
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
}

.candidate-stat-tile span {
  color: rgba(255, 255, 255, 0.8);
  font-size: 12px;
  font-weight: 600;
}

.candidate-stat-tile strong {
  color: #ffffff;
  font-size: 26px;
  line-height: 1;
}

.candidate-surface-card {
  border: none;
  border-radius: 24px;
  background: #ffffff;
  box-shadow: 0 16px 36px rgba(15, 23, 42, 0.06);
}

.candidate-surface-card :deep(.el-card__body) {
  display: grid;
  gap: 18px;
  padding: 26px 28px;
}

.candidate-surface-head,
.candidate-section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
}

.candidate-section-head {
  margin-top: 6px;
}

.candidate-surface-head p,
.candidate-section-head p {
  color: #64748b;
}

.candidate-section-tools {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.candidate-record-grid {
  display: grid;
  gap: 20px;
}

.resume-record-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.application-record-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.schedule-record-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.offer-record-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.onboarding-record-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.candidate-record-card {
  border: none;
  border-radius: 22px;
  background: #ffffff;
  box-shadow: 0 16px 36px rgba(15, 23, 42, 0.06);
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.candidate-record-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 20px 40px rgba(15, 23, 42, 0.1);
}

.candidate-record-card :deep(.el-card__body) {
  display: grid;
  gap: 18px;
  padding: 22px 22px 20px;
}

.candidate-record-card.selected {
  box-shadow: 0 22px 44px rgba(245, 158, 11, 0.18);
  outline: 2px solid rgba(245, 158, 11, 0.2);
}

.record-card-top,
.record-card-top-side,
.record-card-title-stack,
.record-card-actions,
.record-card-fileline,
.record-card-rail,
.offer-record-salary-box {
  display: flex;
}

.record-card-top {
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
}

.record-card-top-side {
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
}

.record-card-title-stack {
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.record-card-caption {
  color: #64748b;
  font-size: 12px;
  font-weight: 700;
}

.record-card-title-stack strong {
  color: #1f2937;
  font-size: 20px;
  line-height: 1.35;
}

.record-card-salary {
  color: var(--theme-salary);
  font-size: 18px;
  font-weight: 700;
}

.record-card-fileline {
  align-items: center;
  min-height: 42px;
  padding: 12px 14px;
  border-radius: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #eef6f6 100%);
  color: #475467;
  font-size: 13px;
}

.record-card-meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.candidate-soft-chip {
  background: #eef6f6;
  color: #0f766e;
}

.candidate-skill-list :deep(.el-tag),
.schedule-record-card :deep(.el-tag),
.offer-record-card :deep(.el-tag),
.onboarding-record-card :deep(.el-tag),
.application-record-card :deep(.el-tag) {
  border-radius: 999px;
  font-weight: 600;
}

.record-info-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.schedule-info-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.record-info-item {
  display: grid;
  gap: 6px;
  padding: 14px 16px;
  border-radius: 18px;
  background: #f8fafc;
}

.record-info-item span {
  color: #64748b;
  font-size: 12px;
  font-weight: 600;
}

.record-info-item strong {
  color: #1f2937;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.record-card-rail {
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 16px;
  background: linear-gradient(135deg, #f0fdfa 0%, #f8fafc 100%);
}

.record-card-rail p {
  margin: 0;
  color: #0f766e;
  font-size: 13px;
  line-height: 1.6;
}

.record-card-rail-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: linear-gradient(135deg, #14b8a6 0%, #0ea5e9 100%);
  box-shadow: 0 0 0 6px rgba(20, 184, 166, 0.12);
}

.record-card-actions {
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
  padding-top: 4px;
}

.record-card-actions-schedule {
  justify-content: flex-start;
}

.schedule-confirm-button {
  border-color: #2563eb;
  background: #2563eb;
}

.schedule-confirm-button:hover,
.schedule-confirm-button:focus {
  border-color: #1d4ed8;
  background: #1d4ed8;
}

.schedule-reject-button {
  color: #be185d;
  border-color: rgba(190, 24, 93, 0.24);
  background: rgba(244, 114, 182, 0.08);
}

.schedule-reject-button:hover,
.schedule-reject-button:focus {
  color: #ffffff;
  border-color: #db2777;
  background: #db2777;
}

.offer-record-salary-box {
  flex-direction: column;
  gap: 8px;
  padding: 18px 20px;
  border-radius: 20px;
  background: linear-gradient(135deg, #fff7ed 0%, #fff1f2 100%);
}

.offer-record-salary-box span {
  color: #9a3412;
  font-size: 12px;
  font-weight: 700;
}

.offer-record-salary-box strong {
  color: #f97316;
  font-size: 28px;
  line-height: 1;
}

.offer-card-actions {
  justify-content: flex-start;
}

.boss-upload-block :deep(.el-upload-dragger) {
  min-height: 220px;
  border-radius: 22px;
  border: 1.5px dashed rgba(14, 165, 164, 0.32);
  background: linear-gradient(135deg, #f8fafc 0%, #eef9fb 100%);
}

.boss-upload-block :deep(.el-upload-dragger:hover) {
  border-color: var(--theme-primary);
  background: linear-gradient(135deg, #f0fdfa 0%, #eef9fb 100%);
}

.resume-record-card .resume-summary {
  min-height: 72px;
}

.onboarding-section-head {
  margin-top: 8px;
}

.dashboard-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.dashboard-card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.dashboard-card-header h4 {
  margin: 0;
  color: #1f2937;
  font-size: 18px;
}

.dashboard-card-header p {
  margin: 6px 0 0;
  color: #667085;
  font-size: 13px;
  line-height: 1.6;
}

.dashboard-chart {
  display: block;
  width: 100%;
  height: 320px;
  min-height: 320px;
}

.dashboard-chart--funnel {
  height: 320px;
  min-height: 320px;
}

.dashboard-metric-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.dashboard-metric-card,
.dashboard-insight-item {
  display: grid;
  gap: 8px;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid rgba(255, 122, 0, 0.12);
  background: #fffaf5;
}

.dashboard-metric-label,
.dashboard-insight-item span {
  color: #9a3412;
  font-size: 13px;
  font-weight: 600;
}

.dashboard-metric-value,
.dashboard-insight-item strong {
  color: #1f2937;
  font-size: 26px;
  font-weight: 700;
  line-height: 1.1;
}

.dashboard-metric-note {
  color: #667085;
  font-size: 12px;
  line-height: 1.6;
}

.dashboard-insight-list {
  display: grid;
  gap: 10px;
}

.kanban-board {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 14px;
}

.kanban-column {
  display: grid;
  gap: 12px;
  align-content: start;
  min-height: 300px;
  padding: 14px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: var(--surface-soft);
}

.kanban-column-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.kanban-column-header p {
  margin: 4px 0 0;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.5;
}

.kanban-dropzone {
  display: grid;
  gap: 10px;
  min-height: 220px;
}

.kanban-card {
  display: grid;
  gap: 10px;
  padding: 12px;
  border-radius: 8px;
  background: #ffffff;
  border: 1px solid #edf2f7;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.04);
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.kanban-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.08);
  border-color: rgba(249, 115, 22, 0.2);
}

.kanban-card.syncing {
  opacity: 0.68;
}

.kanban-card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.kanban-card-meta {
  display: grid;
  gap: 6px;
  color: var(--muted);
  font-size: 13px;
  line-height: 1.5;
}

.kanban-card-ghost {
  opacity: 0.45;
}

.kanban-card-chosen,
.kanban-card-drag {
  transform: rotate(1deg);
  box-shadow: 0 18px 36px rgba(249, 115, 22, 0.18);
}

.copilot-layout {
  display: grid;
  grid-template-columns: minmax(0, 420px) minmax(0, 1fr);
  gap: 16px;
}

.copilot-card-header {
  display: grid;
  gap: 4px;
}

.copilot-card-header span {
  color: var(--muted);
  font-size: 12px;
}

.copilot-radar-chart {
  height: 320px;
  width: 100%;
}

.copilot-metric-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.copilot-metric-chip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  background: #fff7ed;
  color: #9a3412;
}

.copilot-metric-chip span {
  font-size: 13px;
}

.copilot-metric-chip strong {
  font-size: 18px;
  line-height: 1;
}

.copilot-empty-state {
  display: grid;
  place-items: center;
  min-height: 220px;
  padding: 20px;
  border: 1px dashed rgba(249, 115, 22, 0.25);
  border-radius: 8px;
  background: linear-gradient(135deg, #fff7ed 0%, #ffffff 100%);
  color: var(--muted);
  text-align: center;
}

.question-list {
  display: grid;
  gap: 12px;
  padding-left: 18px;
  margin: 0;
}

.question-list li {
  display: grid;
  gap: 6px;
}

.evaluation-form {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.dialog-form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 16px;
}

.form-span-2 {
  grid-column: 1 / -1;
}

.credential-upload-field {
  display: grid;
  gap: 10px;
}

.credential-uploader {
  width: 100%;
}

.credential-uploader :deep(.el-upload) {
  width: 100%;
}

.credential-upload-card {
  width: 100%;
  min-height: 146px;
  padding: 16px;
  border: 1px dashed rgba(249, 115, 22, 0.35);
  border-radius: 8px;
  background: #fffaf5;
  display: grid;
  place-items: center;
  gap: 6px;
  color: #9a3412;
  text-align: center;
  overflow: hidden;
}

.credential-upload-card strong {
  font-size: 14px;
}

.credential-upload-card span {
  font-size: 12px;
  color: #78716c;
}

.credential-upload-card.filled {
  padding: 0;
  border-style: solid;
  background: #ffffff;
}

.credential-upload-card.uploading {
  opacity: 0.65;
}

.credential-upload-preview {
  width: 100%;
  height: 146px;
  display: block;
}

.credential-upload-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.dept-tree {
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: #fffdf9;
}

@keyframes authVisualEnter {
  from {
    opacity: 0;
    transform: translateX(-24px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateX(0) scale(1);
  }
}

@keyframes authPanelEnter {
  from {
    opacity: 0;
    transform: translateY(28px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes authIllustrationFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-12px);
  }
}

@keyframes authIllustrationFloatWide {
  0%, 100% {
    transform: translateY(0) translateX(0);
  }
  50% {
    transform: translateY(-10px) translateX(6px);
  }
}

@keyframes authBubbleFloatA {
  0%, 100% {
    transform: translateY(0) translateX(0);
  }
  50% {
    transform: translateY(-10px) translateX(-6px);
  }
}

@keyframes authBubbleFloatB {
  0%, 100% {
    transform: translateY(0) translateX(0);
  }
  50% {
    transform: translateY(-14px) translateX(8px);
  }
}

@media (max-width: 1200px) {
  .boss-header-main,
  .boss-header-left,
  .boss-header-right {
    flex-wrap: wrap;
  }

  .admin-welcome-band {
    grid-template-columns: 1fr;
  }

  .admin-summary-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .global-search-copy {
    align-items: flex-start;
    flex-direction: column;
  }

  .summary-grid,
  .dashboard-grid,
  .recommend-grid,
  .candidate-card-grid,
  .kanban-board,
  .copilot-layout {
    grid-template-columns: 1fr;
  }

  .candidate-page-hero,
  .application-record-grid,
  .offer-record-grid,
  .onboarding-record-grid,
  .resume-record-grid,
  .schedule-record-grid {
    grid-template-columns: 1fr;
  }

  .work-grid {
    grid-template-columns: 1fr;
  }

  .dashboard-metric-grid {
    grid-template-columns: 1fr;
  }

  .content-container {
    display: flex;
    flex-direction: column;
    align-items: stretch;
    gap: 24px;
    padding: 32px 20px;
    transform: translateY(-3vh);
  }

  .left-text-area {
    width: 100%;
  }

  .auth-narrative {
    min-width: 0;
    padding: 0;
  }

  .right-card-area {
    width: 100%;
    max-width: 460px;
  }

  .auth-panel {
    justify-self: stretch;
  }

  .span-2,
  .span-3 {
    grid-column: auto;
  }

  .job-card {
    display: grid;
    grid-template-columns: 1fr;
    align-items: start;
  }

  .job-card-head,
  .job-card-footer {
    flex-direction: column;
    align-items: flex-start;
  }

  .job-card-right,
  .job-hall-sidebar {
    position: static;
  }

  .job-card-right {
    justify-items: start;
  }

  .smart-calendar-head {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .admin-summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .boss-header-main,
  .boss-header-left,
  .boss-header-right,
  .global-search-bar,
  .candidate-page-hero-actions,
  .candidate-page-hero-stats,
  .candidate-surface-head,
  .candidate-section-head,
  .candidate-section-tools,
  .record-card-top,
  .record-card-actions {
    flex-direction: column;
    align-items: stretch;
  }

  .boss-main-nav {
    overflow-x: auto;
    padding-bottom: 4px;
  }

  .boss-nav-link {
    flex: 0 0 auto;
    text-align: left;
  }

  .profile-panel.boss-user-center {
    justify-content: space-between;
    width: 100%;
  }

  .global-search-bar :deep(.el-button--primary) {
    width: 100%;
  }

  .top-navbar {
    padding: 0 20px;
  }

  .content-container {
    top: 56px;
    transform: translateY(-1vh);
  }

  .top-green {
    height: 64vh;
  }

  .bottom-white {
    height: 36vh;
  }

  .auth-narrative-copy h1 {
    font-size: 30px;
  }

  .auth-narrative-copy p {
    font-size: 15px;
  }

  .auth-illustration {
    max-width: 320px;
  }

  .auth-qr-corner-fold {
    width: 80px;
    height: 80px;
  }

  .auth-qr-icon {
    top: 12px;
    right: 10px;
  }

  .auth-capability-item,
  .auth-account-pill {
    border-radius: 20px;
  }

  .dialog-form-grid,
  .evaluation-form,
  .auth-form-grid,
  .hc-form-grid,
  .schedule-form-grid {
    grid-template-columns: 1fr;
  }

  .offer-highlight-grid {
    grid-template-columns: 1fr;
  }

  .panel-header,
  .search-row,
  .role-audit-head {
    flex-direction: column;
    align-items: stretch;
  }

  .job-title-row,
  .job-company-row,
  .recommend-side-head,
  .recommend-side-actions,
  .resume-card-head,
  .resume-card-footer,
  .detail-hero,
  .offer-detail-hero {
    align-items: flex-start;
    flex-direction: column;
  }

  .smart-slot-list {
    grid-template-columns: 1fr;
  }

  .record-info-grid,
  .schedule-info-grid,
  .detail-info-grid,
  .detail-info-grid--triple,
  .detail-profile-grid {
    grid-template-columns: 1fr;
  }

  .detail-asset-hero {
    grid-template-columns: 1fr;
  }

  .detail-asset-side {
    justify-items: start;
  }

  .detail-side-note {
    text-align: left;
  }

  .detail-section-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .credential-upload-actions {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>



