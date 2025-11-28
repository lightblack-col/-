package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.EmployeeDTO;
import com.smartparkassetmanagementsystem.dto.EmployeeOptionDTO;
import com.smartparkassetmanagementsystem.dto.EmployeeSaveRequest;

import java.util.List;

public interface EmployeeService {
    /**
     * 获取员工列表
     * @param includeSalary 是否包含薪资信息
     */
    List<EmployeeDTO> getEmployeeList(boolean includeSalary);

    /**
     * 获取单个员工档案
     */
    EmployeeDTO getEmployeeProfile(Long userId, boolean includeSalary);

    /**
     * 保存或更新员工档案
     */
    void saveEmployee(EmployeeSaveRequest request);

    /**
     * 删除员工档案
     */
    void deleteEmployee(Long id);

    /**
     * 获取员工选项（用于部门负责人选择等场景）
     */
    List<EmployeeOptionDTO> getEmployeeOptions();
}

