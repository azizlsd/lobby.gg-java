package org.example.service;

import org.example.database.MySqlConnection;
import org.example.model.TournamentParticipation;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ParticipantFilterService {

    public List<TournamentParticipation> filterParticipants(
            Integer viewerUserId,
            Integer tournamentId,
            String playerNameOrEmail,
            LocalDate dateJoined
    ) {
        List<TournamentParticipation> participants = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT tp.id, tp.user_id, tp.tournament_id, tp.status, tp.registration_date,
                       u.username, u.email, t.title AS tournament_title,
                       COALESCE(NULLIF(TRIM(CONCAT(COALESCE(u.prenom, ''), ' ', COALESCE(u.nom, ''))), ''), u.username) AS display_name
                FROM tournament_participation tp
                JOIN user u ON u.id = tp.user_id
                JOIN tournament t ON t.id = tp.tournament_id
                WHERE 1=1
                """);

        List<Object> params = new ArrayList<>();
        if (viewerUserId != null) {
            sql.append(" AND tp.user_id = ? ");
            params.add(viewerUserId);
        }
        if (tournamentId != null) {
            sql.append(" AND tp.tournament_id = ? ");
            params.add(tournamentId);
        }
        if (playerNameOrEmail != null && !playerNameOrEmail.isBlank()) {
            sql.append("""
                     AND (
                        LOWER(u.username) LIKE ?
                        OR LOWER(u.email) LIKE ?
                        OR LOWER(CONCAT(COALESCE(u.prenom, ''), ' ', COALESCE(u.nom, ''))) LIKE ?
                     )
                    """);
            String pattern = "%" + playerNameOrEmail.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (dateJoined != null) {
            sql.append(" AND DATE(tp.registration_date) = ? ");
            params.add(Date.valueOf(dateJoined));
        }
        sql.append(" ORDER BY tp.registration_date DESC, tp.id DESC ");

        try (Connection connection = MySqlConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParams(statement, params);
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
            System.err.println("Erreur filtrage participants : " + e.getMessage());
        }

        return participants;
    }

    private void bindParams(PreparedStatement statement, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object value = params.get(i);
            if (value instanceof Integer integer) {
                statement.setInt(i + 1, integer);
            } else if (value instanceof Date date) {
                statement.setDate(i + 1, date);
            } else {
                statement.setString(i + 1, String.valueOf(value));
            }
        }
    }
}
