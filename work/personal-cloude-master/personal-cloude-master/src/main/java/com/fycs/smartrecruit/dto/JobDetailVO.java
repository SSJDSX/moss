package com.fycs.smartrecruit.dto;

import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.JobPost;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobDetailVO {

    private Long id;
    private String title;
    private String companyName;
    private String city;
    private String jobCategory;
    private Integer salaryMin;
    private Integer salaryMax;
    private String experienceRequirement;
    private String educationRequirement;
    private String description;
    private String requiredSkills;
    private String status;
    private Integer urgentFlag;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean applied;
    private Long applicationId;
    private String applicationStatus;

    public static JobDetailVO from(JobPost jobPost) {
        return from(jobPost, null);
    }

    public static JobDetailVO from(JobPost jobPost, BizApplication application) {
        if (jobPost == null) {
            return null;
        }
        JobDetailVO vo = new JobDetailVO();
        vo.setId(jobPost.getId());
        vo.setTitle(jobPost.getTitle());
        vo.setCompanyName(jobPost.getCompanyName());
        vo.setCity(jobPost.getCity());
        vo.setJobCategory(jobPost.getJobCategory());
        vo.setSalaryMin(jobPost.getSalaryMin());
        vo.setSalaryMax(jobPost.getSalaryMax());
        vo.setExperienceRequirement(jobPost.getExperienceRequirement());
        vo.setEducationRequirement(jobPost.getEducationRequirement());
        vo.setDescription(jobPost.getDescription());
        vo.setRequiredSkills(jobPost.getRequiredSkills());
        vo.setStatus(jobPost.getStatus());
        vo.setUrgentFlag(jobPost.getUrgentFlag());
        vo.setCreateTime(jobPost.getCreateTime());
        vo.setUpdateTime(jobPost.getUpdateTime());
        vo.setApplied(application != null);
        vo.setApplicationId(application == null ? null : application.getId());
        vo.setApplicationStatus(application == null ? null : application.getStatus());
        return vo;
    }
}
