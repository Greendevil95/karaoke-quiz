package com.example.karaoke.dao;

import com.example.karaoke.database.DatabaseManager;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Team;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameSessionDAO {
    private final DatabaseManager dbManager;
    private final TeamDAO teamDAO;
    private final GameDAO gameDAO;
    
    public GameSessionDAO() {
        this.dbManager = DatabaseManager.getInstance();
        this.teamDAO = new TeamDAO();
        this.gameDAO = new GameDAO();
    }
    
    public Long save(GameSession session) {
        String sql = "INSERT INTO game_sessions (game_id, current_round_index, current_task_index, winner_team_id, is_completed, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, session.getGameId());
            pstmt.setInt(2, session.getCurrentRoundIndex());
            pstmt.setInt(3, session.getCurrentTaskIndex());
            if (session.getWinnerTeamId() != null) {
                pstmt.setLong(4, session.getWinnerTeamId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }
            pstmt.setInt(5, session.isCompleted() ? 1 : 0);
            pstmt.setLong(6, session.getCreatedAt().getTime());
            pstmt.setLong(7, session.getUpdatedAt().getTime());
            pstmt.executeUpdate();
            
            // Получаем ID последней вставленной записи
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    Long sessionId = rs.getLong(1);
                    session.setId(sessionId);
                    
                    // Сохраняем команды сессии
                    saveSessionTeams(sessionId, session.getTeams());
                    
                    // Сохраняем очки
                    saveScores(sessionId, session);
                    
                    return sessionId;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public void update(GameSession session) {
        String sql = "UPDATE game_sessions SET current_round_index = ?, current_task_index = ?, winner_team_id = ?, is_completed = ?, updated_at = ? WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, session.getCurrentRoundIndex());
            pstmt.setInt(2, session.getCurrentTaskIndex());
            if (session.getWinnerTeamId() != null) {
                pstmt.setLong(3, session.getWinnerTeamId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setInt(4, session.isCompleted() ? 1 : 0);
            pstmt.setLong(5, session.getUpdatedAt().getTime());
            pstmt.setLong(6, session.getId());
            pstmt.executeUpdate();
            
            // Обновляем очки
            deleteScores(session.getId());
            saveScores(session.getId(), session);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public GameSession findById(Long id) {
        String sql = "SELECT id, game_id, current_round_index, current_task_index, winner_team_id, is_completed, created_at, updated_at " +
                     "FROM game_sessions WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    GameSession session = new GameSession();
                    session.setId(rs.getLong("id"));
                    session.setGameId(rs.getLong("game_id"));
                    session.setGame(gameDAO.findById(session.getGameId()));
                    session.setCurrentRoundIndex(rs.getInt("current_round_index"));
                    try {
                        session.setCurrentTaskIndex(rs.getInt("current_task_index"));
                    } catch (SQLException e) {
                        session.setCurrentTaskIndex(0);
                    }
                    long winnerId = rs.getLong("winner_team_id");
                    if (!rs.wasNull()) {
                        session.setWinnerTeamId(winnerId);
                    }
                    session.setCompleted(rs.getInt("is_completed") == 1);
                    session.setCreatedAt(new java.util.Date(rs.getLong("created_at")));
                    session.setUpdatedAt(new java.util.Date(rs.getLong("updated_at")));
                    
                    // Загружаем команды
                    session.setTeams(loadSessionTeams(id));
                    
                    // Загружаем очки
                    session.setScores(loadScores(id));
                    
                    return session;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<GameSession> findAll() {
        List<GameSession> sessions = new ArrayList<>();
        String sql = "SELECT id FROM game_sessions ORDER BY updated_at DESC";
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                GameSession session = findById(rs.getLong("id"));
                if (session != null) {
                    sessions.add(session);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sessions;
    }
    
    public List<GameSession> findIncomplete() {
        List<GameSession> sessions = new ArrayList<>();
        String sql = "SELECT id FROM game_sessions WHERE is_completed = 0 ORDER BY updated_at DESC";
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                GameSession session = findById(rs.getLong("id"));
                if (session != null) {
                    sessions.add(session);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sessions;
    }
    
    private void saveSessionTeams(Long sessionId, List<Team> teams) throws SQLException {
        String sql = "INSERT INTO session_teams (session_id, team_id) VALUES (?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (Team team : teams) {
                pstmt.setLong(1, sessionId);
                pstmt.setLong(2, team.getId());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        }
    }
    
    private List<Team> loadSessionTeams(Long sessionId) {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT team_id FROM session_teams WHERE session_id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, sessionId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Team team = teamDAO.findById(rs.getLong("team_id"));
                    if (team != null) {
                        teams.add(team);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teams;
    }
    
    private void saveScores(Long sessionId, GameSession session) throws SQLException {
        String sql = "INSERT INTO scores (session_id, team_id, round_id, score) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (Map.Entry<Long, Map<Long, Integer>> teamEntry : session.getScores().entrySet()) {
                Long teamId = teamEntry.getKey();
                for (Map.Entry<Long, Integer> roundEntry : teamEntry.getValue().entrySet()) {
                    Long roundId = roundEntry.getKey();
                    Integer score = roundEntry.getValue();
                    
                    pstmt.setLong(1, sessionId);
                    pstmt.setLong(2, teamId);
                    pstmt.setLong(3, roundId);
                    pstmt.setInt(4, score);
                    pstmt.addBatch();
                }
            }
            pstmt.executeBatch();
        }
    }
    
    private Map<Long, Map<Long, Integer>> loadScores(Long sessionId) {
        Map<Long, Map<Long, Integer>> scores = new HashMap<>();
        String sql = "SELECT team_id, round_id, score FROM scores WHERE session_id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, sessionId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Long teamId = rs.getLong("team_id");
                    Long roundId = rs.getLong("round_id");
                    Integer score = rs.getInt("score");
                    
                    scores.computeIfAbsent(teamId, k -> new HashMap<>()).put(roundId, score);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return scores;
    }
    
    private void deleteScores(Long sessionId) throws SQLException {
        String sql = "DELETE FROM scores WHERE session_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, sessionId);
            pstmt.executeUpdate();
        }
    }

    /** Удаляет сессию и все связанные данные (очки, привязки команд). */
    public void delete(Long sessionId) {
        if (sessionId == null) return;
        try (Connection conn = dbManager.getConnection()) {
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM scores WHERE session_id = ?")) {
                pstmt.setLong(1, sessionId);
                pstmt.executeUpdate();
            }
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM session_teams WHERE session_id = ?")) {
                pstmt.setLong(1, sessionId);
                pstmt.executeUpdate();
            }
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM game_sessions WHERE id = ?")) {
                pstmt.setLong(1, sessionId);
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
