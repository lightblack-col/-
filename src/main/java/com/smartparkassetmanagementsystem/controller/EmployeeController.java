package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.dto.EmployeeDTO;
import com.smartparkassetmanagementsystem.dto.EmployeeOptionDTO;
import com.smartparkassetmanagementsystem.dto.EmployeeSaveRequest;
import com.smartparkassetmanagementsystem.service.EmployeeService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 员工档案控制器
 */
@RestController
@RequestMapping("/api/hr/employee")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * 查询员工列表（管理员）
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('hr:employee:list')")
    public Result<List<EmployeeDTO>> getEmployeeList() {
        return Result.success(employeeService.getEmployeeList(true));
    }

    /**
     * 员工下拉选项（含职级）
     */
    @GetMapping("/options")
    @PreAuthorize("hasAnyAuthority('hr:employee:list','system:dept:list','system:dept:edit','complaint:list','complaint:handle')")
    public Result<List<EmployeeOptionDTO>> getEmployeeOptions() {
        return Result.success(employeeService.getEmployeeOptions());
    }

    /**
     * 查看个人档案
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Result<EmployeeDTO> getMyProfile() {
        Long userId = UserContext.getCurrentUserId();
        boolean includeSalary = true;
        return Result.success(employeeService.getEmployeeProfile(userId, includeSalary));
    }

    /**
     * 查看单个员工档案
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('hr:employee:list')")
    public Result<EmployeeDTO> getEmployee(@PathVariable Long userId) {
        return Result.success(employeeService.getEmployeeProfile(userId, true));
    }

    /**
     * 新增或更新员工档案
     */
    @PostMapping
    @PreAuthorize("hasAuthority('hr:employee:edit')")
    public Result<?> saveEmployee(@RequestBody EmployeeSaveRequest request) {
        employeeService.saveEmployee(request);
        return Result.success();
    }

    /**
     * 删除员工档案
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('hr:employee:edit')")
    public Result<?> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return Result.success();
    }
}

