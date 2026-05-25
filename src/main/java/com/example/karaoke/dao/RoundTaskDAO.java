package com.example.karaoke.dao;

import com.example.karaoke.database.DatabaseManager;
import com.example.karaoke.model.RoundTask;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoundTaskDAO {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    public Long save(RoundTask task) {
        String sql = "INSERT INTO round_tasks (round_id, order_index, task_type, task_content) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, task.getRoundId());
            pstmt.setInt(2, task.getOrderIndex());
            pstmt.setString(3, task.getTaskType());
            pstmt.setString(4, task.getTaskContent());
            pstmt.executeUpdate();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    task.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<RoundTask> findByRoundId(Long roundId) {
        List<RoundTask> list = new ArrayList<>();
        String sql = "SELECT id, round_id, order_index, task_type, task_content FROM round_tasks WHERE round_id = ? ORDER BY order_index";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roundId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    RoundTask t = new RoundTask();
                    t.setId(rs.getLong("id"));
                    t.setRoundId(rs.getLong("round_id"));
                    t.setOrderIndex(rs.getInt("order_index"));
                    t.setTaskType(rs.getString("task_type"));
                    t.setTaskContent(rs.getString("task_content"));
                    list.add(t);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void deleteByRoundId(Long roundId) {
        String sql = "DELETE FROM round_tasks WHERE round_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roundId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
