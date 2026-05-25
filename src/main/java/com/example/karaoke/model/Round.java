package com.example.karaoke.model;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Round {
    private Long id;
    private Long gameId;
    private String name;
    private String description;
    private String taskType; // "text" or "image" — для обратной совместимости (один старый задание)
    private String taskContent;
    private String video1Path;
    private String video2Path;
    private String video1Name;
    private String video2Name;
    private int orderIndex;
    /** Список заданий раунда (может быть несколько). Если пустой — используется legacy taskType/taskContent. */
    private List<RoundTask> tasks = new ArrayList<>();
    /** Слайды текста песни для клипа 1 (HTML). Показываются после просмотра клипа, перед вводом очков. */
    private List<String> video1LyricSlides = new ArrayList<>();
    /** Слайды текста песни для клипа 2 (HTML). */
    private List<String> video2LyricSlides = new ArrayList<>();

    public Round() {
    }
    
    public Round(String name, String description, String taskType, String taskContent) {
        this.name = name;
        this.description = description;
        this.taskType = taskType;
        this.taskContent = taskContent;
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getTaskType() {
        return taskType;
    }
    
    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }
    
    public String getTaskContent() {
        return taskContent;
    }
    
    public void setTaskContent(String taskContent) {
        this.taskContent = taskContent;
    }
    
    public String getVideo1Path() {
        return video1Path;
    }
    
    public void setVideo1Path(String video1Path) {
        this.video1Path = video1Path;
    }
    
    public String getVideo2Path() {
        return video2Path;
    }
    
    public void setVideo2Path(String video2Path) {
        this.video2Path = video2Path;
    }
    
    public int getOrderIndex() {
        return orderIndex;
    }
    
    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }
    
    public File getVideo1File() {
        return video1Path != null ? new File(video1Path) : null;
    }
    
    public File getVideo2File() {
        return video2Path != null ? new File(video2Path) : null;
    }
    
    public String getVideo1Name() {
        return video1Name;
    }
    
    public void setVideo1Name(String video1Name) {
        this.video1Name = video1Name;
    }
    
    public String getVideo2Name() {
        return video2Name;
    }
    
    public void setVideo2Name(String video2Name) {
        this.video2Name = video2Name;
    }

    public List<RoundTask> getTasks() {
        return tasks;
    }

    public void setTasks(List<RoundTask> tasks) {
        this.tasks = tasks != null ? tasks : new ArrayList<>();
    }

    /** Возвращает задание по индексу. Если есть список tasks — из него, иначе одно legacy-задание. */
    public RoundTask getTaskAt(int index) {
        if (tasks != null && !tasks.isEmpty()) {
            return index >= 0 && index < tasks.size() ? tasks.get(index) : null;
        }
        if (index == 0 && (taskType != null || taskContent != null)) {
            RoundTask legacy = new RoundTask(taskType != null ? taskType : "text", taskContent);
            legacy.setOrderIndex(0);
            return legacy;
        }
        return null;
    }

    public int getTaskCount() {
        if (tasks != null && !tasks.isEmpty()) {
            return tasks.size();
        }
        return (taskType != null || taskContent != null) ? 1 : 0;
    }

    public List<String> getVideo1LyricSlides() {
        return video1LyricSlides != null ? video1LyricSlides : new ArrayList<>();
    }

    public void setVideo1LyricSlides(List<String> list) {
        this.video1LyricSlides = list != null ? list : new ArrayList<>();
    }

    public List<String> getVideo2LyricSlides() {
        return video2LyricSlides != null ? video2LyricSlides : new ArrayList<>();
    }

    public void setVideo2LyricSlides(List<String> list) {
        this.video2LyricSlides = list != null ? list : new ArrayList<>();
    }

    /** Слайды текста для выбранного клипа (1 или 2). */
    public List<String> getLyricSlidesForClip(int clipNumber) {
        return clipNumber == 1 ? getVideo1LyricSlides() : getVideo2LyricSlides();
    }
}
