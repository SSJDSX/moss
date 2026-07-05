package com.fycs.smartrecruit.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.DepartmentDetailVO;
import com.fycs.smartrecruit.dto.DepartmentSaveReqDTO;
import com.fycs.smartrecruit.entity.HrDepartment;
import com.fycs.smartrecruit.mapper.HrDepartmentMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sys/department")
public class DepartmentController {

    @Autowired
    private HrDepartmentMapper hrDepartmentMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private DepartmentService departmentService;

    /**
     * @description Create a new resource.
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/create")
    public ResultDTO<HrDepartment> create(@RequestBody DepartmentSaveReqDTO req,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireSystemManagement(currentUserId, sysUserMapper);
        if (req == null || StrUtil.isBlank(req.getName())) {
            return ResultDTO.error("Department name cannot be empty.");
        }

        HrDepartment department = new HrDepartment();
        department.setParentId(req.getParentId() == null ? 0L : req.getParentId());
        department.setName(req.getName().trim());
        department.setDeptName(req.getName().trim());
        Long managerUserId = req.getManagerUserId() == null ? currentUserId : req.getManagerUserId();
        department.setManagerUserId(managerUserId);
        department.setLeaderId(managerUserId);
        department.setSortNo(req.getSortNo() == null ? 0 : req.getSortNo());
        hrDepartmentMapper.insert(department);
        return ResultDTO.success(department);
    }

    /**
     * @description Update an existing resource.
     * @param id resource id
     * @param req request payload
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/update/{id}")
    public ResultDTO<HrDepartment> update(@PathVariable("id") Long id,
                                          @RequestBody DepartmentSaveReqDTO req,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireSystemManagement(currentUserId, sysUserMapper);
        HrDepartment department = hrDepartmentMapper.selectById(id);
        if (department == null) {
            return ResultDTO.error("Department not found.");
        }
        if (req == null || StrUtil.isBlank(req.getName())) {
            return ResultDTO.error("Department name cannot be empty.");
        }

        Long parentId = req.getParentId() == null ? 0L : req.getParentId();
        if (id.equals(parentId)) {
            return ResultDTO.error("Department parent cannot be itself.");
        }

        department.setParentId(parentId);
        department.setName(req.getName().trim());
        department.setDeptName(req.getName().trim());
        Long managerUserId = req.getManagerUserId() == null ? currentUserId : req.getManagerUserId();
        department.setManagerUserId(managerUserId);
        department.setLeaderId(managerUserId);
        department.setSortNo(req.getSortNo() == null ? 0 : req.getSortNo());
        hrDepartmentMapper.updateById(department);
        return ResultDTO.success(department);
    }

    /**
     * @description Delete a resource.
     * @param id resource id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @PostMapping("/delete/{id}")
    public ResultDTO<Void> delete(@PathVariable("id") Long id,
                                  @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireSystemManagement(currentUserId, sysUserMapper);
        HrDepartment department = hrDepartmentMapper.selectById(id);
        if (department == null) {
            return ResultDTO.error("Department not found.");
        }

        LambdaQueryWrapper<HrDepartment> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(HrDepartment::getParentId, id);
        if (hrDepartmentMapper.selectCount(childWrapper) > 0) {
            return ResultDTO.error("Please delete child departments first.");
        }

        hrDepartmentMapper.deleteById(id);
        return ResultDTO.success();
    }

    /**
     * @description Query resource list.
     * @return wrapped API response
     */
    @GetMapping("/list")
    public ResultDTO<List<HrDepartment>> list() {
        LambdaQueryWrapper<HrDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(HrDepartment::getParentId)
                .orderByAsc(HrDepartment::getSortNo)
                .orderByAsc(HrDepartment::getId);
        return ResultDTO.success(hrDepartmentMapper.selectList(wrapper));
    }

    /**
     * @description Query department tree data.
     * @return wrapped API response
     */
    @GetMapping("/tree")
    public ResultDTO<JSONArray> tree() {
        LambdaQueryWrapper<HrDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(HrDepartment::getParentId)
                .orderByAsc(HrDepartment::getSortNo)
                .orderByAsc(HrDepartment::getId);
        List<HrDepartment> departments = hrDepartmentMapper.selectList(wrapper);
        return ResultDTO.success(buildTree(departments, 0L));
    }

    /**
     * @description Query department detail by id.
     * @param id department id
     * @param currentUserId current authenticated user id
     * @return wrapped API response
     */
    @GetMapping("/detail/{id}")
    public ResultDTO<DepartmentDetailVO> detail(@PathVariable("id") Long id,
                                                @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireSystemManagement(currentUserId, sysUserMapper);
        return ResultDTO.success(departmentService.detail(id));
    }

    private JSONArray buildTree(List<HrDepartment> departments, Long parentId) {
        JSONArray tree = new JSONArray();
        for (HrDepartment department : departments) {
            if (!parentId.equals(department.getParentId())) {
                continue;
            }

            JSONObject node = new JSONObject();
            node.set("id", department.getId());
            node.set("parentId", department.getParentId());
            node.set("name", department.getName());
            node.set("managerUserId", department.getManagerUserId());
            node.set("sortNo", department.getSortNo());
            node.set("children", buildTree(departments, department.getId()));
            tree.add(node);
        }
        return tree;
    }
}
