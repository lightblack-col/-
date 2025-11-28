package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.enums.ApprovalModuleType;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.dto.ApprovalActionRequest;
import com.smartparkassetmanagementsystem.dto.ApprovalModuleSummaryDTO;
import com.smartparkassetmanagementsystem.dto.ApprovalSummaryDTO;
import com.smartparkassetmanagementsystem.dto.ApprovalTaskDTO;
import com.smartparkassetmanagementsystem.entity.BizAssetBorrow;
import com.smartparkassetmanagementsystem.entity.BizAssetRepair;
import com.smartparkassetmanagementsystem.entity.BizAssetScrap;
import com.smartparkassetmanagementsystem.entity.BizPurchaseRequest;
import com.smartparkassetmanagementsystem.entity.SysDept;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.mapper.BizAssetBorrowMapper;
import com.smartparkassetmanagementsystem.mapper.BizAssetRepairMapper;
import com.smartparkassetmanagementsystem.mapper.BizAssetScrapMapper;
import com.smartparkassetmanagementsystem.mapper.BizPurchaseRequestMapper;
import com.smartparkassetmanagementsystem.mapper.SysDeptMapper;
import com.smartparkassetmanagementsystem.mapper.SysUserMapper;
import com.smartparkassetmanagementsystem.service.ApprovalService;
import com.smartparkassetmanagementsystem.service.AssetBorrowService;
import com.smartparkassetmanagementsystem.service.AssetRepairService;
import com.smartparkassetmanagementsystem.service.AssetScrapService;
import com.smartparkassetmanagementsystem.service.PurchaseRequestService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 审批中心服务实现
 */
@Service
public class ApprovalServiceImpl implements ApprovalService {

    private final BizPurchaseRequestMapper purchaseRequestMapper;
    private final BizAssetBorrowMapper assetBorrowMapper;
    private final BizAssetRepairMapper assetRepairMapper;
    private final BizAssetScrapMapper assetScrapMapper;
    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;
    private final PurchaseRequestService purchaseRequestService;
    private final AssetBorrowService assetBorrowService;
    private final AssetRepairService assetRepairService;
    private final AssetScrapService assetScrapService;

    public ApprovalServiceImpl(BizPurchaseRequestMapper purchaseRequestMapper,
                               BizAssetBorrowMapper assetBorrowMapper,
                               BizAssetRepairMapper assetRepairMapper,
                               BizAssetScrapMapper assetScrapMapper,
                               SysUserMapper userMapper,
                               SysDeptMapper deptMapper,
                               PurchaseRequestService purchaseRequestService,
                               AssetBorrowService assetBorrowService,
                               AssetRepairService assetRepairService,
                               AssetScrapService assetScrapService) {
        this.purchaseRequestMapper = purchaseRequestMapper;
        this.assetBorrowMapper = assetBorrowMapper;
        this.assetRepairMapper = assetRepairMapper;
        this.assetScrapMapper = assetScrapMapper;
        this.userMapper = userMapper;
        this.deptMapper = deptMapper;
        this.purchaseRequestService = purchaseRequestService;
        this.assetBorrowService = assetBorrowService;
        this.assetRepairService = assetRepairService;
        this.assetScrapService = assetScrapService;
    }

    @Override
    public ApprovalSummaryDTO getPendingSummary() {
        List<ApprovalTaskDTO> tasks = new ArrayList<>();

        tasks.addAll(buildPurchaseTasks());
        tasks.addAll(buildBorrowTasks());
        tasks.addAll(buildRepairTasks());
        tasks.addAll(buildScrapTasks());

        tasks.sort((a, b) -> {
            LocalDateTime ta = a.getSubmitTime();
            LocalDateTime tb = b.getSubmitTime();
            if (ta == null && tb == null) {
                return 0;
            }
            if (ta == null) {
                return 1;
            }
            if (tb == null) {
                return -1;
            }
            return tb.compareTo(ta);
        });

        Map<String, Long> moduleCountMap = tasks.stream()
            .collect(Collectors.groupingBy(ApprovalTaskDTO::getModuleType, LinkedHashMap::new, Collectors.counting()));

        List<ApprovalModuleSummaryDTO> moduleStats = new ArrayList<>();
        for (ApprovalModuleType moduleType : ApprovalModuleType.values()) {
            ApprovalModuleSummaryDTO summary = new ApprovalModuleSummaryDTO();
            summary.setModuleType(moduleType.getCode());
            summary.setModuleName(moduleType.getName());
            summary.setPendingCount(moduleCountMap.getOrDefault(moduleType.getCode(), 0L));
            moduleStats.add(summary);
        }

        ApprovalSummaryDTO summaryDTO = new ApprovalSummaryDTO();
        summaryDTO.setTotalPending((long) tasks.size());
        summaryDTO.setModuleStats(moduleStats);
        summaryDTO.setTasks(tasks);
        return summaryDTO;
    }

    @Override
    @Transactional
    public void handleApproval(ApprovalActionRequest request) {
        ApprovalModuleType moduleType = ApprovalModuleType.fromCode(request.getModuleType());
        if (moduleType == null) {
            throw new BusinessException(400, "不支持的模块类型");
        }

        switch (moduleType) {
            case PURCHASE:
                purchaseRequestService.approvePurchaseRequest(request.getBusinessId(), request.getApproved(), request.getRemark());
                break;
            case BORROW:
                assetBorrowService.approveBorrowRequest(request.getBusinessId(), request.getApproved(), request.getRemark());
                break;
            case REPAIR:
                assetRepairService.approveRepairRequest(request.getBusinessId(), request.getApproved(), request.getRemark());
                break;
            case SCRAP:
                assetScrapService.approveScrapRequest(request.getBusinessId(), request.getApproved(), request.getRemark());
                break;
            default:
                throw new BusinessException(400, "暂不支持的审批类型");
        }
    }

    private List<ApprovalTaskDTO> buildPurchaseTasks() {
        List<BizPurchaseRequest> list = purchaseRequestMapper.selectList(
            new LambdaQueryWrapper<BizPurchaseRequest>().eq(BizPurchaseRequest::getStatus, 0)
        );
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> applicantIds = list.stream()
            .map(BizPurchaseRequest::getApplicantId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Set<Long> deptIds = list.stream()
            .map(BizPurchaseRequest::getDeptId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Map<Long, String> userNameMap = loadUserNames(applicantIds);
        Map<Long, String> deptNameMap = loadDeptNames(deptIds);

        ApprovalModuleType moduleType = ApprovalModuleType.PURCHASE;
        return list.stream().map(item -> {
            ApprovalTaskDTO dto = new ApprovalTaskDTO();
            dto.setModuleType(moduleType.getCode());
            dto.setModuleName(moduleType.getName());
            dto.setBusinessNo(item.getRequestNo());
            dto.setBusinessId(item.getId());
            dto.setTitle(item.getAssetName());
            dto.setApplicantName(userNameMap.getOrDefault(item.getApplicantId(), "-"));
            dto.setDeptName(deptNameMap.getOrDefault(item.getDeptId(), "-"));
            dto.setSubmitTime(item.getCreateTime());
            dto.setStatus(item.getStatus());
            dto.setStatusLabel("待审批");
            dto.setRoutePath(moduleType.getRoute());
            return dto;
        }).collect(Collectors.toList());
    }

    private List<ApprovalTaskDTO> buildBorrowTasks() {
        List<BizAssetBorrow> list = assetBorrowMapper.selectList(
            new LambdaQueryWrapper<BizAssetBorrow>().eq(BizAssetBorrow::getStatus, 0)
        );
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> applicantIds = list.stream()
            .map(BizAssetBorrow::getBorrowerId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Set<Long> deptIds = list.stream()
            .map(BizAssetBorrow::getDeptId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Map<Long, String> userNameMap = loadUserNames(applicantIds);
        Map<Long, String> deptNameMap = loadDeptNames(deptIds);

        ApprovalModuleType moduleType = ApprovalModuleType.BORROW;
        return list.stream().map(item -> {
            ApprovalTaskDTO dto = new ApprovalTaskDTO();
            dto.setModuleType(moduleType.getCode());
            dto.setModuleName(moduleType.getName());
            dto.setBusinessNo(item.getBorrowNo());
            dto.setBusinessId(item.getId());
            dto.setTitle("资产领用 - " + item.getBorrowNo());
            dto.setApplicantName(userNameMap.getOrDefault(item.getBorrowerId(), "-"));
            dto.setDeptName(deptNameMap.getOrDefault(item.getDeptId(), "-"));
            dto.setSubmitTime(item.getCreateTime());
            dto.setStatus(item.getStatus());
            dto.setStatusLabel("待审批");
            dto.setRoutePath(moduleType.getRoute());
            return dto;
        }).collect(Collectors.toList());
    }

    private List<ApprovalTaskDTO> buildRepairTasks() {
        List<BizAssetRepair> list = assetRepairMapper.selectList(
            new LambdaQueryWrapper<BizAssetRepair>().eq(BizAssetRepair::getStatus, 0)
        );
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> applicantIds = list.stream()
            .map(BizAssetRepair::getReporterId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Set<Long> deptIds = list.stream()
            .map(BizAssetRepair::getDeptId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Map<Long, String> userNameMap = loadUserNames(applicantIds);
        Map<Long, String> deptNameMap = loadDeptNames(deptIds);

        ApprovalModuleType moduleType = ApprovalModuleType.REPAIR;
        return list.stream().map(item -> {
            ApprovalTaskDTO dto = new ApprovalTaskDTO();
            dto.setModuleType(moduleType.getCode());
            dto.setModuleName(moduleType.getName());
            dto.setBusinessNo(item.getRepairNo());
            dto.setBusinessId(item.getId());
            dto.setTitle(item.getFaultDescription());
            dto.setApplicantName(userNameMap.getOrDefault(item.getReporterId(), "-"));
            dto.setDeptName(deptNameMap.getOrDefault(item.getDeptId(), "-"));
            dto.setSubmitTime(item.getCreateTime());
            dto.setStatus(item.getStatus());
            dto.setStatusLabel("待审批");
            dto.setRoutePath(moduleType.getRoute());
            return dto;
        }).collect(Collectors.toList());
    }

    private List<ApprovalTaskDTO> buildScrapTasks() {
        List<BizAssetScrap> list = assetScrapMapper.selectList(
            new LambdaQueryWrapper<BizAssetScrap>().eq(BizAssetScrap::getStatus, 0)
        );
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> applicantIds = list.stream()
            .map(BizAssetScrap::getApplicantId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Set<Long> deptIds = list.stream()
            .map(BizAssetScrap::getDeptId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Map<Long, String> userNameMap = loadUserNames(applicantIds);
        Map<Long, String> deptNameMap = loadDeptNames(deptIds);

        ApprovalModuleType moduleType = ApprovalModuleType.SCRAP;
        return list.stream().map(item -> {
            ApprovalTaskDTO dto = new ApprovalTaskDTO();
            dto.setModuleType(moduleType.getCode());
            dto.setModuleName(moduleType.getName());
            dto.setBusinessNo(item.getScrapNo());
            dto.setBusinessId(item.getId());
            dto.setTitle(item.getScrapReason());
            dto.setApplicantName(userNameMap.getOrDefault(item.getApplicantId(), "-"));
            dto.setDeptName(deptNameMap.getOrDefault(item.getDeptId(), "-"));
            dto.setSubmitTime(item.getCreateTime());
            dto.setStatus(item.getStatus());
            dto.setStatusLabel("待审批");
            dto.setRoutePath(moduleType.getRoute());
            return dto;
        }).collect(Collectors.toList());
    }

    private Map<Long, String> loadUserNames(Set<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysUser> users = userMapper.selectBatchIds(userIds);
        return users.stream().collect(Collectors.toMap(SysUser::getId,
            user -> user.getRealName() != null ? user.getRealName() : user.getUsername()));
    }

    private Map<Long, String> loadDeptNames(Set<Long> deptIds) {
        if (deptIds == null || deptIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysDept> depts = deptMapper.selectBatchIds(deptIds);
        return depts.stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName));
    }
}

