package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.dto.ComplaintDTO;
import com.smartparkassetmanagementsystem.dto.ComplaintHandleRequest;
import com.smartparkassetmanagementsystem.dto.ComplaintSubmitRequest;
import com.smartparkassetmanagementsystem.entity.BizComplaint;
import com.smartparkassetmanagementsystem.entity.SysDept;
import com.smartparkassetmanagementsystem.entity.SysEmployee;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.mapper.BizComplaintMapper;
import com.smartparkassetmanagementsystem.mapper.SysDeptMapper;
import com.smartparkassetmanagementsystem.mapper.SysEmployeeMapper;
import com.smartparkassetmanagementsystem.mapper.SysUserMapper;
import com.smartparkassetmanagementsystem.service.ComplaintService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ComplaintServiceImpl implements ComplaintService {

    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final BizComplaintMapper complaintMapper;
    private final SysEmployeeMapper employeeMapper;
    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;

    public ComplaintServiceImpl(BizComplaintMapper complaintMapper,
                                SysEmployeeMapper employeeMapper,
                                SysUserMapper userMapper,
                                SysDeptMapper deptMapper) {
        this.complaintMapper = complaintMapper;
        this.employeeMapper = employeeMapper;
        this.userMapper = userMapper;
        this.deptMapper = deptMapper;
    }

    @Override
    @Transactional
    public void submitComplaint(ComplaintSubmitRequest request) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "用户未登录");
        }
        SysEmployee employee = employeeMapper.selectOne(
            new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUserId, userId)
        );
        if (employee == null) {
            throw new BusinessException(400, "请先完善员工档案后再提交投诉");
        }

        BizComplaint complaint = new BizComplaint();
        complaint.setComplaintNo(generateComplaintNo());
        complaint.setTitle(request.getTitle());
        complaint.setContent(request.getContent());
        complaint.setAttachments(request.getAttachments());
        complaint.setPriority(request.getPriority());
        complaint.setStatus(0);
        complaint.setApplicantUserId(userId);
        complaint.setApplicantDeptId(employee.getDeptId());
        complaint.setCreateTime(LocalDateTime.now());
        complaint.setUpdateTime(LocalDateTime.now());
        complaintMapper.insert(complaint);
    }

    @Override
    public List<ComplaintDTO> getMyComplaints() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "用户未登录");
        }
        List<BizComplaint> complaints = complaintMapper.selectList(
            new LambdaQueryWrapper<BizComplaint>()
                .eq(BizComplaint::getApplicantUserId, userId)
                .orderByDesc(BizComplaint::getCreateTime)
        );
        return assembleComplaintDTOs(complaints);
    }

    @Override
    public List<ComplaintDTO> getComplaintList(Integer status) {
        ensureReviewer();
        LambdaQueryWrapper<BizComplaint> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(BizComplaint::getStatus, status);
        }
        wrapper.orderByDesc(BizComplaint::getCreateTime);
        List<BizComplaint> complaints = complaintMapper.selectList(wrapper);
        return assembleComplaintDTOs(complaints);
    }

    @Override
    @Transactional
    public void handleComplaint(Long complaintId, ComplaintHandleRequest request) {
        ensureReviewer();
        BizComplaint complaint = complaintMapper.selectById(complaintId);
        if (complaint == null) {
            throw new BusinessException(404, "投诉单不存在");
        }
        if (complaint.getStatus() != null && complaint.getStatus() >= 2) {
            throw new BusinessException(400, "该投诉已完成或结案，无需重复处理");
        }
        int status = request.getStatus();
        if (status < 1 || status > 3) {
            throw new BusinessException(400, "非法的处理状态");
        }
        Long currentUserId = UserContext.getCurrentUserId();
        complaint.setStatus(status);
        complaint.setHandleResult(request.getResult());
        if (StringUtils.hasText(request.getRemark())) {
            complaint.setRemark(request.getRemark());
        }
        complaint.setHandlerUserId(currentUserId);
        complaint.setUpdateTime(LocalDateTime.now());
        if (status == 2 || status == 3) {
            complaint.setHandleTime(LocalDateTime.now());
        }
        complaintMapper.updateById(complaint);
    }

    private void ensureReviewer() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "用户未登录");
        }
        SysEmployee employee = employeeMapper.selectOne(
            new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUserId, userId)
        );
        if (employee == null) {
            throw new BusinessException(403, "仅限管理员或稽查部处理投诉");
        }
        String grade = employee.getGradeCode();
        if ("A9".equalsIgnoreCase(grade)) {
            return;
        }
        if (employee.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(employee.getDeptId());
            if (dept != null) {
                String deptName = dept.getDeptName();
                if (deptName != null && deptName.contains("稽查")) {
                    return;
                }
                String deptCode = dept.getDeptCode();
                if (deptCode != null && deptCode.toUpperCase().contains("DEPT005")) {
                    return;
                }
            }
        }
        throw new BusinessException(403, "仅限A9或稽查部成员处理投诉");
    }

    private List<ComplaintDTO> assembleComplaintDTOs(List<BizComplaint> complaints) {
        if (complaints == null || complaints.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = complaints.stream()
            .flatMap(c -> Stream.of(c.getApplicantUserId(), c.getHandlerUserId()))
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        Map<Long, SysUser> userMap = userIds.isEmpty() ? Map.of()
            : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));
        Map<Long, SysDept> deptMap = new HashMap<>();
        complaints.stream()
            .map(BizComplaint::getApplicantDeptId)
            .filter(Objects::nonNull)
            .distinct()
            .forEach(id -> {
                SysDept dept = deptMapper.selectById(id);
                if (dept != null) {
                    deptMap.put(id, dept);
                }
            });

        return complaints.stream().map(complaint -> {
            ComplaintDTO dto = new ComplaintDTO();
            dto.setId(complaint.getId());
            dto.setComplaintNo(complaint.getComplaintNo());
            dto.setTitle(complaint.getTitle());
            dto.setContent(complaint.getContent());
            dto.setAttachments(complaint.getAttachments());
            dto.setPriority(complaint.getPriority());
            dto.setStatus(complaint.getStatus());
            dto.setApplicantUserId(complaint.getApplicantUserId());
            SysUser applicant = userMap.get(complaint.getApplicantUserId());
            dto.setApplicantName(applicant != null ? applicant.getRealName() : null);
            SysDept dept = deptMap.get(complaint.getApplicantDeptId());
            dto.setApplicantDeptName(dept != null ? dept.getDeptName() : null);
            dto.setHandlerUserId(complaint.getHandlerUserId());
            SysUser handler = userMap.get(complaint.getHandlerUserId());
            dto.setHandlerName(handler != null ? handler.getRealName() : null);
            dto.setHandleResult(complaint.getHandleResult());
            dto.setRemark(complaint.getRemark());
            dto.setCreateTime(complaint.getCreateTime());
            dto.setUpdateTime(complaint.getUpdateTime());
            dto.setHandleTime(complaint.getHandleTime());
            return dto;
        }).collect(Collectors.toList());
    }

    private String generateComplaintNo() {
        return "CP" + LocalDateTime.now().format(NO_FORMATTER);
    }
}

