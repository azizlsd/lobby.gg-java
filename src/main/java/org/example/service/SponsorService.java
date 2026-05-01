package org.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.example.database.MyConnection;
import org.example.model.Candidature;
import org.example.model.Offer;

public class SponsorService {
    private Connection conn;

    public SponsorService() {
        this.conn = MyConnection.getInstance().getConnection();
    }

    // --- Offres ---
    public boolean addOffer(Offer offer) {
        String sql = "INSERT INTO sponsor_offer (nom_societe, description, amount, target_type, dossier, sponsor_id, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, offer.getNomSociete());
            ps.setString(2, offer.getDescription());
            ps.setDouble(3, offer.getAmount());
            ps.setString(4, offer.getTargetType());
            ps.setString(5, offer.getDossier());
            ps.setInt(6, offer.getSponsorId());
            ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur addOffer (vérifiez les colonnes) : " + e.getMessage());
            return false;
        }
    }

    public List<Offer> getAllOffers() {
        List<Offer> offers = new ArrayList<>();
        String sql = "SELECT o.*, u.nom as sponsor_name FROM sponsor_offer o JOIN user u ON o.sponsor_id = u.id ORDER BY o.created_at DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                offers.add(mapOffer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllOffers : " + e.getMessage());
        }
        return offers;
    }

    public List<Offer> getOffersBySponsor(int sponsorId) {
        List<Offer> offers = new ArrayList<>();
        String sql = "SELECT o.*, u.nom as sponsor_name FROM sponsor_offer o JOIN user u ON o.sponsor_id = u.id WHERE o.sponsor_id = ? ORDER BY o.created_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sponsorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    offers.add(mapOffer(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur getOffersBySponsor : " + e.getMessage());
        }
        return offers;
    }

    private Offer mapOffer(ResultSet rs) throws SQLException {
        Offer o = new Offer();
        o.setId(rs.getInt("id"));
        o.setNomSociete(rs.getString("nom_societe"));
        o.setDescription(rs.getString("description"));
        o.setAmount(rs.getDouble("amount"));
        o.setTargetType(rs.getString("target_type"));
        o.setDossier(rs.getString("dossier"));
        o.setSponsorId(rs.getInt("sponsor_id"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) o.setCreatedAt(ts.toLocalDateTime());
        o.setSponsorName(rs.getString("sponsor_name"));
        return o;
    }

    public boolean updateOffer(Offer offer) {
        String sql = "UPDATE sponsor_offer SET nom_societe = ?, description = ?, amount = ?, target_type = ?, dossier = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, offer.getNomSociete());
            ps.setString(2, offer.getDescription());
            ps.setDouble(3, offer.getAmount());
            ps.setString(4, offer.getTargetType());
            ps.setString(5, offer.getDossier());
            ps.setInt(6, offer.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur updateOffer : " + e.getMessage());
            return false;
        }
    }

    public List<org.example.model.User> getAllSponsors() {
        List<org.example.model.User> sponsors = new ArrayList<>();
        String sql = "SELECT * FROM user WHERE role = 'sponsor' ORDER BY nom ASC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                org.example.model.User u = new org.example.model.User();
                u.setId(rs.getInt("id"));
                u.setNom(rs.getString("nom"));
                u.setUsername(rs.getString("username"));
                sponsors.add(u);
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllSponsors : " + e.getMessage());
        }
        return sponsors;
    }

    public boolean deleteOffer(int offerId) {
        // Supprimer d'abord les candidatures associées
        String delCandidatures = "DELETE FROM candidature WHERE offer_id = ?";
        try (PreparedStatement ps1 = conn.prepareStatement(delCandidatures)) {
            ps1.setInt(1, offerId);
            ps1.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Note: Candidatures non supprimées ou table manquante.");
        }

        String sql = "DELETE FROM sponsor_offer WHERE id = ?";
        try (PreparedStatement ps2 = conn.prepareStatement(sql)) {
            ps2.setInt(1, offerId);
            return ps2.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur deleteOffer : " + e.getMessage());
            return false;
        }
    }

    // --- Candidatures ---
    public boolean applyToOffer(int offerId, int userId) {
        String sql = "INSERT INTO candidature (offer_id, user_id, status, applied_at) VALUES (?, ?, 'PENDING', ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, offerId);
            ps.setInt(2, userId);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur applyToOffer : " + e.getMessage());
            return false;
        }
    }

    public List<Candidature> getAllCandidatures() {
        List<Candidature> candidatures = new ArrayList<>();
        String sql = "SELECT c.*, o.nom_societe as offer_title, u.nom as user_name " +
                     "FROM candidature c " +
                     "JOIN sponsor_offer o ON c.offer_id = o.id " +
                     "JOIN user u ON c.user_id = u.id ORDER BY c.applied_at DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                candidatures.add(mapCandidature(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllCandidatures : " + e.getMessage());
        }
        return candidatures;
    }

    public List<Candidature> getCandidaturesBySponsor(int sponsorId) {
        List<Candidature> candidatures = new ArrayList<>();
        String sql = "SELECT c.*, o.nom_societe as offer_title, u.nom as user_name " +
                     "FROM candidature c " +
                     "JOIN sponsor_offer o ON c.offer_id = o.id " +
                     "JOIN user u ON c.user_id = u.id " +
                     "WHERE o.sponsor_id = ? ORDER BY c.applied_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sponsorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    candidatures.add(mapCandidature(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur getCandidaturesBySponsor : " + e.getMessage());
        }
        return candidatures;
    }

    public List<Candidature> getCandidaturesByUser(int userId) {
        List<Candidature> candidatures = new ArrayList<>();
        String sql = "SELECT c.*, o.nom_societe as offer_title, u.nom as user_name " +
                     "FROM candidature c " +
                     "JOIN sponsor_offer o ON c.offer_id = o.id " +
                     "JOIN user u ON c.user_id = u.id " +
                     "WHERE c.user_id = ? ORDER BY c.applied_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    candidatures.add(mapCandidature(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur getCandidaturesByUser : " + e.getMessage());
        }
        return candidatures;
    }

    private Candidature mapCandidature(ResultSet rs) throws SQLException {
        Candidature c = new Candidature();
        c.setId(rs.getInt("id"));
        c.setOfferId(rs.getInt("offer_id"));
        c.setUserId(rs.getInt("user_id"));
        c.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("applied_at");
        if (ts != null) c.setAppliedAt(ts.toLocalDateTime());
        c.setOfferTitle(rs.getString("offer_title"));
        c.setUserName(rs.getString("user_name"));
        return c;
    }

    public boolean updateCandidatureStatus(int candidatureId, String status) {
        String sql = "UPDATE candidature SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, candidatureId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur updateCandidatureStatus : " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCandidature(int candidatureId) {
        String sql = "DELETE FROM candidature WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, candidatureId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur deleteCandidature : " + e.getMessage());
            return false;
        }
    }
}
