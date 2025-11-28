package com.smartparkassetmanagementsystem;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 测试数据库中的哈希值
        String dbHash = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iw9hQbBm";
        String password = "123456";
        
        System.out.println("=========================================");
        System.out.println("密码验证测试");
        System.out.println("=========================================");
        System.out.println("数据库中的哈希值: " + dbHash);
        System.out.println("测试密码: " + password);
        System.out.println("验证结果: " + encoder.matches(password, dbHash));
        System.out.println("=========================================");
        
        // 如果验证失败，生成新的哈希值
        if (!encoder.matches(password, dbHash)) {
            System.out.println("\n验证失败！生成新的哈希值：");
            String newHash = encoder.encode(password);
            System.out.println("新哈希值: " + newHash);
            System.out.println("\nSQL更新语句：");
            System.out.println("UPDATE sys_user SET password = '" + newHash + "' WHERE username = 'admin';");
            System.out.println("UPDATE sys_user SET password = '" + newHash + "' WHERE username = 'manager';");
            System.out.println("UPDATE sys_user SET password = '" + newHash + "' WHERE username = 'user';");
            System.out.println("UPDATE sys_user SET password = '" + newHash + "' WHERE username = 'repair';");
        } else {
            System.out.println("\n验证成功！密码哈希值正确。");
        }
    }
}

