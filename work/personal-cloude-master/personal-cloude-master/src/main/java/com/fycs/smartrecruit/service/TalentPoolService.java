package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.common.RoleType;
import com.fycs.smartrecruit.common.TalentPoolStatus;
import com.fycs.smartrecruit.dto.TalentPoolDetailVO;
import com.fycs.smartrecruit.dto.TalentPoolUpsertReqDTO;
import com.fycs.smartrecruit.entity.BizTalentPool;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.BizTalentPoolMapper;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TalentPoolService {

    @Autowired
    private BizTalentPoolMapper bizTalentPoolMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private CvResumeMapper cvResumeMapper;

    @Transactional(rollbackFor = Exception.class)
    public BizTalentPool upsert(TalentPoolUpsertReqDTO req, Long currentUserId) {
        if (req == null || req.getCandidateUserId() == null) {
            throw badRequest("candidateUserId is required.");
        }
        SysUser candidate = sysUserMapper.selectById(req.getCandidateUserId());
        if (candidate == null) {
            throw notFound("Candidate user not found.");
        }
        if (!RoleType.isCandidate(candidate.getRoleType())) {
            throw badRequest("Target user is not candidate role.");
        }

        Long resumeId = validateResume(req.getResumeId(), req.getCandidateUserId());
        String status = StrUtil.isBlank(req.getPoolStatus()) ? TalentPoolStatus.ACTIVE : req.getPoolStatus().trim();
        if (!TalentPoolStatus.isValid(status)) {
            throw badRequest("Invalid talent pool status.");
        }

        LambdaQueryWrapper<BizTalentPool> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizTalentPool::getCandidateUserId, req.getCandidateUserId()).last("limit 1");
        BizTalentPool existing = bizTalentPoolMapper.selectOne(wrapper);
        if (existing == null) {
            BizTalentPool row = new BizTalentPool();
            row.setCandidateUserId(req.getCandidateUserId());
            row.setResumeId(resumeId);
            row.setOwnerUserId(req.getOwnerUserId() == null ? currentUserId : req.getOwnerUserId());
            row.setSource(StrUtil.blankToDefault(req.getSource(), "MANUAL").trim());
            row.setPoolStatus(status);
            row.setTags(StrUtil.blankToDefault(req.getTags(), "").trim());
            row.setBlacklistFlag(TalentPoolStatus.BLACKLISTED.equals(status) ? 1 : 0);
            row.setBlacklistReason("");
            row.setRemark(StrUtil.blankToDefault(req.getRemark(), "").trim());
            row.setLastContactTime(LocalDateTime.now());
            bizTalentPoolMapper.insert(row);
            return row;
        }

        existing.setResumeId(resumeId == null ? existing.getResumeId() : resumeId);
        existing.setOwnerUserId(req.getOwnerUserId() == null ? existing.getOwnerUserId() : req.getOwnerUserId());
        if (StrUtil.isNotBlank(req.getSource())) {
            existing.setSource(req.getSource().trim());
        }
        if (StrUtil.isNotBlank(req.getTags())) {
            existing.setTags(req.getTags().trim());
        }
        if (StrUtil.isNotBlank(req.getRemark())) {
            existing.setRemark(req.getRemark().trim());
        }
        if (!TalentPoolStatus.canMove(existing.getPoolStatus(), status)) {
            throw conflict("Invalid talent status transition: " + existing.getPoolStatus() + " -> " + status);
        }
        existing.setPoolStatus(status);
        existing.setBlacklistFlag(TalentPoolStatus.BLACKLISTED.equals(status) ? 1 : 0);
        if (!TalentPoolStatus.BLACKLISTED.equals(status)) {
            existing.setBlacklistReason("");
        }
        existing.setLastContactTime(LocalDateTime.now());
        bizTalentPoolMapper.updateById(existing);
        return existing;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizTalentPool moveStatus(Long poolId, String targetStatus) {
        BizTalentPool row = mustGet(poolId);
        String status = StrUtil.blankToDefault(targetStatus, "").trim();
        if (!TalentPoolStatus.isValid(status)) {
            throw badRequest("Invalid talent pool status.");
        }
        if (!TalentPoolStatus.canMove(row.getPoolStatus(), status)) {
            throw conflict("Invalid talent status transition: " + row.getPoolStatus() + " -> " + status);
        }
        row.setPoolStatus(status);
        row.setBlacklistFlag(TalentPoolStatus.BLACKLISTED.equals(status) ? 1 : 0);
        if (!TalentPoolStatus.BLACKLISTED.equals(status)) {
            row.setBlacklistReason("");
        }
        row.setLastContactTime(LocalDateTime.now());
        bizTalentPoolMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizTalentPool blacklist(Long poolId, String reason) {
        BizTalentPool row = mustGet(poolId);
        if (!TalentPoolStatus.canMove(row.getPoolStatus(), TalentPoolStatus.BLACKLISTED)
                && !TalentPoolStatus.BLACKLISTED.equals(row.getPoolStatus())) {
            throw conflict("Cannot blacklist from current status: " + row.getPoolStatus());
        }
        row.setPoolStatus(TalentPoolStatus.BLACKLISTED);
        row.setBlacklistFlag(1);
        row.setBlacklistReason(StrUtil.blankToDefault(reason, "").trim());
        row.setLastContactTime(LocalDateTime.now());
        bizTalentPoolMapper.updateById(row);
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizTalentPool removeBlacklist(Long poolId) {
        BizTalentPool row = mustGet(poolId);
        row.setPoolStatus(TalentPoolStatus.RESERVE);
        row.setBlacklistFlag(0);
        row.setBlacklistReason("");
        row.setLastContactTime(LocalDateTime.now());
        bizTalentPoolMapper.updateById(row);
        return row;
    }

    public TalentPoolDetailVO detail(Long poolId) {
        BizTalentPool row = mustGet(poolId);
        TalentPoolDetailVO detail = new TalentPoolDetailVO();
        detail.setId(row.getId());
        detail.setCandidateUserId(row.getCandidateUserId());
        detail.setResumeId(row.getResumeId());
        detail.setOwnerUserId(row.getOwnerUserId());
        detail.setSource(row.getSource());
        detail.setPoolStatus(row.getPoolStatus());
        detail.setTags(row.getTags());
        detail.setLastContactTime(row.getLastContactTime());
        detail.setBlacklistFlag(row.getBlacklistFlag());
        detail.setBlacklistReason(row.getBlacklistReason());
        detail.setRemark(row.getRemark());
        detail.setCreateTime(row.getCreateTime());
        detail.setUpdateTime(row.getUpdateTime());

        SysUser candidate = row.getCandidateUserId() == null ? null : sysUserMapper.selectById(row.getCandidateUserId());
        if (candidate != null) {
            detail.setCandidateUsername(candidate.getUsername());
            detail.setCandidatePhone(candidate.getPhone());
            detail.setCandidateEmail(candidate.getEmail());
        }

        SysUser owner = row.getOwnerUserId() == null ? null : sysUserMapper.selectById(row.getOwnerUserId());
        if (owner != null) {
            detail.setOwnerUsername(owner.getUsername());
            detail.setOwnerPhone(owner.getPhone());
            detail.setOwnerEmail(owner.getEmail());
        }

        CvResume resume = row.getResumeId() == null ? null : cvResumeMapper.selectById(row.getResumeId());
        if (resume != null) {
            detail.setResumeOriginalFileUrl(resume.getOriginalFileUrl());
            detail.setResumeCoreSkills(resume.getCoreSkills());
            detail.setResumeAiParsedJson(resume.getAiParsedJson());
            detail.setResumeUpdateTime(resume.getUpdateTime());
            JSONObject parsed = parseResumeJson(resume.getAiParsedJson());
            detail.setResumeParsedName(parsed.getStr("name", ""));
            detail.setResumeParsedPhone(parsed.getStr("phone", ""));
            detail.setResumeParsedEducation(parsed.getStr("education", ""));
            detail.setResumeParsedRecentCompany(parsed.getStr("recentCompany", ""));
        }
        return detail;
    }

    public JSONObject list(String keyword, String poolStatus, Integer blacklistFlag, Long ownerUserId, Integer pageNo,
                           Integer pageSize, int offset) {
        LambdaQueryWrapper<BizTalentPool> countWrapper = buildFilter(keyword, poolStatus, blacklistFlag, ownerUserId);
        Long total = bizTalentPoolMapper.selectCount(countWrapper);

        List<BizTalentPool> rows = List.of();
        if (total != null && total > 0) {
            LambdaQueryWrapper<BizTalentPool> pageWrapper = buildFilter(keyword, poolStatus, blacklistFlag, ownerUserId);
            pageWrapper.orderByDesc(BizTalentPool::getUpdateTime)
                    .orderByDesc(BizTalentPool::getId)
                    .last("limit " + offset + "," + pageSize);
            rows = bizTalentPoolMapper.selectList(pageWrapper);
        }

        JSONObject result = new JSONObject();
        result.set("total", total == null ? 0 : total);
        result.set("pageNo", pageNo);
        result.set("pageSize", pageSize);
        result.set("records", rows);
        return result;
    }

    private LambdaQueryWrapper<BizTalentPool> buildFilter(String keyword, String poolStatus, Integer blacklistFlag,
                                                          Long ownerUserId) {
        LambdaQueryWrapper<BizTalentPool> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(poolStatus)) {
            String status = poolStatus.trim();
            if (!TalentPoolStatus.isValid(status)) {
                throw badRequest("Invalid talent pool status.");
            }
            wrapper.eq(BizTalentPool::getPoolStatus, status);
        }
        if (blacklistFlag != null) {
            wrapper.eq(BizTalentPool::getBlacklistFlag, blacklistFlag == 1 ? 1 : 0);
        }
        if (ownerUserId != null) {
            wrapper.eq(BizTalentPool::getOwnerUserId, ownerUserId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(BizTalentPool::getTags, kw)
                    .or().like(BizTalentPool::getRemark, kw)
                    .or().like(BizTalentPool::getBlacklistReason, kw));
        }
        return wrapper;
    }

    private Long validateResume(Long resumeId, Long candidateUserId) {
        if (resumeId == null) {
            return null;
        }
        CvResume resume = cvResumeMapper.selectById(resumeId);
        if (resume == null) {
            throw notFound("Resume not found.");
        }
        if (!candidateUserId.equals(resume.getUserId())) {
            throw forbidden("Resume does not belong to candidate.");
        }
        return resumeId;
    }

    private BizTalentPool mustGet(Long poolId) {
        if (poolId == null) {
            throw badRequest("poolId is required.");
        }
        BizTalentPool row = bizTalentPoolMapper.selectById(poolId);
        if (row == null) {
            throw notFound("Talent pool record not found.");
        }
        return row;
    }

    private JSONObject parseResumeJson(String aiParsedJson) {
        if (StrUtil.isBlank(aiParsedJson)) {
            return new JSONObject();
        }
        try {
            return JSONUtil.parseObj(aiParsedJson);
        } catch (Exception ignored) {
            return new JSONObject();
        }
    }

    private BizException badRequest(String message) {
        return new BizException(ApiErrorCode.BAD_REQUEST, message);
    }

    private BizException forbidden(String message) {
        return new BizException(ApiErrorCode.FORBIDDEN, message);
    }

    private BizException notFound(String message) {
        return new BizException(ApiErrorCode.NOT_FOUND, message);
    }

    private BizException conflict(String message) {
        return new BizException(ApiErrorCode.CONFLICT, message);
    }
}
