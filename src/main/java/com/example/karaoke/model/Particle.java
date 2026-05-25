package com.example.karaoke.model;

import javafx.scene.paint.Color;

class Particle {
    double x, y;
    double vx, vy;
    double life;
    Color color;

    Particle(double x, double y, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;

        double angle = Math.random() * 2 * Math.PI;
        double speed = 2 + Math.random() * 4;

        vx = Math.cos(angle) * speed;
        vy = Math.sin(angle) * speed;
        life = 60 + Math.random() * 40;
    }

    void update() {
        x += vx;
        y += vy;
        vy += 0.05; // гравитация
        life--;
    }

    boolean isAlive() {
        return life > 0;
    }
}
