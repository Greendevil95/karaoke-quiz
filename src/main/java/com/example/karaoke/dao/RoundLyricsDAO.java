package com.example.karaoke.dao;

import com.example.karaoke.database.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoundLyricsDAO {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    public List<String> findByRoundIdAndClip(Long roundId, int clipNumber) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT content_html FROM round_lyrics WHERE round_id = ? AND clip_number = ? ORDER BY order_index";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roundId);
            pstmt.setInt(2, clipNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String html = rs.getString("content_html");
                    list.add(html != null ? html : "");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void deleteByRoundIdAndClip(Long roundId, int clipNumber) {
        String sql = "DELETE FROM round_lyrics WHERE round_id = ? AND clip_number = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roundId);
            pstmt.setInt(2, clipNumber);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void save(Long roundId, int clipNumber, List<String> slides) {
        if (roundId == null || slides == null) return;
        deleteByRoundIdAndClip(roundId, clipNumber);
        String sql = "INSERT INTO round_lyrics (round_id, clip_number, order_index, content_html) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < slides.size(); i++) {
                pstmt.setLong(1, roundId);
                pstmt.setInt(2, clipNumber);
                pstmt.setInt(3, i);
                pstmt.setString(4, slides.get(i));
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
