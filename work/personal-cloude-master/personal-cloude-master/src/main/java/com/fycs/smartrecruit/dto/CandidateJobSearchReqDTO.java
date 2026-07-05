package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class CandidateJobSearchReqDTO {
    private String keyword;
    private String city;
    private Integer salaryMin;
    private Integer salaryMax;
    private String jobCategory;
    private String skillKeyword;
    private String experienceRequirement;
    private Integer pageNo = 1;
    private Integer pageSize = 10;
}
