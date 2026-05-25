package com.example.karaoke.controller;

import com.example.karaoke.dao.GameDAO;
import com.example.karaoke.dao.GameSessionDAO;
import com.example.karaoke.model.GameSession;
import com.example.karaoke.util.NavigationManager;
import com.example.karaoke.util.ThemeManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import java.io.IOException;
import java.util.List;

public class MainMenuController {
    @FXML
    public VBox root;
    @FXML
    private ToggleButton themeToggle;
    @FXML
    private Label themeLabel;
    @FXML
    private Button startGameButton;
    @FXML
    private Button continueGameButton;

    private GameSessionDAO sessionDAO;

    private FontIcon themeSunIcon;
    private FontIcon themeMoonIcon;

    public void initialize() {
        sessionDAO = new GameSessionDAO();
        themeToggle.setSelected(ThemeManager.getInstance().isDarkTheme());
        themeToggle.setText("");
        buildThemeSwitchGraphic();
        updateThemeIcon();
        updateContinueButton();

      /*  ImageView gifView = new ImageView();
        Image gifImage = new Image(getClass().getResource("/images/cat2.gif").toString());
        gifView.setImage(gifImage);

// Настраиваем размер и позицию (опционально)
        gifView.setFitWidth(300);
        gifView.setFitHeight(300);
        gifView.setPreserveRatio(true);

// Добавляем на экран, например, в StackPane
        root.getChildren().add(gifView);*/
    }

    private void buildThemeSwitchGraphic() {
        themeSunIcon = new FontIcon(FontAwesomeSolid.SUN);
        themeSunIcon.setIconSize(18);
        themeSunIcon.getStyleClass().add("sun-icon");
        themeMoonIcon = new FontIcon(FontAwesomeSolid.MOON);
        themeMoonIcon.setIconSize(18);
        themeMoonIcon.getStyleClass().add("moon-icon");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox iconsBox = new HBox(themeSunIcon, spacer, themeMoonIcon);
        iconsBox.setMinWidth(76);
        iconsBox.setPrefWidth(76);
        iconsBox.setAlignment(javafx.geometry.Pos.CENTER);
        themeToggle.setGraphic(iconsBox);
    }

    private void updateContinueButton() {
        List<GameSession> incomplete = sessionDAO.findIncomplete();
        boolean hasIncomplete = !incomplete.isEmpty();
        continueGameButton.setVisible(hasIncomplete);
        continueGameButton.setManaged(hasIncomplete);
        startGameButton.setVisible(!hasIncomplete);
        startGameButton.setManaged(!hasIncomplete);
    }

    @FXML
    private void onToggleTheme() {
        Scene scene = themeToggle.getScene();
        ThemeManager.getInstance().toggleTheme(scene);
        updateThemeIcon();
    }

    private void updateThemeIcon() {
        boolean dark = ThemeManager.getInstance().isDarkTheme();
        if (themeSunIcon != null && themeMoonIcon != null) {
            themeSunIcon.setIconColor(Color.GOLD);
            if (dark) {
                themeMoonIcon.setIconColor(Color.WHITE);
            } else {
                themeMoonIcon.setIconColor(Color.GRAY);
            }
        }
    }

    @FXML
    private void onStartGame() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/team-setup.fxml"));
            Parent root = loader.load();
            NavigationManager.getInstance().navigateTo(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onContinueGame() {
        List<GameSession> incomplete = sessionDAO.findIncomplete();
        if (incomplete.isEmpty()) {
            updateContinueButton();
            return;
        }
        GameSession session = incomplete.get(0);
        if (session.getGame() == null && session.getGameId() != null) {
            GameDAO gameDAO = new GameDAO();
            session.setGame(gameDAO.findById(session.getGameId()));
        }
        if (session.getGame() == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/scoreboard.fxml"));
            Parent root = loader.load();
            ScoreboardController controller = loader.getController();
            controller.setGameSession(session);
            NavigationManager.getInstance().navigateTo(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onCreateGame() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/game-creation.fxml"));
            Parent root = loader.load();
            NavigationManager.getInstance().navigateTo(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onManageGames() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/game-management.fxml"));
            Parent root = loader.load();
            NavigationManager.getInstance().navigateTo(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onExit() {
        Platform.exit();
    }
}
