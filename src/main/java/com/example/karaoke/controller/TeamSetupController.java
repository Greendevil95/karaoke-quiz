package com.example.karaoke.controller;

import com.example.karaoke.dao.TeamDAO;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.ColorUtil;
import com.example.karaoke.util.NavigationManager;
import com.example.karaoke.util.ThemeManager;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.example.karaoke.util.ColorUtil.getAlphaForLightTheme;

public class TeamSetupController {
    @FXML
    private TextField teamNameField;
    @FXML
    private Button colorPickerToggle;
    @FXML
    private VBox editPanel;
    @FXML
    private TextField editNameField;
    @FXML
    private VBox colorPaletteBox;
    @FXML
    private VBox deleteConfirmBox;
    @FXML
    private Label deleteConfirmLabel;
    @FXML
    private VBox teamsContainer;
    @FXML
    private Button nextButton;

    private List<Team> teams;
    private TeamDAO teamDAO;
    private Color selectedColor = Color.RED;
    private Team editingTeam;
    private Team teamToDelete;

    private static final String[] LIGHT_THEME_COLORS = {
            "#F44336", // красный
            "#E91E63", // розовый
            "#9C27B0", // пурпурный
            "#673AB7", // индиго
            "#3F51B5", // синий
            "#2196F3", // голубой
            "#03A9F4", // небесный
            "#00BCD4", // бирюзовый
            "#009688", // тёмно-зелёный
            "#4CAF50", // зелёный
            "#8BC34A", // лайм
            "#CDDC39", // жёлтый
            "#FFEB3B", // яркий жёлтый
            "#FFC107", // янтарный
            "#FF9800", // оранжевый
            "#FF5722", // тёплый оранж
            "#795548", // коричневый
            "#607D8B", // сине-серый
            "#9E9E9E", // серый
            "#F06292", // светло-розовый
            "#BA68C8", // светло-пурпурный
            "#64B5F6", // светло-синий
            "#81C784", // светло-зелёный
            "#FFD54F"  // светло-жёлтый
    };

    private static final String[] DARK_THEME_COLORS = {
            "#E53935", // красный
            "#D81B60", // розовый
            "#8E24AA", // пурпурный
            "#5E35B1", // индиго
            "#3949AB", // синий
            "#1E88E5", // голубой
            "#039BE5", // небесный
            "#00ACC1", // бирюзовый
            "#00897B", // тёмно-зелёный
            "#43A047", // зелёный
            "#7CB342", // лайм
            "#C0CA33", // мягкий жёлтый
            "#FDD835", // жёлтый
            "#FFB300", // янтарный
            "#FB8C00", // оранжевый
            "#F4511E", // тёплый оранж
            "#6D4C41", // коричневый
            "#546E7A", // сине-серый
            "#757575", // серый
            "#EC407A", // светло-розовый
            "#AB47BC", // светло-пурпурный
            "#42A5F5", // светло-синий
            "#66BB6A", // светло-зелёный
            "#FFCA28"  // светло-жёлтый
    };

    @FXML
    public void initialize() {
        teamDAO = new TeamDAO();
        teams = new ArrayList<>();
        updateColorPreview();
        buildColorPalette();
        updateNextButton();
    }

    private void updateColorPreview() {
        String hex = String.format("#%02X%02X%02X",
            (int) (selectedColor.getRed() * 255),
            (int) (selectedColor.getGreen() * 255),
            (int) (selectedColor.getBlue() * 255));
        colorPickerToggle.setStyle("-fx-background-color: " + hex + "; -fx-background-radius: 6; -fx-cursor: hand;");
    }

    private void buildColorPalette() {
        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);
        int cols = 8;
        boolean dark = ThemeManager.getInstance().isDarkTheme();
        var paletteColors = dark ? DARK_THEME_COLORS : LIGHT_THEME_COLORS;
        for (int i = 0; i < paletteColors.length; i++) {
            String hex = paletteColors[i];
            Button tile = new Button();
            tile.setPrefSize(32, 32);
            tile.setStyle("-fx-background-color: " + hex + "; -fx-background-radius: 6; -fx-cursor: hand;");
            Color color = Color.web(hex);
            tile.setOnAction(e -> onPaletteColorChosen(color));
            grid.add(tile, i % cols, i / cols);
        }
        colorPaletteBox.getChildren().add(grid);
    }

    private void onPaletteColorChosen(Color color) {
        if (editingTeam != null) {
            editingTeam.setColor(color);
            teamDAO.update(editingTeam);
            updateTeamsList();
        } else {
            selectedColor = color;
            updateColorPreview();
            colorPaletteBox.setVisible(false);
            colorPaletteBox.setManaged(false);
        }
    }

    @FXML
    private void onToggleColorPalette() {
        editingTeam = null;
        boolean show = !colorPaletteBox.isVisible();
        colorPaletteBox.setVisible(show);
        colorPaletteBox.setManaged(show);
    }

    @FXML
    private void onAddTeam() {
        String name = teamNameField.getText().trim();
        if (name.isEmpty()) {
            showAlert("Ошибка", "Введите название команды");
            return;
        }
        if (teams.size() >= 6) {
            showAlert("Ошибка", "Максимум 6 команд");
            return;
        }
        Team team = new Team(name, selectedColor);
        Long id = teamDAO.save(team);
        team.setId(id);
        teams.add(team);
        teamNameField.clear();
        selectedColor = Color.RED;
        updateColorPreview();
        updateTeamsList();
        updateNextButton();
    }

    private void updateTeamsList() {
        teamsContainer.getChildren().clear();
        for (Team team : teams) {
            HBox teamBox = new HBox(10);
            teamBox.getStyleClass().add("team-setup-team-row");

            var alpha = ColorUtil.getAlphaForLightThemeByHex(team.getColorHex());
            teamBox.setStyle("-fx-background-color: " + team.getColorHex() + alpha + ";");
            Label nameLabel = new Label(team.getName());
            //("-fx-text-fill: " + team.getColorHex() + ";");
            nameLabel.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(nameLabel, javafx.scene.layout.Priority.ALWAYS);

            FontIcon editIcon = new FontIcon(FontAwesomeSolid.EDIT);
            editIcon.setIconSize(16);
            editIcon.setIconColor(Color.WHITE);
            Button editButton = new Button("", editIcon);
            editButton.getStyleClass().add("team-edit-button");
            editButton.setOnAction(e -> editTeam(team));

            FontIcon deleteIcon = new FontIcon(FontAwesomeSolid.TRASH);
            deleteIcon.setIconSize(16);
            deleteIcon.setIconColor(Color.WHITE);
            Button deleteButton = new Button("", deleteIcon);
            deleteButton.getStyleClass().add("team-delete-button");
            deleteButton.setOnAction(e -> deleteTeam(team));

            teamBox.getChildren().addAll(nameLabel, editButton, deleteButton);
            teamsContainer.getChildren().add(teamBox);
        }
    }

    private void editTeam(Team team) {
        editingTeam = team;
        editNameField.setText(team.getName());
        editPanel.setVisible(true);
        editPanel.setManaged(true);
        colorPaletteBox.setVisible(true);
        colorPaletteBox.setManaged(true);
    }

    @FXML
    private void onSaveEditTeam() {
        if (editingTeam == null) return;
        String name = editNameField.getText().trim();
        if (name.isEmpty()) {
            showAlert("Ошибка", "Введите название команды");
            return;
        }
        editingTeam.setName(name);
        teamDAO.update(editingTeam);
        updateTeamsList();
        editingTeam = null;
        editPanel.setVisible(false);
        editPanel.setManaged(false);
        colorPaletteBox.setVisible(false);
        colorPaletteBox.setManaged(false);
    }

    @FXML
    private void onCancelEdit() {
        editingTeam = null;
        editPanel.setVisible(false);
        editPanel.setManaged(false);
        colorPaletteBox.setVisible(false);
        colorPaletteBox.setManaged(false);
    }

    private void deleteTeam(Team team) {
        teamToDelete = team;
        deleteConfirmLabel.setText("Удалить команду \"" + team.getName() + "\"?");
        deleteConfirmBox.setVisible(true);
        deleteConfirmBox.setManaged(true);
    }

    @FXML
    private void onConfirmDeleteTeam() {
        if (teamToDelete != null) {
            teamDAO.delete(teamToDelete.getId());
            teams.remove(teamToDelete);
            updateTeamsList();
            updateNextButton();
        }
        teamToDelete = null;
        deleteConfirmBox.setVisible(false);
        deleteConfirmBox.setManaged(false);
    }

    @FXML
    private void onCancelDeleteTeam() {
        teamToDelete = null;
        deleteConfirmBox.setVisible(false);
        deleteConfirmBox.setManaged(false);
    }

    private void updateNextButton() {
        nextButton.setDisable(teams.isEmpty());
    }

    @FXML
    private void onBack() {
        NavigationManager.getInstance().navigateBack();
    }

    @FXML
    private void onNext() {
        if (teams.isEmpty()) {
            showAlert("Ошибка", "Добавьте хотя бы одну команду");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/game-selection.fxml"));
            Parent root = loader.load();
            GameSelectionController controller = loader.getController();
            controller.setTeams(teams);
            NavigationManager.getInstance().navigateTo(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
