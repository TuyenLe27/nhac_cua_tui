package com.example.nhaccuatui.dao;

import com.example.nhaccuatui.model.Genre;
import com.example.nhaccuatui.service.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GenreDAO {
    public List<Genre> getAll() {
        List<Genre> list = new ArrayList<>();
        String sql = "SELECT * FROM genres ORDER BY name";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Genre(
                        rs.getInt("genre_id"),
                        rs.getString("name"),
                        rs.getString("icon")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int insert(Genre g) {
        String sql = "INSERT INTO genres (name, icon) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, g.getName());
            ps.setString(2, g.getIcon());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) { e.printStackTrace(); return -1; }
    }

    public boolean update(Genre g) {
        String sql = "UPDATE genres SET name = ?, icon = ? WHERE genre_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, g.getName());
            ps.setString(2, g.getIcon());
            ps.setInt(3, g.getGenreId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM genres WHERE genre_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}