package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Tournament {
    private int id;
    private String title;
    private String game;
    private String region;
    private String description;
    private LocalDateTime startDate;
    private LocalDate endDate;
    private int maxPlayers;
    private int currentPlayers;
    private String status;
    private LocalDateTime createdAt;
    private String mode;
    private BigDecimal entryFee;
    private boolean aiGenerated;
    private boolean joined;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getGame() { return game; }
    public void setGame(String game) { this.game = game; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }
    public int getCurrentPlayers() { return currentPlayers; }
    public void setCurrentPlayers(int currentPlayers) { this.currentPlayers = currentPlayers; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public BigDecimal getEntryFee() { return entryFee; }
    public void setEntryFee(BigDecimal entryFee) { this.entryFee = entryFee; }
    public boolean isAiGenerated() { return aiGenerated; }
    public void setAiGenerated(boolean aiGenerated) { this.aiGenerated = aiGenerated; }
    public boolean isJoined() { return joined; }
    public void setJoined(boolean joined) { this.joined = joined; }
    public boolean isOpen() { return "OPEN".equalsIgnoreCase(status); }
    public boolean isFull() { return "FULL".equalsIgnoreCase(status) || currentPlayers >= maxPlayers; }
    public boolean isOngoing() { return "ONGOING".equalsIgnoreCase(status); }
    public boolean isFinished() { return "FINISHED".equalsIgnoreCase(status); }
}
