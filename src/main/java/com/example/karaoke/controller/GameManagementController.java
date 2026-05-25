package com.example.karaoke.controller;

import com.example.karaoke.dao.GameDAO;
import com.example.karaoke.model.Game;
import com.example.karaoke.util.NavigationManager;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.util.Callback;

import java.io.IOException;
import java.util.List;

public class GameManagementController {
    @FXML
    private ListView<Game> gamesListView;

    private GameDAO gameDAO;

    public void initialize() {
        gameDAO = new GameDAO();
        gamesListView.setCellFactory(new Callback<>() {
            @Override
            public ListCell<Game> call(ListView<Game> listView) {
                return new ListCell<>() {
                    private final HBox row = new HBox(15);
                    private final Label nameLabel = new Label();
                    private final Label roundsLabel = new Label();
                    private final Button editButton = new Button();
                    private final Button deleteButton = new Button();

                    {
                        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                        row.getStyleClass().add("game-list-cell");
                        nameLabel.getStyleClass().add("game-name-label");
                        roundsLabel.getStyleClass().add("game-rounds-label");
                        editButton.getStyleClass().add("team-edit-button");
                        deleteButton.getStyleClass().add("team-delete-button");
                        FontIcon editIcon = new FontIcon(FontAwesomeSolid.EDIT);
                        editIcon.setIconSize(16);
                        editIcon.setIconColor(Color.WHITE);
                        editButton.setGraphic(editIcon);
                        FontIcon deleteIcon = new FontIcon(FontAwesomeSolid.TRASH);
                        deleteIcon.setIconSize(16);
                        deleteIcon.setIconColor(Color.WHITE);
                        deleteButton.setGraphic(deleteIcon);
                        nameLabel.setMaxWidth(Double.MAX_VALUE);
                        HBox.setHgrow(nameLabel, Priority.ALWAYS);
                        row.getChildren().addAll(nameLabel, roundsLabel, editButton, deleteButton);
                    }

                    @Override
                    protected void updateItem(Game game, boolean empty) {
                        super.updateItem(game, empty);
                        if (empty || game == null) {
                            setGraphic(null);
                            setText(null);
                            editButton.setOnAction(null);
                            deleteButton.setOnAction(null);
                        } else {
                            nameLabel.setText(game.getName());
                            roundsLabel.setText("Раундов: " + game.getRounds().size());
                            editButton.setOnAction(e -> editGame(game));
                            deleteButton.setOnAction(e -> deleteGame(game));
                            setGraphic(row);
                            setText(null);
                        }
                    }
                };
            }
        });
        loadGames();
    }

    private void loadGames() {
        List<Game> games = gameDAO.findAll();
        gamesListView.getItems().setAll(games);
    }

    private void editGame(Game game) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/game-creation.fxml"));
            Parent root = loader.load();
            GameCreationController controller = loader.getController();
            controller.setGameForEdit(game);
            NavigationManager.getInstance().navigateTo(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void deleteGame(Game game) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение");
        alert.setHeaderText("Удалить игру?");
        alert.setContentText("Вы уверены, что хотите удалить игру \"" + game.getName() + "\"? Все связанные данные будут удалены.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                gameDAO.delete(game.getId());
                loadGames();
            }
        });
    }

    @FXML
    private void onBack() {
        NavigationManager.getInstance().navigateBack();
    }
}
