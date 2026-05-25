package com.example.karaoke.controller;

import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.NavigationManager;
import com.example.karaoke.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class WinnerSelectionController {
    @FXML
    private VBox teamsContainer;
    
    private GameSession gameSession;
    
    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
        loadTeams();
    }
    
    private void loadTeams() {
        teamsContainer.getChildren().clear();
        
        for (Team team : gameSession.getTeams()) {
            Button teamButton = new Button(team.getName());
            teamButton.setStyle(
                "-fx-font-size: 24px; " +
                "-fx-padding: 20 40; " +
                "-fx-background-color: " + team.getColorHex() + "; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 10; " +
                "-fx-cursor: hand;"
            );
            teamButton.setMinWidth(300);
            
            teamButton.setOnAction(e -> selectWinner(team));
            
            teamsContainer.getChildren().add(teamButton);
        }
    }
    
    private void selectWinner(Team team) {
        gameSession.setWinnerTeamId(team.getId());
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/song-selection.fxml"));
            Parent root = loader.load();
            SongSelectionController controller = loader.getController();
            controller.setGameSession(gameSession);
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
