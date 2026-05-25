package com.example.karaoke.util;

import javafx.scene.Scene;

import java.util.prefs.Preferences;

public class ThemeManager {
    private static ThemeManager instance;
    private boolean isDarkTheme = true;
    private static final String DARK_THEME = "/com/example/karaoke/styles.css";
    private static final String LIGHT_THEME = "/com/example/karaoke/styles-light.css";
    private static final String PREF_THEME = "theme";
    private static final String PREF_DARK = "dark";
    private static final String PREF_LIGHT = "light";

    private ThemeManager() {
        try {
            String saved = Preferences.userNodeForPackage(ThemeManager.class).get(PREF_THEME, PREF_DARK);
            isDarkTheme = PREF_LIGHT.equals(saved) ? false : true;
        } catch (Exception e) {
            isDarkTheme = true;
        }
    }

    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    public boolean isDarkTheme() {
        return isDarkTheme;
    }

    public void setDarkTheme(boolean dark) {
        this.isDarkTheme = dark;
        saveTheme();
    }

    private void saveTheme() {
        try {
            Preferences.userNodeForPackage(ThemeManager.class).put(PREF_THEME, isDarkTheme ? PREF_DARK : PREF_LIGHT);
        } catch (Exception ignored) {
        }
    }

    public void applyTheme(Scene scene) {
        if (scene == null) return;
        scene.getStylesheets().clear();
        if (isDarkTheme) {
            scene.getStylesheets().add(getClass().getResource(DARK_THEME).toExternalForm());
        } else {
            scene.getStylesheets().add(getClass().getResource(LIGHT_THEME).toExternalForm());
        }
    }

    public void toggleTheme(Scene scene) {
        isDarkTheme = !isDarkTheme;
        saveTheme();
        applyTheme(scene);
    }
}
