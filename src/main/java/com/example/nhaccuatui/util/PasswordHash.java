// src/main/java/com/example/nhaccuatui/util/PasswordHash.java
package com.example.nhaccuatui.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class để mã hóa và kiểm tra mật khẩu
 * Hỗ trợ cả tên gọi phổ biến: hashPassword / checkPassword
 */
public class PasswordHash {

    private static final int WORKLOAD = 12; // Càng cao càng an toàn

    /**
     * Mã hóa mật khẩu (tên phổ biến)
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            return null;
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORKLOAD));
    }

    /**
     * Kiểm tra mật khẩu (tên phổ biến)
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false; // Hash không hợp lệ
        }
    }

    // === Giữ lại tên cũ của bạn (tương thích ngược) ===
    public static String hash(String password) {
        return hashPassword(password);
    }

    public static boolean check(String password, String hashed) {
        return checkPassword(password, hashed);
    }
}