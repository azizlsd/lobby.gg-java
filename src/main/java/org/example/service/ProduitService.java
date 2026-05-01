package org.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.example.database.MyConnection;
import org.example.model.Produit;

public class ProduitService {
    private Connection connection;

    public ProduitService() {
        this.connection = MyConnection.getInstance().getConnection();
    }

    public void ajouter(Produit p) {
        String query = "INSERT INTO product (name, price, description, image, stock, category_id, seller_id, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, p.getName());
            pst.setDouble(2, p.getPrice());
            pst.setString(3, p.getDescription());
            pst.setString(4, p.getImage());
            pst.setInt(5, p.getStock());
            pst.setInt(6, p.getCategoryId());
            pst.setInt(7, p.getSellerId());
            pst.setTimestamp(8, Timestamp.valueOf(java.time.LocalDateTime.now()));
            pst.executeUpdate();
            System.out.println("Produit ajouté avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur ajout produit : " + e.getMessage());
        }
    }

    public void modifier(Produit p) {
        String query = "UPDATE product SET name = ?, price = ?, description = ?, image = ?, stock = ?, category_id = ? WHERE id = ? AND seller_id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, p.getName());
            pst.setDouble(2, p.getPrice());
            pst.setString(3, p.getDescription());
            pst.setString(4, p.getImage());
            pst.setInt(5, p.getStock());
            pst.setInt(6, p.getCategoryId());
            pst.setInt(7, p.getId());
            pst.setInt(8, p.getSellerId());
            pst.executeUpdate();
            System.out.println("Produit modifié avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur modification produit : " + e.getMessage());
        }
    }

    public List<Produit> rechercherParVendeur(int sellerId) {
        List<Produit> produits = new ArrayList<>();
        String query = "SELECT p.*, c.name as category_name FROM product p " +
                       "LEFT JOIN category c ON p.category_id = c.id " +
                       "WHERE p.seller_id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, sellerId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Produit p = new Produit(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            rs.getString("description"),
                            rs.getString("image"),
                            rs.getInt("stock"),
                            rs.getInt("category_id")
                    );
                    p.setSellerId(rs.getInt("seller_id"));
                    p.setCategoryName(rs.getString("category_name"));
                    produits.add(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur recherche produits par vendeur : " + e.getMessage());
        }
        return produits;
    }

    public void supprimer(int id) {
        String query = "DELETE FROM product WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("Produit supprimé avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur suppression produit : " + e.getMessage());
        }
    }

    public List<Produit> afficherAll() {
        List<Produit> produits = new ArrayList<>();
        String query = "SELECT p.*, c.name as category_name FROM product p " +
                       "LEFT JOIN category c ON p.category_id = c.id";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                Produit p = new Produit(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getString("description"),
                        rs.getString("image"),
                        rs.getInt("stock"),
                        rs.getInt("category_id")
                );
                p.setSellerId(rs.getInt("seller_id"));
                p.setCategoryName(rs.getString("category_name"));
                produits.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Erreur affichage produits : " + e.getMessage());
        }
        return produits;
    }

    public List<Produit> rechercherParCategorie(int categoryId) {
        List<Produit> produits = new ArrayList<>();
        String query = "SELECT p.*, c.name as category_name FROM product p " +
                       "LEFT JOIN category c ON p.category_id = c.id " +
                       "WHERE p.category_id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, categoryId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Produit p = new Produit(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            rs.getString("description"),
                            rs.getString("image"),
                            rs.getInt("stock"),
                            rs.getInt("category_id")
                    );
                    p.setSellerId(rs.getInt("seller_id"));
                    p.setCategoryName(rs.getString("category_name"));
                    produits.add(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur recherche produits : " + e.getMessage());
        }
        return produits;
    }
}
