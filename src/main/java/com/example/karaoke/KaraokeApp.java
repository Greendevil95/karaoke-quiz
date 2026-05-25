package com.example.karaoke;

import com.example.karaoke.dao.GameSessionDAO;
import com.example.karaoke.util.NavigationManager;
import com.example.karaoke.util.ThemeManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;

public class KaraokeApp extends Application {
    private StackPane contentRoot;

    @Override
    public void start(Stage stage) throws IOException {
        double width = javafx.stage.Screen.getPrimary().getVisualBounds().getWidth();
        double height = javafx.stage.Screen.getPrimary().getVisualBounds().getHeight();

        contentRoot = new StackPane();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/karaoke/main-menu.fxml"));
        Parent mainMenu = fxmlLoader.load();
        contentRoot.getChildren().setAll(mainMenu);

        MenuItem toMainItem = new MenuItem("На главный экран");
        toMainItem.setOnAction(e -> {
            NavigationManager.getInstance().clearHistory();
            try {
                Parent root = new FXMLLoader(getClass().getResource("/com/example/karaoke/main-menu.fxml")).load();
                contentRoot.getChildren().setAll(root);
                if (contentRoot.getScene() != null) {
                    ThemeManager.getInstance().applyTheme(contentRoot.getScene());
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
        MenuItem finishSessionItem = new MenuItem("Завершить игру");
        finishSessionItem.setOnAction(e -> {
            GameSessionDAO sessionDAO = new GameSessionDAO();
            var incomplete = sessionDAO.findIncomplete();
            if (!incomplete.isEmpty()) {
                sessionDAO.delete(incomplete.get(0).getId());
            }
            NavigationManager.getInstance().clearHistory();
            try {
                Parent root = new FXMLLoader(getClass().getResource("/com/example/karaoke/main-menu.fxml")).load();
                contentRoot.getChildren().setAll(root);
                if (contentRoot.getScene() != null) {
                    ThemeManager.getInstance().applyTheme(contentRoot.getScene());
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        MenuItem exitItem = new MenuItem("Выйти из приложения");
        exitItem.setOnAction(e -> Platform.exit());

        FontIcon gearIcon = new FontIcon(FontAwesomeSolid.COG);
        gearIcon.setIconSize(18);
        MenuButton menuButton = new MenuButton("", gearIcon);
        menuButton.getStyleClass().add("header-menu-button");
        menuButton.getItems().addAll(finishSessionItem, toMainItem, exitItem);

        HBox header = new HBox(menuButton);
        header.getStyleClass().add("app-header");
        header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        header.setMinHeight(0);
        header.setPrefHeight(32);

        VBox root = new VBox(header, contentRoot);
        VBox.setVgrow(contentRoot, Priority.ALWAYS);

        Scene scene = new Scene(root, width, height);
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
            }
        });
        NavigationManager.getInstance().init(stage, contentRoot);
        ThemeManager.getInstance().applyTheme(scene);

        stage.setTitle("Караоке Соревнования");
        stage.setFullScreen(true);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
