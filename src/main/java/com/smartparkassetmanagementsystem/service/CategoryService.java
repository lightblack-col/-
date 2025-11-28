package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.CategoryTreeNode;
import com.smartparkassetmanagementsystem.entity.SysCategory;

import java.util.List;

/**
 * 资产分类服务接口
 */
public interface CategoryService {

    /**
     * 获取所有资产分类（平铺列表）
     */
    List<SysCategory> getAllCategories();

    /**
     * 获取资产分类树形结构
     */
    List<CategoryTreeNode> getCategoryTree();

    /**
     * 根据ID获取资产分类
     */
    SysCategory getCategoryById(Long id);

    /**
     * 新增资产分类
     */
    void addCategory(SysCategory category);

    /**
     * 更新资产分类
     */
    void updateCategory(SysCategory category);

    /**
     * 删除资产分类
     */
    void deleteCategory(Long id);
}


