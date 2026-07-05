package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.HcRequestCreateReqDTO;
import com.fycs.smartrecruit.dto.HcRequestRejectReqDTO;
import com.fycs.smartrecruit.dto.HcRequestUpdateReqDTO;
import com.fycs.smartrecruit.entity.BizHcRequest;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.HcRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sys/hc")
public class HcRequestController {

    @Autowired
    private HcRequestService hcRequestService;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * @description Create a new resource.
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/create")
    public ResultDTO<BizHcRequest> create(@RequestBody HcRequestCreateReqDTO req,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHcCreateAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(hcRequestService.create(req, currentUserId));
    }

    /**
     * @description Update an existing resource.
     * @param requestId HC request id
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/update/{requestId}")
    public ResultDTO<BizHcRequest> update(@PathVariable("requestId") Long requestId,
                                          @RequestBody HcRequestUpdateReqDTO req,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHcCreateAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(hcRequestService.update(requestId, req, currentUserId));
    }

    /**
     * @description Submit the resource to the next workflow step.
     * @param requestId HC request id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/submit/{requestId}")
    public ResultDTO<BizHcRequest> submit(@PathVariable("requestId") Long requestId,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHcCreateAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(hcRequestService.submit(requestId, currentUserId));
    }

    /**
     * @description Approve the current resource.
     * @param requestId HC request id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/approve/{requestId}")
    public ResultDTO<BizHcRequest> approve(@PathVariable("requestId") Long requestId,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHcApprovalAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(hcRequestService.approve(requestId, currentUserId));
    }

    /**
     * @description Reject the current resource.
     * @param requestId HC request id
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/reject/{requestId}")
    public ResultDTO<BizHcRequest> reject(@PathVariable("requestId") Long requestId,
                                          @RequestBody(required = false) HcRequestRejectReqDTO req,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHcApprovalAccess(currentUserId, sysUserMapper);
        String reason = req == null ? "" : req.getReason();
        return ResultDTO.success(hcRequestService.reject(requestId, currentUserId, reason));
    }

    /**
     * @description Cancel the current resource.
     * @param requestId HC request id
     * @param reason reason text
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/cancel/{requestId}")
    public ResultDTO<BizHcRequest> cancel(@PathVariable("requestId") Long requestId,
                                          @RequestParam(value = "reason", required = false) String reason,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHcCreateAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(hcRequestService.cancel(requestId, currentUserId, reason));
    }

    /**
     * @description Query resource detail.
     * @param requestId HC request id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/detail/{requestId}")
    public ResultDTO<BizHcRequest> detail(@PathVariable("requestId") Long requestId,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHcApprovalAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(hcRequestService.detail(requestId));
    }

    /**
     * @description Query the current user's paged list.
     * @param status status filter
     * @param pageNo requested page number
     * @param pageSize requested page size
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/myList")
    public ResultDTO<JSONObject> myList(@RequestParam(value = "status", required = false) String status,
                                        @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                        @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHcCreateAccess(currentUserId, sysUserMapper);
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(hcRequestService.myList(
                currentUserId,
                status,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }

    /**
     * @description Query resource list.
     * @param requesterUserId requester user id
     * @param approverUserId a pp ro ve ru se ri d
     * @param deptId d ep ti d
     * @param status status filter
     * @param pageNo requested page number
     * @param pageSize requested page size
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/list")
    public ResultDTO<JSONObject> list(@RequestParam(value = "requesterUserId", required = false) Long requesterUserId,
                                      @RequestParam(value = "approverUserId", required = false) Long approverUserId,
                                      @RequestParam(value = "deptId", required = false) Long deptId,
                                      @RequestParam(value = "status", required = false) String status,
                                      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHcApprovalAccess(currentUserId, sysUserMapper);
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(hcRequestService.list(
                requesterUserId,
                approverUserId,
                deptId,
                status,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }
}
