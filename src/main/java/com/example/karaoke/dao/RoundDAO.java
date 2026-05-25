package com.example.karaoke.dao;

import com.example.karaoke.database.DatabaseManager;
import com.example.karaoke.model.Round;
import com.example.karaoke.model.RoundTask;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoundDAO {
    private final DatabaseManager dbManager;
    private final RoundTaskDAO taskDAO = new RoundTaskDAO();
    private final RoundLyricsDAO lyricsDAO = new RoundLyricsDAO();

    public RoundDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public Long save(Round round) {
        String sql = "INSERT INTO rounds (game_id, name, description, task_type, task_content, video1_path, video2_path, video1_name, video2_name, order_index) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, round.getGameId());
            pstmt.setString(2, round.getName());
            pstmt.setString(3, round.getDescription());
            pstmt.setString(4, round.getTaskType());
            pstmt.setString(5, round.getTaskContent());
            pstmt.setString(6, round.getVideo1Path());
            pstmt.setString(7, round.getVideo2Path());
            pstmt.setString(8, round.getVideo1Name());
            pstmt.setString(9, round.getVideo2Name());
            pstmt.setInt(10, round.getOrderIndex());
            pstmt.executeUpdate();

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    round.setId(id);
                    taskDAO.deleteByRoundId(id);
                    for (int i = 0; i < round.getTasks().size(); i++) {
                        RoundTask t = round.getTasks().get(i);
                        t.setRoundId(id);
                        t.setOrderIndex(i);
                        taskDAO.save(t);
                    }
                    lyricsDAO.save(id, 1, round.getVideo1LyricSlides());
                    lyricsDAO.save(id, 2, round.getVideo2LyricSlides());
                    return id;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Round> findByGameId(Long gameId) {
        List<Round> rounds = new ArrayList<>();
        String sql = "SELECT id, game_id, name, description, task_type, task_content, video1_path, video2_path, video1_name, video2_name, order_index " +
                     "FROM rounds WHERE game_id = ? ORDER BY order_index";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, gameId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Round round = new Round();
                    round.setId(rs.getLong("id"));
                    round.setGameId(rs.getLong("game_id"));
                    round.setName(rs.getString("name"));
                    round.setDescription(rs.getString("description"));
                    round.setTaskType(rs.getString("task_type"));
                    round.setTaskContent(rs.getString("task_content"));
                    round.setVideo1Path(rs.getString("video1_path"));
                    round.setVideo2Path(rs.getString("video2_path"));
                    round.setVideo1Name(rs.getString("video1_name"));
                    round.setVideo2Name(rs.getString("video2_name"));
                    round.setOrderIndex(rs.getInt("order_index"));
                    round.setTasks(taskDAO.findByRoundId(round.getId()));
                    round.setVideo1LyricSlides(lyricsDAO.findByRoundIdAndClip(round.getId(), 1));
                    round.setVideo2LyricSlides(lyricsDAO.findByRoundIdAndClip(round.getId(), 2));
                    rounds.add(round);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rounds;
    }
    
    public void deleteByGameId(Long gameId) {
        String sql = "DELETE FROM rounds WHERE game_id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, gameId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
