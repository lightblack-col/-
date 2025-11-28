package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.CategoryTreeNode;
import com.smartparkassetmanagementsystem.entity.SysCategory;
import com.smartparkassetmanagementsystem.service.CategoryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资产分类控制器
 */
@RestController
@RequestMapping("/api/asset/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 获取资产分类列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:category')")
    public Result<List<SysCategory>> getCategoryList() {
        return Result.success(categoryService.getAllCategories());
    }

    /**
     * 获取资产分类树
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('asset:category')")
    public Result<List<CategoryTreeNode>> getCategoryTree() {
        return Result.success(categoryService.getCategoryTree());
    }

    /**
     * 获取分类详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:category')")
    public Result<SysCategory> getCategoryById(@PathVariable Long id) {
        return Result.success(categoryService.getCategoryById(id));
    }

    /**
     * 新增分类
     */
    @PostMapping
    @PreAuthorize("hasAuthority('asset:category')")
    public Result<?> addCategory(@RequestBody SysCategory category) {
        categoryService.addCategory(category);
        return Result.success("新增分类成功");
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:category')")
    public Result<?> updateCategory(@PathVariable Long id, @RequestBody SysCategory category) {
        category.setId(id);
        categoryService.updateCategory(category);
        return Result.success("更新分类成功");
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:category')")
    public Result<?> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success("删除分类成功");
    }
}


