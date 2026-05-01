package org.example.service;

import org.example.database.MySqlConnection;
import org.example.model.Tournament;
import org.example.model.TournamentParticipation;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TournamentService {
    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_FULL = "FULL";
    private static final String STATUS_ONGOING = "ONGOING";
    private static final String STATUS_FINISHED = "FINISHED";

    public List<Tournament> getAllTournamentsForUser(int userId) {
        List<Tournament> tournaments = new ArrayList<>();
        String sql = """
                SELECT t.id, t.title, t.game, t.region, t.description, t.start_date, t.end_date, t.max_players,
                       t.current_players, t.status, t.created_at, t.mode, t.entry_fee, t.is_ai_generated,
                       CASE WHEN tp.id IS NULL THEN 0 ELSE 1 END AS joined
                FROM tournament t
                LEFT JOIN tournament_participation tp ON tp.tournament_id = t.id AND tp.user_id = ?
                ORDER BY
                    CASE t.status
                        WHEN 'OPEN' THEN 1
                        WHEN 'FULL' THEN 2
                        WHEN 'ONGOING' THEN 3
                        WHEN 'FINISHED' THEN 4
                        ELSE 5
                    END,
                    t.start_date ASC,
                    t.id DESC
                """;
        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Tournament tournament = mapTournament(resultSet);
                    tournament.setJoined(resultSet.getInt("joined") == 1);
                    tournaments.add(tournament);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur chargement tournois : " + e.getMessage());
        }
        return tournaments;
    }

    public List<Tournament> getAllTournaments() {
        List<Tournament> tournaments = new ArrayList<>();
        String sql = """
                SELECT id, title, game, region, description, start_date, end_date, max_players,
                       current_players, status, created_at, mode, entry_fee, is_ai_generated
                FROM tournament
                ORDER BY created_at DESC, id DESC
                """;
        try (Connection connection = MySqlConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                tournaments.add(mapTournament(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Erreur chargement admin tournois : " + e.getMessage());
        }
        return tournaments;
    }

    public Optional<Tournament> getTournamentById(int tournamentId) {
        String sql = """
                SELECT id, title, game, region, description, start_date, end_date, max_players,
                       current_players, status, created_at, mode, entry_fee, is_ai_generated
                FROM tournament
                WHERE id = ?
                LIMIT 1
                """;
        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, tournamentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTournament(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture tournoi : " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<TournamentParticipation> getParticipants(int tournamentId) {
        List<TournamentParticipation> participants = new ArrayList<>();
        String sql = """
                SELECT tp.id, tp.user_id, tp.tournament_id, tp.status, tp.registration_date,
                       u.username, u.email, t.title AS tournament_title,
                       COALESCE(NULLIF(TRIM(CONCAT(COALESCE(u.prenom, ''), ' ', COALESCE(u.nom, ''))), ''), u.username) AS display_name
                FROM tournament_participation tp
                JOIN user u ON u.id = tp.user_id
                JOIN tournament t ON t.id = tp.tournament_id
                WHERE tp.tournament_id = ?
                ORDER BY tp.registration_date ASC
                """;
        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, tournamentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    TournamentParticipation participation = new TournamentParticipation();
                    participation.setId(resultSet.getInt("id"));
                    participation.setUserId(resultSet.getInt("user_id"));
                    participation.setTournamentId(resultSet.getInt("tournament_id"));
                    participation.setStatus(resultSet.getString("status"));
                    Timestamp registration = resultSet.getTimestamp("registration_date");
                    if (registration != null) {
                        participation.setRegistrationDate(registration.toLocalDateTime());
                    }
                    participation.setUsername(resultSet.getString("username"));
                    participation.setEmail(resultSet.getString("email"));
                    participation.setTournamentTitle(resultSet.getString("tournament_title"));
                    participation.setDisplayName(resultSet.getString("display_name"));
                    participants.add(participation);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur chargement participants : " + e.getMessage());
        }
        return participants;
    }

    public List<TournamentParticipation> getParticipationsByUser(int userId) {
        List<TournamentParticipation> participations = new ArrayList<>();
        String sql = """
                SELECT tp.id, tp.user_id, tp.tournament_id, tp.status, tp.registration_date,
                       u.username, u.email, t.title AS tournament_title,
                       COALESCE(NULLIF(TRIM(CONCAT(COALESCE(u.prenom, ''), ' ', COALESCE(u.nom, ''))), ''), u.username) AS display_name
                FROM tournament_participation tp
                JOIN user u ON u.id = tp.user_id
                JOIN tournament t ON t.id = tp.tournament_id
                WHERE tp.user_id = ?
                ORDER BY tp.registration_date DESC
                """;
        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    TournamentParticipation participation = new TournamentParticipation();
                    participation.setId(resultSet.getInt("id"));
                    participation.setUserId(resultSet.getInt("user_id"));
                    participation.setTournamentId(resultSet.getInt("tournament_id"));
                    participation.setStatus(resultSet.getString("status"));
                    Timestamp registration = resultSet.getTimestamp("registration_date");
                    if (registration != null) {
                        participation.setRegistrationDate(registration.toLocalDateTime());
                    }
                    participation.setUsername(resultSet.getString("username"));
                    participation.setEmail(resultSet.getString("email"));
                    participation.setTournamentTitle(resultSet.getString("tournament_title"));
                    participation.setDisplayName(resultSet.getString("display_name"));
                    participations.add(participation);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur chargement participations utilisateur : " + e.getMessage());
        }
        return participations;
    }

    public TournamentActionResult createTournament(Tournament tournament) {
        String validationError = validateTournamentInput(tournament, false);
        if (validationError != null) {
            return TournamentActionResult.failure(validationError);
        }

        String sql = """
                INSERT INTO tournament (title, game, region, description, start_date, end_date, max_players,
                                        current_players, status, created_at, mode, entry_fee, is_ai_generated)
                VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, tournament.getTitle());
            statement.setString(2, tournament.getGame());
            statement.setString(3, tournament.getRegion() == null || tournament.getRegion().isBlank() ? "Global" : tournament.getRegion());
            statement.setString(4, tournament.getDescription());
            statement.setTimestamp(5, Timestamp.valueOf(tournament.getStartDate()));
            statement.setDate(6, Date.valueOf(tournament.getEndDate()));
            statement.setInt(7, tournament.getMaxPlayers());
            statement.setString(8, STATUS_OPEN);
            statement.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            statement.setString(10, tournament.getMode() == null || tournament.getMode().isBlank() ? "solo" : tournament.getMode());
            statement.setBigDecimal(11, tournament.getEntryFee() == null ? BigDecimal.ZERO : tournament.getEntryFee());
            statement.setBoolean(12, tournament.isAiGenerated());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return TournamentActionResult.success("Tournament created successfully", getTournamentById(generatedKeys.getInt(1)).orElse(null));
                }
            }
        } catch (SQLException e) {
            return TournamentActionResult.failure("Unable to create tournament: " + e.getMessage());
        }
        return TournamentActionResult.failure("Unable to create tournament");
    }

    public TournamentActionResult updateTournament(Tournament tournament) {
        String validationError = validateTournamentInput(tournament, true);
        if (validationError != null) {
            return TournamentActionResult.failure(validationError);
        }

        Optional<Tournament> existingOptional = getTournamentById(tournament.getId());
        if (existingOptional.isEmpty()) {
            return TournamentActionResult.failure("Tournament not found");
        }

        Tournament existing = existingOptional.get();
        if (tournament.getMaxPlayers() < existing.getCurrentPlayers()) {
            return TournamentActionResult.failure("Max players cannot be lower than current participants");
        }

        String nextStatus = existing.getStatus();
        if (!STATUS_ONGOING.equals(existing.getStatus()) && !STATUS_FINISHED.equals(existing.getStatus())) {
            nextStatus = tournament.getMaxPlayers() == existing.getCurrentPlayers() ? STATUS_FULL : STATUS_OPEN;
        }

        String sql = """
                UPDATE tournament
                SET title = ?, game = ?, region = ?, description = ?, start_date = ?, end_date = ?, max_players = ?,
                    status = ?, mode = ?, entry_fee = ?
                WHERE id = ?
                """;
        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tournament.getTitle());
            statement.setString(2, tournament.getGame());
            statement.setString(3, tournament.getRegion() == null || tournament.getRegion().isBlank() ? existing.getRegion() : tournament.getRegion());
            statement.setString(4, tournament.getDescription());
            statement.setTimestamp(5, Timestamp.valueOf(tournament.getStartDate()));
            statement.setDate(6, Date.valueOf(tournament.getEndDate()));
            statement.setInt(7, tournament.getMaxPlayers());
            statement.setString(8, nextStatus);
            statement.setString(9, tournament.getMode() == null || tournament.getMode().isBlank() ? existing.getMode() : tournament.getMode());
            statement.setBigDecimal(10, tournament.getEntryFee() == null ? existing.getEntryFee() : tournament.getEntryFee());
            statement.setInt(11, tournament.getId());
            statement.executeUpdate();
            syncTournamentCounts(tournament.getId(), connection);
            return TournamentActionResult.success("Tournament updated successfully", getTournamentById(tournament.getId()).orElse(null));
        } catch (SQLException e) {
            return TournamentActionResult.failure("Unable to update tournament: " + e.getMessage());
        }
    }

    public TournamentActionResult deleteTournament(int tournamentId) {
        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM tournament WHERE id = ?")) {
            statement.setInt(1, tournamentId);
            int updated = statement.executeUpdate();
            return updated > 0
                    ? TournamentActionResult.success("Tournament deleted successfully", null)
                    : TournamentActionResult.failure("Tournament not found");
        } catch (SQLException e) {
            return TournamentActionResult.failure("Unable to delete tournament: " + e.getMessage());
        }
    }

    public TournamentActionResult startTournament(int tournamentId) {
        return updateTournamentStatus(tournamentId, STATUS_ONGOING, "Tournament started successfully");
    }

    public TournamentActionResult finishTournament(int tournamentId) {
        return updateTournamentStatus(tournamentId, STATUS_FINISHED, "Tournament finished successfully");
    }

    public TournamentActionResult joinTournament(int tournamentId, int userId) {
        try (Connection connection = MySqlConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Tournament tournament = lockTournament(connection, tournamentId);
                if (tournament == null) {
                    connection.rollback();
                    return TournamentActionResult.failure("Tournament not found");
                }
                if (!STATUS_OPEN.equals(tournament.getStatus())) {
                    connection.rollback();
                    return TournamentActionResult.failure(STATUS_FULL.equals(tournament.getStatus()) ? "Tournament is full" : "Tournament not open");
                }
                if (tournament.getCurrentPlayers() >= tournament.getMaxPlayers()) {
                    setTournamentStatus(connection, tournamentId, STATUS_FULL, tournament.getCurrentPlayers());
                    connection.commit();
                    return TournamentActionResult.failure("Tournament is full");
                }
                if (isUserAlreadyJoined(connection, tournamentId, userId)) {
                    connection.rollback();
                    return TournamentActionResult.failure("Already joined");
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        INSERT INTO tournament_participation (registration_date, status, user_id, tournament_id)
                        VALUES (?, ?, ?, ?)
                        """)) {
                    statement.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                    statement.setString(2, "REGISTERED");
                    statement.setInt(3, userId);
                    statement.setInt(4, tournamentId);
                    statement.executeUpdate();
                }

                int nextCount = tournament.getCurrentPlayers() + 1;
                String nextStatus = nextCount >= tournament.getMaxPlayers() ? STATUS_FULL : STATUS_OPEN;
                setTournamentStatus(connection, tournamentId, nextStatus, nextCount);
                connection.commit();
                return TournamentActionResult.success("Joined tournament successfully", getTournamentById(tournamentId).orElse(null));
            } catch (SQLException e) {
                connection.rollback();
                if (e.getMessage() != null && e.getMessage().contains("uniq_tournament_user")) {
                    return TournamentActionResult.failure("Already joined");
                }
                return TournamentActionResult.failure("Unable to join tournament: " + e.getMessage());
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            return TournamentActionResult.failure("Unable to join tournament: " + e.getMessage());
        }
    }

    public TournamentActionResult leaveTournament(int tournamentId, int userId) {
        try (Connection connection = MySqlConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Tournament tournament = lockTournament(connection, tournamentId);
                if (tournament == null) {
                    connection.rollback();
                    return TournamentActionResult.failure("Tournament not found");
                }
                if (STATUS_ONGOING.equals(tournament.getStatus()) || STATUS_FINISHED.equals(tournament.getStatus())) {
                    connection.rollback();
                    return TournamentActionResult.failure("Tournament not open");
                }
                int deleted;
                try (PreparedStatement statement = connection.prepareStatement("""
                        DELETE FROM tournament_participation
                        WHERE tournament_id = ? AND user_id = ?
                        """)) {
                    statement.setInt(1, tournamentId);
                    statement.setInt(2, userId);
                    deleted = statement.executeUpdate();
                }
                if (deleted == 0) {
                    connection.rollback();
                    return TournamentActionResult.failure("Participation not found");
                }

                int nextCount = Math.max(0, tournament.getCurrentPlayers() - 1);
                setTournamentStatus(connection, tournamentId, STATUS_OPEN, nextCount);
                connection.commit();
                return TournamentActionResult.success("Left tournament successfully", getTournamentById(tournamentId).orElse(null));
            } catch (SQLException e) {
                connection.rollback();
                return TournamentActionResult.failure("Unable to leave tournament: " + e.getMessage());
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            return TournamentActionResult.failure("Unable to leave tournament: " + e.getMessage());
        }
    }

    public TournamentActionResult removeParticipationAsAdmin(int tournamentId, int userId) {
        try (Connection connection = MySqlConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Tournament tournament = lockTournament(connection, tournamentId);
                if (tournament == null) {
                    connection.rollback();
                    return TournamentActionResult.failure("Tournament not found");
                }

                int deleted;
                try (PreparedStatement statement = connection.prepareStatement("""
                        DELETE FROM tournament_participation
                        WHERE tournament_id = ? AND user_id = ?
                        """)) {
                    statement.setInt(1, tournamentId);
                    statement.setInt(2, userId);
                    deleted = statement.executeUpdate();
                }

                if (deleted == 0) {
                    connection.rollback();
                    return TournamentActionResult.failure("Participation not found");
                }

                int nextCount = Math.max(0, tournament.getCurrentPlayers() - 1);
                String nextStatus = "FINISHED".equals(tournament.getStatus()) || "ONGOING".equals(tournament.getStatus())
                        ? tournament.getStatus()
                        : STATUS_OPEN;
                setTournamentStatus(connection, tournamentId, nextStatus, nextCount);
                connection.commit();
                return TournamentActionResult.success("Participation removed successfully", getTournamentById(tournamentId).orElse(null));
            } catch (SQLException e) {
                connection.rollback();
                return TournamentActionResult.failure("Unable to remove participation: " + e.getMessage());
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            return TournamentActionResult.failure("Unable to remove participation: " + e.getMessage());
        }
    }

    public void syncAllTournamentCounts() {
        try (Connection connection = MySqlConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT id FROM tournament")) {
            while (resultSet.next()) {
                syncTournamentCounts(resultSet.getInt("id"), connection);
            }
        } catch (SQLException e) {
            System.err.println("Erreur synchronisation globale tournois : " + e.getMessage());
        }
    }

    private TournamentActionResult updateTournamentStatus(int tournamentId, String nextStatus, String successMessage) {
        Optional<Tournament> tournamentOptional = getTournamentById(tournamentId);
        if (tournamentOptional.isEmpty()) {
            return TournamentActionResult.failure("Tournament not found");
        }

        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE tournament SET status = ? WHERE id = ?")) {
            statement.setString(1, nextStatus);
            statement.setInt(2, tournamentId);
            statement.executeUpdate();
            syncTournamentCounts(tournamentId, connection);
            return TournamentActionResult.success(successMessage, getTournamentById(tournamentId).orElse(null));
        } catch (SQLException e) {
            return TournamentActionResult.failure("Unable to update tournament status: " + e.getMessage());
        }
    }

    private Tournament lockTournament(Connection connection, int tournamentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT id, title, game, region, description, start_date, end_date, max_players,
                       current_players, status, created_at, mode, entry_fee, is_ai_generated
                FROM tournament
                WHERE id = ?
                FOR UPDATE
                """)) {
            statement.setInt(1, tournamentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapTournament(resultSet);
                }
            }
        }
        return null;
    }

    private boolean isUserAlreadyJoined(Connection connection, int tournamentId, int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT 1 FROM tournament_participation
                WHERE tournament_id = ? AND user_id = ?
                LIMIT 1
                """)) {
            statement.setInt(1, tournamentId);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private void setTournamentStatus(Connection connection, int tournamentId, String status, int currentPlayers) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                UPDATE tournament
                SET current_players = ?, status = ?
                WHERE id = ?
                """)) {
            statement.setInt(1, currentPlayers);
            statement.setString(2, status);
            statement.setInt(3, tournamentId);
            statement.executeUpdate();
        }
    }

    private void syncTournamentCounts(int tournamentId, Connection connection) throws SQLException {
        int count = 0;
        int maxPlayers = 0;
        String currentStatus = STATUS_OPEN;

        try (PreparedStatement countStatement = connection.prepareStatement("""
                SELECT COUNT(*) AS total
                FROM tournament_participation
                WHERE tournament_id = ?
                """)) {
            countStatement.setInt(1, tournamentId);
            try (ResultSet resultSet = countStatement.executeQuery()) {
                if (resultSet.next()) {
                    count = resultSet.getInt("total");
                }
            }
        }

        try (PreparedStatement tournamentStatement = connection.prepareStatement("""
                SELECT max_players, status
                FROM tournament
                WHERE id = ?
                """)) {
            tournamentStatement.setInt(1, tournamentId);
            try (ResultSet resultSet = tournamentStatement.executeQuery()) {
                if (resultSet.next()) {
                    maxPlayers = resultSet.getInt("max_players");
                    currentStatus = resultSet.getString("status");
                }
            }
        }

        String nextStatus = currentStatus;
        if (!STATUS_ONGOING.equalsIgnoreCase(currentStatus) && !STATUS_FINISHED.equalsIgnoreCase(currentStatus)) {
            nextStatus = count >= maxPlayers && maxPlayers > 0 ? STATUS_FULL : STATUS_OPEN;
        }

        setTournamentStatus(connection, tournamentId, nextStatus, count);
    }

    private Tournament mapTournament(ResultSet resultSet) throws SQLException {
        Tournament tournament = new Tournament();
        tournament.setId(resultSet.getInt("id"));
        tournament.setTitle(resultSet.getString("title"));
        tournament.setGame(getStringSafely(resultSet, "game", "General"));
        tournament.setRegion(getStringSafely(resultSet, "region", "Global"));
        tournament.setDescription(resultSet.getString("description"));
        Timestamp startDate = resultSet.getTimestamp("start_date");
        if (startDate != null) {
            tournament.setStartDate(startDate.toLocalDateTime());
        }
        Date endDate = resultSet.getDate("end_date");
        if (endDate != null) {
            tournament.setEndDate(endDate.toLocalDate());
        }
        tournament.setMaxPlayers(resultSet.getInt("max_players"));
        tournament.setCurrentPlayers(getIntSafely(resultSet, "current_players", 0));
        tournament.setStatus(normalizeStatus(resultSet.getString("status"), tournament.getCurrentPlayers(), tournament.getMaxPlayers()));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            tournament.setCreatedAt(createdAt.toLocalDateTime());
        }
        tournament.setMode(getStringSafely(resultSet, "mode", "solo"));
        tournament.setEntryFee(getBigDecimalSafely(resultSet, "entry_fee", BigDecimal.ZERO));
        tournament.setAiGenerated(getBooleanSafely(resultSet, "is_ai_generated", false));
        return tournament;
    }

    private String normalizeStatus(String status, int currentPlayers, int maxPlayers) {
        if (status == null) {
            return currentPlayers >= maxPlayers && maxPlayers > 0 ? STATUS_FULL : STATUS_OPEN;
        }
        return switch (status.toLowerCase()) {
            case "upcoming", "open" -> currentPlayers >= maxPlayers && maxPlayers > 0 ? STATUS_FULL : STATUS_OPEN;
            case "full" -> STATUS_FULL;
            case "live", "ongoing" -> STATUS_ONGOING;
            case "finished", "completed" -> STATUS_FINISHED;
            default -> status.toUpperCase();
        };
    }

    private String validateTournamentInput(Tournament tournament, boolean requireId) {
        if (tournament == null) {
            return "Tournament data is required";
        }
        if (requireId && tournament.getId() <= 0) {
            return "Tournament id is required";
        }
        if (tournament.getTitle() == null || tournament.getTitle().isBlank()) {
            return "Tournament title is required";
        }
        if (tournament.getGame() == null || tournament.getGame().isBlank()) {
            return "Tournament game is required";
        }
        if (tournament.getRegion() == null || tournament.getRegion().isBlank()) {
            return "Tournament region is required";
        }
        if (tournament.getStartDate() == null) {
            return "Start date is required";
        }
        if (tournament.getEndDate() == null) {
            return "End date is required";
        }
        if (tournament.getMaxPlayers() <= 1) {
            return "Max players must be greater than 1";
        }
        if (tournament.getEndDate().isBefore(tournament.getStartDate().toLocalDate())) {
            return "End date must be after start date";
        }
        return null;
    }

    private String getStringSafely(ResultSet resultSet, String column, String fallback) {
        try {
            String value = resultSet.getString(column);
            return value == null || value.isBlank() ? fallback : value;
        } catch (SQLException ignored) {
            return fallback;
        }
    }

    private int getIntSafely(ResultSet resultSet, String column, int fallback) {
        try {
            return resultSet.getInt(column);
        } catch (SQLException ignored) {
            return fallback;
        }
    }

    private BigDecimal getBigDecimalSafely(ResultSet resultSet, String column, BigDecimal fallback) {
        try {
            BigDecimal value = resultSet.getBigDecimal(column);
            return value == null ? fallback : value;
        } catch (SQLException ignored) {
            return fallback;
        }
    }

    private boolean getBooleanSafely(ResultSet resultSet, String column, boolean fallback) {
        try {
            return resultSet.getBoolean(column);
        } catch (SQLException ignored) {
            return fallback;
        }
    }
}
