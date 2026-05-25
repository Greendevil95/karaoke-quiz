package com.example.karaoke.database;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:karaoke.db";
    private static DatabaseManager instance;
    
    private DatabaseManager() {
        initializeDatabase();
    }
    
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    private void initializeDatabase() {
        try (Connection conn = getConnection()) {
            // Таблица команд
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS teams (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "color_hex TEXT NOT NULL)"
            );
            
            // Миграция: пересоздаем таблицу games без UNIQUE, если она уже существует
            try {
                // Проверяем, существует ли таблица games
                boolean tableExists = false;
                try (ResultSet rs = conn.getMetaData().getTables(null, null, "games", null)) {
                    tableExists = rs.next();
                }
                
                if (tableExists) {
                    // Сохраняем данные во временную таблицу
                    conn.createStatement().execute(
                        "CREATE TABLE IF NOT EXISTS games_temp AS SELECT * FROM games"
                    );
                    
                    // Удаляем старую таблицу (CASCADE удалит связанные раунды, но мы их восстановим)
                    conn.createStatement().execute("DROP TABLE IF EXISTS games");
                }
            } catch (SQLException e) {
                // Игнорируем ошибки миграции
            }
            
            // Создаем таблицу игр без UNIQUE
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS games (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL)"
            );

            try {
                conn.createStatement().execute("ALTER TABLE games ADD COLUMN start_image_path TEXT");
            } catch (SQLException e) { /* уже есть */ }
            try {
                conn.createStatement().execute("ALTER TABLE games ADD COLUMN start_music_path TEXT");
            } catch (SQLException e) { /* уже есть */ }
            
            // Восстанавливаем данные из временной таблицы, если она существует
            try {
                conn.createStatement().execute(
                    "INSERT OR IGNORE INTO games (id, name) " +
                    "SELECT id, name FROM games_temp WHERE NOT EXISTS " +
                    "(SELECT 1 FROM games WHERE games.id = games_temp.id)"
                );
                // Удаляем временную таблицу
                conn.createStatement().execute("DROP TABLE IF EXISTS games_temp");
            } catch (SQLException e) {
                // Игнорируем, если временной таблицы нет
            }
            
            // Таблица раундов
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS rounds (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "game_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                "task_type TEXT NOT NULL, " +
                "task_content TEXT, " +
                "video1_path TEXT, " +
                "video2_path TEXT, " +
                "video1_name TEXT, " +
                "video2_name TEXT, " +
                "order_index INTEGER NOT NULL, " +
                "FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE)"
            );
            
            // Миграция: добавляем колонки для названий видео, если их нет
            try {
                conn.createStatement().execute("ALTER TABLE rounds ADD COLUMN video1_name TEXT");
            } catch (SQLException e) {
                // Колонка уже существует, игнорируем
            }
            try {
                conn.createStatement().execute("ALTER TABLE rounds ADD COLUMN video2_name TEXT");
            } catch (SQLException e) {
                // Колонка уже существует, игнорируем
            }

            // Таблица заданий раунда (несколько заданий на один раунд)
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS round_tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "round_id INTEGER NOT NULL, " +
                "order_index INTEGER NOT NULL, " +
                "task_type TEXT NOT NULL, " +
                "task_content TEXT, " +
                "FOREIGN KEY (round_id) REFERENCES rounds(id) ON DELETE CASCADE)"
            );

            // Слайды текста песни для раунда по клипам (HTML с форматированием)
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS round_lyrics (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "round_id INTEGER NOT NULL, " +
                "clip_number INTEGER NOT NULL DEFAULT 1, " +
                "order_index INTEGER NOT NULL, " +
                "content_html TEXT, " +
                "FOREIGN KEY (round_id) REFERENCES rounds(id) ON DELETE CASCADE)"
            );
            try {
                conn.createStatement().execute("ALTER TABLE round_lyrics ADD COLUMN clip_number INTEGER NOT NULL DEFAULT 1");
            } catch (SQLException e) { /* уже есть */ }

            // Миграция: перенос старых заданий из rounds в round_tasks
            try {
                conn.createStatement().execute(
                    "INSERT OR IGNORE INTO round_tasks (round_id, order_index, task_type, task_content) " +
                    "SELECT id, 0, COALESCE(task_type, 'text'), task_content FROM rounds " +
                    "WHERE NOT EXISTS (SELECT 1 FROM round_tasks rt WHERE rt.round_id = rounds.id)"
                );
            } catch (SQLException e) {
                // Игнорируем, если уже мигрировали
            }
            
            // Таблица сессий игр
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS game_sessions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "game_id INTEGER NOT NULL, " +
                "current_round_index INTEGER DEFAULT 0, " +
                "current_task_index INTEGER DEFAULT 0, " +
                "winner_team_id INTEGER, " +
                "is_completed INTEGER DEFAULT 0, " +
                "created_at INTEGER NOT NULL, " +
                "updated_at INTEGER NOT NULL, " +
                "FOREIGN KEY (game_id) REFERENCES games(id))"
            );
            try {
                conn.createStatement().execute("ALTER TABLE game_sessions ADD COLUMN current_task_index INTEGER DEFAULT 0");
            } catch (SQLException e) {
                // Колонка уже существует
            }
            
            // Таблица связи сессий и команд
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS session_teams (" +
                "session_id INTEGER NOT NULL, " +
                "team_id INTEGER NOT NULL, " +
                "PRIMARY KEY (session_id, team_id), " +
                "FOREIGN KEY (session_id) REFERENCES game_sessions(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (team_id) REFERENCES teams(id))"
            );
            
            // Таблица очков
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS scores (" +
                "session_id INTEGER NOT NULL, " +
                "team_id INTEGER NOT NULL, " +
                "round_id INTEGER NOT NULL, " +
                "score INTEGER NOT NULL DEFAULT 0, " +
                "PRIMARY KEY (session_id, team_id, round_id), " +
                "FOREIGN KEY (session_id) REFERENCES game_sessions(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (team_id) REFERENCES teams(id), " +
                "FOREIGN KEY (round_id) REFERENCES rounds(id))"
            );
            
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize database", e);
        }
    }
    
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
}
