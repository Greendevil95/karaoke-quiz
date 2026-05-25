package com.example.karaoke.controller;

import com.example.karaoke.model.Round;
import com.example.karaoke.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;

import java.io.IOException;

public class RoundIntroController {
    @FXML
    private Label roundNameLabel;

    private com.example.karaoke.model.GameSession gameSession;

    public void setGameSession(com.example.karaoke.model.GameSession gameSession) {
        this.gameSession = gameSession;
        Round round = gameSession != null ? gameSession.getCurrentRound() : null;
        if (roundNameLabel != null && round != null) {
            roundNameLabel.setText(round.getName());
        }
    }

    @FXML
    private void onContinue() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/round-task.fxml"));
        Parent root = loader.load();
        RoundTaskController controller = loader.getController();
        controller.setGameSession(gameSession);
        NavigationManager.getInstance().navigateTo(root);
    }
}
