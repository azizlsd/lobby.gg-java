package org.example;

import org.example.database.MySqlConnection;
import org.example.service.PasswordUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class SetupDatabase {
    public static void main(String[] args) throws SQLException {
        MySqlConnection.migrate();

        try (Connection connection = MySqlConnection.getConnection()) {
            seedUser(connection, "admin", "admin@example.com", "Admin1234", "admin",
                    "Admin", "System", "0100000001", LocalDate.of(1995, 1, 1), "Compte administrateur de demo");
            seedUser(connection, "client", "client@example.com", "Client1234", "client",
                    "Client", "Demo", "0100000002", LocalDate.of(1998, 5, 10), "Compte client de demo");
            seedUser(connection, "sponsor", "sponsor@example.com", "Sponsor1234", "sponsor",
                    "Sponsor", "Demo", "0100000003", LocalDate.of(1992, 9, 15), "Compte sponsor de demo");
        }

        System.out.println("Base de donnees prete.");
        System.out.println("admin@example.com / Admin1234");
        System.out.println("client@example.com / Client1234");
        System.out.println("sponsor@example.com / Sponsor1234");
    }

    private static void seedUser(
            Connection connection,
            String username,
            String email,
            String plainPassword,
            String role,
            String nom,
            String prenom,
            String telephone,
            LocalDate dateNaissance,
            String bio
    ) throws SQLException {
        Integer existingId = findUserIdByEmail(connection, email);
        String passwordHash = PasswordUtils.hashPassword(plainPassword);

        if (existingId == null) {
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO user (username, email, password, bio, role, nom, prenom, telephone, datenaissance, created_at, image)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """)) {
                statement.setString(1, username);
                statement.setString(2, email);
                statement.setString(3, passwordHash);
                statement.setString(4, bio);
                statement.setString(5, role);
                statement.setString(6, nom);
                statement.setString(7, prenom);
                statement.setString(8, telephone);
                statement.setDate(9, java.sql.Date.valueOf(dateNaissance));
                statement.setTimestamp(10, Timestamp.valueOf(LocalDateTime.now()));
                statement.setString(11, null);
                statement.executeUpdate();
            }
            existingId = findUserIdByEmail(connection, email);
        } else {
            try (PreparedStatement statement = connection.prepareStatement("""
                    UPDATE user
                    SET username = ?, password = ?, bio = ?, role = ?, nom = ?, prenom = ?, telephone = ?, datenaissance = ?
                    WHERE id = ?
                    """)) {
                statement.setString(1, username);
                statement.setString(2, passwordHash);
                statement.setString(3, bio);
                statement.setString(4, role);
                statement.setString(5, nom);
                statement.setString(6, prenom);
                statement.setString(7, telephone);
                statement.setDate(8, java.sql.Date.valueOf(dateNaissance));
                statement.setInt(9, existingId);
                statement.executeUpdate();
            }
        }

        ensureGoldAccount(connection, existingId);
    }

    private static Integer findUserIdByEmail(Connection connection, String email) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM user WHERE email = ? LIMIT 1")) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("id");
                }
                return null;
            }
        }
    }

    private static void ensureGoldAccount(Connection connection, int userId) throws SQLException {
        try (PreparedStatement select = connection.prepareStatement("SELECT id FROM gold WHERE id_utilisateur = ? LIMIT 1")) {
            select.setInt(1, userId);
            try (ResultSet resultSet = select.executeQuery()) {
                if (resultSet.next()) {
                    return;
                }
            }
        }

        try (PreparedStatement insert = connection.prepareStatement("""
                INSERT INTO gold (id_utilisateur, solde, derniere_maj)
                VALUES (?, ?, ?)
                """)) {
            insert.setInt(1, userId);
            insert.setDouble(2, 0.0);
            insert.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            insert.executeUpdate();
        }
    }
}
