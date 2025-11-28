package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 权限表
 */
@Data
@TableName("sys_permission")
public class SysPermission {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * 权限编码
     */
    private String permissionCode;

    /**
     * 父权限ID，0表示顶级
     */
    private Long parentId;

    /**
     * 类型：1-菜单，2-按钮/接口
     */
    private Integer type;

    /**
     * 路由路径（菜单类型）
     */
    private String path;

    /**
     * 组件路径（菜单类型）
     */
    private String component;

    /**
     * 图标
     */
    private String icon;

    /**
     * API路径（按钮/接口类型）
     */
    private String apiPath;

    /**
     * HTTP方法（GET/POST/PUT/DELETE）
     */
    private String method;

    /**
     * 排序号
     */
    private Integer orderNum;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 子权限列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<SysPermission> children;
}

