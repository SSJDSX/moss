package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.InterviewEvaluateReqDTO;
import com.fycs.smartrecruit.dto.InterviewScheduleConfirmReqDTO;
import com.fycs.smartrecruit.dto.InterviewScheduleCreateReqDTO;
import com.fycs.smartrecruit.dto.InterviewScheduleNotifyReqDTO;
import com.fycs.smartrecruit.dto.InterviewScheduleUpdateReqDTO;
import com.fycs.smartrecruit.entity.BizInterviewSchedule;
import com.fycs.smartrecruit.entity.InterviewEvaluation;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.InterviewScheduleService;
import com.fycs.smartrecruit.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sys/interview")
public class InterviewController {

    @Value("${ai.deepseek.api-key}")
    private String deepSeekApiKey;

    @Value("${ai.deepseek.api-url}")
    private String deepSeekApiUrl;

    @Autowired
    private InterviewService interviewService;

    @Autowired
    private InterviewScheduleService interviewScheduleService;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * @description Submit an interview evaluation.
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/evaluate")
    public ResultDTO<InterviewEvaluation> evaluate(@RequestBody InterviewEvaluateReqDTO req,
                                                   @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewWorkspaceAccess(currentUserId, sysUserMapper);
        if (req == null || req.getApplicationId() == null) {
            return ResultDTO.error("applicationId is required.");
        }
        if (!isValidScore(req.getTechnicalScore())
                || !isValidScore(req.getCommunicationScore())
                || !isValidScore(req.getPotentialScore())) {
            return ResultDTO.error("Scores must be integers between 0 and 100.");
        }

        InterviewEvaluation evaluation = interviewService.evaluate(req, currentUserId, deepSeekApiKey, deepSeekApiUrl);
        return ResultDTO.success(evaluation);
    }

    /**
     * @description Query resource detail.
     * @param applicationId application id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/detail/{applicationId}")
    public ResultDTO<JSONObject> detail(@PathVariable("applicationId") Long applicationId,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewWorkspaceAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(interviewService.detail(applicationId));
    }

    /**
     * @description Query resource list.
     * @param applicationId application id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/list")
    public ResultDTO<JSONArray> list(@RequestParam("applicationId") Long applicationId,
                                     @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewWorkspaceAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(interviewService.list(applicationId));
    }

    private boolean isValidScore(Integer score) {
        return score != null && score >= 0 && score <= 100;
    }

    /**
     * @description Create an interview schedule.
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/schedule/create")
    public ResultDTO<BizInterviewSchedule> createSchedule(@RequestBody InterviewScheduleCreateReqDTO req,
                                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewSchedulingAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(interviewScheduleService.create(req, currentUserId));
    }

    /**
     * @description Update an interview schedule.
     * @param scheduleId interview schedule id
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/schedule/update/{scheduleId}")
    public ResultDTO<BizInterviewSchedule> updateSchedule(@PathVariable("scheduleId") Long scheduleId,
                                                          @RequestBody InterviewScheduleUpdateReqDTO req,
                                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewSchedulingAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(interviewScheduleService.update(scheduleId, req));
    }

    /**
     * @description Cancel an interview schedule.
     * @param scheduleId interview schedule id
     * @param reason reason text
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/schedule/cancel/{scheduleId}")
    public ResultDTO<BizInterviewSchedule> cancelSchedule(@PathVariable("scheduleId") Long scheduleId,
                                                          @RequestParam(value = "reason", required = false) String reason,
                                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewSchedulingAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(interviewScheduleService.cancel(scheduleId, reason));
    }

    /**
     * @description Confirm or reject an interview schedule.
     * @param scheduleId interview schedule id
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/schedule/confirm/{scheduleId}")
    public ResultDTO<BizInterviewSchedule> confirmSchedule(@PathVariable("scheduleId") Long scheduleId,
                                                           @RequestBody InterviewScheduleConfirmReqDTO req,
                                                           @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(interviewScheduleService.confirm(scheduleId, currentUserId, req));
    }

    /**
     * @description Mark an interview schedule as completed.
     * @param scheduleId interview schedule id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/schedule/complete/{scheduleId}")
    public ResultDTO<BizInterviewSchedule> completeSchedule(@PathVariable("scheduleId") Long scheduleId,
                                                            @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewWorkspaceAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(interviewScheduleService.markComplete(scheduleId));
    }

    /**
     * @description Mark an interview schedule as notified.
     * @param scheduleId interview schedule id
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/schedule/notify/{scheduleId}")
    public ResultDTO<BizInterviewSchedule> markNotify(@PathVariable("scheduleId") Long scheduleId,
                                                      @RequestBody InterviewScheduleNotifyReqDTO req,
                                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewSchedulingAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(interviewScheduleService.markNotify(scheduleId, req));
    }

    /**
     * @description Query interview schedule detail.
     * @param scheduleId interview schedule id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/schedule/detail/{scheduleId}")
    public ResultDTO<BizInterviewSchedule> scheduleDetail(@PathVariable("scheduleId") Long scheduleId,
                                                          @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(interviewScheduleService.detail(scheduleId, currentUserId));
    }

    /**
     * @description Query the current user's interview schedule list.
     * @param status status filter
     * @param pageNo requested page number
     * @param pageSize requested page size
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/schedule/myList")
    public ResultDTO<JSONObject> scheduleMyList(@RequestParam(value = "status", required = false) String status,
                                                @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                @RequestAttribute("currentUserId") Long currentUserId) {
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(interviewScheduleService.myList(
                currentUserId,
                status,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }

    /**
     * @description Query interview schedule list.
     * @param applicationId application id
     * @param candidateUserId candidate user id
     * @param interviewerUserId interviewer user id
     * @param status status filter
     * @param pageNo requested page number
     * @param pageSize requested page size
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/schedule/list")
    public ResultDTO<JSONObject> scheduleList(@RequestParam(value = "applicationId", required = false) Long applicationId,
                                              @RequestParam(value = "candidateUserId", required = false) Long candidateUserId,
                                              @RequestParam(value = "interviewerUserId", required = false) Long interviewerUserId,
                                              @RequestParam(value = "status", required = false) String status,
                                              @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                              @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                              @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewWorkspaceAccess(currentUserId, sysUserMapper);
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(interviewScheduleService.listForHr(
                applicationId,
                candidateUserId,
                interviewerUserId,
                status,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }

    /**
     * @description Query upcoming interview reminders.
     * @param hours hour window for reminder lookup
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/schedule/remindUpcoming")
    public ResultDTO<JSONObject> remindUpcoming(@RequestParam(value = "hours", required = false) Integer hours,
                                                @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewSchedulingAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(interviewScheduleService.remindUpcoming(hours));
    }

    /**
     * @description Query pending interview confirmation reminders.
     * @param hours hour window for reminder lookup
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/schedule/remindPendingConfirm")
    public ResultDTO<JSONObject> remindPendingConfirm(@RequestParam(value = "hours", required = false) Integer hours,
                                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireInterviewSchedulingAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(interviewScheduleService.remindPendingConfirm(hours));
    }

    /**
     * @description Export an interview schedule calendar payload.
     * @param scheduleId interview schedule id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/schedule/calendar/{scheduleId}")
    public ResultDTO<JSONObject> exportCalendar(@PathVariable("scheduleId") Long scheduleId,
                                                @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(interviewScheduleService.exportCalendar(scheduleId, currentUserId));
    }
}
