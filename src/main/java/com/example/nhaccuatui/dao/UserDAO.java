package com.example.nhaccuatui.dao;

import com.example.nhaccuatui.model.User;
import com.example.nhaccuatui.service.DBConnection;
import com.example.nhaccuatui.util.PasswordHash;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    /**
     * Đăng nhập người dùng
     */
    public User login(String email, String password) {
        String sql = "SELECT user_id, email, password, full_name, avatar, role, is_active " +
                "FROM users WHERE email = ? AND is_active = TRUE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String hashedPassword = rs.getString("password");
                if (PasswordHash.check(password, hashedPassword)) {
                    // Dùng constructor đầy đủ (7 tham số)
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("email"),
                            hashedPassword,                    // password (hashed)
                            rs.getString("full_name"),
                            rs.getString("avatar"),
                            rs.getString("role"),
                            rs.getBoolean("is_active")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Sai email/mật khẩu hoặc tài khoản bị khóa
    }

    /**
     * Lấy tất cả người dùng (dùng trong Admin Panel)
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, email, full_name, avatar, role, is_active FROM users ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("email"),
                        null, // không cần password
                        rs.getString("full_name"),
                        rs.getString("avatar"),
                        rs.getString("role"),
                        rs.getBoolean("is_active")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Thêm người dùng mới (dùng trong Admin)
     */
    public boolean insertUser(String email, String password, String fullName) {
        String hashed = PasswordHash.hashPassword(password);
        String sql = "INSERT INTO users (email, password, full_name, role, is_active) VALUES (?, ?, ?, 'USER', TRUE)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, hashed);
            ps.setString(3, fullName != null && !fullName.isEmpty() ? fullName : null);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Xóa người dùng (soft delete hoặc hard delete)
     */
    public boolean deleteUser(String email) {
        // Không cho xóa admin chính
        if ("admin@nct.com".equalsIgnoreCase(email)) {
            return false;
        }

        String sql = "DELETE FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Cập nhật vai trò thành Admin
     */
    public boolean promoteToAdmin(String email) {
        String sql = "UPDATE users SET role = 'ADMIN' WHERE email = ? AND role = 'USER'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Cập nhật thông tin người dùng (tên, avatar, v.v.)
     */
    public boolean updateUser(int userId, String fullName, String avatar) {
        String sql = "UPDATE users SET full_name = ?, avatar = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, avatar);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Kiểm tra email đã tồn tại chưa
     */
    public boolean isEmailExists(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}