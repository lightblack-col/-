package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.SysPermission;
import com.smartparkassetmanagementsystem.mapper.SysPermissionMapper;
import com.smartparkassetmanagementsystem.service.PermissionService;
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
 * 权限管理服务实现
 */
@Service
public class PermissionServiceImpl implements PermissionService {

    private final SysPermissionMapper permissionMapper;

    public PermissionServiceImpl(SysPermissionMapper permissionMapper) {
        this.permissionMapper = permissionMapper;
    }

    @Override
    public List<SysPermission> getPermissionTree() {
        List<SysPermission> permissionList = queryAllPermissions();
        return buildPermissionTree(permissionList);
    }

    @Override
    public List<SysPermission> getPermissionList() {
        return queryAllPermissions();
    }

    @Override
    public SysPermission getPermissionById(Long id) {
        SysPermission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException(404, "权限不存在");
        }
        return permission;
    }

    @Override
    @Transactional
    public void addPermission(SysPermission permission) {
        if (permission == null) {
            throw new BusinessException(400, "权限信息不能为空");
        }
        validatePermission(permission);

        if (permission.getParentId() == null) {
            permission.setParentId(0L);
        }
        if (permission.getStatus() == null) {
            permission.setStatus(1);
        }
        if (permission.getOrderNum() == null) {
            permission.setOrderNum(0);
        }

        permission.setCreateTime(LocalDateTime.now());
        permission.setUpdateTime(LocalDateTime.now());
        permissionMapper.insert(permission);
    }

    @Override
    @Transactional
    public void updatePermission(SysPermission permission) {
        if (permission == null || permission.getId() == null) {
            throw new BusinessException(400, "权限ID不能为空");
        }
        SysPermission dbPermission = permissionMapper.selectById(permission.getId());
        if (dbPermission == null) {
            throw new BusinessException(404, "权限不存在");
        }

        validatePermission(permission);

        if (Objects.equals(permission.getId(), permission.getParentId())) {
            throw new BusinessException(400, "父权限不能为自身");
        }

        permission.setUpdateTime(LocalDateTime.now());
        permissionMapper.updateById(permission);
    }

    @Override
    @Transactional
    public void deletePermission(Long id) {
        SysPermission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException(404, "权限不存在");
        }

        List<SysPermission> allPermissions = queryAllPermissions();
        List<Long> idsToDelete = collectPermissionIds(id, allPermissions);

        for (Long deleteId : idsToDelete) {
            permissionMapper.deleteById(deleteId);
        }
    }

    private List<SysPermission> queryAllPermissions() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysPermission::getOrderNum)
               .orderByAsc(SysPermission::getId);
        return permissionMapper.selectList(wrapper);
    }

    private List<SysPermission> buildPermissionTree(List<SysPermission> permissionList) {
        if (permissionList == null || permissionList.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, SysPermission> permissionMap = new HashMap<>();
        for (SysPermission permission : permissionList) {
            permission.setChildren(new ArrayList<>());
            permissionMap.put(permission.getId(), permission);
        }

        List<SysPermission> rootList = new ArrayList<>();
        for (SysPermission permission : permissionList) {
            Long parentId = permission.getParentId() == null ? 0L : permission.getParentId();
            if (parentId == 0) {
                rootList.add(permission);
            } else {
                SysPermission parent = permissionMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(permission);
                } else {
                    rootList.add(permission);
                }
            }
        }

        // 对每个节点的子节点按 orderNum/id 排序
        rootList.forEach(this::sortChildrenRecursively);
        rootList.sort(this::comparePermission);
        return rootList;
    }

    private void sortChildrenRecursively(SysPermission permission) {
        if (permission.getChildren() != null && !permission.getChildren().isEmpty()) {
            permission.getChildren().sort(this::comparePermission);
            permission.getChildren().forEach(this::sortChildrenRecursively);
        }
    }

    private int comparePermission(SysPermission p1, SysPermission p2) {
        Comparator<SysPermission> comparator = Comparator
            .comparing((SysPermission p) -> p.getOrderNum() == null ? 0 : p.getOrderNum())
            .thenComparing(SysPermission::getId);
        return comparator.compare(p1, p2);
    }

    private List<Long> collectPermissionIds(Long rootId, List<SysPermission> allPermissions) {
        Map<Long, List<SysPermission>> childrenMap = allPermissions.stream()
            .filter(item -> item.getParentId() != null)
            .collect(Collectors.groupingBy(SysPermission::getParentId));

        List<Long> result = new ArrayList<>();
        collectRecursive(rootId, childrenMap, result);
        return result;
    }

    private void collectRecursive(Long id, Map<Long, List<SysPermission>> childrenMap, List<Long> result) {
        result.add(id);
        List<SysPermission> children = childrenMap.get(id);
        if (children != null && !children.isEmpty()) {
            for (SysPermission child : children) {
                collectRecursive(child.getId(), childrenMap, result);
            }
        }
    }

    private void validatePermission(SysPermission permission) {
        if (permission.getPermissionName() == null || permission.getPermissionName().isBlank()) {
            throw new BusinessException(400, "权限名称不能为空");
        }
        if (permission.getPermissionCode() == null || permission.getPermissionCode().isBlank()) {
            throw new BusinessException(400, "权限编码不能为空");
        }
        if (permission.getType() == null) {
            throw new BusinessException(400, "权限类型不能为空");
        }

        // 按编码唯一性校验
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getPermissionCode, permission.getPermissionCode());
        if (permission.getId() != null) {
            wrapper.ne(SysPermission::getId, permission.getId());
        }
        Long count = permissionMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(400, "权限编码已存在");
        }
    }
}


