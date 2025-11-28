package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.SysDept;
import com.smartparkassetmanagementsystem.mapper.SysDeptMapper;
import com.smartparkassetmanagementsystem.service.DeptService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 部门管理服务实现
 */
@Service
public class DeptServiceImpl implements DeptService {

    private final SysDeptMapper deptMapper;

    public DeptServiceImpl(SysDeptMapper deptMapper) {
        this.deptMapper = deptMapper;
    }

    @Override
    public List<SysDept> getDeptTree() {
        List<SysDept> deptList = queryAllDepts();
        return buildDeptTree(deptList);
    }

    @Override
    public List<SysDept> getDeptList() {
        return queryAllDepts();
    }

    @Override
    public SysDept getDeptById(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException(404, "部门不存在");
        }
        return dept;
    }

    @Override
    @Transactional
    public void addDept(SysDept dept) {
        if (dept == null) {
            throw new BusinessException(400, "部门信息不能为空");
        }
        validateDept(dept);

        if (dept.getParentId() == null) {
            dept.setParentId(0L);
        }
        if (dept.getStatus() == null) {
            dept.setStatus(1);
        }
        if (dept.getOrderNum() == null) {
            dept.setOrderNum(0);
        }

        dept.setCreateTime(LocalDateTime.now());
        dept.setUpdateTime(LocalDateTime.now());
        deptMapper.insert(dept);
    }

    @Override
    @Transactional
    public void updateDept(SysDept dept) {
        if (dept == null || dept.getId() == null) {
            throw new BusinessException(400, "部门ID不能为空");
        }
        SysDept dbDept = deptMapper.selectById(dept.getId());
        if (dbDept == null) {
            throw new BusinessException(404, "部门不存在");
        }

        validateDept(dept);

        if (Objects.equals(dept.getId(), dept.getParentId())) {
            throw new BusinessException(400, "父部门不能为自身");
        }

        dept.setUpdateTime(LocalDateTime.now());
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional
    public void deleteDept(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException(404, "部门不存在");
        }

        List<SysDept> deptList = queryAllDepts();
        List<Long> idsToDelete = collectDeptIds(id, deptList);

        for (Long deleteId : idsToDelete) {
            deptMapper.deleteById(deleteId);
        }
    }

    private List<SysDept> queryAllDepts() {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysDept::getOrderNum)
               .orderByAsc(SysDept::getId);
        return deptMapper.selectList(wrapper);
    }

    private List<SysDept> buildDeptTree(List<SysDept> deptList) {
        if (deptList == null || deptList.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, SysDept> deptMap = new HashMap<>();
        for (SysDept dept : deptList) {
            dept.setChildren(new ArrayList<>());
            deptMap.put(dept.getId(), dept);
        }

        List<SysDept> rootList = new ArrayList<>();
        for (SysDept dept : deptList) {
            Long parentId = dept.getParentId() == null ? 0L : dept.getParentId();
            if (parentId == 0) {
                rootList.add(dept);
            } else {
                SysDept parent = deptMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(dept);
                } else {
                    rootList.add(dept);
                }
            }
        }

        rootList.forEach(this::sortChildrenRecursively);
        rootList.sort(this::compareDept);
        return rootList;
    }

    private void sortChildrenRecursively(SysDept dept) {
        if (dept.getChildren() != null && !dept.getChildren().isEmpty()) {
            dept.getChildren().sort(this::compareDept);
            dept.getChildren().forEach(this::sortChildrenRecursively);
        }
    }

    private int compareDept(SysDept d1, SysDept d2) {
        Comparator<SysDept> comparator = Comparator
            .comparing((SysDept d) -> d.getOrderNum() == null ? 0 : d.getOrderNum())
            .thenComparing(SysDept::getId);
        return comparator.compare(d1, d2);
    }

    private List<Long> collectDeptIds(Long rootId, List<SysDept> deptList) {
        Map<Long, List<SysDept>> childrenMap = deptList.stream()
            .filter(item -> item.getParentId() != null)
            .collect(Collectors.groupingBy(SysDept::getParentId));

        List<Long> result = new ArrayList<>();
        collectRecursive(rootId, childrenMap, result);
        return result;
    }

    private void collectRecursive(Long id, Map<Long, List<SysDept>> childrenMap, List<Long> result) {
        result.add(id);
        List<SysDept> children = childrenMap.get(id);
        if (children != null && !children.isEmpty()) {
            for (SysDept child : children) {
                collectRecursive(child.getId(), childrenMap, result);
            }
        }
    }

    private void validateDept(SysDept dept) {
        if (dept.getDeptName() == null || dept.getDeptName().isBlank()) {
            throw new BusinessException(400, "部门名称不能为空");
        }

        if (dept.getDeptCode() != null && !dept.getDeptCode().isBlank()) {
            LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysDept::getDeptCode, dept.getDeptCode());
            if (dept.getId() != null) {
                wrapper.ne(SysDept::getId, dept.getId());
            }
            Long count = deptMapper.selectCount(wrapper);
            if (count != null && count > 0) {
                throw new BusinessException(400, "部门编码已存在");
            }
        }
    }
}


