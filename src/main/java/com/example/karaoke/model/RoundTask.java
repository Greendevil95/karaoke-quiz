package com.example.karaoke.model;

/**
 * Задание в рамках раунда (раунд может содержать несколько заданий).
 */
public class RoundTask {
    private Long id;
    private Long roundId;
    private int orderIndex;
    private String taskType; // "text" or "image"
    private String taskContent; // текст задания или путь к изображению

    public RoundTask() {
    }

    public RoundTask(String taskType, String taskContent) {
        this.taskType = taskType;
        this.taskContent = taskContent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRoundId() {
        return roundId;
    }

    public void setRoundId(Long roundId) {
        this.roundId = roundId;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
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
}
