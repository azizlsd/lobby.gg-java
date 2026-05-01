package org.example.service;

import org.example.model.Tournament;
import org.example.model.TournamentParticipation;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public class TournamentChatbotService {
    private final TournamentService tournamentService = new TournamentService();

    public String getResponse(String message, int currentUserId) {
        if (message == null || message.isBlank()) {
            return "I only assist with tournaments.";
        }

        String normalized = message.toLowerCase(Locale.ROOT);
        List<Tournament> tournaments = tournamentService.getAllTournamentsForUser(currentUserId);
        Optional<Tournament> targetedTournament = tournaments.stream()
                .filter(tournament -> normalized.contains(tournament.getTitle().toLowerCase(Locale.ROOT)))
                .findFirst();

        if (mentionsRecommendation(normalized)) {
            return recommendTournament(tournaments);
        }
        if (mentionsJoin(normalized)) {
            return targetedTournament
                    .map(tournament -> "To join \"" + tournament.getTitle() + "\", open the Tournament section and click JOIN. Current status: "
                            + tournament.getStatus() + " (" + tournament.getCurrentPlayers() + "/" + tournament.getMaxPlayers() + ").")
                    .orElse("Open the Tournament section and press JOIN on any tournament marked OPEN.");
        }
        if (mentionsLeave(normalized)) {
            return targetedTournament
                    .map(tournament -> "To leave \"" + tournament.getTitle() + "\", open the Tournament section and click LEAVE while the tournament is still open.")
                    .orElse("Open the Tournament section and click LEAVE on the tournament you already joined.");
        }
        if (mentionsStatus(normalized)) {
            if (targetedTournament.isPresent()) {
                Tournament tournament = targetedTournament.get();
                return tournament.getTitle() + " is currently " + tournament.getStatus()
                        + " with " + tournament.getCurrentPlayers() + "/" + tournament.getMaxPlayers() + " players.";
            }
            long open = tournaments.stream().filter(Tournament::isOpen).count();
            long full = tournaments.stream().filter(Tournament::isFull).count();
            long ongoing = tournaments.stream().filter(Tournament::isOngoing).count();
            return "Tournament status summary: " + open + " open, " + full + " full, " + ongoing + " ongoing.";
        }
        if (mentionsParticipants(normalized)) {
            if (targetedTournament.isEmpty()) {
                return "Tell me the tournament title and I can list its participants.";
            }
            Tournament tournament = targetedTournament.get();
            List<TournamentParticipation> participants = tournamentService.getParticipants(tournament.getId());
            if (participants.isEmpty()) {
                return tournament.getTitle() + " has no participants yet.";
            }
            String names = participants.stream()
                    .limit(8)
                    .map(TournamentParticipation::getDisplayName)
                    .collect(Collectors.joining(", "));
            return tournament.getTitle() + " has " + participants.size() + " participants: " + names + ".";
        }

        return "I only assist with tournaments.";
    }

    private String recommendTournament(List<Tournament> tournaments) {
        return tournaments.stream()
                .filter(Tournament::isOpen)
                .max(Comparator.comparingInt(tournament -> tournament.getMaxPlayers() - tournament.getCurrentPlayers()))
                .map(tournament -> "Recommended tournament: " + tournament.getTitle() + " (" + tournament.getGame() + "), "
                        + tournament.getCurrentPlayers() + "/" + tournament.getMaxPlayers() + " players, starts "
                        + tournament.getStartDate().toLocalDate() + ".")
                .orElse("There are no open tournaments to recommend right now.");
    }

    private boolean mentionsJoin(String normalized) {
        return normalized.contains("join") || normalized.contains("particip") || normalized.contains("inscri");
    }

    private boolean mentionsLeave(String normalized) {
        return normalized.contains("leave") || normalized.contains("quit") || normalized.contains("cancel") || normalized.contains("desinscri");
    }

    private boolean mentionsStatus(String normalized) {
        return normalized.contains("status") || normalized.contains("open") || normalized.contains("full") || normalized.contains("ongoing");
    }

    private boolean mentionsParticipants(String normalized) {
        return normalized.contains("participant") || normalized.contains("player") || normalized.contains("team");
    }

    private boolean mentionsRecommendation(String normalized) {
        return normalized.contains("recommend") || normalized.contains("suggest") || normalized.contains("best tournament");
    }
}
