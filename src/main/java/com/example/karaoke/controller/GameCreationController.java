package com.example.karaoke.controller;

import com.example.karaoke.dao.GameDAO;
import com.example.karaoke.model.Game;
import com.example.karaoke.model.Round;
import com.example.karaoke.model.RoundTask;
import com.example.karaoke.util.FileUtils;
import com.example.karaoke.util.NavigationManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class GameCreationController {
    @FXML
    private TextField gameNameField;
    @FXML
    private VBox roundsListPanel;
    @FXML
    private VBox roundsContainer;
    @FXML
    private Button saveButton;
    @FXML
    private Button addRoundButton;
    @FXML
    private Label toastLabel;
    @FXML
    private VBox roundFormPanel;
    @FXML
    private TextField roundNameField;
    @FXML
    private VBox tasksFormContainer;
    @FXML
    private Button video1SelectButton;
    @FXML
    private Button video2SelectButton;
    @FXML
    private TextField video1NameField;
    @FXML
    private TextField video2NameField;
    @FXML
    private Button startImageButton;
    @FXML
    private Button startMusicButton;
    @FXML
    private Label startImageLabel;
    @FXML
    private Label startMusicLabel;
    @FXML
    private VBox lyricSlidesContainer1;
    @FXML
    private VBox lyricSlidesContainer2;

    private List<Round> rounds = new ArrayList<>();
    private GameDAO gameDAO;
    private Game existingGame;
    private int editingRoundIndex = -1;
    private String video1Path;
    private String video2Path;
    private String startImagePath;
    private String startMusicPath;
    private List<RoundTask> formTasks = new ArrayList<>();
    private List<WebView> formLyricWebViews1 = new ArrayList<>();
    private List<WebView> formLyricWebViews2 = new ArrayList<>();

    @FXML
    public void initialize() {
        gameDAO = new GameDAO();
        gameNameField.textProperty().addListener((o, ov, nv) -> updateSaveButton());
        if (video1NameField != null) video1NameField.textProperty().addListener((o, ov, nv) -> video1SelectButton.setText(nv != null && !nv.trim().isEmpty() ? nv.trim() : "Выбрать MP4"));
        if (video2NameField != null) video2NameField.textProperty().addListener((o, ov, nv) -> video2SelectButton.setText(nv != null && !nv.trim().isEmpty() ? nv.trim() : "Выбрать MP4"));
        updateSaveButton();
    }

    public void setGameForEdit(Game game) {
        this.existingGame = game;
        gameNameField.setText(game.getName());
        startImagePath = game.getStartImagePath();
        startMusicPath = game.getStartMusicPath();
        if (startImageLabel != null) startImageLabel.setText(startImagePath != null ? new File(startImagePath).getName() : "Не выбрано");
        if (startMusicLabel != null) startMusicLabel.setText(startMusicPath != null ? new File(startMusicPath).getName() : "Не выбрано");
        rounds = new ArrayList<>(game.getRounds());
        updateRoundsList();
        updateSaveButton();
    }

    @FXML
    private void onAddRound() {
        editingRoundIndex = -1;
        roundNameField.clear();
        formTasks.clear();
        formTasks.add(new RoundTask("text", ""));
        formLyricWebViews1.clear();
        formLyricWebViews2.clear();
        if (lyricSlidesContainer1 != null) lyricSlidesContainer1.getChildren().clear();
        if (lyricSlidesContainer2 != null) lyricSlidesContainer2.getChildren().clear();
        video1Path = null;
        video2Path = null;
        video1NameField.clear();
        video2NameField.clear();
        if (video1SelectButton != null) video1SelectButton.setText("Выбрать MP4");
        if (video2SelectButton != null) video2SelectButton.setText("Выбрать MP4");
        refreshTaskPanels();
        addRoundButton.setVisible(false);
        addRoundButton.setManaged(false);
        if (roundsListPanel != null) {
            roundsListPanel.setVisible(false);
            roundsListPanel.setManaged(false);
        }
        roundFormPanel.setVisible(true);
        roundFormPanel.setManaged(true);
    }

    @FXML
    private void onAddTask() {
        formTasks.add(new RoundTask("text", ""));
        refreshTaskPanels();
    }

    @FXML
    private void onAddLyricSlide1() {
        addLyricSlidePanel(lyricSlidesContainer1, formLyricWebViews1, "");
    }

    @FXML
    private void onAddLyricSlide2() {
        addLyricSlidePanel(lyricSlidesContainer2, formLyricWebViews2, "");
    }

    private static List<String> collectHtmlFromWebViews(List<WebView> list) {
        List<String> out = new ArrayList<>();
        for (WebView wv : list) {
            try {
                Object o = wv.getEngine().executeScript("document.body ? document.body.innerHTML : ''");
                out.add(o != null ? o.toString() : "");
            } catch (Exception e) {
                out.add("");
            }
        }
        return out;
    }

    private static final String LYRIC_EDITOR_HTML_PREFIX = "<html><head><meta charset='utf-8'></head><body contenteditable='true' style='font-family: Arial; font-size: 14px; padding: 8px; min-height: 80px;'>";
    private static final String LYRIC_EDITOR_HTML_SUFFIX = "</body></html>";

    private void addLyricSlidePanel(VBox container, List<WebView> webViewsList, String existingHtml) {
        if (container == null) return;
        Label title = new Label("Слайд " + (webViewsList.size() + 1));
        title.getStyleClass().add("admin-label");
        WebView webView = new WebView();
        webView.setPrefHeight(120);
        webView.setMinHeight(120);
        webView.getEngine().loadContent(LYRIC_EDITOR_HTML_PREFIX + (existingHtml != null ? existingHtml : "") + LYRIC_EDITOR_HTML_SUFFIX);
        Button deleteBtn = new Button("Удалить слайд");
        deleteBtn.getStyleClass().add("team-delete-button");
        VBox panel = new VBox(5);
        panel.getStyleClass().add("round-form-panel");
        panel.getChildren().addAll(title, webView, deleteBtn);
        webViewsList.add(webView);
        container.getChildren().add(panel);
        deleteBtn.setOnAction(e -> {
            webViewsList.remove(webView);
            container.getChildren().remove(panel);
            for (int i = 0; i < container.getChildren().size(); i++) {
                VBox p = (VBox) container.getChildren().get(i);
                ((Label) p.getChildren().get(0)).setText("Слайд " + (i + 1));
            }
        });
    }

    private void refreshTaskPanels() {
        tasksFormContainer.getChildren().clear();
        for (int i = 0; i < formTasks.size(); i++) {
            tasksFormContainer.getChildren().add(buildTaskPanel(formTasks.get(i), i));
        }
    }

    private VBox buildTaskPanel(RoundTask task, int index) {
        VBox panel = new VBox(8);
        panel.getStyleClass().add("round-form-panel");
        panel.setUserData(task);
        Label title = new Label("Задание " + (index + 1));
        title.getStyleClass().add("admin-label");
        TextArea contentArea = new TextArea(task.getTaskContent() != null ? task.getTaskContent() : "");
        contentArea.setPromptText("Текст задания");
        contentArea.setPrefRowCount(2);
        contentArea.setWrapText(true);
        contentArea.textProperty().addListener((o, ov, nv) -> task.setTaskContent(nv));
        ToggleGroup group = new ToggleGroup();
        RadioButton textRadio = new RadioButton("Текст");
        textRadio.setToggleGroup(group);
        RadioButton imageRadio = new RadioButton("Изображение");
        imageRadio.setToggleGroup(group);
        if ("image".equals(task.getTaskType())) imageRadio.setSelected(true);
        else textRadio.setSelected(true);
        textRadio.selectedProperty().addListener((o, ov, nv) -> { if (nv) task.setTaskType("text"); });
        imageRadio.selectedProperty().addListener((o, ov, nv) -> { if (nv) task.setTaskType("image"); });
        Label imagePathLabel = new Label(task.getTaskType().equals("image") && task.getTaskContent() != null ? new File(task.getTaskContent()).getName() : "Не выбрано");
        HBox imageBox = new HBox(10);
        Button selectImageBtn = new Button("Выбрать изображение");
        selectImageBtn.getStyleClass().add("round-form-small-button");
        selectImageBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Выберите изображение");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
            File file = fc.showOpenDialog(getWindow());
            if (file != null) {
                try {
                    String path = FileUtils.copyImageFile(file);
                    task.setTaskContent(path);
                    task.setTaskType("image");
                    imagePathLabel.setText(file.getName());
                    imageRadio.setSelected(true);
                } catch (Exception ex) {
                    showAlert("Ошибка", "Не удалось скопировать: " + ex.getMessage());
                }
            }
        });
        imageBox.getChildren().addAll(selectImageBtn, imagePathLabel);
        imageBox.visibleProperty().bind(imageRadio.selectedProperty());
        imageBox.managedProperty().bind(imageRadio.selectedProperty());
        Button deleteBtn = new Button("Удалить задание");
        deleteBtn.getStyleClass().add("team-delete-button");
        deleteBtn.setOnAction(e -> {
            formTasks.remove(task);
            refreshTaskPanels();
        });
        panel.getChildren().addAll(title, contentArea, new HBox(15, textRadio, imageRadio), imageBox, deleteBtn);
        return panel;
    }

    /**
     * Сохраняет текущий раунд из формы в список rounds.
     * @return true если раунд сохранён или форма не открыта, false при ошибке валидации
     */
    private boolean saveRoundFromForm() {
        String name = roundNameField.getText().trim();
        if (name.isEmpty()) {
            showAlert("Ошибка", "Введите название раунда");
            return false;
        }
        if (formTasks.isEmpty()) {
            showAlert("Ошибка", "Добавьте хотя бы одно задание");
            return false;
        }
        for (RoundTask t : formTasks) {
            if ("image".equals(t.getTaskType()) && (t.getTaskContent() == null || t.getTaskContent().isEmpty())) {
                showAlert("Ошибка", "Для задания типа «Изображение» выберите файл");
                return false;
            }
        }
        if (video1Path == null || video2Path == null) {
            showAlert("Ошибка", "Выберите оба видео файла");
            return false;
        }
        Round round = editingRoundIndex >= 0 ? rounds.get(editingRoundIndex) : new Round();
        round.setName(name);
        round.setDescription(null);
        round.setTaskType(formTasks.get(0).getTaskType());
        round.setTaskContent(formTasks.get(0).getTaskContent());
        round.setTasks(new ArrayList<>(formTasks));
        round.setVideo1LyricSlides(collectHtmlFromWebViews(formLyricWebViews1));
        round.setVideo2LyricSlides(collectHtmlFromWebViews(formLyricWebViews2));
        round.setVideo1Path(video1Path);
        round.setVideo2Path(video2Path);
        round.setVideo1Name(video1NameField.getText().trim());
        round.setVideo2Name(video2NameField.getText().trim());
        if (editingRoundIndex < 0) {
            rounds.add(round);
        }
        updateRoundsList();
        updateSaveButton();
        roundFormPanel.setVisible(false);
        roundFormPanel.setManaged(false);
        addRoundButton.setVisible(true);
        addRoundButton.setManaged(true);
        if (roundsListPanel != null) {
            roundsListPanel.setVisible(true);
            roundsListPanel.setManaged(true);
        }
        return true;
    }

    @FXML
    private void onSaveRound() {
        saveRoundFromForm();
    }

    @FXML
    private void onCancelRound() {
        roundFormPanel.setVisible(false);
        roundFormPanel.setManaged(false);
        addRoundButton.setVisible(true);
        addRoundButton.setManaged(true);
        if (roundsListPanel != null) {
            roundsListPanel.setVisible(true);
            roundsListPanel.setManaged(true);
        }
    }

    @FXML
    private void onSelectRoundVideo1() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Выберите видео");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Видео", "*.mp4"));
        File file = fc.showOpenDialog(getWindow());
        if (file != null) {
            try {
                video1Path = FileUtils.copyVideoFile(file);
                if (video1NameField.getText().trim().isEmpty()) {
                    video1NameField.setText(file.getName().replaceFirst("\\.mp4$", ""));
                }
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось скопировать видео: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onSelectRoundVideo2() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Выберите видео");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Видео", "*.mp4"));
        File file = fc.showOpenDialog(getWindow());
        if (file != null) {
            try {
                video2Path = FileUtils.copyVideoFile(file);
                if (video2NameField.getText().trim().isEmpty()) {
                    video2NameField.setText(file.getName().replaceFirst("\\.mp4$", ""));
                }
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось скопировать видео: " + e.getMessage());
            }
        }
    }

    private Stage getWindow() {
        if (gameNameField.getScene() != null && gameNameField.getScene().getWindow() instanceof Stage) {
            return (Stage) gameNameField.getScene().getWindow();
        }
        return NavigationManager.getInstance().getPrimaryStage();
    }

    private void updateRoundsList() {
        roundsContainer.getChildren().clear();
        for (int i = 0; i < rounds.size(); i++) {
            Round round = rounds.get(i);
            HBox roundBox = new HBox(15);
            roundBox.getStyleClass().add("game-list-cell");
            Label nameLabel = new Label((i + 1) + ". " + round.getName());
            nameLabel.getStyleClass().add("game-name-label");
            nameLabel.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(nameLabel, javafx.scene.layout.Priority.ALWAYS);

            FontIcon editIcon = new FontIcon(FontAwesomeSolid.EDIT);
            editIcon.setIconSize(16);
            editIcon.setIconColor(Color.WHITE);
            Button editButton = new Button("", editIcon);
            editButton.getStyleClass().add("team-edit-button");
            final int index = i;
            editButton.setOnAction(e -> editRound(index));

            FontIcon deleteIcon = new FontIcon(FontAwesomeSolid.TRASH);
            deleteIcon.setIconSize(16);
            deleteIcon.setIconColor(Color.WHITE);
            Button deleteButton = new Button("", deleteIcon);
            deleteButton.getStyleClass().add("team-delete-button");
            deleteButton.setOnAction(e -> deleteRound(index));

            roundBox.getChildren().addAll(nameLabel, editButton, deleteButton);
            roundsContainer.getChildren().add(roundBox);
        }
    }

    private void editRound(int index) {
        editingRoundIndex = index;
        Round round = rounds.get(index);
        roundNameField.setText(round.getName());
        formTasks.clear();
        if (round.getTasks() != null && !round.getTasks().isEmpty()) {
            formTasks.addAll(round.getTasks());
        } else {
            formTasks.add(new RoundTask(round.getTaskType() != null ? round.getTaskType() : "text", round.getTaskContent()));
        }
        video1Path = round.getVideo1Path();
        video2Path = round.getVideo2Path();
        video1NameField.setText(round.getVideo1Name() != null ? round.getVideo1Name() : "");
        video2NameField.setText(round.getVideo2Name() != null ? round.getVideo2Name() : "");
        if (video1SelectButton != null) video1SelectButton.setText(round.getVideo1Name() != null && !round.getVideo1Name().isEmpty() ? round.getVideo1Name() : "Выбрать MP4");
        if (video2SelectButton != null) video2SelectButton.setText(round.getVideo2Name() != null && !round.getVideo2Name().isEmpty() ? round.getVideo2Name() : "Выбрать MP4");
        formLyricWebViews1.clear();
        formLyricWebViews2.clear();
        if (lyricSlidesContainer1 != null) {
            lyricSlidesContainer1.getChildren().clear();
            for (String html : round.getVideo1LyricSlides()) addLyricSlidePanel(lyricSlidesContainer1, formLyricWebViews1, html);
        }
        if (lyricSlidesContainer2 != null) {
            lyricSlidesContainer2.getChildren().clear();
            for (String html : round.getVideo2LyricSlides()) addLyricSlidePanel(lyricSlidesContainer2, formLyricWebViews2, html);
        }
        refreshTaskPanels();
        addRoundButton.setVisible(false);
        addRoundButton.setManaged(false);
        if (roundsListPanel != null) {
            roundsListPanel.setVisible(false);
            roundsListPanel.setManaged(false);
        }
        roundFormPanel.setVisible(true);
        roundFormPanel.setManaged(true);
    }

    private void deleteRound(int index) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение");
        alert.setHeaderText("Удалить раунд?");
        alert.setContentText("Вы уверены, что хотите удалить раунд \"" + rounds.get(index).getName() + "\"?");
        alert.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                rounds.remove(index);
                updateRoundsList();
                updateSaveButton();
            }
        });
    }

    @FXML
    private void onSaveGame() {
        if (roundFormPanel.isVisible()) {
            if (!saveRoundFromForm()) return;
        }
        String gameName = gameNameField.getText().trim();
        if (gameName.isEmpty()) {
            showAlert("Ошибка", "Введите название игры");
            return;
        }
        if (rounds.isEmpty()) {
            showAlert("Ошибка", "Добавьте хотя бы один раунд");
            return;
        }
        if (existingGame != null) {
            existingGame.setName(gameName);
            existingGame.setRounds(rounds);
            existingGame.setStartImagePath(startImagePath);
            existingGame.setStartMusicPath(startMusicPath);
            gameDAO.update(existingGame);
            showToast("Игра успешно обновлена!");
        } else {
            Game game = new Game(gameName);
            game.setRounds(rounds);
            game.setStartImagePath(startImagePath);
            game.setStartMusicPath(startMusicPath);
            gameDAO.save(game);
            showToast("Игра успешно создана!");
        }
        gameNameField.clear();
        rounds.clear();
        startImagePath = null;
        startMusicPath = null;
        if (startImageLabel != null) startImageLabel.setText("Не выбрано");
        if (startMusicLabel != null) startMusicLabel.setText("Не выбрано");
        existingGame = null;
        updateRoundsList();
        updateSaveButton();
    }

    @FXML
    private void onSelectStartImage() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Выберите изображение для стартового экрана");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File file = fc.showOpenDialog(getWindow());
        if (file != null) {
            try {
                startImagePath = FileUtils.copyImageFile(file);
                if (startImageLabel != null) startImageLabel.setText(file.getName());
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось скопировать: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onSelectStartMusic() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Выберите мелодию для стартового экрана");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Аудио", "*.mp3", "*.wav", "*.m4a", "*.ogg"));
        File file = fc.showOpenDialog(getWindow());
        if (file != null) {
            try {
                startMusicPath = FileUtils.copyMusicFile(file);
                if (startMusicLabel != null) startMusicLabel.setText(file.getName());
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось скопировать: " + e.getMessage());
            }
        }
    }

    private void showToast(String message) {
        toastLabel.setText(message);
        toastLabel.setVisible(true);
        toastLabel.setManaged(true);
        Timeline t = new Timeline(new KeyFrame(Duration.seconds(3), e -> {
            toastLabel.setVisible(false);
            toastLabel.setManaged(false);
        }));
        t.play();
    }

    @FXML
    private void onBack() {
        NavigationManager.getInstance().navigateBack();
    }

    private void updateSaveButton() {
        saveButton.setDisable(gameNameField.getText().trim().isEmpty() || rounds.isEmpty());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
