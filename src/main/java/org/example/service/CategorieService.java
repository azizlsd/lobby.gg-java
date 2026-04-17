package org.example.service;

import org.example.database.MyConnection;
import org.example.model.Categorie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieService {
    private Connection connection;

    public CategorieService() {
        this.connection = MyConnection.getInstance().getConnection();
    }

    public void ajouter(Categorie c) {
        String query = "INSERT INTO category (name, description) VALUES (?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, c.getName());
            pst.setString(2, c.getDescription());
            pst.executeUpdate();
            System.out.println("Catégorie ajoutée avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur ajout catégorie : " + e.getMessage());
        }
    }

    public void modifier(Categorie c) {
        String query = "UPDATE category SET name = ?, description = ? WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, c.getName());
            pst.setString(2, c.getDescription());
            pst.setInt(3, c.getId());
            pst.executeUpdate();
            System.out.println("Catégorie modifiée avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur modification catégorie : " + e.getMessage());
        }
    }

    public void supprimer(int id) {
        String query = "DELETE FROM category WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("Catégorie supprimée avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur suppression catégorie : " + e.getMessage());
        }
    }

    public List<Categorie> afficherAll() {
        List<Categorie> categories = new ArrayList<>();
        String query = "SELECT * FROM category";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                categories.add(new Categorie(
                    rs.getInt("id"), 
                    rs.getString("name"), 
                    rs.getString("description")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erreur affichage catégories : " + e.getMessage());
        }
        return categories;
    }
}
