package org.example.model;

import java.time.LocalDateTime;

public class Candidature {
    private int id;
    private int offerId;
    private int userId;
    private String status; // PENDING, ACCEPTED, REJECTED
    private LocalDateTime appliedAt;
    
    // Affichage
    private String offerTitle;
    private String userName;

    public Candidature() {}

    public Candidature(int id, int offerId, int userId, String status) {
        this.id = id;
        this.offerId = offerId;
        this.userId = userId;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getOfferId() { return offerId; }
    public void setOfferId(int offerId) { this.offerId = offerId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
    public String getOfferTitle() { return offerTitle; }
    public void setOfferTitle(String offerTitle) { this.offerTitle = offerTitle; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
