package com.fycs.smartrecruit.common;

public final class RoleType {

    public static final int ADMIN = 1;
    public static final int HR = 2;
    public static final int HRBP = 2;
    public static final int CANDIDATE = 3;
    public static final int DEPT_MANAGER = 4;
    public static final int LEGACY_CANDIDATE = 5;
    public static final int INTERVIEWER = 6;

    private RoleType() {
    }

    public static boolean isHrOrAdmin(Integer roleType) {
        return isHrbpOrAdmin(roleType);
    }

    public static boolean isAdmin(Integer roleType) {
        return roleType != null && roleType == ADMIN;
    }

    public static boolean isHrbp(Integer roleType) {
        return roleType != null && roleType == HRBP;
    }

    public static boolean isHrbpOrAdmin(Integer roleType) {
        return roleType != null && (roleType == ADMIN || roleType == HRBP);
    }

    public static boolean isDeptManager(Integer roleType) {
        return roleType != null && roleType == DEPT_MANAGER;
    }

    public static boolean isDeptManagerOrAdmin(Integer roleType) {
        return roleType != null && (roleType == ADMIN || roleType == DEPT_MANAGER);
    }

    public static boolean isInterviewer(Integer roleType) {
        return roleType != null && roleType == INTERVIEWER;
    }

    public static boolean isInterviewerOrAdmin(Integer roleType) {
        return roleType != null && (roleType == ADMIN || roleType == INTERVIEWER);
    }

    public static boolean isCandidate(Integer roleType) {
        return roleType != null && (roleType == CANDIDATE || roleType == LEGACY_CANDIDATE);
    }

    public static boolean isBEndRole(Integer roleType) {
        return roleType != null && (roleType == ADMIN
                || roleType == HRBP
                || roleType == DEPT_MANAGER
                || roleType == INTERVIEWER);
    }

    public static boolean canAccessDashboard(Integer roleType) {
        return isAdmin(roleType) || isHrbp(roleType);
    }

    public static boolean canManageJobs(Integer roleType) {
        return isAdmin(roleType) || isHrbp(roleType);
    }

    public static boolean canAccessResumePool(Integer roleType) {
        return isAdmin(roleType) || isHrbp(roleType);
    }

    public static boolean canCreateHcRequest(Integer roleType) {
        return isAdmin(roleType) || isDeptManager(roleType);
    }

    public static boolean canApproveHc(Integer roleType) {
        return isAdmin(roleType) || isDeptManager(roleType) || isHrbp(roleType);
    }

    public static boolean canOperateInterview(Integer roleType) {
        return isAdmin(roleType) || isHrbp(roleType) || isInterviewer(roleType);
    }

    public static boolean canScheduleInterview(Integer roleType) {
        return canOperateInterview(roleType);
    }

    public static boolean canManageOffer(Integer roleType) {
        return isAdmin(roleType) || isHrbp(roleType);
    }

    public static boolean canAccessTalentPool(Integer roleType) {
        return isAdmin(roleType) || isHrbp(roleType) || isDeptManager(roleType);
    }

    public static boolean canManageSystem(Integer roleType) {
        return isAdmin(roleType);
    }

    public static boolean canReviewOnboarding(Integer roleType) {
        return canManageOffer(roleType);
    }
}
