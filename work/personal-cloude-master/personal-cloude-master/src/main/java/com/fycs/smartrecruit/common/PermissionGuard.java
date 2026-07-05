package com.fycs.smartrecruit.common;

import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.SysUserMapper;

import java.util.function.Predicate;

public final class PermissionGuard {

    private PermissionGuard() {
    }

    public static void requireHrOrAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        if (!isHrOrAdmin(currentUserId, sysUserMapper)) {
            throw new BizException(ApiErrorCode.FORBIDDEN, "Permission denied: HR or Admin role required.");
        }
    }

    public static void requireAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        if (!isAdmin(currentUserId, sysUserMapper)) {
            throw new BizException(ApiErrorCode.FORBIDDEN, "Permission denied: Admin role required.");
        }
    }

    public static void requireHrbpOrAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::isHrbpOrAdmin,
                "Permission denied: HRBP or Admin role required.");
    }

    public static void requireDeptManagerOrAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::isDeptManagerOrAdmin,
                "Permission denied: Department Manager or Admin role required.");
    }

    public static void requireInterviewerOrAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::isInterviewerOrAdmin,
                "Permission denied: Interviewer or Admin role required.");
    }

    public static void requireBEndRole(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::isBEndRole,
                "Permission denied: B-end role required.");
    }

    public static void requireDashboardAccess(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canAccessDashboard,
                "Permission denied: dashboard access requires Admin or HRBP role.");
    }

    public static void requireJobManagement(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canManageJobs,
                "Permission denied: job management requires Admin or HRBP role.");
    }

    public static void requireResumePoolAccess(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canAccessResumePool,
                "Permission denied: resume pool access requires Admin or HRBP role.");
    }

    public static void requireHcCreateAccess(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canCreateHcRequest,
                "Permission denied: HC request creation requires Department Manager or Admin role.");
    }

    public static void requireHcApprovalAccess(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canApproveHc,
                "Permission denied: HC approval requires Department Manager, HRBP, or Admin role.");
    }

    public static void requireInterviewWorkspaceAccess(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canOperateInterview,
                "Permission denied: interview workspace requires Interviewer, HRBP, or Admin role.");
    }

    public static void requireInterviewSchedulingAccess(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canScheduleInterview,
                "Permission denied: interview scheduling requires Interviewer, HRBP, or Admin role.");
    }

    public static void requireOfferManagement(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canManageOffer,
                "Permission denied: offer management requires HRBP or Admin role.");
    }

    public static void requireTalentPoolAccess(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canAccessTalentPool,
                "Permission denied: talent pool access requires Department Manager, HRBP, or Admin role.");
    }

    public static void requireSystemManagement(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canManageSystem,
                "Permission denied: system management requires Admin role.");
    }

    public static void requireOnboardingReviewAccess(Long currentUserId, SysUserMapper sysUserMapper) {
        require(currentUserId, sysUserMapper, RoleType::canReviewOnboarding,
                "Permission denied: onboarding review requires HRBP or Admin role.");
    }

    public static boolean isHrOrAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        return matches(currentUserId, sysUserMapper, RoleType::isHrOrAdmin);
    }

    public static boolean isAdmin(Long currentUserId, SysUserMapper sysUserMapper) {
        return matches(currentUserId, sysUserMapper, RoleType::isAdmin);
    }

    public static boolean isBEndRole(Long currentUserId, SysUserMapper sysUserMapper) {
        return matches(currentUserId, sysUserMapper, RoleType::isBEndRole);
    }

    public static SysUser getCurrentUser(Long currentUserId, SysUserMapper sysUserMapper) {
        if (currentUserId == null) {
            throw new BizException(ApiErrorCode.UNAUTHORIZED, "Unauthorized.");
        }
        SysUser user = sysUserMapper.selectById(currentUserId);
        if (user == null) {
            throw new BizException(ApiErrorCode.UNAUTHORIZED, "Current user does not exist.");
        }
        return user;
    }

    private static void require(Long currentUserId, SysUserMapper sysUserMapper, Predicate<Integer> roleCheck, String message) {
        if (!matches(currentUserId, sysUserMapper, roleCheck)) {
            throw new BizException(ApiErrorCode.FORBIDDEN, message);
        }
    }

    private static boolean matches(Long currentUserId, SysUserMapper sysUserMapper, Predicate<Integer> roleCheck) {
        SysUser user = getCurrentUser(currentUserId, sysUserMapper);
        return roleCheck.test(user.getRoleType());
    }
}
