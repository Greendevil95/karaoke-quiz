package com.example.karaoke.controller;

import com.example.karaoke.model.Round;
import com.example.karaoke.util.FileUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class RoundCreationDialogController {
    @FXML
    private TextField roundNameField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private RadioButton textRadio;
    @FXML
    private RadioButton imageRadio;
    @FXML
    private VBox imageTaskContainer;
    @FXML
    private Label imagePathLabel;
    @FXML
    private Button video1SelectButton;
    @FXML
    private Button video2SelectButton;
    @FXML
    private TextField video1NameField;
    @FXML
    private TextField video2NameField;
    
    private Round createdRound;
    private Round existingRound;
    private String imagePath;
    private String video1Path;
    private String video2Path;
    private ToggleGroup taskTypeGroup;
    
    public void initialize() {
        // Создаем ToggleGroup и связываем с RadioButton
        taskTypeGroup = new ToggleGroup();
        textRadio.setToggleGroup(taskTypeGroup);
        imageRadio.setToggleGroup(taskTypeGroup);
        textRadio.setSelected(true);
        
        textRadio.setOnAction(e -> updateTaskType());
        imageRadio.setOnAction(e -> updateTaskType());
        video1NameField.textProperty().addListener((o, ov, nv) -> video1SelectButton.setText(nv != null && !nv.trim().isEmpty() ? nv.trim() : "Выбрать MP4"));
        video2NameField.textProperty().addListener((o, ov, nv) -> video2SelectButton.setText(nv != null && !nv.trim().isEmpty() ? nv.trim() : "Выбрать MP4"));
    }

    public void setRound(Round round) {
        this.existingRound = round;
        roundNameField.setText(round.getName());
        descriptionField.setText(round.getDescription());
        
        if ("text".equals(round.getTaskType())) {
            textRadio.setSelected(true);
        } else {
            imageRadio.setSelected(true);
            imagePath = round.getTaskContent();
            imagePathLabel.setText(imagePath != null ? new File(imagePath).getName() : "Не выбрано");
        }
        
        video1Path = round.getVideo1Path();
        video2Path = round.getVideo2Path();
        if (round.getVideo1Name() != null) {
            video1NameField.setText(round.getVideo1Name());
        }
        if (round.getVideo2Name() != null) {
            video2NameField.setText(round.getVideo2Name());
        }
        if (video1SelectButton != null) video1SelectButton.setText(round.getVideo1Name() != null && !round.getVideo1Name().isEmpty() ? round.getVideo1Name() : "Выбрать MP4");
        if (video2SelectButton != null) video2SelectButton.setText(round.getVideo2Name() != null && !round.getVideo2Name().isEmpty() ? round.getVideo2Name() : "Выбрать MP4");
        updateTaskType();
    }
    
    private void updateTaskType() {
        boolean isImage = imageRadio.isSelected();
        imageTaskContainer.setVisible(isImage);
        imageTaskContainer.setManaged(isImage);
    }
    
    @FXML
    private void onSelectImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите изображение");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );
        
        File file = fileChooser.showOpenDialog(getStage());
        if (file != null) {
            try {
                imagePath = FileUtils.copyImageFile(file);
                imagePathLabel.setText(file.getName());
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось скопировать изображение: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void onSelectVideo1() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите видео файл");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Видео файлы", "*.mp4")
        );
        
        File file = fileChooser.showOpenDialog(getStage());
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
    private void onSelectVideo2() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите видео файл");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Видео файлы", "*.mp4")
        );
        
        File file = fileChooser.showOpenDialog(getStage());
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

    @FXML
    private void onSave() {
        String name = roundNameField.getText().trim();
        if (name.isEmpty()) {
            showAlert("Ошибка", "Введите название раунда");
            return;
        }
        
        if (video1Path == null || video2Path == null) {
            showAlert("Ошибка", "Выберите оба видео файла");
            return;
        }
        
        Round round = existingRound != null ? existingRound : new Round();
        round.setName(name);
        round.setDescription(descriptionField.getText());
        
        if (textRadio.isSelected()) {
            round.setTaskType("text");
            round.setTaskContent(null);
        } else {
            round.setTaskType("image");
            if (imagePath == null) {
                showAlert("Ошибка", "Выберите изображение");
                return;
            }
            round.setTaskContent(imagePath);
        }
        
        round.setVideo1Path(video1Path);
        round.setVideo2Path(video2Path);
        round.setVideo1Name(video1NameField.getText().trim());
        round.setVideo2Name(video2NameField.getText().trim());
        
        createdRound = round;
        getStage().close();
    }
    
    @FXML
    private void onCancel() {
        getStage().close();
    }
    
    public Round getCreatedRound() {
        return createdRound;
    }
    
    private Stage getStage() {
        return (Stage) roundNameField.getScene().getWindow();
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
