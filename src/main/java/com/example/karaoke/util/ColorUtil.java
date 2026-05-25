package com.example.karaoke.util;

import javafx.scene.paint.Color;

public class ColorUtil {

    public static String getAlphaForLightThemeByHex(String colorHex) {
        Color teamColor = Color.web(colorHex);
        boolean dark = ThemeManager.getInstance().isDarkTheme();
        return dark ? "FF" : getAlphaForLightTheme(teamColor);
    }

    public static String getAlphaForLightTheme(Color color) {
        double brightness = (color.getRed() + color.getGreen() + color.getBlue()) / 3.0;
        int alpha = (int) (255 * (0.2 + 0.3 * brightness));
        return String.format("%02X", alpha);
    }
}
