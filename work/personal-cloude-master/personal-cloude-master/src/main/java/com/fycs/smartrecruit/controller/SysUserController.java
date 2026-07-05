package com.fycs.smartrecruit.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.RoleType;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.LoginReqDTO;
import com.fycs.smartrecruit.dto.RegisterReqDTO;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.AuthTokenStore;
import com.fycs.smartrecruit.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/sys/user")
public class SysUserController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private AuthTokenStore authTokenStore;

    /**
     * @description Authenticate a user and return an access token.
     * @param req request payload
     * @return wrapped API response
     */
    @PostMapping("/login")
    public ResultDTO<String> login(@RequestBody LoginReqDTO req) {
        if (req == null
                || req.getUsername() == null || req.getUsername().isBlank()
                || req.getPassword() == null || req.getPassword().isBlank()) {
            return ResultDTO.error(ApiErrorCode.BAD_REQUEST, "username and password are required.");
        }

        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, req.getUsername());
        SysUser user = sysUserMapper.selectOne(queryWrapper);

        if (user == null || !req.getPassword().equals(user.getPasswordHash())) {
            return ResultDTO.error(ApiErrorCode.UNAUTHORIZED, "username or password is invalid.");
        }

        String token = JwtUtil.generateToken(user.getId());
        authTokenStore.saveToken(user.getId(), token, 24, TimeUnit.HOURS);
        return ResultDTO.success(token);
    }

    /**
     * @description Register a new candidate account.
     * @param req request payload
     * @return wrapped API response
     */
    @PostMapping("/register")
    public ResultDTO<Long> register(@RequestBody RegisterReqDTO req) {
        if (req == null) {
            return ResultDTO.error(ApiErrorCode.BAD_REQUEST, "request body is required.");
        }

        String username = trimToEmpty(req.getUsername());
        String password = trimToEmpty(req.getPassword());
        String phone = trimToEmpty(req.getPhone());
        String email = trimToEmpty(req.getEmail());

        if (username.isEmpty() || password.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            return ResultDTO.error(ApiErrorCode.BAD_REQUEST, "username, password, phone and email are required.");
        }
        if (username.length() > 50) {
            return ResultDTO.error(ApiErrorCode.BAD_REQUEST, "username length must be <= 50.");
        }
        if (password.length() < 6 || password.length() > 255) {
            return ResultDTO.error(ApiErrorCode.BAD_REQUEST, "password length must be between 6 and 255.");
        }
        if (phone.length() > 20) {
            return ResultDTO.error(ApiErrorCode.BAD_REQUEST, "phone length must be <= 20.");
        }
        if (email.length() > 100) {
            return ResultDTO.error(ApiErrorCode.BAD_REQUEST, "email length must be <= 100.");
        }

        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username);
        if (sysUserMapper.selectCount(queryWrapper) > 0) {
            return ResultDTO.error(ApiErrorCode.CONFLICT, "username already exists.");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPasswordHash(password);
        user.setRoleType(RoleType.CANDIDATE);
        user.setPhone(phone);
        user.setEmail(email);
        user.setCreateTime(LocalDateTime.now());

        try {
            int inserted = sysUserMapper.insert(user);
            if (inserted != 1 || user.getId() == null) {
                return ResultDTO.error(ApiErrorCode.INTERNAL_ERROR, "failed to create user.");
            }
            return ResultDTO.success(user.getId());
        } catch (DuplicateKeyException e) {
            return ResultDTO.error(ApiErrorCode.CONFLICT, "username already exists.");
        }
    }

    /**
     * @description Query the current user profile.
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/info")
    public ResultDTO<SysUser> getUserInfo(@RequestAttribute("currentUserId") Long currentUserId) {
        SysUser user = sysUserMapper.selectById(currentUserId);
        return ResultDTO.success(user);
    }

    /**
     * @description Query the default test user.
     * @return wrapped API response
     */
    @GetMapping("/test")
    public ResultDTO<SysUser> testDB() {
        SysUser user = sysUserMapper.selectById(1L);
        return ResultDTO.success(user);
    }

    /**
     * @description Trigger the error test endpoint.
     * @return wrapped API response
     */
    @GetMapping("/error")
    public ResultDTO<Void> testError() {
        int a = 1 / 0;
        return ResultDTO.success();
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
