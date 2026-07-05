package com.fycs.smartrecruit.config;

import com.fycs.smartrecruit.common.RoleType;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class RbacUserBootstrap implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public RbacUserBootstrap(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedOrUpdateUser("admin_rbac", "123456", RoleType.ADMIN, "13800000001", "admin_rbac@smartrecruit.local");
        seedOrUpdateUser("hrbp_rbac", "123456", RoleType.HRBP, "13800000002", "hrbp_rbac@smartrecruit.local");
        seedOrUpdateUser("manager_rbac", "123456", RoleType.DEPT_MANAGER, "13800000003", "manager_rbac@smartrecruit.local");
        seedOrUpdateUser("interviewer_rbac", "123456", RoleType.INTERVIEWER, "13800000004", "interviewer_rbac@smartrecruit.local");
    }

    private void seedOrUpdateUser(String username, String password, int roleType, String phone, String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user WHERE username = ?",
                Integer.class,
                username
        );
        if (count != null && count > 0) {
            jdbcTemplate.update(
                    "UPDATE sys_user SET password_hash = ?, role_type = ?, phone = ?, email = ? WHERE username = ?",
                    password,
                    roleType,
                    phone,
                    email,
                    username
            );
            return;
        }
        jdbcTemplate.update(
                "INSERT INTO sys_user (username, password_hash, role_type, phone, email, create_time) VALUES (?, ?, ?, ?, ?, NOW())",
                username,
                password,
                roleType,
                phone,
                email
        );
    }
}
