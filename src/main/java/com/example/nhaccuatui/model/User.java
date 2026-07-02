package com.example.nhaccuatui.model;

public class User {
    private int userId;
    private String email;
    private String password;
    private String fullName;
    private String avatar;
    private String role;
    private boolean isActive;

    // Constructor đầy đủ (7 tham số)
    public User(int userId, String email, String password, String fullName, String avatar, String role, boolean isActive) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.avatar = avatar;
        this.role = role;
        this.isActive = isActive;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }




    // Getters
    public int getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getAvatar() { return avatar; }
    public String getRole() { return role; }
    public boolean isActive() { return isActive; }

    @Override
    public String toString() {
        return email + " - " + (fullName != null ? fullName : "Chưa đặt tên") +
                " (" + role + ")";
    }
}