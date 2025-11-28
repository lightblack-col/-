package com.smartparkassetmanagementsystem.common.enums;

/**
 * 审批模块类型
 */
public enum ApprovalModuleType {
    PURCHASE("purchase", "资产申购", "/asset/purchase"),
    BORROW("borrow", "资产领用", "/asset/borrow"),
    REPAIR("repair", "资产维修", "/asset/repair"),
    SCRAP("scrap", "资产报废", "/asset/scrap");

    private final String code;
    private final String name;
    private final String route;

    ApprovalModuleType(String code, String name, String route) {
        this.code = code;
        this.name = name;
        this.route = route;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getRoute() {
        return route;
    }

    public static ApprovalModuleType fromCode(String code) {
        for (ApprovalModuleType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}

