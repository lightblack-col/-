package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.dto.ChangePasswordRequest;
import com.smartparkassetmanagementsystem.dto.LoginRequest;
import com.smartparkassetmanagementsystem.dto.LoginResponse;
import com.smartparkassetmanagementsystem.dto.UpdateProfileRequest;
import com.smartparkassetmanagementsystem.entity.*;
import com.smartparkassetmanagementsystem.mapper.*;
import com.smartparkassetmanagementsystem.service.AuthService;
import com.smartparkassetmanagementsystem.util.JwtUtil;
import com.smartparkassetmanagementsystem.util.PasswordUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 认证服务实现
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysEmployeeMapper employeeMapper;
    private final SysPositionMapper positionMapper;
    private final SysPositionPermissionMapper positionPermissionMapper;
    private final SysDeptMapper deptMapper;
    private final JwtUtil jwtUtil;
    private final PasswordUtil passwordUtil;

    public AuthServiceImpl(SysUserMapper userMapper,
                           SysUserRoleMapper userRoleMapper,
                           SysRoleMapper roleMapper,
                           SysRolePermissionMapper rolePermissionMapper,
                           SysPermissionMapper permissionMapper,
                           SysEmployeeMapper employeeMapper,
                           SysPositionMapper positionMapper,
                           SysPositionPermissionMapper positionPermissionMapper,
                           SysDeptMapper deptMapper,
                           JwtUtil jwtUtil,
                           PasswordUtil passwordUtil) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.permissionMapper = permissionMapper;
        this.employeeMapper = employeeMapper;
        this.positionMapper = positionMapper;
        this.positionPermissionMapper = positionPermissionMapper;
        this.deptMapper = deptMapper;
        this.jwtUtil = jwtUtil;
        this.passwordUtil = passwordUtil;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        SysUser user = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername())
        );

        if (user == null) {
            throw new BusinessException(1001, "用户名或密码错误");
        }

        // 验证密码
        boolean passwordMatches = passwordUtil.matches(request.getPassword(), user.getPassword());
        if (!passwordMatches) {
            // 添加调试日志
            System.out.println("密码验证失败 - 用户名: " + request.getUsername());
            System.out.println("输入的密码: " + request.getPassword());
            System.out.println("数据库中的哈希值: " + user.getPassword());
            throw new BusinessException(1001, "用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(1002, "用户已被禁用");
        }

        // 查询用户的角色
        List<SysUserRole> userRoles = userRoleMapper.selectList(
            new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, user.getId())
        );

        List<String> roleCodes = new ArrayList<>();
        Set<String> permissionSet = new LinkedHashSet<>();
        
        // 如果是admin用户，给予所有权限
        boolean isAdmin = "admin".equalsIgnoreCase(user.getUsername());
        
        if (isAdmin) {
            roleCodes.add("ADMIN");
            // 管理员拥有所有权限，这里不设置具体权限，在JwtAuthenticationFilter中处理
        } else {
            // 查询角色和权限
            for (SysUserRole userRole : userRoles) {
                SysRole role = roleMapper.selectById(userRole.getRoleId());
                if (role != null && role.getStatus() == 1) {
                    roleCodes.add(role.getRoleCode());
                    
                    // 查询角色的权限
                    List<SysRolePermission> rolePermissions = rolePermissionMapper.selectList(
                        new LambdaQueryWrapper<SysRolePermission>()
                            .eq(SysRolePermission::getRoleId, role.getId())
                    );
                    
                    for (SysRolePermission rolePermission : rolePermissions) {
                        SysPermission permission = permissionMapper.selectById(rolePermission.getPermissionId());
                        if (permission != null && permission.getStatus() == 1 && permission.getType() == 2) {
                            // 只添加按钮/接口类型的权限
                            permissionSet.add(permission.getPermissionCode());
                        }
                    }
                }
            }
        }

        // 如果没有角色，默认设置为USER
        if (roleCodes.isEmpty()) {
            roleCodes.add("USER");
        }

        String gradeCode = null;
        String gradeName = null;
        String defaultRouter = null;
        Long deptId = null;

        // 职级绑定权限模板
        SysEmployee employee = employeeMapper.selectOne(
            new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUserId, user.getId())
        );
        
        // 如果员工档案不存在，自动创建一个
        if (employee == null) {
            employee = new SysEmployee();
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
        }
        
        if (employee != null) {
            deptId = employee.getDeptId();
            if (employee.getPositionId() != null) {
                SysPosition position = positionMapper.selectById(employee.getPositionId());
                if (position != null) {
                    gradeCode = position.getGradeCode();
                    gradeName = position.getPositionName();
                    defaultRouter = position.getDefaultRouter();
                    List<SysPosition> gradePositions = positionMapper.selectList(
                        new LambdaQueryWrapper<SysPosition>()
                            .le(SysPosition::getGradeOrder, position.getGradeOrder())
                    );
                    if (!gradePositions.isEmpty()) {
                        List<Long> templateIds = gradePositions.stream()
                            .map(SysPosition::getId)
                            .collect(Collectors.toList());
                        List<SysPositionPermission> positionPermissions = positionPermissionMapper.selectList(
                            new LambdaQueryWrapper<SysPositionPermission>().in(SysPositionPermission::getPositionId, templateIds)
                        );
                        for (SysPositionPermission template : positionPermissions) {
                            permissionSet.add(template.getPermissionCode());
                        }
                    }
                }
            }
            // 如果员工档案中有职级但没有职位，使用员工档案中的职级
            if (gradeCode == null && employee.getGradeCode() != null) {
                gradeCode = employee.getGradeCode();
            }
        }

        if (gradeCode == null) {
            gradeCode = user.getGradeCode();
        }
        int gradeRank = resolveGradeRank(gradeCode);
        SysDept dept = null;
        if (deptId == null && employee != null) {
            deptId = employee.getDeptId();
        }
        if (deptId == null) {
            deptId = user.getDeptId();
        }
        if (deptId != null) {
            dept = deptMapper.selectById(deptId);
        }
        
        // 检查是否是部门负责人
        boolean isDeptLeader = false;
        if (dept != null && dept.getLeaderId() != null && dept.getLeaderId().equals(user.getId())) {
            isDeptLeader = true;
        }
        
        if (dept != null) {
            String deptName = dept.getDeptName() == null ? "" : dept.getDeptName();
            String deptCode = dept.getDeptCode() == null ? "" : dept.getDeptCode();
            if (deptName.contains("稽查") || deptCode.toUpperCase().contains("DEPT005")) {
                permissionSet.add("complaint:list");
                permissionSet.add("complaint:handle");
            }
        }

        // 基础功能所有登录用户可用
        permissionSet.add("dashboard:view");
        
        // A6及以上职级用户或部门负责人拥有更多权限
        if (gradeRank >= 6 || isDeptLeader) {
            permissionSet.add("hr:employee:self");
            permissionSet.add("complaint:submit");
            permissionSet.add("promotion:apply");
            permissionSet.add("promotion:list");
            permissionSet.add("promotion:detail");
            permissionSet.add("booking:calendar");
            permissionSet.add("booking:list");
            permissionSet.add("booking:add");
            permissionSet.add("booking:cancel");
            permissionSet.add("booking:my");
            permissionSet.add("asset:list");
            permissionSet.add("asset:detail");
            permissionSet.add("asset:ledger:view");
            permissionSet.add("asset:purchase:list");
            permissionSet.add("asset:purchase:detail");
            permissionSet.add("asset:borrow:list");
            permissionSet.add("asset:borrow:detail");
            permissionSet.add("asset:borrow:add");
            permissionSet.add("asset:repair:list");
            permissionSet.add("asset:repair:detail");
            permissionSet.add("asset:repair:add");
            permissionSet.add("asset:scrap:list");
            permissionSet.add("asset:scrap:detail");
            permissionSet.add("workflow:approval:view");
            
            // 部门负责人额外权限
            if (isDeptLeader) {
                permissionSet.add("asset:purchase:approve");
                permissionSet.add("asset:borrow:approve");
                permissionSet.add("asset:repair:approve");
                permissionSet.add("asset:scrap:approve");
                permissionSet.add("workflow:approval:handle");
                permissionSet.add("promotion:vote");
            }
        }
        
        // A7及以上职级用户拥有所有权限
        if (gradeRank >= 7) {
            permissionSet.add("hr:employee:list");
            permissionSet.add("hr:employee:edit");
            permissionSet.add("hr:employee:self");
            permissionSet.add("hr:position:list");
            permissionSet.add("hr:position:edit");
            permissionSet.add("complaint:submit");
            permissionSet.add("complaint:list");
            permissionSet.add("complaint:handle");
            permissionSet.add("promotion:apply");
            permissionSet.add("promotion:list");
            permissionSet.add("promotion:vote");
            permissionSet.add("promotion:detail");
            permissionSet.add("booking:calendar");
            permissionSet.add("booking:list");
            permissionSet.add("booking:add");
            permissionSet.add("booking:cancel");
            permissionSet.add("booking:my");
            permissionSet.add("asset:list");
            permissionSet.add("asset:detail");
            permissionSet.add("asset:add");
            permissionSet.add("asset:edit");
            permissionSet.add("asset:delete");
            permissionSet.add("asset:import");
            permissionSet.add("asset:export");
            permissionSet.add("asset:ledger:view");
            permissionSet.add("asset:purchase:list");
            permissionSet.add("asset:purchase:detail");
            permissionSet.add("asset:purchase:add");
            permissionSet.add("asset:purchase:approve");
            permissionSet.add("asset:purchase:purchase");
            permissionSet.add("asset:borrow:list");
            permissionSet.add("asset:borrow:detail");
            permissionSet.add("asset:borrow:add");
            permissionSet.add("asset:borrow:approve");
            permissionSet.add("asset:borrow:return");
            permissionSet.add("asset:repair:list");
            permissionSet.add("asset:repair:detail");
            permissionSet.add("asset:repair:add");
            permissionSet.add("asset:repair:approve");
            permissionSet.add("asset:repair:assign");
            permissionSet.add("asset:repair:complete");
            permissionSet.add("asset:repair:confirm");
            permissionSet.add("asset:repair:accept");
            permissionSet.add("asset:repair:my");
            permissionSet.add("asset:repair:my:list");
            permissionSet.add("asset:scrap:list");
            permissionSet.add("asset:scrap:detail");
            permissionSet.add("asset:scrap:add");
            permissionSet.add("asset:scrap:approve");
            permissionSet.add("asset:scrap:execute");
            permissionSet.add("workflow:approval:view");
            permissionSet.add("workflow:approval:handle");
        } else {
            if (gradeRank >= 2) {
                permissionSet.add("booking:calendar");
            }
            if (gradeRank >= 5) {
                permissionSet.add("booking:list");
            }
        }

        List<String> permissions = new ArrayList<>(permissionSet);

        if (defaultRouter == null || defaultRouter.isBlank()) {
            defaultRouter = "/dashboard";
        }

        // 生成JWT令牌（包含权限列表）
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), 
            roleCodes.get(0), permissions);

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);

        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setRole(roleCodes.get(0));
        userInfo.setRoles(roleCodes);
        userInfo.setPermissions(permissions);
        userInfo.setGradeCode(gradeCode);
        userInfo.setGradeName(gradeName);
        userInfo.setDefaultRouter(defaultRouter);
        response.setUserInfo(userInfo);

        return response;
    }

    private int resolveGradeRank(String gradeCode) {
        if (gradeCode == null) {
            return 0;
        }
        return switch (gradeCode.toUpperCase()) {
            case "A1" -> 1;
            case "A2" -> 2;
            case "A3" -> 3;
            case "A4" -> 4;
            case "A5" -> 5;
            case "A6" -> 6;
            case "A7" -> 7;
            case "A8" -> 8;
            case "A9" -> 9;
            default -> 0;
        };
    }

    @Override
    public SysUser getCurrentUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在或已被删除");
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public SysUser updateProfile(Long userId, UpdateProfileRequest request) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在或已被删除");
        }

        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);

        user.setPassword(null);
        return user;
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在或已被删除");
        }

        if (!passwordUtil.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException(1003, "当前密码不正确");
        }

        if (!Objects.equals(request.getNewPassword(), request.getConfirmPassword())) {
            throw new BusinessException(1004, "两次输入的密码不一致");
        }

        if (passwordUtil.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException(1005, "新密码不能与旧密码相同");
        }

        user.setPassword(passwordUtil.encode(request.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
}

