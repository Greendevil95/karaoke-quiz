package com.example.karaoke.dao;

import com.example.karaoke.database.DatabaseManager;
import com.example.karaoke.model.Game;
import com.example.karaoke.model.Round;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GameDAO {
    private final DatabaseManager dbManager;
    private final RoundDAO roundDAO;
    
    public GameDAO() {
        this.dbManager = DatabaseManager.getInstance();
        this.roundDAO = new RoundDAO();
    }
    
    public Long save(Game game) {
        String sql = "INSERT INTO games (name, start_image_path, start_music_path) VALUES (?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, game.getName());
            pstmt.setString(2, game.getStartImagePath());
            pstmt.setString(3, game.getStartMusicPath());
            pstmt.executeUpdate();
            
            // Получаем ID последней вставленной записи
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    Long gameId = rs.getLong(1);
                    game.setId(gameId);
                    
                    // Сохраняем раунды
                    for (int i = 0; i < game.getRounds().size(); i++) {
                        Round round = game.getRounds().get(i);
                        round.setGameId(gameId);
                        round.setOrderIndex(i);
                        roundDAO.save(round);
                    }
                    
                    return gameId;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Game> findAll() {
        List<Game> games = new ArrayList<>();
        String sql = "SELECT id, name, start_image_path, start_music_path FROM games ORDER BY name";
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Game game = new Game();
                game.setId(rs.getLong("id"));
                game.setName(rs.getString("name"));
                game.setStartImagePath(rs.getString("start_image_path"));
                game.setStartMusicPath(rs.getString("start_music_path"));
                game.setRounds(roundDAO.findByGameId(game.getId()));
                games.add(game);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return games;
    }
    
    public Game findById(Long id) {
        String sql = "SELECT id, name, start_image_path, start_music_path FROM games WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Game game = new Game();
                    game.setId(rs.getLong("id"));
                    game.setName(rs.getString("name"));
                    game.setStartImagePath(rs.getString("start_image_path"));
                    game.setStartMusicPath(rs.getString("start_music_path"));
                    game.setRounds(roundDAO.findByGameId(game.getId()));
                    return game;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public void update(Game game) {
        String sql = "UPDATE games SET name = ?, start_image_path = ?, start_music_path = ? WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, game.getName());
            pstmt.setString(2, game.getStartImagePath());
            pstmt.setString(3, game.getStartMusicPath());
            pstmt.setLong(4, game.getId());
            pstmt.executeUpdate();
            
            // Удаляем старые раунды и добавляем новые
            roundDAO.deleteByGameId(game.getId());
            for (int i = 0; i < game.getRounds().size(); i++) {
                Round round = game.getRounds().get(i);
                round.setGameId(game.getId());
                round.setOrderIndex(i);
                roundDAO.save(round);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void delete(Long id) {
        String sql = "DELETE FROM games WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
