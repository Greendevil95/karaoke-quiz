package com.example.karaoke.controller;

import com.example.karaoke.dao.GameDAO;
import com.example.karaoke.dao.GameSessionDAO;
import com.example.karaoke.model.Game;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.util.Callback;

import java.io.IOException;
import java.util.List;

public class GameSelectionController {
    @FXML
    private ListView<Game> gamesListView;

    private List<Team> teams;
    private GameDAO gameDAO;
    private GameSessionDAO sessionDAO;

    @FXML
    public void initialize() {
        gameDAO = new GameDAO();
        sessionDAO = new GameSessionDAO();
        gamesListView.setCellFactory(new Callback<>() {
            @Override
            public ListCell<Game> call(ListView<Game> listView) {
                return new ListCell<>() {
                    private final HBox row = new HBox(15);
                    private final Label nameLabel = new Label();
                    private final Label roundsLabel = new Label();
                    private final Button selectButton = new Button("Выбрать");

                    {
                        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                        row.getStyleClass().add("game-list-cell");
                        nameLabel.getStyleClass().add("game-name-label");
                        roundsLabel.getStyleClass().add("game-rounds-label");
                        selectButton.getStyleClass().add("select-game-button");
                        nameLabel.setMaxWidth(Double.MAX_VALUE);
                        HBox.setHgrow(nameLabel, Priority.ALWAYS);
                        selectButton.setOnAction(e -> {
                            Game g = getItem();
                            if (g != null) selectGame(g);
                        });
                        row.getChildren().addAll(nameLabel, roundsLabel, selectButton);
                    }

                    @Override
                    protected void updateItem(Game game, boolean empty) {
                        super.updateItem(game, empty);
                        if (empty || game == null) {
                            setGraphic(null);
                            setText(null);
                        } else {
                            nameLabel.setText(game.getName());
                            roundsLabel.setText("Раундов: " + game.getRounds().size());
                            setGraphic(row);
                            setText(null);
                        }
                    }
                };
            }
        });
        loadGames();
    }

    public void setTeams(List<Team> teams) {
        this.teams = teams;
    }

    private void loadGames() {
        List<Game> games = gameDAO.findAll();
        gamesListView.getItems().setAll(games);
    }

    private void selectGame(Game game) {
        if (teams == null || teams.isEmpty()) {
            showAlert("Ошибка", "Команды не выбраны");
            return;
        }
        GameSession session = new GameSession(game, teams);
        Long sessionId = sessionDAO.save(session);
        session.setId(sessionId);
        try {
            boolean hasStartScreen = (game.getStartImagePath() != null && !game.getStartImagePath().isEmpty())
                || (game.getStartMusicPath() != null && !game.getStartMusicPath().isEmpty());
            if (hasStartScreen) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/start-screen.fxml"));
                Parent root = loader.load();
                StartScreenController controller = loader.getController();
                controller.setGameSession(session);
                NavigationManager.getInstance().navigateTo(root);
            } else {
                navigateToRoundTask(session);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void navigateToRoundTask(GameSession session) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/round-task.fxml"));
        Parent root = loader.load();
        RoundTaskController controller = loader.getController();
        controller.setGameSession(session);
        NavigationManager.getInstance().navigateTo(root);
    }

    @FXML
    private void onBack() {
        NavigationManager.getInstance().navigateBack();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
