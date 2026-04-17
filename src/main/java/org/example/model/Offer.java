package org.example.model;

import java.time.LocalDateTime;

public class Offer {
    private int id;
    private String nomSociete;
    private String description;
    private double amount;
    private String targetType;
    private String dossier;
    private int sponsorId;
    private LocalDateTime createdAt;
    private String sponsorName;

    public Offer() {}

    public Offer(int id, String nomSociete, String description, double amount, int sponsorId) {
        this.id = id;
        this.nomSociete = nomSociete;
        this.description = description;
        this.amount = amount;
        this.sponsorId = sponsorId;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNomSociete() { return nomSociete; }
    public void setNomSociete(String nomSociete) { this.nomSociete = nomSociete; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public String getDossier() { return dossier; }
    public void setDossier(String dossier) { this.dossier = dossier; }
    public int getSponsorId() { return sponsorId; }
    public void setSponsorId(int sponsorId) { this.sponsorId = sponsorId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getSponsorName() { return sponsorName; }
    public void setSponsorName(String sponsorName) { this.sponsorName = sponsorName; }
}
