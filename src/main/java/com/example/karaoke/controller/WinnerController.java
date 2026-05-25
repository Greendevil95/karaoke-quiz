package com.example.karaoke.controller;

import com.example.karaoke.model.Firework;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.NavigationManager;
import com.example.karaoke.util.ThemeManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;

import java.net.URL;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class WinnerController {
    @FXML
    public StackPane root;
    @FXML
    private Label winnerLabel;
    @FXML
    private VBox finalScoresContainer;
    @FXML
    private Canvas fireworksCanvas;

    private GameSession gameSession;

    private AudioClip fireworkSound;

    private Timeline soundTimeline;

    @FXML
    public void initialize() {
        fireworksCanvas.widthProperty().bind(root.widthProperty());
        fireworksCanvas.heightProperty().bind(root.heightProperty());

        URL soundURL = getClass().getResource("/sounds/firework.mp3");
        if (soundURL != null) {
            fireworkSound = new AudioClip(soundURL.toString());
        }

        // Ждем, пока Canvas реально покажется
        fireworksCanvas.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                // Запускаем салют только после появления Canvas
                Platform.runLater(() -> {
                    var firework = new Firework();
                    firework.startFireworks(fireworksCanvas);

                    if (fireworkSound != null) {
                        soundTimeline = new Timeline(
                                new KeyFrame(Duration.ZERO, e -> fireworkSound.play()),   // сразу воспроизвести
                                new KeyFrame(Duration.seconds(2))                      // интервал 2 секунды
                        );
                        soundTimeline.setCycleCount(Timeline.INDEFINITE);             // повторять бесконечно
                        soundTimeline.play();
                    }
                });
            }
        });
    }

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
        displayWinner();
    }

    private void displayWinner() {
        Team winner = gameSession.getWinnerTeam();

        if (winner != null) {
            winnerLabel.setText(winner.getName());
            winnerLabel.setStyle(
                "-fx-text-fill: " + winner.getColorHex() + "; " +
                "-fx-font-size: 48px; " +
                "-fx-font-weight: bold;"
            );
        }

        // Показываем финальную таблицу
        List<Team> sortedTeams = gameSession.getTeams().stream()
            .sorted(Comparator.comparingInt(team -> -gameSession.getTotalScore(team.getId())))
            .collect(Collectors.toList());

        for (Team team : sortedTeams) {
            HBox teamBox = new HBox(20);
            teamBox.setStyle(
                "-fx-background-color: " + team.getColorHex() + "33; " +
                "-fx-padding: 20; " +
                "-fx-background-radius: 10;"
            );

            Label teamName = new Label(team.getName());
            teamName.setStyle(
                "-fx-text-fill: " + team.getColorHex() + "; " +
                "-fx-font-size: 24px; " +
                "-fx-font-weight: bold;"
            );
            teamName.setPrefWidth(300);

            int totalScore = gameSession.getTotalScore(team.getId());
            Label scoreLabel = new Label(String.valueOf(totalScore) + " очков");
            scoreLabel.setStyle(
                "-fx-text-fill: " + team.getColorHex() + "; " +
                "-fx-font-size: 24px; " +
                "-fx-font-weight: bold;"
            );

            teamBox.getChildren().addAll(teamName, scoreLabel);
            finalScoresContainer.getChildren().add(teamBox);
        }
    }

    @FXML
    private void onBackToMenu() {
        try {
            if (soundTimeline != null) {
                soundTimeline.stop();
            }
            if (fireworkSound != null) {
                fireworkSound.stop();
            }
            NavigationManager.getInstance().clearHistory();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/main-menu.fxml"));
            Parent root = loader.load();
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
