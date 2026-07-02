package com.example.nhaccuatui.dao;

import com.example.nhaccuatui.model.Album;
import com.example.nhaccuatui.service.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlbumDAO {
    public List<Album> getAll() {
        List<Album> list = new ArrayList<>();
        String sql = """
            SELECT al.*, ar.name AS artist_name
            FROM albums al
            LEFT JOIN artists ar ON al.artist_id = ar.artist_id
            ORDER BY al.title
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Album(
                        rs.getInt("album_id"),
                        rs.getString("title"),
                        rs.getObject("artist_id", Integer.class),
                        rs.getString("artist_name"),
                        rs.getObject("release_year", Integer.class),
                        rs.getString("cover_image")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int insert(Album a) {
        String sql = "INSERT INTO albums (title, artist_id, release_year, cover_image) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getTitle());
            ps.setObject(2, a.getArtistId());
            ps.setObject(3, a.getReleaseYear());
            ps.setString(4, a.getCoverImage());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) { e.printStackTrace(); return -1; }
    }

    public boolean update(Album a) {
        String sql = "UPDATE albums SET title = ?, artist_id = ?, release_year = ?, cover_image = ? WHERE album_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getTitle());
            ps.setObject(2, a.getArtistId());
            ps.setObject(3, a.getReleaseYear());
            ps.setString(4, a.getCoverImage());
            ps.setInt(5, a.getAlbumId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM albums WHERE album_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}