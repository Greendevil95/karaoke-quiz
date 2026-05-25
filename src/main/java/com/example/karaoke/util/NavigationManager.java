package com.example.karaoke.util;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.Stack;

public class NavigationManager {
    private static NavigationManager instance;
    private Stage primaryStage;
    private StackPane contentRoot;
    private Stack<Parent> viewHistory;

    private NavigationManager() {
        this.viewHistory = new Stack<>();
    }

    public static NavigationManager getInstance() {
        if (instance == null) {
            instance = new NavigationManager();
        }
        return instance;
    }

    /**
     * Инициализация: одна сцена, контент меняется через смену root в StackPane.
     */
    public void init(Stage stage, StackPane contentRoot) {
        this.primaryStage = stage;
        this.contentRoot = contentRoot;
        if (stage != null) {
            stage.setFullScreen(true);
        }
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
        if (stage != null) {
            stage.setFullScreen(true);
        }
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public Scene getScene() {
        return primaryStage != null ? primaryStage.getScene() : null;
    }

    /**
     * Переход на новый экран: текущий root сохраняется в историю, в StackPane показывается новый.
     */
    public void navigateTo(Parent root) {
        if (primaryStage == null || contentRoot == null) {
            throw new IllegalStateException("NavigationManager not initialized: call init(stage, stackPane)");
        }

        Parent current = contentRoot.getChildren().isEmpty() ? null : (Parent) contentRoot.getChildren().get(0);
        if (current != null) {
            viewHistory.push(current);
        }

        contentRoot.getChildren().setAll(root);
        ThemeManager.getInstance().applyTheme(getScene());
        applyTransition(root);
        primaryStage.setFullScreen(true);
    }

    /**
     * Возврат назад: восстанавливаем предыдущий root из истории.
     */
    public void navigateBack() {
        if (!viewHistory.isEmpty()) {
            Parent previous = viewHistory.pop();
            contentRoot.getChildren().setAll(previous);
            ThemeManager.getInstance().applyTheme(getScene());
            applyTransition(previous);
            primaryStage.setFullScreen(true);
        }
    }

    public void clearHistory() {
        viewHistory.clear();
    }

    private void applyTransition(Parent node) {
        node.setOpacity(0);
        javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(300), node);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    public boolean canGoBack() {
        return !viewHistory.isEmpty();
    }
}
