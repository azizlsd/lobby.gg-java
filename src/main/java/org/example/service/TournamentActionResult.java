package org.example.service;

import org.example.model.Tournament;

public class TournamentActionResult {
    private final boolean success;
    private final String message;
    private final Tournament tournament;

    private TournamentActionResult(boolean success, String message, Tournament tournament) {
        this.success = success;
        this.message = message;
        this.tournament = tournament;
    }

    public static TournamentActionResult success(String message, Tournament tournament) {
        return new TournamentActionResult(true, message, tournament);
    }

    public static TournamentActionResult failure(String message) {
        return new TournamentActionResult(false, message, null);
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Tournament getTournament() { return tournament; }
}
