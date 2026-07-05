package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class JobPostSaveReqDTO {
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
}
