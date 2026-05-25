package com.example.karaoke.controller;

import com.example.karaoke.dao.GameSessionDAO;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Round;
import com.example.karaoke.model.RoundTask;
import com.example.karaoke.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.io.File;

public class RoundTaskController {
    @FXML
    private Label roundNameSlideLabel;
    @FXML
    private Label descriptionLabel;
    @FXML
    private VBox taskContainer;

    private GameSession gameSession;
    private GameSessionDAO sessionDAO = new GameSessionDAO();
    /** Первый слайд раунда — только название крупно; после «Продолжить» — слайды с заданиями. */
    private boolean showingRoundNameSlide;

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
        showingRoundNameSlide = (gameSession.getCurrentTaskIndex() == 0 && gameSession.getCurrentRound() != null && gameSession.getCurrentRound().getTaskCount() > 0);
        loadRound();
    }

    private void loadRound() {
        Round round = gameSession.getCurrentRound();
        if (round == null) {
            return;
        }
        taskContainer.getChildren().clear();
        if (showingRoundNameSlide) {
            if (roundNameSlideLabel != null) {
                roundNameSlideLabel.setText(round.getName());
                roundNameSlideLabel.setVisible(true);
                roundNameSlideLabel.setManaged(true);
            }
            taskContainer.setVisible(false);
            taskContainer.setManaged(false);
            return;
        }
        if (roundNameSlideLabel != null) {
            roundNameSlideLabel.setVisible(false);
            roundNameSlideLabel.setManaged(false);
        }
        taskContainer.setVisible(true);
        taskContainer.setManaged(true);
        RoundTask task = gameSession.getCurrentTask();
        if (task == null) {
            Label noTask = new Label("Нет заданий в раунде.");
            noTask.getStyleClass().add("task-content-text");
            taskContainer.getChildren().add(noTask);
            return;
        }

        if ("text".equals(task.getTaskType())) {
            String text = task.getTaskContent() != null ? task.getTaskContent() : "";
            Label taskLabel = new Label(text);
            taskLabel.setWrapText(true);
            taskLabel.getStyleClass().add("task-content-text");
            taskContainer.getChildren().add(taskLabel);
        } else if ("image".equals(task.getTaskType())) {
            String path = task.getTaskContent();
            if (path != null && !path.isEmpty()) {
                File imageFile = new File(path);
                if (imageFile.exists()) {
                    try {
                        Image image = new Image(imageFile.toURI().toString());
                        ImageView imageView = new ImageView(image);
                        imageView.setPreserveRatio(true);
                        imageView.setFitWidth(800);
                        imageView.setFitHeight(600);
                        taskContainer.getChildren().add(imageView);
                    } catch (Exception e) {
                        Label errorLabel = new Label("Не удалось загрузить изображение");
                        taskContainer.getChildren().add(errorLabel);
                    }
                } else {
                    Label errorLabel = new Label("Изображение не найдено");
                    taskContainer.getChildren().add(errorLabel);
                }
            }
        }
    }

    @FXML
    private void onBack() {
        NavigationManager.getInstance().navigateBack();
    }

    @FXML
    private void onStartCompetition() {
        if (showingRoundNameSlide) {
            showingRoundNameSlide = false;
            loadRound();
            return;
        }
        if (gameSession.hasNextTaskInRound()) {
            gameSession.nextTaskInRound();
            sessionDAO.update(gameSession);
            loadRound();
        } else {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/winner-selection.fxml"));
                Parent root = loader.load();
                WinnerSelectionController controller = loader.getController();
                controller.setGameSession(gameSession);
                NavigationManager.getInstance().navigateTo(root);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
