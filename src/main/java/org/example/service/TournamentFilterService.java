package org.example.service;

import org.example.database.MySqlConnection;
import org.example.model.Tournament;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TournamentFilterService {

    public List<Tournament> filterTournaments(
            Integer userId,
            String keyword,
            String game,
            String region,
            String status,
            Integer minPlayers,
            Integer maxPlayers
    ) {
        List<Tournament> tournaments = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT t.id, t.title, t.game, t.region, t.description, t.start_date, t.end_date, t.max_players,
                       t.current_players, t.status, t.created_at, t.mode, t.entry_fee, t.is_ai_generated
                """);
        if (userId != null) {
            sql.append(", CASE WHEN tp.id IS NULL THEN 0 ELSE 1 END AS joined ");
        }
        sql.append(" FROM tournament t ");
        if (userId != null) {
            sql.append(" LEFT JOIN tournament_participation tp ON tp.tournament_id = t.id AND tp.user_id = ? ");
        }
        sql.append(" WHERE 1=1 ");

        List<Object> params = new ArrayList<>();
        if (userId != null) {
            params.add(userId);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(t.title) LIKE ? OR LOWER(t.game) LIKE ?) ");
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (game != null && !game.isBlank()) {
            sql.append(" AND LOWER(t.game) = ? ");
            params.add(game.trim().toLowerCase());
        }
        if (region != null && !region.isBlank()) {
            sql.append(" AND LOWER(t.region) = ? ");
            params.add(region.trim().toLowerCase());
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND UPPER(t.status) = ? ");
            params.add(status.trim().toUpperCase());
        }
        if (minPlayers != null) {
            sql.append(" AND t.max_players >= ? ");
            params.add(minPlayers);
        }
        if (maxPlayers != null) {
            sql.append(" AND t.max_players <= ? ");
            params.add(maxPlayers);
        }

        sql.append("""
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
                """);

        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParams(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Tournament tournament = new Tournament();
                    tournament.setId(resultSet.getInt("id"));
                    tournament.setTitle(resultSet.getString("title"));
                    tournament.setGame(resultSet.getString("game"));
                    tournament.setRegion(resultSet.getString("region"));
                    tournament.setDescription(resultSet.getString("description"));
                    Timestamp startDate = resultSet.getTimestamp("start_date");
                    if (startDate != null) {
                        tournament.setStartDate(startDate.toLocalDateTime());
                    }
                    java.sql.Date endDate = resultSet.getDate("end_date");
                    if (endDate != null) {
                        tournament.setEndDate(endDate.toLocalDate());
                    }
                    tournament.setMaxPlayers(resultSet.getInt("max_players"));
                    tournament.setCurrentPlayers(resultSet.getInt("current_players"));
                    tournament.setStatus(resultSet.getString("status"));
                    Timestamp createdAt = resultSet.getTimestamp("created_at");
                    if (createdAt != null) {
                        tournament.setCreatedAt(createdAt.toLocalDateTime());
                    }
                    tournament.setMode(resultSet.getString("mode"));
                    tournament.setEntryFee(resultSet.getBigDecimal("entry_fee"));
                    tournament.setAiGenerated(resultSet.getBoolean("is_ai_generated"));
                    if (userId != null) {
                        tournament.setJoined(resultSet.getInt("joined") == 1);
                    }
                    tournaments.add(tournament);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur filtrage tournois : " + e.getMessage());
        }

        return tournaments;
    }

    private void bindParams(PreparedStatement statement, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object value = params.get(i);
            if (value instanceof Integer integer) {
                statement.setInt(i + 1, integer);
            } else {
                statement.setString(i + 1, String.valueOf(value));
            }
        }
    }
}
