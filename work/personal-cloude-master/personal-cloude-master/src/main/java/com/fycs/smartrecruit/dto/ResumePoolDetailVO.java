package com.fycs.smartrecruit.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResumePoolDetailVO {

    private Long resumeId;
    private Long userId;
    private String username;
    private String phone;
    private String email;
    private String originalFileUrl;
    private String coreSkills;
    private String aiParsedJson;
    private String name;
    private String education;
    private String recentCompany;
    private String workYears;
    private LocalDateTime updateTime;
    private Long latestApplicationId;
    private String latestApplicationStatus;
}
