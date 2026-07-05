package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.TalentPoolDetailVO;
import com.fycs.smartrecruit.dto.TalentPoolBlacklistReqDTO;
import com.fycs.smartrecruit.dto.TalentPoolUpsertReqDTO;
import com.fycs.smartrecruit.entity.BizTalentPool;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.TalentPoolService;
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
@RequestMapping("/sys/talent")
public class TalentPoolController {

    @Autowired
    private TalentPoolService talentPoolService;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * @description Create or update a talent pool record.
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/upsert")
    public ResultDTO<BizTalentPool> upsert(@RequestBody TalentPoolUpsertReqDTO req,
                                           @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireTalentPoolAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(talentPoolService.upsert(req, currentUserId));
    }

    /**
     * @description Move a talent pool record to another status.
     * @param poolId talent pool id
     * @param status status filter
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/moveStatus/{poolId}")
    public ResultDTO<BizTalentPool> moveStatus(@PathVariable("poolId") Long poolId,
                                               @RequestParam("status") String status,
                                               @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireTalentPoolAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(talentPoolService.moveStatus(poolId, status));
    }

    /**
     * @description Move a talent pool record into blacklist status.
     * @param poolId talent pool id
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/blacklist/{poolId}")
    public ResultDTO<BizTalentPool> blacklist(@PathVariable("poolId") Long poolId,
                                              @RequestBody(required = false) TalentPoolBlacklistReqDTO req,
                                              @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireTalentPoolAccess(currentUserId, sysUserMapper);
        String reason = req == null ? "" : req.getReason();
        return ResultDTO.success(talentPoolService.blacklist(poolId, reason));
    }

    /**
     * @description Remove a talent pool record from blacklist status.
     * @param poolId talent pool id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/removeBlacklist/{poolId}")
    public ResultDTO<BizTalentPool> removeBlacklist(@PathVariable("poolId") Long poolId,
                                                    @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireTalentPoolAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(talentPoolService.removeBlacklist(poolId));
    }

    /**
     * @description Query resource detail.
     * @param poolId talent pool id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/detail/{poolId}")
    public ResultDTO<TalentPoolDetailVO> detail(@PathVariable("poolId") Long poolId,
                                                @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireTalentPoolAccess(currentUserId, sysUserMapper);
        return ResultDTO.success(talentPoolService.detail(poolId));
    }

    /**
     * @description Query resource list.
     * @param keyword keyword filter
     * @param poolStatus talent pool status filter
     * @param blacklistFlag blacklist flag
     * @param ownerUserId owner user id
     * @param pageNo requested page number
     * @param pageSize requested page size
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/list")
    public ResultDTO<JSONObject> list(@RequestParam(value = "keyword", required = false) String keyword,
                                      @RequestParam(value = "poolStatus", required = false) String poolStatus,
                                      @RequestParam(value = "blacklistFlag", required = false) Integer blacklistFlag,
                                      @RequestParam(value = "ownerUserId", required = false) Long ownerUserId,
                                      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                      @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireTalentPoolAccess(currentUserId, sysUserMapper);
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        return ResultDTO.success(talentPoolService.list(
                keyword,
                poolStatus,
                blacklistFlag,
                ownerUserId,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        ));
    }
}
