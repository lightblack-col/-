package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.dto.CategoryTreeNode;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.entity.SysCategory;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.mapper.SysCategoryMapper;
import com.smartparkassetmanagementsystem.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 资产分类服务实现
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final SysCategoryMapper categoryMapper;
    private final SysAssetMapper assetMapper;

    public CategoryServiceImpl(SysCategoryMapper categoryMapper, SysAssetMapper assetMapper) {
        this.categoryMapper = categoryMapper;
        this.assetMapper = assetMapper;
    }

    @Override
    public List<SysCategory> getAllCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<SysCategory>()
            .orderByAsc(SysCategory::getOrderNum, SysCategory::getId));
    }

    @Override
    public List<CategoryTreeNode> getCategoryTree() {
        List<SysCategory> categories = getAllCategories();
        Map<Long, CategoryTreeNode> nodeMap = categories.stream()
            .map(this::convertToNode)
            .collect(Collectors.toMap(CategoryTreeNode::getId, node -> node));

        List<CategoryTreeNode> roots = nodeMap.values().stream()
            .filter(node -> {
                SysCategory category = categories.stream()
                    .filter(item -> Objects.equals(item.getId(), node.getId()))
                    .findFirst()
                    .orElse(null);
                return category == null || category.getParentId() == null || category.getParentId() == 0;
            })
            .sorted(Comparator.comparing(CategoryTreeNode::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(CategoryTreeNode::getId))
            .collect(Collectors.toList());

        categories.forEach(category -> {
            if (category.getParentId() != null && category.getParentId() != 0) {
                CategoryTreeNode parent = nodeMap.get(category.getParentId());
                CategoryTreeNode current = nodeMap.get(category.getId());
                if (parent != null && current != null) {
                    parent.getChildren().add(current);
                    parent.getChildren().sort(Comparator.comparing(CategoryTreeNode::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(CategoryTreeNode::getId));
                }
            }
        });

        return roots;
    }

    @Override
    public SysCategory getCategoryById(Long id) {
        return categoryMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCategory(SysCategory category) {
        if (category == null) {
            throw new BusinessException("分类信息不能为空");
        }

        // 校验同一父节点下名称是否重复
        Long count = categoryMapper.selectCount(new LambdaQueryWrapper<SysCategory>()
            .eq(SysCategory::getParentId, category.getParentId() == null ? 0L : category.getParentId())
            .eq(SysCategory::getCategoryName, category.getCategoryName()));
        if (count != null && count > 0) {
            throw new BusinessException("同一级别下已存在相同的分类名称");
        }

        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        categoryMapper.insert(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(SysCategory category) {
        if (category == null || category.getId() == null) {
            throw new BusinessException("分类ID不能为空");
        }

        // 校验同一父节点下名称是否重复
        Long count = categoryMapper.selectCount(new LambdaQueryWrapper<SysCategory>()
            .eq(SysCategory::getParentId, category.getParentId() == null ? 0L : category.getParentId())
            .eq(SysCategory::getCategoryName, category.getCategoryName())
            .ne(SysCategory::getId, category.getId()));
        if (count != null && count > 0) {
            throw new BusinessException("同一级别下已存在相同的分类名称");
        }

        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        categoryMapper.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        if (id == null) {
            throw new BusinessException("分类ID不能为空");
        }

        Long childCount = categoryMapper.selectCount(new LambdaQueryWrapper<SysCategory>()
            .eq(SysCategory::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BusinessException("存在子分类，无法删除");
        }

        Long assetCount = assetMapper.selectCount(new LambdaQueryWrapper<SysAsset>()
            .eq(SysAsset::getCategoryId, id));
        if (assetCount != null && assetCount > 0) {
            throw new BusinessException("该分类已关联资产，无法删除");
        }

        categoryMapper.deleteById(id);
    }

    private CategoryTreeNode convertToNode(SysCategory category) {
        CategoryTreeNode node = new CategoryTreeNode();
        node.setId(category.getId());
        node.setCategoryName(category.getCategoryName());
        node.setCategoryCode(category.getCategoryCode());
        node.setDescription(category.getDescription());
        node.setOrderNum(category.getOrderNum());
        node.setStatus(category.getStatus());
        return node;
    }
}


