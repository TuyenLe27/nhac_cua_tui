package com.example.nhaccuatui.service;
import com.example.nhaccuatui.controller.HomeUserController;
import com.example.nhaccuatui.model.PlayList;
import com.example.nhaccuatui.model.SongChartItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class PlaylistService {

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


    // ===================================================================
    // 1. LẤY DANH SÁCH PLAYLIST CỦA USER
    // ===================================================================
    public ObservableList<PlayList> getPlaylistsByUser(int userId) {
        ObservableList<PlayList> playlists = FXCollections.observableArrayList();
        String sql = """
            SELECT 
                p.playlist_id,
                p.title,
                p.cover_image,
                p.is_public,
                COUNT(ps.song_id) AS song_count
            FROM user_playlists p
            LEFT JOIN playlist_songs ps ON p.playlist_id = ps.playlist_id
            WHERE p.user_id = ?
            GROUP BY p.playlist_id
            ORDER BY p.created_at DESC
            """;

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                PlayList pl = new PlayList(
                        rs.getInt("playlist_id"),
                        rs.getString("title"),
                        rs.getString("cover_image"),
                        rs.getBoolean("is_public"),
                        rs.getInt("song_count")
                );
                playlists.add(pl);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy playlist: " + e.getMessage());
            e.printStackTrace();
        }
        return playlists;
    }

    // ===================================================================
    // 2. LẤY BÀI HÁT TRONG PLAYLIST (CHO SONG LIST)
    // ===================================================================
    public ObservableList<SongChartItem> getSongsInPlaylist(int playlistId) {
        ObservableList<SongChartItem> songs = FXCollections.observableArrayList();
        String sql = """
            SELECT 
                s.song_id,
                s.title,
                a.name AS artist_name,
                s.duration,
                s.cover_image,
                ps.position
            FROM playlist_songs ps
            JOIN songs s ON ps.song_id = s.song_id
            LEFT JOIN artists a ON s.artist_id = a.artist_id
            WHERE ps.playlist_id = ?
            AND s.is_active = TRUE
            ORDER BY ps.position ASC
            """;

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, playlistId);
            ResultSet rs = pstmt.executeQuery();

            int index = 1;
            while (rs.next()) {
                SongChartItem item = new SongChartItem(
                        index++,
                        rs.getString("title"),
                        rs.getString("artist_name"),
                        rs.getInt("duration"),
                        rs.getString("cover_image"),
                        rs.getInt("song_id")  // Để play song
                );
                songs.add(item);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy bài hát playlist: " + e.getMessage());
            e.printStackTrace();
        }
        return songs;
    }

    // ===================================================================
    // 3. TẠO PLAYLIST MỚI
    // ===================================================================
    public int createPlaylist(int userId, String title) {
        String sql = "INSERT INTO user_playlists (user_id, title) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, title);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);  // Trả về playlist_id mới
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tạo playlist: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;  // Lỗi
    }

    // ===================================================================
    // 4. XÓA PLAYLIST (CASCADE sẽ xóa bài hát)
    // ===================================================================
    public boolean deletePlaylist(int playlistId, int userId) {
        String sql = "DELETE FROM user_playlists WHERE playlist_id = ? AND user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, playlistId);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi xóa playlist: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ===================================================================
    // 5. THÊM BÀI HÁT VÀO PLAYLIST
    // ===================================================================
    public boolean addSongToPlaylist(int playlistId, int songId) {
        // Kiểm tra đã tồn tại chưa
        String checkSql = "SELECT COUNT(*) FROM playlist_songs WHERE playlist_id = ? AND song_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement checkPstmt = conn.prepareStatement(checkSql)) {
            checkPstmt.setInt(1, playlistId);
            checkPstmt.setInt(2, songId);
            ResultSet rs = checkPstmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return false;  // Đã tồn tại
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Thêm mới
        String sql = """
            INSERT INTO playlist_songs (playlist_id, song_id, position)
            VALUES (?, ?, COALESCE((SELECT MAX(position) FROM playlist_songs WHERE playlist_id = ?), 0) + 1)
            """;
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, playlistId);
            pstmt.setInt(2, songId);
            pstmt.setInt(3, playlistId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi thêm bài hát: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ===================================================================
    // 6. XÓA BÀI HÁT KHỎI PLAYLIST
    // ===================================================================
    public boolean removeSongFromPlaylist(int playlistId, int songId) {
        String sql = "DELETE FROM playlist_songs WHERE playlist_id = ? AND song_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, playlistId);
            pstmt.setInt(2, songId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi xóa bài hát: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ===================================================================
    // 7. ĐẾM SỐ BÀI HÁT TRONG PLAYLIST
    // ===================================================================
    public int getSongCount(int playlistId) {
        String sql = "SELECT COUNT(*) FROM playlist_songs WHERE playlist_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, playlistId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi đếm bài hát: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    // ===================================================================
    // 8. CẬP NHẬT TÊN PLAYLIST
    // ===================================================================
    public boolean updatePlaylistTitle(int playlistId, String newTitle) {
        String sql = "UPDATE user_playlists SET title = ? WHERE playlist_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newTitle);
            pstmt.setInt(2, playlistId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật tên: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    public String getPlaylistName(int playlistId) {
        String sql = "SELECT title FROM user_playlists WHERE playlist_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, playlistId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("title");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown Playlist";
    }
}