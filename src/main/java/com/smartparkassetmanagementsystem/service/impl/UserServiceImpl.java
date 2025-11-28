package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.entity.SysUserRole;
import com.smartparkassetmanagementsystem.entity.SysDept;
import com.smartparkassetmanagementsystem.entity.SysEmployee;
import com.smartparkassetmanagementsystem.entity.SysPosition;
import com.smartparkassetmanagementsystem.mapper.SysUserMapper;
import com.smartparkassetmanagementsystem.mapper.SysUserRoleMapper;
import com.smartparkassetmanagementsystem.mapper.SysDeptMapper;
import com.smartparkassetmanagementsystem.mapper.SysEmployeeMapper;
import com.smartparkassetmanagementsystem.mapper.SysPositionMapper;
import com.smartparkassetmanagementsystem.service.UserService;
import com.smartparkassetmanagementsystem.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户管理服务实现
 */
@Service
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysDeptMapper deptMapper;
    private final SysEmployeeMapper employeeMapper;
    private final SysPositionMapper positionMapper;
    private final PasswordUtil passwordUtil;

    public UserServiceImpl(SysUserMapper userMapper, SysUserRoleMapper userRoleMapper, 
                          SysDeptMapper deptMapper, SysEmployeeMapper employeeMapper,
                          SysPositionMapper positionMapper, PasswordUtil passwordUtil) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.deptMapper = deptMapper;
        this.employeeMapper = employeeMapper;
        this.positionMapper = positionMapper;
        this.passwordUtil = passwordUtil;
    }

    @Override
    public Page<SysUser> getUserPage(Integer pageNum, Integer pageSize, String username, String realName, Long deptId) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (StringUtils.hasText(realName)) {
            wrapper.like(SysUser::getRealName, realName);
        }
        if (deptId != null) {
            wrapper.eq(SysUser::getDeptId, deptId);
        }
        
        wrapper.orderByDesc(SysUser::getCreateTime);
        return userMapper.selectPage(page, wrapper);
    }

    @Override
    public SysUser getUserById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    @Override
    @Transactional
    public void addUser(SysUser user) {
        // 检查用户名是否重复
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, user.getUsername());
        if (userMapper.selectOne(wrapper) != null) {
            throw new BusinessException(1008, "用户名已存在");
        }

        // 加密密码（如果提供了密码）
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordUtil.encode(user.getPassword()));
        } else {
            // 默认密码
            user.setPassword(passwordUtil.encode("123456"));
        }
        if (!StringUtils.hasText(user.getRealName())) {
            throw new BusinessException(400, "真实姓名不能为空");
        }

        user.setStatus(1); // 默认启用
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    @Override
    @Transactional
    public void addUser(com.smartparkassetmanagementsystem.dto.UserAddRequest request) {
        // 检查用户名是否重复
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, request.getUsername());
        if (userMapper.selectOne(wrapper) != null) {
            throw new BusinessException(1008, "用户名已存在");
        }

        // 验证职级（不能大于A7）
        if (StringUtils.hasText(request.getGradeCode())) {
            String gradeCode = request.getGradeCode().toUpperCase();
            if (!gradeCode.matches("^A[1-9]$")) {
                throw new BusinessException(400, "职级格式不正确，应为A1-A9");
            }
            // 提取数字部分
            int gradeNum = Integer.parseInt(gradeCode.substring(1));
            if (gradeNum > 7) {
                throw new BusinessException(400, "职级不能大于A7");
            }
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setRealName(request.getRealName());
        user.setDeptId(request.getDeptId());
        user.setGradeCode(request.getGradeCode() != null ? request.getGradeCode().toUpperCase() : null);
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(request.getStatus() != null ? request.getStatus() : 1);

        // 加密密码
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordUtil.encode(request.getPassword()));
        } else {
            // 默认密码
            user.setPassword(passwordUtil.encode("123456"));
        }

        if (!StringUtils.hasText(user.getRealName())) {
            throw new BusinessException(400, "真实姓名不能为空");
        }

        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);

        // 自动创建员工档案
        SysEmployee employee = new SysEmployee();
        employee.setUserId(user.getId());
        employee.setDeptId(user.getDeptId());
        employee.setGradeCode(user.getGradeCode());
        employee.setEmploymentStatus(1); // 在职
        employee.setEntryDate(java.time.LocalDate.now());
        employee.setCreateTime(LocalDateTime.now());
        employee.setUpdateTime(LocalDateTime.now());
        
        // 根据gradeCode查找对应的职位
        if (user.getGradeCode() != null && !user.getGradeCode().isBlank()) {
            SysPosition position = positionMapper.selectOne(
                new LambdaQueryWrapper<SysPosition>()
                    .eq(SysPosition::getGradeCode, user.getGradeCode())
            );
            if (position != null) {
                employee.setPositionId(position.getId());
            }
        }
        
        // 如果找不到职位，尝试使用默认职位（A1）
        if (employee.getPositionId() == null) {
            SysPosition defaultPosition = positionMapper.selectOne(
                new LambdaQueryWrapper<SysPosition>()
                    .eq(SysPosition::getGradeCode, "A1")
            );
            if (defaultPosition != null) {
                employee.setPositionId(defaultPosition.getId());
            }
        }
        
        employeeMapper.insert(employee);

        // 分配角色
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            assignRoles(user.getId(), request.getRoleIds());
        }
    }

    @Override
    @Transactional
    public void updateUser(SysUser user) {
        SysUser existUser = userMapper.selectById(user.getId());
        if (existUser == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 如果修改了用户名，检查是否重复
        if (!existUser.getUsername().equals(user.getUsername())) {
            LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUser::getUsername, user.getUsername());
            if (userMapper.selectOne(wrapper) != null) {
                throw new BusinessException(1008, "用户名已存在");
            }
        }

        // 如果提供了新密码，则加密更新
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordUtil.encode(user.getPassword()));
        } else {
            // 不更新密码
            user.setPassword(null);
        }

        if (user.getGradeCode() == null) {
            user.setGradeCode(existUser.getGradeCode());
        }

        if (!StringUtils.hasText(user.getRealName())) {
            throw new BusinessException(400, "真实姓名不能为空");
        }

        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        
        // 删除用户角色关联
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getUserId, id);
        userRoleMapper.delete(wrapper);
        
        userMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void importUsers(MultipartFile file) {
        try {
            // 读取Excel
            List<com.smartparkassetmanagementsystem.dto.UserImportDTO> importList = 
                com.smartparkassetmanagementsystem.util.ExcelUtil.readExcel(
                    file.getInputStream(), 
                    com.smartparkassetmanagementsystem.dto.UserImportDTO.class
                );

            // 导入用户
            for (com.smartparkassetmanagementsystem.dto.UserImportDTO importDTO : importList) {
                // 检查用户名是否已存在
                LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(SysUser::getUsername, importDTO.getUsername());
                if (userMapper.selectOne(wrapper) != null) {
                    continue; // 跳过已存在的用户
                }

                // 创建用户
                SysUser user = new SysUser();
                user.setUsername(importDTO.getUsername());
                user.setRealName(importDTO.getRealName());
                user.setPassword(passwordUtil.encode(
                    StringUtils.hasText(importDTO.getPassword()) ? importDTO.getPassword() : "123456"
                ));
                user.setEmail(importDTO.getEmail());
                user.setPhone(importDTO.getPhone());
                user.setStatus("启用".equals(importDTO.getStatus()) ? 1 : 0);
                
                // TODO: 根据部门名称查询部门ID
                user.setDeptId(1L); // 临时设置
                
                user.setCreateTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());
                userMapper.insert(user);
            }
        } catch (Exception e) {
            throw new BusinessException(500, "导入用户失败：" + e.getMessage());
        }
    }

    @Override
    public void exportUsers(HttpServletResponse response) {
        // 查询所有用户
        List<SysUser> users = userMapper.selectList(null);
        
        // 批量查询部门信息，提高性能
        Set<Long> deptIds = users.stream()
            .map(SysUser::getDeptId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        
        final Map<Long, SysDept> deptMap = deptIds.isEmpty() 
            ? Collections.emptyMap()
            : deptMapper.selectBatchIds(deptIds).stream()
                .collect(Collectors.toMap(SysDept::getId, d -> d));
        
        // 转换为导出DTO
        List<com.smartparkassetmanagementsystem.dto.UserExportDTO> exportList = users.stream().map(user -> {
            com.smartparkassetmanagementsystem.dto.UserExportDTO dto = new com.smartparkassetmanagementsystem.dto.UserExportDTO();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setRealName(user.getRealName());
            dto.setGradeCode(user.getGradeCode() != null ? user.getGradeCode() : "-");
            
            // 查询部门名称
            if (user.getDeptId() != null && deptMap.containsKey(user.getDeptId())) {
                dto.setDeptName(deptMap.get(user.getDeptId()).getDeptName());
            } else {
                dto.setDeptName("-");
            }
            
            dto.setEmail(user.getEmail() != null ? user.getEmail() : "-");
            dto.setPhone(user.getPhone() != null ? user.getPhone() : "-");
            dto.setStatus(user.getStatus() == 1 ? "启用" : "禁用");
            dto.setCreateTime(user.getCreateTime());
            return dto;
        }).collect(Collectors.toList());

        // 生成文件名（包含时间戳）
        String fileName = "用户数据_" + LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
        );

        // 导出Excel
        com.smartparkassetmanagementsystem.util.ExcelUtil.exportExcel(
            response, 
            exportList, 
            com.smartparkassetmanagementsystem.dto.UserExportDTO.class, 
            fileName
        );
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 删除原有角色
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getUserId, userId);
        userRoleMapper.delete(wrapper);

        // 添加新角色
        if (roleIds != null && !roleIds.isEmpty()) {
            List<SysUserRole> userRoles = roleIds.stream().map(roleId -> {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRole.setCreateTime(LocalDateTime.now());
                return userRole;
            }).collect(Collectors.toList());
            
            for (SysUserRole userRole : userRoles) {
                userRoleMapper.insert(userRole);
            }
        }
    }
}

