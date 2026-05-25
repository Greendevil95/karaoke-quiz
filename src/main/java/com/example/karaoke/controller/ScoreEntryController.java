package com.example.karaoke.controller;

import com.example.karaoke.dao.GameSessionDAO;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Round;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;

/**
 * Ввод очков после просмотра клипа (и при необходимости — просмотра текста песни).
 */
public class ScoreEntryController {
    @FXML
    private Label teamLabel;
    @FXML
    private TextField scoreField;

    private GameSession gameSession;
    private Team currentTeam;
    private List<Team> remainingTeams;
    private String selectedVideo1;
    private String selectedVideo2;
    private Long nextClipOwner1;
    private Long nextClipOwner2;
    private GameSessionDAO sessionDAO = new GameSessionDAO();

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
    }

    public void setTeam(Team team) {
        this.currentTeam = team;
        if (teamLabel != null && team != null) {
            teamLabel.setText(team.getName());
            teamLabel.setStyle("-fx-text-fill: " + team.getColorHex() + "; -fx-font-size: 28px; -fx-font-weight: bold;");
        }
    }

    public void setRemainingTeams(List<Team> remainingTeams) {
        this.remainingTeams = remainingTeams;
    }

    public void setSelectedVideos(String video1, String video2) {
        this.selectedVideo1 = video1;
        this.selectedVideo2 = video2;
    }

    public void setClipOwnersForNextScreen(Long owner1, Long owner2) {
        this.nextClipOwner1 = owner1;
        this.nextClipOwner2 = owner2;
    }

    @FXML
    private void onContinue() {
        try {
            int score = Integer.parseInt(scoreField.getText().trim());
            Round currentRound = gameSession.getCurrentRound();
            if (currentRound != null && currentTeam != null) {
                gameSession.setScore(currentTeam.getId(), currentRound.getId(), score);
                sessionDAO.update(gameSession);
            }
            if (remainingTeams != null && !remainingTeams.isEmpty()) {
                remainingTeams.remove(currentTeam);
                if (!remainingTeams.isEmpty()) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/song-selection.fxml"));
                    Parent root = loader.load();
                    SongSelectionController controller = loader.getController();
                    controller.setGameSession(gameSession);
                    controller.setCurrentTeam(remainingTeams.get(0));
                    controller.setSelectedVideos(selectedVideo1, selectedVideo2);
                    controller.setClipOwners(nextClipOwner1, nextClipOwner2);
                    NavigationManager.getInstance().navigateTo(root);
                } else {
                    navigateToScoreboard();
                }
            } else {
                navigateToScoreboard();
            }
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText(null);
            alert.setContentText("Введите корректное число очков");
            alert.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException(e);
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
}
