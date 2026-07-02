package com.example.nhaccuatui.dao;

import com.example.nhaccuatui.model.Song;
import com.example.nhaccuatui.service.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SongDAO {
    public List<Song> getAllActive() {
        List<Song> list = new ArrayList<>();
        String sql = """
            SELECT s.*, ar.name AS artist_name, al.title AS album_title, g.name AS genre_name
            FROM songs s
            LEFT JOIN artists ar ON s.artist_id = ar.artist_id
            LEFT JOIN albums al ON s.album_id = al.album_id
            LEFT JOIN genres g ON s.genre_id = g.genre_id
            WHERE s.is_active = TRUE
            ORDER BY s.upload_date DESC
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Song(
                        rs.getInt("song_id"),
                        rs.getString("title"),
                        rs.getObject("artist_id", Integer.class),
                        rs.getString("artist_name"),
                        rs.getObject("album_id", Integer.class),
                        rs.getString("album_title"),
                        rs.getObject("genre_id", Integer.class),
                        rs.getString("genre_name"),
                        rs.getInt("duration"),
                        rs.getString("file_path"),
                        rs.getString("cover_image"),
                        rs.getString("lyrics"),
                        rs.getInt("play_count"),
                        rs.getBoolean("is_active")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean update(Song s) {
        String sql = """
            UPDATE songs SET title = ?, artist_id = ?, album_id = ?, genre_id = ?, 
            duration = ?, file_path = ?, cover_image = ?, lyrics = ?, is_active = ?
            WHERE song_id = ?
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getTitle());
            ps.setObject(2, s.getArtistId());
            ps.setObject(3, s.getAlbumId());
            ps.setObject(4, s.getGenreId());
            ps.setInt(5, s.getDuration());
            ps.setString(6, s.getFilePath());
            ps.setString(7, s.getCoverImage());
            ps.setString(8, s.getLyrics());
            ps.setBoolean(9, s.isActive());
            ps.setInt(10, s.getSongId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean softDelete(int id) {
        String sql = "UPDATE songs SET is_active = FALSE WHERE song_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}