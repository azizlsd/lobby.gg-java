package org.example.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class MySqlConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/first_project?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private MySqlConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void migrate() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            System.out.println("Debut de la migration de la base de donnees...");

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS user (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        username VARCHAR(255) NOT NULL,
                        email VARCHAR(255) NOT NULL,
                        password VARCHAR(255) NOT NULL,
                        bio LONGTEXT NULL,
                        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        telephone VARCHAR(20) NULL,
                        role VARCHAR(20) NOT NULL DEFAULT 'client',
                        nom VARCHAR(255) NULL,
                        datenaissance DATE NULL,
                        prenom VARCHAR(255) NULL,
                        image VARCHAR(255) NULL
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS reservation (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        user_id INT,
                        product_id INT,
                        status VARCHAR(50),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS article (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        title VARCHAR(255),
                        content TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS orders (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        user_id INT,
                        total_amount DOUBLE,
                        tax DOUBLE,
                        fees DOUBLE,
                        stamp DOUBLE,
                        status VARCHAR(50) DEFAULT 'COMPLETED',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS order_items (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        order_id INT,
                        product_id INT,
                        quantity INT,
                        price DOUBLE
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS order_returns (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        order_id INT,
                        reason TEXT,
                        status VARCHAR(50) DEFAULT 'PENDING',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS messages (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        sender_id INT,
                        receiver_id INT,
                        content LONGTEXT,
                        type VARCHAR(20) DEFAULT 'text',
                        is_read TINYINT DEFAULT 0,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS gold (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        id_utilisateur INT NOT NULL,
                        solde DOUBLE NOT NULL DEFAULT 0,
                        derniere_maj DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        UNIQUE KEY uq_gold_user (id_utilisateur)
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS gold_operation (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        id_gold INT NOT NULL,
                        type VARCHAR(50) NOT NULL,
                        montant DOUBLE NOT NULL DEFAULT 0,
                        date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        status VARCHAR(30) NOT NULL DEFAULT 'VALIDE'
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS sponsor_offer (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        nom_societe VARCHAR(255) NOT NULL,
                        description LONGTEXT NULL,
                        amount DOUBLE NOT NULL DEFAULT 0,
                        target_type VARCHAR(100) NULL,
                        dossier VARCHAR(255) NULL,
                        sponsor_id INT NOT NULL,
                        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS candidature (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        offer_id INT NOT NULL,
                        user_id INT NOT NULL,
                        status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                        applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS personne (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        nom VARCHAR(255) NOT NULL,
                        prenom VARCHAR(255) NOT NULL
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS tournament (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        title VARCHAR(255) NOT NULL,
                        game VARCHAR(100) NOT NULL DEFAULT 'General',
                        region VARCHAR(100) NOT NULL DEFAULT 'Global',
                        description LONGTEXT NULL,
                        start_date DATETIME NOT NULL,
                        end_date DATE NOT NULL,
                        max_players INT NOT NULL,
                        current_players INT NOT NULL DEFAULT 0,
                        status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
                        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        mode VARCHAR(20) NOT NULL DEFAULT 'solo',
                        entry_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                        is_ai_generated TINYINT(1) NOT NULL DEFAULT 0
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS tournament_participation (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        registration_date DATETIME NOT NULL,
                        status VARCHAR(50) NOT NULL,
                        user_id INT NULL,
                        tournament_id INT NULL,
                        UNIQUE KEY uniq_tournament_user (tournament_id, user_id)
                    )
                    """);

            try {
                stmt.execute("ALTER TABLE product ADD COLUMN seller_id INT");
                System.out.println("Colonne seller_id ajoutee a la table product.");
            } catch (SQLException e) {
                if (e.getErrorCode() != 1060 && !e.getMessage().contains("Duplicate column")) {
                    System.err.println("Erreur lors de l'ajout de seller_id : " + e.getMessage());
                }
            }

            try {
                stmt.execute("ALTER TABLE messages MODIFY COLUMN content LONGTEXT");
            } catch (SQLException ignored) {
            }
            try {
                stmt.execute("ALTER TABLE messages ADD COLUMN type VARCHAR(20) DEFAULT 'text'");
            } catch (SQLException ignored) {
            }
            try {
                stmt.execute("ALTER TABLE messages ADD COLUMN is_read TINYINT DEFAULT 0");
            } catch (SQLException ignored) {
            }
            try {
                stmt.execute("ALTER TABLE tournament ADD COLUMN game VARCHAR(100) NOT NULL DEFAULT 'General'");
            } catch (SQLException ignored) {
            }
            try {
                stmt.execute("ALTER TABLE tournament ADD COLUMN region VARCHAR(100) NOT NULL DEFAULT 'Global'");
            } catch (SQLException ignored) {
            }
            try {
                stmt.execute("ALTER TABLE tournament ADD COLUMN current_players INT NOT NULL DEFAULT 0");
            } catch (SQLException ignored) {
            }

            stmt.execute("UPDATE tournament SET region = 'Global' WHERE region IS NULL OR TRIM(region) = ''");

            stmt.execute("UPDATE tournament SET status = 'OPEN' WHERE LOWER(status) IN ('upcoming', 'open')");
            stmt.execute("UPDATE tournament SET status = 'ONGOING' WHERE LOWER(status) IN ('live', 'ongoing')");
            stmt.execute("UPDATE tournament SET status = 'FINISHED' WHERE LOWER(status) IN ('finished', 'completed')");
            stmt.execute("""
                    UPDATE tournament t
                    SET current_players = (
                        SELECT COUNT(*)
                        FROM tournament_participation tp
                        WHERE tp.tournament_id = t.id
                    )
                    """);
            stmt.execute("""
                    UPDATE tournament
                    SET status = 'FULL'
                    WHERE status = 'OPEN' AND current_players >= max_players AND max_players > 0
                    """);
            stmt.execute("""
                    UPDATE tournament
                    SET status = 'OPEN'
                    WHERE status = 'FULL' AND current_players < max_players
                    """);

            System.out.println("Migration terminee avec succes !");
        } catch (SQLException e) {
            System.err.println("Erreur generale lors de la migration : " + e.getMessage());
        }
    }

    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la connexion a MySQL : " + e.getMessage());
            return false;
        }
    }
}
