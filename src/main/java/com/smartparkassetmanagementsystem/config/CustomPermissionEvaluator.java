package com.smartparkassetmanagementsystem.config;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Collection;

/**
 * 自定义权限评估器
 * 管理员自动拥有所有权限
 */
@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null) {
            return false;
        }

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
            .anyMatch(auth -> {
                String authority = auth.getAuthority();
                return authority.equals("ROLE_ADMIN") || 
                       authority.equals("*") ||
                       authority.equals("ROLE_admin") ||
                       authority.toLowerCase().contains("admin");
            });
        
        if (isAdmin) {
            return true; // 管理员拥有所有权限
        }

        // 检查是否有具体权限
        if (permission != null) {
            String permissionString = permission.toString();
            return authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals(permissionString));
        }

        return false;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        return hasPermission(authentication, null, permission);
    }
}

