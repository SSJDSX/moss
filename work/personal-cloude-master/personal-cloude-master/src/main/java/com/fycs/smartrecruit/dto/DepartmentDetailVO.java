package com.fycs.smartrecruit.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DepartmentDetailVO {

    private Long id;
    private Long parentId;
    private String parentName;
    private String name;
    private String deptName;
    private Long managerUserId;
    private String managerUsername;
    private String managerPhone;
    private String managerEmail;
    private Long leaderId;
    private String leaderUsername;
    private String leaderPhone;
    private String leaderEmail;
    private Integer sortNo;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
