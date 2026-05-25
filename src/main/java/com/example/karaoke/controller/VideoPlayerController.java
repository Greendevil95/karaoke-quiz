package com.example.karaoke.controller;

import com.example.karaoke.dao.GameSessionDAO;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Round;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.AppConfig;
import com.example.karaoke.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.File;
import java.util.List;

public class VideoPlayerController {
    @FXML
    private Label teamLabel;

    private GameSession gameSession;
    private Team currentTeam;
    private String videoPath;
    private List<Team> remainingTeams;
    private String selectedVideo1;
    private String selectedVideo2;
    private GameSessionDAO sessionDAO;
    private Long nextClipOwner1;
    private Long nextClipOwner2;

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
        this.sessionDAO = new GameSessionDAO();
    }

    public void setTeam(Team team) {
        this.currentTeam = team;
        teamLabel.setText(team.getName());
        teamLabel.setStyle("-fx-text-fill: " + team.getColorHex() + "; -fx-font-size: 28px; -fx-font-weight: bold;");
    }

    public void setVideoPath(String videoPath) {
        this.videoPath = videoPath;
        openVideoInSystemPlayer();
    }

    public void setRemainingTeams(List<Team> remainingTeams) {
        this.remainingTeams = remainingTeams;
    }

    public void setSelectedVideos(String video1, String video2) {
        this.selectedVideo1 = video1;
        this.selectedVideo2 = video2;
    }

    /** После того как текущая команда спела выбранный клип — передаём владельцев для экрана выбора следующей команды. */
    public void setClipOwnersForNextScreen(Long ownerVideo1, Long ownerVideo2, int justSangClipNumber, Long singingTeamId) {
        if (justSangClipNumber == 1) {
            nextClipOwner1 = singingTeamId;
            nextClipOwner2 = ownerVideo2;
        } else {
            nextClipOwner1 = ownerVideo1;
            nextClipOwner2 = singingTeamId;
        }
    }

    private void openVideoInSystemPlayer() {
        if (videoPath == null) return;
        File file = new File(videoPath);
        if (!file.exists()) {
            showAlert("Ошибка", "Файл не найден: " + videoPath);
            return;
        }
        try {
            String path = file.getAbsolutePath();
            ProcessBuilder pb;
            if (AppConfig.isCustomVideoPlayerSet()) {
                pb = new ProcessBuilder(AppConfig.getVideoPlayerPath(), "/fullscreen", path);
            } else {
                String os = System.getProperty("os.name", "").toLowerCase();
                if (os.contains("win")) {
                    pb = new ProcessBuilder("cmd", "/c", "start", "\"\"", "\"" + path + "\"");
                } else if (os.contains("mac")) {
                    pb = new ProcessBuilder("open", path);
                } else {
                    pb = new ProcessBuilder("xdg-open", path);
                }
            }
            pb.inheritIO();
            pb.start();
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось открыть видео: " + e.getMessage());
        }
    }

    @FXML
    private void onContinue() {
        Round currentRound = gameSession.getCurrentRound();
        if (currentRound == null) return;
        int chosenClip = (videoPath != null && videoPath.equals(currentRound.getVideo1Path())) ? 1 : 2;
        java.util.List<String> lyrics = currentRound.getLyricSlidesForClip(chosenClip);
        if (lyrics != null && !lyrics.isEmpty()) {
            navigateToLyrics(lyrics, chosenClip);
        } else {
            navigateToScoreEntry();
        }
    }

    private void navigateToLyrics(java.util.List<String> lyrics, int chosenClip) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/lyrics-display.fxml"));
            Parent root = loader.load();
            LyricsDisplayController controller = loader.getController();
            controller.setGameSession(gameSession);
            controller.setTeam(currentTeam);
            controller.setVideoPath(videoPath);
            controller.setRemainingTeams(remainingTeams);
            controller.setSelectedVideos(selectedVideo1, selectedVideo2);
            controller.setClipOwners(nextClipOwner1, nextClipOwner2);
            controller.setChosenClipNumber(chosenClip);
            controller.setLyricSlides(lyrics);
            controller.showFirstSlide();
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void navigateToScoreEntry() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/score-entry.fxml"));
            Parent root = loader.load();
            ScoreEntryController controller = loader.getController();
            controller.setGameSession(gameSession);
            controller.setTeam(currentTeam);
            controller.setRemainingTeams(remainingTeams);
            controller.setSelectedVideos(selectedVideo1, selectedVideo2);
            controller.setClipOwnersForNextScreen(nextClipOwner1, nextClipOwner2);
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onBack() {
        NavigationManager.getInstance().navigateBack();
    }

    private void navigateToScoreboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/scoreboard.fxml"));
            Parent root = loader.load();
            ScoreboardController controller = loader.getController();
            controller.setGameSession(gameSession);
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
