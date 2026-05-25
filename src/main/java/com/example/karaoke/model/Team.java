package com.example.karaoke.model;

import javafx.scene.paint.Color;

public class Team {
    private Long id;
    private String name;
    private String colorHex; // Hex представление цвета
    private Color color; // JavaFX Color объект
    
    public Team() {
    }
    
    public Team(String name, Color color) {
        this.name = name;
        this.color = color;
        this.colorHex = colorToHex(color);
    }
    
    public Team(Long id, String name, Color color) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.colorHex = colorToHex(color);
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Color getColor() {
        if (color == null && colorHex != null) {
            color = Color.web(colorHex);
        }
        return color;
    }
    
    public void setColor(Color color) {
        this.color = color;
        this.colorHex = colorToHex(color);
    }
    
    public String getColorHex() {
        return colorHex;
    }
    
    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
        this.color = Color.web(colorHex);
    }
    
    private String colorToHex(Color color) {
        return String.format("#%02X%02X%02X",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255));
    }
    
    @Override
    public String toString() {
        return name;
    }
}
