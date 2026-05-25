package com.example.karaoke.util;

import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Загружает настройки из karaoke.properties (сначала из текущей директории, затем из ресурсов).
 * video.player.path — путь к плееру; если задан, видео открывается в нём с параметром /fullscreen.
 */
public class AppConfig {
    private static final String CONFIG_FILE = "karaoke.properties";
    private static final String KEY_VIDEO_PLAYER_PATH = "video.player.path";

    private static Properties props;
    private static String videoPlayerPath;

    static {
        props = new Properties();
        Path userDir = Paths.get(System.getProperty("user.dir"), CONFIG_FILE);
        try {
            if (Files.exists(userDir)) {
                try (FileInputStream in = new FileInputStream(userDir.toFile())) {
                    props.load(in);
                }
            }
        } catch (Exception ignored) {
        }
        if (props.getProperty(KEY_VIDEO_PLAYER_PATH) == null || props.getProperty(KEY_VIDEO_PLAYER_PATH).trim().isEmpty()) {
            try {
                props.load(AppConfig.class.getResourceAsStream("/" + CONFIG_FILE));
            } catch (Exception ignored) {
            }
        }
        String path = props.getProperty(KEY_VIDEO_PLAYER_PATH);
        videoPlayerPath = (path != null && !path.trim().isEmpty()) ? path.trim() : null;
    }

    public static String getVideoPlayerPath() {
        return videoPlayerPath;
    }

    public static boolean isCustomVideoPlayerSet() {
        return videoPlayerPath != null;
    }
}
