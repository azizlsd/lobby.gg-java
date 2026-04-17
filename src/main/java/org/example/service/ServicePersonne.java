package org.example.service;

import org.example.database.MyConnection;
import org.example.model.Personne;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicePersonne {
    private Connection connection;

    public ServicePersonne() {
        this.connection = MyConnection.getInstance().getConnection();
    }

    public void ajouter(Personne p) {
        String query = "INSERT INTO personne (nom, prenom) VALUES (?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, p.getNom());
            pst.setString(2, p.getPrenom());
            pst.executeUpdate();
            System.out.println("Personne ajoutée avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout : " + e.getMessage());
        }
    }

    public void modifier(Personne p) {
        String query = "UPDATE personne SET nom = ?, prenom = ? WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, p.getNom());
            pst.setString(2, p.getPrenom());
            pst.setInt(3, p.getId());
            pst.executeUpdate();
            System.out.println("Personne modifiée avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la modification : " + e.getMessage());
        }
    }

    public void supprimer(int id) {
        String query = "DELETE FROM personne WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("Personne supprimée avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression : " + e.getMessage());
        }
    }

    public List<Personne> afficherAll() {
        List<Personne> personnes = new ArrayList<>();
        String query = "SELECT * FROM personne";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                Personne p = new Personne(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom")
                );
                personnes.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération : " + e.getMessage());
        }
        return personnes;
    }
}
