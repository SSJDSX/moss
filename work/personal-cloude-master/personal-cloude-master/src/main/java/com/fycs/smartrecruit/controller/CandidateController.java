package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.dto.JobDetailVO;
import com.fycs.smartrecruit.common.JobPostStatus;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.CandidateJobSearchReqDTO;
import com.fycs.smartrecruit.dto.CandidateQuickApplyReqDTO;
import com.fycs.smartrecruit.entity.BizApplication;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.service.ApplicationFlowService;
import com.fycs.smartrecruit.service.CandidateQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sys/candidate")
public class CandidateController {

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private ApplicationFlowService applicationFlowService;

    @Autowired
    private CandidateQueryService candidateQueryService;

    /**
     * @description Query the candidate job list.
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/jobs")
    public ResultDTO<JSONObject> jobs(@ModelAttribute CandidateJobSearchReqDTO req,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(req.getPageNo(), req.getPageSize());
        return ResultDTO.success(candidateQueryService.jobs(req, page.pageNo(), page.pageSize(), currentUserId));
    }

    /**
     * @description Query candidate-visible job detail.
     * @param jobPostId job post id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/jobDetail/{jobPostId}")
    public ResultDTO<JobDetailVO> jobDetail(@PathVariable("jobPostId") Long jobPostId,
                                            @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(candidateQueryService.jobDetail(jobPostId, currentUserId));
    }

    /**
     * @description Query AI recommended jobs for the current candidate.
     * @param limit maximum number of items to return
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/recommendJobs")
    public ResultDTO<JSONObject> recommendJobs(@RequestParam(value = "limit", defaultValue = "10") Integer limit,
                                               @RequestAttribute("currentUserId") Long currentUserId) {
        int safeLimit = PageRequestUtil.normalizeLimit(limit, 10, 20);
        JSONObject data = candidateQueryService.recommendJobs(currentUserId, safeLimit);
        if (data == null) {
            return ResultDTO.error("No available resume. Please upload and parse a resume first.");
        }
        return ResultDTO.success(data);
    }

    /**
     * @description Submit a quick application for a job.
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/quickApply")
    public ResultDTO<BizApplication> quickApply(@RequestBody CandidateQuickApplyReqDTO req,
                                                @RequestAttribute("currentUserId") Long currentUserId) {
        if (req == null || req.getJobPostId() == null) {
            return ResultDTO.error("jobPostId is required.");
        }
        JobPost jobPost = jobPostMapper.selectById(req.getJobPostId());
        if (jobPost == null) {
            return ResultDTO.error("Job post not found.");
        }
        if (!JobPostStatus.isOpen(jobPost.getStatus())) {
            return ResultDTO.error("Job post is not open for application.");
        }

        CvResume resume = req.getResumeId() == null
                ? applicationFlowService.resolveLatestResume(currentUserId)
                : null;
        Long resumeId = req.getResumeId() == null ? (resume == null ? null : resume.getId()) : req.getResumeId();
        if (resumeId == null) {
            return ResultDTO.error("No available resume. Please upload and parse a resume first.");
        }
        BizApplication application = applicationFlowService.submitApplication(
                currentUserId,
                resumeId,
                req.getJobPostId(),
                "Candidate quick apply"
        );

        return ResultDTO.success(application);
    }

}
