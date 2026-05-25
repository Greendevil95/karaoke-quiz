package com.example.karaoke.controller;

import com.example.karaoke.dao.GameSessionDAO;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Round;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.ColorUtil;
import com.example.karaoke.util.NavigationManager;
import com.example.karaoke.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;

public class EditScoresController {
    @FXML
    private VBox scoresContainer;

    private GameSession gameSession;
    private GameSessionDAO sessionDAO;
    private Map<String, TextField> scoreFields;

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
        this.sessionDAO = new GameSessionDAO();
        this.scoreFields = new HashMap<>();
        loadScores();
    }

    private void loadScores() {
        scoresContainer.getChildren().clear();

        for (Team team : gameSession.getTeams()) {
            VBox teamBox = new VBox(10);

            var alpha = ColorUtil.getAlphaForLightThemeByHex(team.getColorHex());
            teamBox.setStyle(
                "-fx-background-color: " + team.getColorHex() + alpha + "; " +
                "-fx-padding: 15; " +
                "-fx-background-radius: 5;"
            );

            Label teamLabel = new Label(team.getName());
            teamLabel.setStyle(
                "-fx-text-fill: " + team.getColorHex() + "; " +
                "-fx-font-size: 20px; " +
                "-fx-font-weight: bold;"
            );
            teamBox.getChildren().add(teamLabel);

            for (Round round : gameSession.getGame().getRounds()) {
                HBox scoreBox = new HBox(15);

                Label roundLabel = new Label(round.getName() + ":");
                roundLabel.setPrefWidth(200);

                int currentScore = gameSession.getScore(team.getId(), round.getId());
                TextField scoreField = new TextField(String.valueOf(currentScore));
                scoreField.setPrefWidth(100);

                String key = team.getId() + "_" + round.getId();
                scoreFields.put(key, scoreField);

                scoreBox.getChildren().addAll(roundLabel, scoreField);
                teamBox.getChildren().add(scoreBox);
            }

            scoresContainer.getChildren().add(teamBox);
        }
    }

    @FXML
    private void onSave() {
        try {
            for (Map.Entry<String, TextField> entry : scoreFields.entrySet()) {
                String[] parts = entry.getKey().split("_");
                Long teamId = Long.parseLong(parts[0]);
                Long roundId = Long.parseLong(parts[1]);

                int score = Integer.parseInt(entry.getValue().getText().trim());
                gameSession.setScore(teamId, roundId, score);
            }

            sessionDAO.update(gameSession);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Успех");
            alert.setHeaderText(null);
            alert.setContentText("Очки успешно обновлены!");
            alert.showAndWait();

            onBack();
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText(null);
            alert.setContentText("Введите корректные числа для всех очков");
            alert.showAndWait();
        }
    }

    @FXML
    private void onBack() {
        NavigationManager.getInstance().navigateBack();
    }
}
