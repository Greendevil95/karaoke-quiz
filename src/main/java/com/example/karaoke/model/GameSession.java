package com.example.karaoke.model;

import java.util.*;

public class GameSession {
    private Long id;
    private Long gameId;
    private Game game;
    private List<Team> teams;
    private Map<Long, Map<Long, Integer>> scores; // teamId -> (roundId -> score)
    private int currentRoundIndex;
    /** Индекс текущего задания внутри текущего раунда (0..taskCount-1). */
    private int currentTaskIndex;
    private Long winnerTeamId;
    private boolean isCompleted;
    private Date createdAt;
    private Date updatedAt;
    
    public GameSession() {
        this.teams = new ArrayList<>();
        this.scores = new HashMap<>();
        this.currentRoundIndex = 0;
        this.isCompleted = false;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }
    
    public GameSession(Game game, List<Team> teams) {
        this.game = game;
        this.gameId = game.getId();
        this.teams = new ArrayList<>(teams);
        this.scores = new HashMap<>();
        this.currentRoundIndex = 0;
        this.isCompleted = false;
        this.createdAt = new Date();
        this.updatedAt = new Date();
        
        // Инициализация очков для всех команд и раундов
        for (Team team : teams) {
            scores.put(team.getId(), new HashMap<>());
        }
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getGameId() {
        return gameId;
    }
    
    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }
    
    public Game getGame() {
        return game;
    }
    
    public void setGame(Game game) {
        this.game = game;
        this.gameId = game != null ? game.getId() : null;
    }
    
    public List<Team> getTeams() {
        return teams;
    }
    
    public void setTeams(List<Team> teams) {
        this.teams = teams;
    }
    
    public Map<Long, Map<Long, Integer>> getScores() {
        return scores;
    }
    
    public void setScores(Map<Long, Map<Long, Integer>> scores) {
        this.scores = scores;
    }
    
    public int getCurrentRoundIndex() {
        return currentRoundIndex;
    }
    
    public void setCurrentRoundIndex(int currentRoundIndex) {
        this.currentRoundIndex = currentRoundIndex;
        this.currentTaskIndex = 0;
        this.updatedAt = new Date();
    }

    public int getCurrentTaskIndex() {
        return currentTaskIndex;
    }

    public void setCurrentTaskIndex(int currentTaskIndex) {
        this.currentTaskIndex = currentTaskIndex;
        this.updatedAt = new Date();
    }

    public Round getCurrentRound() {
        if (game == null || game.getRounds().isEmpty() || currentRoundIndex >= game.getRounds().size()) {
            return null;
        }
        return game.getRounds().get(currentRoundIndex);
    }
    
    public Long getWinnerTeamId() {
        return winnerTeamId;
    }
    
    public void setWinnerTeamId(Long winnerTeamId) {
        this.winnerTeamId = winnerTeamId;
    }
    
    public boolean isCompleted() {
        return isCompleted;
    }
    
    public void setCompleted(boolean completed) {
        isCompleted = completed;
        this.updatedAt = new Date();
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public void setScore(Long teamId, Long roundId, int score) {
        scores.computeIfAbsent(teamId, k -> new HashMap<>()).put(roundId, score);
        this.updatedAt = new Date();
    }
    
    public int getScore(Long teamId, Long roundId) {
        return scores.getOrDefault(teamId, new HashMap<>()).getOrDefault(roundId, 0);
    }
    
    public int getTotalScore(Long teamId) {
        return scores.getOrDefault(teamId, new HashMap<>()).values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }
    
    public Team getWinnerTeam() {
        if (teams.isEmpty()) return null;
        
        Team winner = teams.get(0);
        int maxScore = getTotalScore(winner.getId());
        
        for (Team team : teams) {
            int score = getTotalScore(team.getId());
            if (score > maxScore) {
                maxScore = score;
                winner = team;
            }
        }
        
        return winner;
    }
    
    public boolean hasNextRound() {
        return game != null && currentRoundIndex < game.getRounds().size() - 1;
    }
    
    public void nextRound() {
        if (hasNextRound()) {
            currentRoundIndex++;
            currentTaskIndex = 0;
            winnerTeamId = null;
        }
    }

    /** Текущее задание в текущем раунде (по currentTaskIndex). */
    public RoundTask getCurrentTask() {
        Round round = getCurrentRound();
        if (round == null) return null;
        return round.getTaskAt(currentTaskIndex);
    }

    /** Есть ли следующее задание в текущем раунде. */
    public boolean hasNextTaskInRound() {
        Round round = getCurrentRound();
        if (round == null) return false;
        return currentTaskIndex + 1 < round.getTaskCount();
    }

    public void nextTaskInRound() {
        if (hasNextTaskInRound()) {
            currentTaskIndex++;
        }
    }
}
