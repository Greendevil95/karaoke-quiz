package com.example.karaoke.controller;

import com.example.karaoke.model.Game;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.util.NavigationManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StartScreenController {
    private static final Logger LOG = Logger.getLogger(StartScreenController.class.getName());

    @FXML
    private StackPane root;
    @FXML
    private ImageView startImageView;
    @FXML
    private Label startGameLabel;

    private GameSession gameSession;
    private javafx.scene.media.MediaPlayer musicPlayer;
    private Timeline blinkTimeline;

    public void setGameSession(GameSession session) {
        this.gameSession = session;
        if (session == null) return;
        Game game = session.getGame();
        if (game == null) return;

        String imagePath = game.getStartImagePath();
        LOG.log(Level.INFO, "Start screen: imagePath={0}, startImageView={1}, root={2}",
                new Object[]{imagePath, startImageView != null, root != null});

        if (startImageView != null && root != null && imagePath != null && !imagePath.isEmpty()) {
            File f = new File(imagePath);
            if (f.exists()) {
                String url = f.toURI().toString();
                LOG.info("Start screen: loading image from " + url);

                Platform.runLater(() -> {
            try {
                Image img = new Image(url, true);
                img.exceptionProperty().addListener((o, old, ex) -> {
                    if (ex != null) LOG.log(Level.WARNING, "Start screen: image load error (async)", ex);
                });
                if (img.isError()) {
                    Throwable ex = img.getException();
                    LOG.log(Level.WARNING, "Start screen: image load error", ex != null ? ex : new Exception("unknown"));
                    return;
                }
                double rw = root.getWidth();
                double rh = root.getHeight();
                LOG.log(Level.INFO, "Start screen: root size = {0} x {1}", new Object[]{rw, rh});

                startImageView.setImage(img);
                startImageView.setVisible(true);
                startImageView.setManaged(true);
                startImageView.fitWidthProperty().bind(root.widthProperty());
                startImageView.fitHeightProperty().bind(root.heightProperty());
                if (rw <= 0 || rh <= 0) {
                    startImageView.setFitWidth(root.getPrefWidth() > 0 ? root.getPrefWidth() : 1200);
                    startImageView.setFitHeight(root.getPrefHeight() > 0 ? root.getPrefHeight() : 800);
                }
                root.requestLayout();
                LOG.info("Start screen: image set on ImageView");
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Start screen: exception setting image", e);
            }
        });
            } else {
                LOG.warning("Start screen: image file does not exist: " + new File(imagePath).getAbsolutePath());
            }
        } else {
            if (startImageView == null || root == null) LOG.warning("Start screen: startImageView or root is null");
            else if (imagePath == null || imagePath.isEmpty()) LOG.info("Start screen: no image path configured");
        }

        String musicPath = game.getStartMusicPath();
        if (musicPath != null && !musicPath.isEmpty()) {
            try {
                File f = new File(musicPath);
                if (f.exists()) {
                    javafx.scene.media.Media media = new javafx.scene.media.Media(f.toURI().toString());
                    musicPlayer = new javafx.scene.media.MediaPlayer(media);
                    musicPlayer.setCycleCount(javafx.scene.media.MediaPlayer.INDEFINITE);
                    musicPlayer.play();
                }
            } catch (Exception e) {
                // игнорируем ошибки воспроизведения
            }
        }

        if (startGameLabel != null) {
            startGameLabel.setOnMouseClicked(e -> onStartGame());
            startGameLabel.setStyle("-fx-cursor: hand; -fx-text-fill: #ffffff;");
            startBlink();
        }
    }

    private void startBlink() {
        if (blinkTimeline != null) blinkTimeline.stop();
        if (startGameLabel == null) return;
        blinkTimeline = new Timeline(
            new KeyFrame(Duration.ZERO, ev -> startGameLabel.setOpacity(1.0)),
            new KeyFrame(Duration.seconds(0.6), ev -> startGameLabel.setOpacity(0.35)),
            new KeyFrame(Duration.seconds(1.2), ev -> startGameLabel.setOpacity(1.0))
        );
        blinkTimeline.setCycleCount(Timeline.INDEFINITE);
        blinkTimeline.play();
    }

    private void onStartGame() {
        if (blinkTimeline != null) {
            blinkTimeline.stop();
            blinkTimeline = null;
        }
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer = null;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/round-task.fxml"));
            Parent nextRoot = loader.load();
            RoundTaskController controller = loader.getController();
            controller.setGameSession(gameSession);
            NavigationManager.getInstance().navigateTo(nextRoot);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
