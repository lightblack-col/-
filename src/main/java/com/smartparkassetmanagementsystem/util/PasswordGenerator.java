package com.smartparkassetmanagementsystem.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码生成工具类
 * 用于生成BCrypt加密的密码哈希值
 * 
 * 使用方法：
 * 1. 直接运行main方法
 * 2. 输入要加密的密码
 * 3. 复制输出的哈希值到数据库或配置文件中
 */
public class PasswordGenerator {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 默认密码：123456
        String defaultPassword = "123456";
        String encodedPassword = encoder.encode(defaultPassword);
        
        System.out.println("=========================================");
        System.out.println("密码生成工具");
        System.out.println("=========================================");
        System.out.println("原始密码: " + defaultPassword);
        System.out.println("BCrypt哈希: " + encodedPassword);
        System.out.println("=========================================");
        System.out.println();
        System.out.println("SQL更新语句示例：");
        System.out.println("UPDATE sys_user SET password = '" + encodedPassword + "' WHERE username = 'admin';");
        System.out.println();
        
        // 如果需要生成其他密码，可以取消下面的注释
        /*
        if (args.length > 0) {
            String customPassword = args[0];
            String customEncoded = encoder.encode(customPassword);
            System.out.println("自定义密码: " + customPassword);
            System.out.println("BCrypt哈希: " + customEncoded);
        }
        */
    }
}

