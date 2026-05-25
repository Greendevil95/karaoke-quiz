package com.example.karaoke.model;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private Long id;
    private String name;
    private String startImagePath;
    private String startMusicPath;
    private List<Round> rounds;
    
    public Game() {
        this.rounds = new ArrayList<>();
    }
    
    public Game(String name) {
        this.name = name;
        this.rounds = new ArrayList<>();
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }

    public String getStartImagePath() {
        return startImagePath;
    }

    public void setStartImagePath(String startImagePath) {
        this.startImagePath = startImagePath;
    }

    public String getStartMusicPath() {
        return startMusicPath;
    }

    public void setStartMusicPath(String startMusicPath) {
        this.startMusicPath = startMusicPath;
    }

    public List<Round> getRounds() {
        return rounds;
    }
    
    public void setRounds(List<Round> rounds) {
        this.rounds = rounds;
    }
    
    public void addRound(Round round) {
        round.setGameId(this.id);
        rounds.add(round);
    }
    
    @Override
    public String toString() {
        return name;
    }
}
