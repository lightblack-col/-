package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 资产分类树节点
 */
@Data
public class CategoryTreeNode {
    private Long id;
    private String categoryName;
    private String categoryCode;
    private String description;
    private Integer orderNum;
    private Integer status;
    private List<CategoryTreeNode> children = new ArrayList<>();
}


