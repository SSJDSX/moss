package com.fycs.smartrecruit.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TalentPoolDetailVO {

    private Long id;
    private Long candidateUserId;
    private String candidateUsername;
    private String candidatePhone;
    private String candidateEmail;
    private Long resumeId;
    private String resumeOriginalFileUrl;
    private String resumeCoreSkills;
    private String resumeAiParsedJson;
    private String resumeParsedName;
    private String resumeParsedPhone;
    private String resumeParsedEducation;
    private String resumeParsedRecentCompany;
    private LocalDateTime resumeUpdateTime;
    private Long ownerUserId;
    private String ownerUsername;
    private String ownerPhone;
    private String ownerEmail;
    private String source;
    private String poolStatus;
    private String tags;
    private LocalDateTime lastContactTime;
    private Integer blacklistFlag;
    private String blacklistReason;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
