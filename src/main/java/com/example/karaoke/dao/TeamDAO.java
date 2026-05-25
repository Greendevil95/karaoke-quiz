package com.example.karaoke.dao;

import com.example.karaoke.database.DatabaseManager;
import com.example.karaoke.model.Team;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeamDAO {
    private final DatabaseManager dbManager;
    
    public TeamDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }
    
    public Long save(Team team) {
        String sql = "INSERT INTO teams (name, color_hex) VALUES (?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, team.getName());
            pstmt.setString(2, team.getColorHex());
            pstmt.executeUpdate();
            
            // Получаем ID последней вставленной записи
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Team> findAll() {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT id, name, color_hex FROM teams";
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Team team = new Team();
                team.setId(rs.getLong("id"));
                team.setName(rs.getString("name"));
                team.setColorHex(rs.getString("color_hex"));
                teams.add(team);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teams;
    }
    
    public Team findById(Long id) {
        String sql = "SELECT id, name, color_hex FROM teams WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Team team = new Team();
                    team.setId(rs.getLong("id"));
                    team.setName(rs.getString("name"));
                    team.setColorHex(rs.getString("color_hex"));
                    return team;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public void update(Team team) {
        String sql = "UPDATE teams SET name = ?, color_hex = ? WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, team.getName());
            pstmt.setString(2, team.getColorHex());
            pstmt.setLong(3, team.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void delete(Long id) {
        String sql = "DELETE FROM teams WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
