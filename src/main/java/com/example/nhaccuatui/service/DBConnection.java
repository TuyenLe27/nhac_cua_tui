// src/main/java/com/example/nhaccuatui/service/DBConnection.java
package com.example.nhaccuatui.service;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/nhaccuatui_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "12345678"; // THAY ĐỔI

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // LẤY URL THỰC TẾ CỦA FILE NHẠC TRONG resources
    // DBConnection.java → getSongFilePath()
    public static String getSongFilePath(String dbPath) {
        // dbPath = "/music/song.mp3" hoặc "/images/cover.jpg"
        String projectPath = System.getProperty("user.dir");
        String fullPath = projectPath + "/src/main/resources/com/example/nhaccuatui" + dbPath;

        File file = new File(fullPath);
        if (file.exists() && file.isFile()) {
            try {
                return file.toURI().toURL().toExternalForm();
            } catch (MalformedURLException e) {
                e.printStackTrace();
            }
        }

        // Fallback: dùng classloader
        URL resource = DBConnection.class.getResource("/com/example/nhaccuatui" + dbPath);
        return resource != null ? resource.toExternalForm() : null;
    }
}