package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.dto.EmployeeDTO;
import com.smartparkassetmanagementsystem.dto.EmployeeOptionDTO;
import com.smartparkassetmanagementsystem.dto.EmployeeSaveRequest;
import com.smartparkassetmanagementsystem.entity.SysDept;
import com.smartparkassetmanagementsystem.entity.SysEmployee;
import com.smartparkassetmanagementsystem.entity.SysPosition;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.mapper.SysDeptMapper;
import com.smartparkassetmanagementsystem.mapper.SysEmployeeMapper;
import com.smartparkassetmanagementsystem.mapper.SysPositionMapper;
import com.smartparkassetmanagementsystem.mapper.SysUserMapper;
import com.smartparkassetmanagementsystem.service.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final SysEmployeeMapper employeeMapper;
    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;
    private final SysPositionMapper positionMapper;

    public EmployeeServiceImpl(SysEmployeeMapper employeeMapper,
                               SysUserMapper userMapper,
                               SysDeptMapper deptMapper,
                               SysPositionMapper positionMapper) {
        this.employeeMapper = employeeMapper;
        this.userMapper = userMapper;
        this.deptMapper = deptMapper;
        this.positionMapper = positionMapper;
    }

    @Override
    public List<EmployeeDTO> getEmployeeList(boolean includeSalary) {
        List<SysEmployee> employees = employeeMapper.selectList(null);
        return assembleEmployeeDTOs(employees, includeSalary);
    }

    @Override
    public EmployeeDTO getEmployeeProfile(Long userId, boolean includeSalary) {
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        SysEmployee employee = employeeMapper.selectOne(
            new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUserId, userId)
        );
        if (employee == null) {
            throw new BusinessException(404, "员工档案不存在");
        }
        return assembleEmployeeDTOs(List.of(employee), includeSalary).get(0);
    }

    @Override
    @Transactional
    public void saveEmployee(EmployeeSaveRequest request) {
        if (request == null || request.getUserId() == null) {
            throw new BusinessException(400, "员工信息不完整");
        }
        validateParams(request);

        SysEmployee employee = new SysEmployee();
        employee.setId(request.getId());
        employee.setUserId(request.getUserId());
        employee.setDeptId(request.getDeptId());
        employee.setPositionId(request.getPositionId());
        String gradeCode = resolveGradeCode(request);
        employee.setGradeCode(gradeCode);
        employee.setDirectLeaderId(request.getDirectLeaderId());
        employee.setEntryDate(request.getEntryDate());
        employee.setEmploymentStatus(request.getEmploymentStatus() == null ? 1 : request.getEmploymentStatus());
        employee.setMonthlySalary(request.getMonthlySalary());
        employee.setCurrency(request.getCurrency() == null ? "CNY" : request.getCurrency());
        employee.setRemark(request.getRemark());

        if (request.getId() == null) {
            ensureEmployeeNotExists(request.getUserId());
            employee.setCreateTime(LocalDateTime.now());
            employee.setUpdateTime(LocalDateTime.now());
            employeeMapper.insert(employee);
        } else {
            SysEmployee exist = employeeMapper.selectById(request.getId());
            if (exist == null) {
                throw new BusinessException(404, "员工档案不存在");
            }
            employee.setUpdateTime(LocalDateTime.now());
            employeeMapper.updateById(employee);
        }

        // 同步用户信息的部门与职级
        syncUserProfile(request.getUserId(), request.getDeptId(), gradeCode);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        if (id == null) {
            throw new BusinessException(400, "员工ID不能为空");
        }
        SysEmployee exist = employeeMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "员工档案不存在");
        }
        employeeMapper.deleteById(id);
        // 清除用户的职级信息
        syncUserProfile(exist.getUserId(), null, null);
    }

    @Override
    public List<EmployeeOptionDTO> getEmployeeOptions() {
        List<SysEmployee> employees = employeeMapper.selectList(null);
        if (employees == null || employees.isEmpty()) {
            return List.of();
        }

        Set<Long> userIds = employees.stream().map(SysEmployee::getUserId).collect(Collectors.toSet());
        Set<Long> deptIds = employees.stream().map(SysEmployee::getDeptId).collect(Collectors.toSet());
        Set<Long> positionIds = employees.stream().map(SysEmployee::getPositionId).collect(Collectors.toSet());

        Map<Long, SysUser> userMap = userMapper.selectBatchIds(userIds).stream()
            .collect(Collectors.toMap(SysUser::getId, u -> u));
        Map<Long, SysDept> deptMap = deptMapper.selectBatchIds(deptIds).stream()
            .collect(Collectors.toMap(SysDept::getId, d -> d));
        Map<Long, SysPosition> positionMap = positionMapper.selectBatchIds(positionIds).stream()
            .collect(Collectors.toMap(SysPosition::getId, p -> p));

        Map<String, Integer> gradeOrderMap = positionMap.values().stream()
            .collect(Collectors.toMap(SysPosition::getGradeCode, SysPosition::getGradeOrder, Math::min));

        return employees.stream()
            .map(emp -> {
                SysUser user = userMap.get(emp.getUserId());
                if (user == null) {
                    return null;
                }
                EmployeeOptionDTO dto = new EmployeeOptionDTO();
                dto.setEmployeeId(emp.getId());
                dto.setUserId(emp.getUserId());
                dto.setUsername(user.getUsername());
                dto.setRealName(user.getRealName());
                dto.setPhone(user.getPhone());
                dto.setEmail(user.getEmail());
                dto.setDeptId(emp.getDeptId());
                SysDept dept = deptMap.get(emp.getDeptId());
                dto.setDeptName(dept != null ? dept.getDeptName() : null);
                SysPosition position = positionMap.get(emp.getPositionId());
                if (position != null) {
                    dto.setPositionId(position.getId());
                    dto.setPositionName(position.getPositionName());
                    dto.setGradeCode(position.getGradeCode());
                } else {
                    dto.setPositionId(emp.getPositionId());
                    dto.setGradeCode(emp.getGradeCode());
                }
                return dto;
            })
            .filter(Objects::nonNull)
            .sorted(Comparator
                .comparingInt((EmployeeOptionDTO dto) -> gradeOrderMap.getOrDefault(dto.getGradeCode(), Integer.MAX_VALUE))
                .thenComparing(EmployeeOptionDTO::getRealName, Comparator.nullsLast(String::compareTo)))
            .collect(Collectors.toList());
    }

    private void ensureEmployeeNotExists(Long userId) {
        Long count = employeeMapper.selectCount(
            new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUserId, userId)
        );
        if (count != null && count > 0) {
            throw new BusinessException(400, "当前用户已存在员工档案");
        }
    }

    private void validateParams(EmployeeSaveRequest request) {
        if (request.getDeptId() == null) {
            throw new BusinessException(400, "请选择部门");
        }
        if (request.getPositionId() == null) {
            throw new BusinessException(400, "请选择职位");
        }
        if (request.getMonthlySalary() != null && request.getMonthlySalary().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(400, "月薪不能为负数");
        }
        SysPosition position = positionMapper.selectById(request.getPositionId());
        if (position == null) {
            throw new BusinessException(404, "职位不存在");
        }
        SysUser user = userMapper.selectById(request.getUserId());
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        SysDept dept = deptMapper.selectById(request.getDeptId());
        if (dept == null) {
            throw new BusinessException(404, "部门不存在");
        }
        if (request.getEntryDate() != null && request.getEntryDate().isAfter(LocalDate.now())) {
            throw new BusinessException(400, "入职日期不能大于当前日期");
        }
        if (request.getDirectLeaderId() != null && Objects.equals(request.getDirectLeaderId(), request.getId())) {
            throw new BusinessException(400, "直属上级不能是本人");
        }
    }

    private String resolveGradeCode(EmployeeSaveRequest request) {
        if (request.getGradeCode() != null && !request.getGradeCode().isBlank()) {
            return request.getGradeCode();
        }
        SysPosition position = positionMapper.selectById(request.getPositionId());
        if (position == null) {
            throw new BusinessException(404, "职位不存在");
        }
        return position.getGradeCode();
    }

    private void syncUserProfile(Long userId, Long deptId, String gradeCode) {
        if (userId == null) {
            return;
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        if (deptId != null) {
            user.setDeptId(deptId);
        }
        user.setGradeCode(gradeCode);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    private List<EmployeeDTO> assembleEmployeeDTOs(List<SysEmployee> employees, boolean includeSalary) {
        if (employees == null || employees.isEmpty()) {
            return List.of();
        }
        Set<Long> userIds = employees.stream().map(SysEmployee::getUserId).collect(Collectors.toSet());
        Set<Long> deptIds = employees.stream().map(SysEmployee::getDeptId).collect(Collectors.toSet());
        Set<Long> positionIds = employees.stream().map(SysEmployee::getPositionId).collect(Collectors.toSet());
        Set<Long> leaderIds = employees.stream()
            .map(SysEmployee::getDirectLeaderId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Map<Long, SysEmployee> leaderMap = leaderIds.isEmpty() ? Map.of()
            : employeeMapper.selectBatchIds(leaderIds).stream()
                .collect(Collectors.toMap(SysEmployee::getId, e -> e));

        if (!leaderMap.isEmpty()) {
            userIds.addAll(leaderMap.values().stream()
                .map(SysEmployee::getUserId)
                .collect(Collectors.toSet()));
        }

        Map<Long, SysUser> userMap = userMapper.selectBatchIds(userIds).stream()
            .collect(Collectors.toMap(SysUser::getId, u -> u));
        Map<Long, SysDept> deptMap = deptMapper.selectBatchIds(deptIds).stream()
            .collect(Collectors.toMap(SysDept::getId, d -> d));
        Map<Long, SysPosition> positionMap = positionMapper.selectBatchIds(positionIds).stream()
            .collect(Collectors.toMap(SysPosition::getId, p -> p));

        Map<Long, SysEmployee> employeeMap = employees.stream()
            .collect(Collectors.toMap(SysEmployee::getId, e -> e, (a, b) -> a));
        employeeMap.putAll(leaderMap);

        return employees.stream().map(emp -> {
            EmployeeDTO dto = new EmployeeDTO();
            dto.setEmployeeId(emp.getId());
            dto.setUserId(emp.getUserId());
            SysUser user = userMap.get(emp.getUserId());
            if (user != null) {
                dto.setUsername(user.getUsername());
                dto.setRealName(user.getRealName());
            }
            dto.setDeptId(emp.getDeptId());
            SysDept dept = deptMap.get(emp.getDeptId());
            dto.setDeptName(dept != null ? dept.getDeptName() : null);

            dto.setPositionId(emp.getPositionId());
            SysPosition position = positionMap.get(emp.getPositionId());
            if (position != null) {
                dto.setPositionName(position.getPositionName());
            }
            // 优先使用员工表中的gradeCode（晋升时会更新），如果为空则使用职位表中的默认值
            if (emp.getGradeCode() != null && !emp.getGradeCode().isBlank()) {
                dto.setGradeCode(emp.getGradeCode());
            } else if (position != null) {
                dto.setGradeCode(position.getGradeCode());
            }

            dto.setDirectLeaderId(emp.getDirectLeaderId());
            if (emp.getDirectLeaderId() != null) {
                SysEmployee leaderEmp = leaderMap.get(emp.getDirectLeaderId());
                if (leaderEmp != null) {
                    SysUser leaderUser = userMap.get(leaderEmp.getUserId());
                    dto.setDirectLeaderName(leaderUser != null ? leaderUser.getRealName() : null);
                }
            }

            dto.setEntryDate(emp.getEntryDate());
            dto.setEmploymentStatus(emp.getEmploymentStatus());
            if (includeSalary) {
                dto.setMonthlySalary(emp.getMonthlySalary());
                dto.setCurrency(emp.getCurrency());
                dto.setSalaryVisible(true);
            } else {
                dto.setMonthlySalary(null);
                dto.setCurrency(null);
                dto.setSalaryVisible(false);
            }
            dto.setRemark(emp.getRemark());

            return dto;
        }).collect(Collectors.toList());
    }
}

