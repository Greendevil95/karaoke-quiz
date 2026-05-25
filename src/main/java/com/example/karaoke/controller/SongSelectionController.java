package com.example.karaoke.controller;

import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Round;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SongSelectionController {
    @FXML
    private Label teamLabel;
    @FXML
    private Button video1Button;
    @FXML
    private Button video2Button;
    
    private GameSession gameSession;
    private List<Team> remainingTeams;
    private Team currentTeam;
    private Round currentRound;
    private String selectedVideo1;
    private String selectedVideo2;
    /** Команда, выбравшая клип 1 (null = ещё не выбран). */
    private Long teamIdForVideo1;
    /** Команда, выбравшая клип 2 (null = ещё не выбран). */
    private Long teamIdForVideo2;

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
        this.currentRound = gameSession.getCurrentRound();
        
        // Получаем команды, которые еще не пели
        remainingTeams = new ArrayList<>(gameSession.getTeams());
        
        // Убираем команду-победителя из списка, она выбирает первой
        Team winnerTeam = gameSession.getTeams().stream()
            .filter(t -> t.getId().equals(gameSession.getWinnerTeamId()))
            .findFirst()
            .orElse(null);
        
        if (winnerTeam != null && currentTeam == null) {
            remainingTeams.remove(winnerTeam);
            currentTeam = winnerTeam;
            teamLabel.setText(winnerTeam.getName() + " выбирает песню");
            teamLabel.setStyle("-fx-text-fill: " + winnerTeam.getColorHex() + "; -fx-font-size: 28px; -fx-font-weight: bold;");
        }
        
        // Названия клипов — только внутри кнопок
        if (currentRound != null) {
            String video1Name = currentRound.getVideo1Name();
            String video2Name = currentRound.getVideo2Name();
            if (video1Name != null && !video1Name.trim().isEmpty()) {
                video1Button.setText(video1Name);
            } else {
                File video1File = currentRound.getVideo1File();
                video1Button.setText(video1File != null ? video1File.getName() : "Клип 1");
            }
            if (video2Name != null && !video2Name.trim().isEmpty()) {
                video2Button.setText(video2Name);
            } else {
                File video2File = currentRound.getVideo2File();
                video2Button.setText(video2File != null ? video2File.getName() : "Клип 2");
            }
        }
        updateClipButtonStyles();
    }

    /** Кто какой клип уже выбрал (для отображения после ввода очков). */
    public void setClipOwners(Long teamIdVideo1, Long teamIdVideo2) {
        this.teamIdForVideo1 = teamIdVideo1;
        this.teamIdForVideo2 = teamIdVideo2;
        updateClipButtonStyles();
    }
    
    private void updateClipButtonStyles() {
        String color1 = getTeamColorForClip(1);
        String color2 = getTeamColorForClip(2);
        boolean video1Taken = teamIdForVideo1 != null;
        boolean video2Taken = teamIdForVideo2 != null;

        video1Button.setStyle(buildVideoButtonStyle(color1));
        video2Button.setStyle(buildVideoButtonStyle(color2));
        video1Button.setDisable(video1Taken);
        video2Button.setDisable(video2Taken);
    }

    /** Заливка полностью цвет команды, тень со всех сторон (radius), снизу на 50% больше (offsetY 9). */
    private String buildVideoButtonStyle(String teamColorHex) {
        String shadowRgba = hexToRgba(teamColorHex, 0.5);
        return "-fx-background-color: " + teamColorHex + "; "
            + "-fx-text-fill: #ffffff; "
            + "-fx-effect: dropshadow(gaussian, " + shadowRgba + ", 20, 0.6, 0, 9);";
    }

    private static String hexToRgba(String hex, double alpha) {
        if (hex == null || !hex.startsWith("#")) return "rgba(128,128,128," + alpha + ")";
        String s = hex.substring(1);
        int r, g, b;
        if (s.length() == 6) {
            r = Integer.parseInt(s.substring(0, 2), 16);
            g = Integer.parseInt(s.substring(2, 4), 16);
            b = Integer.parseInt(s.substring(4, 6), 16);
        } else if (s.length() == 3) {
            r = Integer.parseInt(s.substring(0, 1) + s.substring(0, 1), 16);
            g = Integer.parseInt(s.substring(1, 2) + s.substring(1, 2), 16);
            b = Integer.parseInt(s.substring(2, 3) + s.substring(2, 3), 16);
        } else {
            return "rgba(128,128,128," + alpha + ")";
        }
        return "rgba(" + r + "," + g + "," + b + "," + alpha + ")";
    }

    private String getTeamColorForClip(int clipNumber) {
        Long ownerId = clipNumber == 1 ? teamIdForVideo1 : teamIdForVideo2;
        if (ownerId != null) {
            Team owner = gameSession.getTeams().stream()
                .filter(t -> t.getId().equals(ownerId))
                .findFirst()
                .orElse(null);
            if (owner != null) return owner.getColorHex();
        }
        return currentTeam != null ? currentTeam.getColorHex() : "#27ae60";
    }
    
    public void setCurrentTeam(Team team) {
        this.currentTeam = team;
        if (team != null) {
            teamLabel.setText(team.getName() + " выбирает песню");
            teamLabel.setStyle("-fx-text-fill: " + team.getColorHex() + "; -fx-font-size: 28px; -fx-font-weight: bold;");
        }
        updateClipButtonStyles();
    }
    
    public void setSelectedVideos(String video1, String video2) {
        this.selectedVideo1 = video1;
        this.selectedVideo2 = video2;
    }
    
    @FXML
    private void onSelectVideo1() {
        if (currentRound == null || currentTeam == null || teamIdForVideo1 != null) return;
        
        String videoPath = currentRound.getVideo1Path();
        if (videoPath == null) return;
        
        selectedVideo1 = videoPath;
        selectedVideo2 = currentRound.getVideo2Path();
        playVideoForTeam(currentTeam, videoPath, 1);
    }
    
    @FXML
    private void onSelectVideo2() {
        if (currentRound == null || currentTeam == null || teamIdForVideo2 != null) return;
        
        String videoPath = currentRound.getVideo2Path();
        if (videoPath == null) return;
        
        selectedVideo1 = currentRound.getVideo1Path();
        selectedVideo2 = videoPath;
        playVideoForTeam(currentTeam, videoPath, 2);
    }
    
    private void playVideoForTeam(Team team, String videoPath, int chosenClipNumber) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/video-player.fxml"));
            Parent root = loader.load();
            VideoPlayerController controller = loader.getController();
            controller.setGameSession(gameSession);
            controller.setTeam(team);
            controller.setVideoPath(videoPath);
            controller.setRemainingTeams(remainingTeams);
            controller.setSelectedVideos(selectedVideo1, selectedVideo2);
            controller.setClipOwnersForNextScreen(teamIdForVideo1, teamIdForVideo2, chosenClipNumber, team.getId());
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
