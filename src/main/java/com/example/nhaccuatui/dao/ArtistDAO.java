package com.example.nhaccuatui.dao;

import com.example.nhaccuatui.model.Artist;
import com.example.nhaccuatui.service.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArtistDAO {
    public List<Artist> getAll() {
        List<Artist> list = new ArrayList<>();
        String sql = "SELECT * FROM artists ORDER BY name";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Artist(
                        rs.getInt("artist_id"),
                        rs.getString("name"),
                        rs.getString("bio"),
                        rs.getString("avatar")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int insert(Artist a) {
        String sql = "INSERT INTO artists (name, bio, avatar) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getName());
            ps.setString(2, a.getBio());
            ps.setString(3, a.getAvatar());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) { e.printStackTrace(); return -1; }
    }

    public boolean update(Artist a) {
        String sql = "UPDATE artists SET name = ?, bio = ?, avatar = ? WHERE artist_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getName());
            ps.setString(2, a.getBio());
            ps.setString(3, a.getAvatar());
            ps.setInt(4, a.getArtistId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM artists WHERE artist_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}