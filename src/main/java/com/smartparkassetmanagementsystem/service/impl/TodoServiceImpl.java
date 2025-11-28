package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.dto.TodoGroupDTO;
import com.smartparkassetmanagementsystem.dto.TodoItemDTO;
import com.smartparkassetmanagementsystem.dto.TodoSummaryDTO;
import com.smartparkassetmanagementsystem.entity.BizAssetBorrow;
import com.smartparkassetmanagementsystem.entity.BizAssetRepair;
import com.smartparkassetmanagementsystem.entity.BizAssetScrap;
import com.smartparkassetmanagementsystem.entity.BizPurchaseRequest;
import com.smartparkassetmanagementsystem.entity.SysRole;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.entity.SysUserRole;
import com.smartparkassetmanagementsystem.mapper.BizAssetBorrowMapper;
import com.smartparkassetmanagementsystem.mapper.BizAssetRepairMapper;
import com.smartparkassetmanagementsystem.mapper.BizAssetScrapMapper;
import com.smartparkassetmanagementsystem.mapper.BizPurchaseRequestMapper;
import com.smartparkassetmanagementsystem.mapper.SysRoleMapper;
import com.smartparkassetmanagementsystem.mapper.SysUserMapper;
import com.smartparkassetmanagementsystem.mapper.SysUserRoleMapper;
import com.smartparkassetmanagementsystem.service.TodoService;
import com.smartparkassetmanagementsystem.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 待办中心服务实现
 */
@Service
public class TodoServiceImpl implements TodoService {

    private static final int MAX_PREVIEW = 5;

    private final BizPurchaseRequestMapper purchaseRequestMapper;
    private final BizAssetBorrowMapper borrowMapper;
    private final BizAssetRepairMapper repairMapper;
    private final BizAssetScrapMapper scrapMapper;
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;

    public TodoServiceImpl(BizPurchaseRequestMapper purchaseRequestMapper,
                           BizAssetBorrowMapper borrowMapper,
                           BizAssetRepairMapper repairMapper,
                           BizAssetScrapMapper scrapMapper,
                           SysUserMapper userMapper,
                           SysUserRoleMapper userRoleMapper,
                           SysRoleMapper roleMapper) {
        this.purchaseRequestMapper = purchaseRequestMapper;
        this.borrowMapper = borrowMapper;
        this.repairMapper = repairMapper;
        this.scrapMapper = scrapMapper;
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
    }

    @Override
    public TodoSummaryDTO getTodoSummary() {
        Long currentUserId = UserContext.getCurrentUserId();
        SysUser user = currentUserId != null ? userMapper.selectById(currentUserId) : null;
        boolean isAdmin = isAdmin(currentUserId, user);
        Long deptId = user != null ? user.getDeptId() : null;

        List<TodoGroupDTO> groups = new ArrayList<>();

        boolean canApprovePurchase = SecurityUtil.hasAuthority("asset:purchase:approve");
        boolean canApproveBorrow = SecurityUtil.hasAuthority("asset:borrow:approve");
        boolean canApproveRepair = SecurityUtil.hasAuthority("asset:repair:approve");
        boolean canAssignRepair = SecurityUtil.hasAuthority("asset:repair:assign") || isAdmin;
        boolean canHandleRepair = SecurityUtil.hasAuthority("asset:repair:complete");
        boolean canApproveScrap = SecurityUtil.hasAuthority("asset:scrap:approve");

        addGroupIfPresent(groups, buildPurchaseApproveGroup(canApprovePurchase, isAdmin, deptId));
        addGroupIfPresent(groups, buildBorrowApproveGroup(canApproveBorrow, isAdmin, deptId));
        addGroupIfPresent(groups, buildRepairApproveGroup(canApproveRepair, isAdmin, deptId));
        addGroupIfPresent(groups, buildRepairAssignGroup(canAssignRepair));
        addGroupIfPresent(groups, buildRepairExecuteGroup(canHandleRepair, currentUserId));
        addGroupIfPresent(groups, buildScrapApproveGroup(canApproveScrap, isAdmin, deptId));

        long total = groups.stream().mapToLong(TodoGroupDTO::getCount).sum();

        TodoSummaryDTO summary = new TodoSummaryDTO();
        summary.setGroups(groups);
        summary.setTotal(total);
        return summary;
    }

    private void addGroupIfPresent(List<TodoGroupDTO> groups, TodoGroupDTO group) {
        if (group != null) {
            groups.add(group);
        }
    }

    private boolean isAdmin(Long userId, SysUser user) {
        if (user == null) {
            return true;
        }
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            return true;
        }
        if (userId == null) {
            return false;
        }
        List<SysUserRole> userRoles = userRoleMapper.selectList(
            new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId)
        );
        if (CollectionUtils.isEmpty(userRoles)) {
            return false;
        }
        List<Long> roleIds = userRoles.stream()
            .map(SysUserRole::getRoleId)
            .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(roleIds)) {
            return false;
        }
        List<SysRole> roles = roleMapper.selectBatchIds(roleIds);
        return roles.stream().anyMatch(role -> "ADMIN".equalsIgnoreCase(role.getRoleCode()));
    }

    private TodoGroupDTO buildPurchaseApproveGroup(boolean canApprove, boolean isAdmin, Long deptId) {
        if (!canApprove) {
            return null;
        }
        LambdaQueryWrapper<BizPurchaseRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizPurchaseRequest::getStatus, 0);
        if (!isAdmin && deptId != null) {
            wrapper.eq(BizPurchaseRequest::getDeptId, deptId);
        }
        wrapper.orderByDesc(BizPurchaseRequest::getCreateTime);

        Page<BizPurchaseRequest> page = purchaseRequestMapper.selectPage(new Page<>(1, MAX_PREVIEW, true), wrapper);
        long count = page.getTotal();
        if (!isAdmin && deptId == null && count == 0) {
            return null;
        }
        TodoGroupDTO group = buildGroup("purchaseApprove", "申购待审批", "/asset/purchase", count);
        group.setItems(page.getRecords().stream().map(req -> {
            TodoItemDTO item = new TodoItemDTO();
            item.setId(req.getId());
            item.setType("purchase");
            item.setTitle(Optional.ofNullable(req.getAssetName()).orElse("申购事项"));
            item.setDescription(String.format("申购单：%s，数量：%d", Optional.ofNullable(req.getRequestNo()).orElse("-"),
                Optional.ofNullable(req.getQuantity()).orElse(0)));
            item.setStatusLabel("待审批");
            item.setCreateTime(req.getCreateTime());
            item.setRoute("/asset/purchase");
            return item;
        }).collect(Collectors.toList()));
        return group;
    }

    private TodoGroupDTO buildBorrowApproveGroup(boolean canApprove, boolean isAdmin, Long deptId) {
        if (!canApprove) {
            return null;
        }
        LambdaQueryWrapper<BizAssetBorrow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizAssetBorrow::getStatus, 0);
        if (!isAdmin && deptId != null) {
            wrapper.eq(BizAssetBorrow::getDeptId, deptId);
        }
        wrapper.orderByDesc(BizAssetBorrow::getCreateTime);

        Page<BizAssetBorrow> page = borrowMapper.selectPage(new Page<>(1, MAX_PREVIEW, true), wrapper);
        long count = page.getTotal();
        if (!isAdmin && deptId == null && count == 0) {
            return null;
        }
        TodoGroupDTO group = buildGroup("borrowApprove", "领用待审批", "/asset/borrow", count);
        group.setItems(page.getRecords().stream().map(borrow -> {
            TodoItemDTO item = new TodoItemDTO();
            item.setId(borrow.getId());
            item.setType("borrow");
            item.setTitle(Optional.ofNullable(borrow.getBorrowNo()).orElse("领用申请"));
            item.setDescription(String.format("资产ID：%s，用途：%s",
                Optional.ofNullable(borrow.getAssetId()).map(String::valueOf).orElse("-"),
                Optional.ofNullable(borrow.getPurpose()).orElse("")));
            item.setStatusLabel("待审批");
            item.setCreateTime(borrow.getCreateTime());
            item.setRoute("/asset/borrow");
            return item;
        }).collect(Collectors.toList()));
        return group;
    }

    private TodoGroupDTO buildRepairApproveGroup(boolean canApprove, boolean isAdmin, Long deptId) {
        if (!canApprove) {
            return null;
        }
        LambdaQueryWrapper<BizAssetRepair> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizAssetRepair::getStatus, 0);
        if (!isAdmin && deptId != null) {
            wrapper.eq(BizAssetRepair::getDeptId, deptId);
        }
        wrapper.orderByDesc(BizAssetRepair::getCreateTime);

        Page<BizAssetRepair> page = repairMapper.selectPage(new Page<>(1, MAX_PREVIEW, true), wrapper);
        long count = page.getTotal();
        if (!isAdmin && deptId == null && count == 0) {
            return null;
        }
        TodoGroupDTO group = buildGroup("repairApprove", "维修待审批", "/asset/repair", count);
        group.setItems(page.getRecords().stream().map(repair -> {
            TodoItemDTO item = new TodoItemDTO();
            item.setId(repair.getId());
            item.setType("repairApprove");
            item.setTitle(Optional.ofNullable(repair.getRepairNo()).orElse("维修申请"));
            item.setDescription(Optional.ofNullable(repair.getFaultDescription()).orElse(""));
            item.setStatusLabel("待审批");
            item.setCreateTime(repair.getCreateTime());
            item.setRoute("/asset/repair");
            return item;
        }).collect(Collectors.toList()));
        return group;
    }

    private TodoGroupDTO buildRepairAssignGroup(boolean canAssign) {
        if (!canAssign) {
            return null;
        }
        LambdaQueryWrapper<BizAssetRepair> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizAssetRepair::getStatus, 1);
        wrapper.orderByDesc(BizAssetRepair::getApproveTime);

        Page<BizAssetRepair> page = repairMapper.selectPage(new Page<>(1, MAX_PREVIEW, true), wrapper);
        long count = page.getTotal();
        if (count == 0) {
            return null;
        }
        TodoGroupDTO group = buildGroup("repairAssign", "维修待派单", "/asset/repair", count);
        group.setItems(page.getRecords().stream().map(repair -> {
            TodoItemDTO item = new TodoItemDTO();
            item.setId(repair.getId());
            item.setType("repairAssign");
            item.setTitle(Optional.ofNullable(repair.getRepairNo()).orElse("维修派单"));
            item.setDescription(Optional.ofNullable(repair.getFaultDescription()).orElse(""));
            item.setStatusLabel("待派单");
            item.setCreateTime(repair.getApproveTime());
            item.setRoute("/asset/repair");
            return item;
        }).collect(Collectors.toList()));
        return group;
    }

    private TodoGroupDTO buildRepairExecuteGroup(boolean canHandle, Long userId) {
        if (!canHandle || userId == null) {
            return null;
        }
        LambdaQueryWrapper<BizAssetRepair> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizAssetRepair::getAssigneeId, userId)
            .in(BizAssetRepair::getStatus, 3, 4);
        wrapper.orderByDesc(BizAssetRepair::getAssignTime);

        Page<BizAssetRepair> page = repairMapper.selectPage(new Page<>(1, MAX_PREVIEW, true), wrapper);
        long count = page.getTotal();
        if (count == 0) {
            return null;
        }
        TodoGroupDTO group = buildGroup("repairExecute", "维修待处理", "/asset/repair", count);
        group.setItems(page.getRecords().stream().map(repair -> {
            TodoItemDTO item = new TodoItemDTO();
            item.setId(repair.getId());
            item.setType("repairExecute");
            item.setTitle(Optional.ofNullable(repair.getRepairNo()).orElse("维修任务"));
            String statusLabel = repair.getStatus() == 3 ? "待维修" : "维修中";
            item.setDescription(Optional.ofNullable(repair.getFaultDescription()).orElse(""));
            item.setStatusLabel(statusLabel);
            item.setCreateTime(repair.getAssignTime());
            item.setRoute("/asset/repair");
            return item;
        }).collect(Collectors.toList()));
        return group;
    }

    private TodoGroupDTO buildScrapApproveGroup(boolean canApprove, boolean isAdmin, Long deptId) {
        if (!canApprove) {
            return null;
        }
        LambdaQueryWrapper<BizAssetScrap> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizAssetScrap::getStatus, 0);
        if (!isAdmin && deptId != null) {
            wrapper.eq(BizAssetScrap::getDeptId, deptId);
        }
        wrapper.orderByDesc(BizAssetScrap::getCreateTime);

        Page<BizAssetScrap> page = scrapMapper.selectPage(new Page<>(1, MAX_PREVIEW, true), wrapper);
        long count = page.getTotal();
        if (!isAdmin && deptId == null && count == 0) {
            return null;
        }
        TodoGroupDTO group = buildGroup("scrapApprove", "报废待审批", "/asset/scrap", count);
        group.setItems(page.getRecords().stream().map(scrap -> {
            TodoItemDTO item = new TodoItemDTO();
            item.setId(scrap.getId());
            item.setType("scrap");
            item.setTitle(Optional.ofNullable(scrap.getScrapNo()).orElse("报废申请"));
            item.setDescription(Optional.ofNullable(scrap.getScrapReason()).orElse(""));
            item.setStatusLabel("待审批");
            item.setCreateTime(scrap.getCreateTime());
            item.setRoute("/asset/scrap");
            return item;
        }).collect(Collectors.toList()));
        return group;
    }

    private TodoGroupDTO buildGroup(String key, String name, String route, long count) {
        TodoGroupDTO group = new TodoGroupDTO();
        group.setKey(key);
        group.setName(name);
        group.setRoute(route);
        group.setCount(count);
        return group;
    }
}

