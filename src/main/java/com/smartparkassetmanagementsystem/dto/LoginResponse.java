package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.util.List;

/**
 * 登录响应DTO
 */
@Data
public class LoginResponse {
    private String token;
    private UserInfo userInfo;

    @Data
    public static class UserInfo {
        private Long id;
        private String username;
        private String realName;
        private String role;
        private List<String> roles;
        private List<String> permissions;
        private String gradeCode;
        private String gradeName;
        private String defaultRouter;
    }
}

