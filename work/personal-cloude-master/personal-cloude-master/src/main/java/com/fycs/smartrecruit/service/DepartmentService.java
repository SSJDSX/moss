package com.fycs.smartrecruit.service;

import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.dto.DepartmentDetailVO;
import com.fycs.smartrecruit.entity.HrDepartment;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.HrDepartmentMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DepartmentService {

    @Autowired
    private HrDepartmentMapper hrDepartmentMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    public DepartmentDetailVO detail(Long id) {
        if (id == null) {
            throw new BizException(ApiErrorCode.BAD_REQUEST, "Department id is required.");
        }
        HrDepartment department = hrDepartmentMapper.selectById(id);
        if (department == null) {
            throw new BizException(ApiErrorCode.NOT_FOUND, "Department not found.");
        }

        DepartmentDetailVO detail = new DepartmentDetailVO();
        detail.setId(department.getId());
        detail.setParentId(department.getParentId());
        detail.setName(department.getName());
        detail.setDeptName(department.getDeptName());
        detail.setManagerUserId(department.getManagerUserId());
        detail.setLeaderId(department.getLeaderId());
        detail.setSortNo(department.getSortNo());
        detail.setCreateTime(department.getCreateTime());
        detail.setUpdateTime(department.getUpdateTime());

        HrDepartment parent = department.getParentId() == null ? null : hrDepartmentMapper.selectById(department.getParentId());
        if (parent != null) {
            detail.setParentName(parent.getName());
        }

        SysUser manager = department.getManagerUserId() == null ? null : sysUserMapper.selectById(department.getManagerUserId());
        if (manager != null) {
            detail.setManagerUsername(manager.getUsername());
            detail.setManagerPhone(manager.getPhone());
            detail.setManagerEmail(manager.getEmail());
        }

        SysUser leader = department.getLeaderId() == null ? null : sysUserMapper.selectById(department.getLeaderId());
        if (leader != null) {
            detail.setLeaderUsername(leader.getUsername());
            detail.setLeaderPhone(leader.getPhone());
            detail.setLeaderEmail(leader.getEmail());
        }

        return detail;
    }
}
