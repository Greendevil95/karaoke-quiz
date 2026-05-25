package com.example.karaoke.controller;

import com.example.karaoke.model.GameSession;
import com.example.karaoke.model.Team;
import com.example.karaoke.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.web.WebView;

import java.util.List;

/**
 * Показ слайдов текста песни (HTML с форматированием) перед вводом очков.
 * После последнего слайда — переход на экран ввода очков (video player / scoreboard).
 */
public class LyricsDisplayController {
    @FXML
    private WebView lyricsWebView;

    private GameSession gameSession;
    private Team currentTeam;
    private String videoPath;
    private List<Team> remainingTeams;
    private String selectedVideo1;
    private String selectedVideo2;
    private Long clipOwner1;
    private Long clipOwner2;
    private int chosenClipNumber = 1;
    private List<String> lyricSlides;
    private int currentSlideIndex;

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
    }

    public void setTeam(Team team) {
        this.currentTeam = team;
    }

    public void setVideoPath(String videoPath) {
        this.videoPath = videoPath;
    }

    public void setRemainingTeams(List<Team> remainingTeams) {
        this.remainingTeams = remainingTeams;
    }

    public void setSelectedVideos(String video1, String video2) {
        this.selectedVideo1 = video1;
        this.selectedVideo2 = video2;
    }

    public void setClipOwners(Long owner1, Long owner2) {
        this.clipOwner1 = owner1;
        this.clipOwner2 = owner2;
    }

    public void setChosenClipNumber(int clipNumber) {
        this.chosenClipNumber = clipNumber;
    }

    public void setLyricSlides(List<String> slides) {
        this.lyricSlides = slides;
        this.currentSlideIndex = 0;
    }

    @FXML
    public void initialize() {
        if (lyricSlides != null && currentSlideIndex < lyricSlides.size() && lyricsWebView != null) {
            showSlide(currentSlideIndex);
        }
    }

    /** Вызывается после setLyricSlides, чтобы показать первый слайд. */
    public void showFirstSlide() {
        currentSlideIndex = 0;
        if (lyricsWebView != null && lyricSlides != null && !lyricSlides.isEmpty()) {
            showSlide(0);
        }
    }

    private void showSlide(int index) {
        if (lyricSlides == null || index < 0 || index >= lyricSlides.size() || lyricsWebView == null) return;
        String html = lyricSlides.get(index);
        String fullHtml = "<html><head><meta charset='utf-8'><style>body { font-family: Arial, sans-serif; font-size: 18px; padding: 20px; line-height: 1.5; white-space: pre-wrap; }</style></head><body>" + html + "</body></html>";
        lyricsWebView.getEngine().loadContent(fullHtml);
    }

    @FXML
    private void onContinue() {
        if (lyricSlides != null && currentSlideIndex < lyricSlides.size() - 1) {
            currentSlideIndex++;
            showSlide(currentSlideIndex);
            return;
        }
        navigateToVideoPlayer();
    }

    private void navigateToVideoPlayer() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/karaoke/score-entry.fxml"));
            Parent root = loader.load();
            ScoreEntryController controller = loader.getController();
            controller.setGameSession(gameSession);
            controller.setTeam(currentTeam);
            controller.setRemainingTeams(remainingTeams);
            controller.setSelectedVideos(selectedVideo1, selectedVideo2);
            controller.setClipOwnersForNextScreen(clipOwner1, clipOwner2);
            NavigationManager.getInstance().navigateTo(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
