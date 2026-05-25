package com.example.karaoke.model;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Firework {

    @FXML
    private Canvas fireworksCanvas;

    private final List<Particle> particles = new ArrayList<>();

    public void startFireworks(Canvas canvas) {
        this.fireworksCanvas = canvas;

        GraphicsContext g = fireworksCanvas.getGraphicsContext2D();

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {

                // очищаем
                g.clearRect(0, 0, fireworksCanvas.getWidth(), fireworksCanvas.getHeight());

                // иногда создаём новый взрыв
                if (Math.random() < 0.05) {
                    spawnExplosion();
                }

                // обновляем частицы
                Iterator<Particle> it = particles.iterator();
                while (it.hasNext()) {
                    Particle p = it.next();
                    p.update();

                    if (!p.isAlive()) {
                        it.remove();
                        continue;
                    }

                    g.setFill(p.color);
                    g.fillOval(p.x, p.y, 4, 4);
                }
            }
        };

        timer.start();
    }

    private void spawnExplosion() {
        double x = Math.random() * fireworksCanvas.getWidth();
        double y = Math.random() * fireworksCanvas.getHeight() * 0.5;

        Color color = Color.hsb(Math.random() * 360, 1, 1);

        for (int i = 0; i < 80; i++) {
            particles.add(new Particle(x, y, color));
        }
    }

}
