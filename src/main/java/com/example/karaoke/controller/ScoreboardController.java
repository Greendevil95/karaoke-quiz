package com.example.karaoke.controller;

import com.example.karaoke.dao.GameDAO;
import com.example.karaoke.dao.GameSessionDAO;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Round;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.ColorUtil;
import com.example.karaoke.util.NavigationManager;
import com.example.karaoke.controller.WinnerController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ScoreboardController {
    @FXML
    private Label titleLabel;
    @FXML
    private VBox scoresContainer;
    @FXML
    private Button nextButton;
    @FXML
    private Button finishButton;

    private GameSession gameSession;
    private GameSessionDAO sessionDAO;
    private GameDAO gameDAO;

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
        this.sessionDAO = new GameSessionDAO();
        this.gameDAO = new GameDAO();
        if (gameSession.getGame() == null && gameSession.getGameId() != null) {
            gameSession.setGame(gameDAO.findById(gameSession.getGameId()));
        }
        if (gameSession.getGame() == null) {
            return;
        }
        loadScores();
    }

    private void loadScores() {
        if (gameSession == null || gameSession.getGame() == null) {
            return;
        }
        scoresContainer.getChildren().clear();

        // Сортируем команды по общему счету (по убыванию)
        List<Team> sortedTeams = gameSession.getTeams().stream()
            .sorted(Comparator.comparingInt(team -> -gameSession.getTotalScore(team.getId())))
            .collect(Collectors.toList());

        // Заголовок таблицы
        HBox headerBox = new HBox(20);
        headerBox.setStyle("-fx-background-color: #333; -fx-padding: 15; -fx-background-radius: 5;");

        Label teamHeader = new Label("Команда");
        teamHeader.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        teamHeader.setPrefWidth(300);

        Label totalHeader = new Label("Всего");
        totalHeader.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        totalHeader.setPrefWidth(150);

        // Заголовки раундов
        List<Round> rounds = gameSession.getGame().getRounds();
        for (Round round : rounds) {
            Label roundHeader = new Label(round.getName());
            roundHeader.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");
            roundHeader.setPrefWidth(120);
            headerBox.getChildren().add(roundHeader);
        }

        headerBox.getChildren().add(0, teamHeader);
        headerBox.getChildren().add(1, totalHeader);
        scoresContainer.getChildren().add(headerBox);

        // Данные команд
        for (Team team : sortedTeams) {
            HBox teamBox = new HBox(20);
            var alpha = ColorUtil.getAlphaForLightThemeByHex(team.getColorHex());
            teamBox.setStyle(
                "-fx-background-color: " + team.getColorHex() + alpha + "; " +
                "-fx-padding: 15; " +
                "-fx-background-radius: 5;"
            );

            Label teamName = new Label(team.getName());
            teamName.setStyle(
                "-fx-text-fill: " + team.getColorHex() + "; " +
                "-fx-font-size: 18px; " +
                "-fx-font-weight: bold;"
            );
            teamName.setPrefWidth(300);

            int totalScore = gameSession.getTotalScore(team.getId());
            Label totalLabel = new Label(String.valueOf(totalScore));
            totalLabel.setStyle(
                "-fx-text-fill: " + team.getColorHex() + "; " +
                "-fx-font-size: 18px; " +
                "-fx-font-weight: bold;"
            );
            totalLabel.setPrefWidth(150);

            teamBox.getChildren().add(teamName);
            teamBox.getChildren().add(totalLabel);

            // Очки по раундам
            for (Round round : rounds) {
                int score = gameSession.getScore(team.getId(), round.getId());
                Label scoreLabel = new Label(String.valueOf(score));
                scoreLabel.setStyle(
                    "-fx-text-fill: " + team.getColorHex() + "; " +
                    "-fx-font-size: 16px;"
                );
                scoreLabel.setPrefWidth(120);
                teamBox.getChildren().add(scoreLabel);
            }

            scoresContainer.getChildren().add(teamBox);
        }

        // Обновляем кнопки
        boolean hasNextRound = gameSession.hasNextRound();
        nextButton.setVisible(hasNextRound);
        finishButton.setVisible(!hasNextRound);
    }

    @FXML
    private void onBack() {
        NavigationManager.getInstance().navigateBack();
    }

    @FXML
    private void onEditScores() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/edit-scores.fxml"));
            Parent root = loader.load();
            EditScoresController controller = loader.getController();
            controller.setGameSession(gameSession);
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onNextRound() {
        gameSession.nextRound();
        sessionDAO.update(gameSession);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/round-task.fxml"));
            Parent root = loader.load();
            RoundTaskController controller = loader.getController();
            controller.setGameSession(gameSession);
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onFinishGame() {
        gameSession.setCompleted(true);
        gameSession.setUpdatedAt(new java.util.Date());
        sessionDAO.update(gameSession);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/winner.fxml"));
            Parent root = loader.load();
            WinnerController controller = loader.getController();
            controller.setGameSession(gameSession);
            NavigationManager.getInstance().clearHistory();
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
