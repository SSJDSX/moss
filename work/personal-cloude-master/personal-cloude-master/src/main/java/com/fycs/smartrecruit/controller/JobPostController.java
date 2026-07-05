package com.fycs.smartrecruit.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.common.JobPostStatus;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.JobDetailVO;
import com.fycs.smartrecruit.dto.JobPostSaveReqDTO;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.JobQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sys/job")
public class JobPostController {

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private JobQueryService jobQueryService;

    /**
     * @description Create a new job post.
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/create")
    public ResultDTO<JobPost> createJob(@RequestBody JobPostSaveReqDTO req,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireJobManagement(currentUserId, sysUserMapper);
        if (req == null || StrUtil.isBlank(req.getTitle())) {
            return ResultDTO.error("Job title cannot be empty.");
        }
        if (StrUtil.isNotBlank(req.getStatus()) && !JobPostStatus.isValid(req.getStatus())) {
            return ResultDTO.error("Invalid job post status.");
        }

        JobPost jobPost = new JobPost();
        applyJobFields(jobPost, req);
        jobPostMapper.insert(jobPost);
        return ResultDTO.success(jobPost);
    }

    /**
     * @description Update an existing job post.
     * @param id resource id
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/update/{id}")
    public ResultDTO<JobPost> updateJob(@PathVariable("id") Long id,
                                        @RequestBody JobPostSaveReqDTO req,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireJobManagement(currentUserId, sysUserMapper);
        JobPost existing = jobPostMapper.selectById(id);
        if (existing == null) {
            return ResultDTO.error("Job post not found.");
        }
        if (req == null || StrUtil.isBlank(req.getTitle())) {
            return ResultDTO.error("Job title cannot be empty.");
        }
        if (StrUtil.isNotBlank(req.getStatus()) && !JobPostStatus.isValid(req.getStatus())) {
            return ResultDTO.error("Invalid job post status.");
        }

        applyJobFields(existing, req);
        jobPostMapper.updateById(existing);
        return ResultDTO.success(existing);
    }

    /**
     * @description Delete a job post.
     * @param id resource id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/delete/{id}")
    public ResultDTO<Void> deleteJob(@PathVariable("id") Long id,
                                     @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireJobManagement(currentUserId, sysUserMapper);
        JobPost existing = jobPostMapper.selectById(id);
        if (existing == null) {
            return ResultDTO.error("Job post not found.");
        }
        jobPostMapper.deleteById(id);
        return ResultDTO.success();
    }

    /**
     * @description Query resource detail.
     * @param id resource id
     * @return wrapped API response
     */
    @GetMapping("/detail/{id}")
    public ResultDTO<JobDetailVO> detail(@PathVariable("id") Long id) {
        if (id == null || id <= 0) {
            throw new BizException(ApiErrorCode.BAD_REQUEST, "Job post id is required.");
        }
        JobPost jobPost = jobPostMapper.selectById(id);
        if (jobPost == null) {
            throw new BizException(ApiErrorCode.NOT_FOUND, "Job post not found with ID: " + id);
        }
        return ResultDTO.success(JobDetailVO.from(jobPost));
    }

    /**
     * @description Query resource list.
     * @param keyword keyword filter
     * @param status status filter
     * @param urgentOnly urgent-only flag
     * @param pageNo requested page number
     * @param pageSize requested page size
     * @return wrapped API response
     */
    @GetMapping("/list")
    public ResultDTO<JSONObject> list(@RequestParam(value = "keyword", required = false) String keyword,
                                      @RequestParam(value = "status", required = false) String status,
                                      @RequestParam(value = "urgentOnly", required = false) Integer urgentOnly,
                                      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(jobQueryService.list(
                keyword,
                status,
                urgentOnly,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }

    /**
     * @description Change the status of a job post.
     * @param id resource id
     * @param status status filter
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/changeStatus/{id}")
    public ResultDTO<JobPost> changeStatus(@PathVariable("id") Long id,
                                           @RequestParam("status") String status,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireJobManagement(currentUserId, sysUserMapper);
        JobPost jobPost = jobPostMapper.selectById(id);
        if (jobPost == null) {
            return ResultDTO.error("Job post not found.");
        }
        if (!JobPostStatus.isValid(status)) {
            return ResultDTO.error("Invalid job post status.");
        }
        jobPost.setStatus(status);
        jobPostMapper.updateById(jobPost);
        return ResultDTO.success(jobPost);
    }

    /**
     * @description Mark or unmark a job post as urgent.
     * @param id resource id
     * @param urgent urgent flag
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/markUrgent/{id}")
    public ResultDTO<JobPost> markUrgent(@PathVariable("id") Long id,
                                         @RequestParam(value = "urgent", defaultValue = "1") Integer urgent,
                                         @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireJobManagement(currentUserId, sysUserMapper);
        JobPost jobPost = jobPostMapper.selectById(id);
        if (jobPost == null) {
            return ResultDTO.error("Job post not found.");
        }
        jobPost.setUrgentFlag(urgent != null && urgent == 1 ? 1 : 0);
        jobPostMapper.updateById(jobPost);
        return ResultDTO.success(jobPost);
    }

    /**
     * @description Query top matched resumes for a job post.
     * @param jobPostId job post id
     * @param limit maximum number of items to return
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/matchTop/{jobPostId}")
    public ResultDTO<JSONArray> matchTop(@PathVariable("jobPostId") Long jobPostId,
                                         @RequestParam(value = "limit", defaultValue = "20") Integer limit,
                                         @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireJobManagement(currentUserId, sysUserMapper);
        JobPost jobPost = jobPostMapper.selectById(jobPostId);
        if (jobPost == null) {
            return ResultDTO.error("Job post not found.");
        }

        int safeLimit = PageRequestUtil.normalizeLimit(limit, 20, 100);
        JSONArray result = jobQueryService.matchTop(jobPostId, safeLimit);
        return ResultDTO.success(result);
    }

    private void applyJobFields(JobPost jobPost, JobPostSaveReqDTO req) {
        jobPost.setTitle(req.getTitle().trim());
        jobPost.setCompanyName(StrUtil.blankToDefault(req.getCompanyName(), inferCompanyName(req.getTitle(), req.getJobCategory())).trim());
        jobPost.setCity(StrUtil.blankToDefault(req.getCity(), inferCity(req.getTitle(), req.getJobCategory())).trim());
        jobPost.setJobCategory(StrUtil.blankToDefault(req.getJobCategory(), inferCategory(req.getTitle(), req.getRequiredSkills())).trim());
        jobPost.setSalaryMin(req.getSalaryMin() != null ? req.getSalaryMin() : inferSalaryMin(req.getJobCategory(), req.getTitle()));
        jobPost.setSalaryMax(req.getSalaryMax() != null ? req.getSalaryMax() : inferSalaryMax(req.getJobCategory(), req.getTitle()));
        jobPost.setExperienceRequirement(StrUtil.blankToDefault(req.getExperienceRequirement(), inferExperience(req.getTitle(), req.getJobCategory())).trim());
        jobPost.setEducationRequirement(StrUtil.blankToDefault(req.getEducationRequirement(), inferEducation(req.getJobCategory(), req.getTitle())).trim());
        jobPost.setDescription(StrUtil.blankToDefault(req.getDescription(), "").trim());
        jobPost.setRequiredSkills(StrUtil.blankToDefault(req.getRequiredSkills(), "").trim());
        String status = JobPostStatus.isValid(req.getStatus()) ? req.getStatus() : StrUtil.blankToDefault(jobPost.getStatus(), JobPostStatus.OPEN);
        jobPost.setStatus(status);
        jobPost.setUrgentFlag(req.getUrgentFlag() != null && req.getUrgentFlag() == 1 ? 1 : 0);
    }

    private String inferCompanyName(String title, String category) {
        String text = (StrUtil.blankToDefault(title, "") + " " + StrUtil.blankToDefault(category, "")).toLowerCase();
        if (text.contains("ai") || text.contains("算法")) {
            return "深链智能科技";
        }
        if (text.contains("物流") || text.contains("供应链")) {
            return "云枢供应链科技";
        }
        if (text.contains("前端") || text.contains("产品")) {
            return "橙聘数字科技";
        }
        return "智聘云科技";
    }

    private String inferCity(String title, String category) {
        String text = (StrUtil.blankToDefault(title, "") + " " + StrUtil.blankToDefault(category, "")).toLowerCase();
        if (text.contains("物流") || text.contains("供应链")) {
            return "深圳";
        }
        if (text.contains("数据")) {
            return "杭州";
        }
        if (text.contains("ai") || text.contains("算法")) {
            return "北京";
        }
        return "上海";
    }

    private String inferCategory(String title, String requiredSkills) {
        String text = (StrUtil.blankToDefault(title, "") + " " + StrUtil.blankToDefault(requiredSkills, "")).toLowerCase();
        if (text.contains("frontend") || text.contains("vue") || text.contains("react") || text.contains("前端")) {
            return "前端开发";
        }
        if (text.contains("ai") || text.contains("nlp") || text.contains("算法")) {
            return "AI工程";
        }
        if (text.contains("数据")) {
            return "数据分析";
        }
        if (text.contains("产品")) {
            return "产品经理";
        }
        if (text.contains("运维") || text.contains("sre") || text.contains("可靠性")) {
            return "运维/测试";
        }
        return "后端开发";
    }

    private String inferExperience(String title, String category) {
        String text = (StrUtil.blankToDefault(title, "") + " " + StrUtil.blankToDefault(category, "")).toLowerCase();
        if (text.contains("经理") || text.contains("负责人")) {
            return "3-5年";
        }
        if (text.contains("ai") || text.contains("算法")) {
            return "1-3年";
        }
        return "经验不限";
    }

    private String inferEducation(String category, String title) {
        String text = (StrUtil.blankToDefault(category, "") + " " + StrUtil.blankToDefault(title, "")).toLowerCase();
        if (text.contains("ai") || text.contains("算法") || text.contains("数据")) {
            return "本科及以上";
        }
        return "大专及以上";
    }

    private Integer inferSalaryMin(String category, String title) {
        String text = (StrUtil.blankToDefault(category, "") + " " + StrUtil.blankToDefault(title, "")).toLowerCase();
        if (text.contains("经理")) {
            return 25000;
        }
        if (text.contains("ai") || text.contains("算法")) {
            return 22000;
        }
        if (text.contains("前端")) {
            return 16000;
        }
        if (text.contains("数据")) {
            return 18000;
        }
        return 14000;
    }

    private Integer inferSalaryMax(String category, String title) {
        String text = (StrUtil.blankToDefault(category, "") + " " + StrUtil.blankToDefault(title, "")).toLowerCase();
        if (text.contains("经理")) {
            return 38000;
        }
        if (text.contains("ai") || text.contains("算法")) {
            return 36000;
        }
        if (text.contains("前端")) {
            return 26000;
        }
        if (text.contains("数据")) {
            return 30000;
        }
        return 24000;
    }
}
