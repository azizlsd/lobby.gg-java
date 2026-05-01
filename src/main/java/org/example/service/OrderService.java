package org.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.database.MySqlConnection;
import org.example.model.Order;
import org.example.model.Produit;
import org.example.model.ReturnRequest;
import org.example.model.User;

public class OrderService {

    private final Connection connection;

    public OrderService() {
        Connection conn = null;
        try {
            conn = MySqlConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.connection = conn;
    }

    public Order getOrderById(int orderId) {
        String query = "SELECT * FROM orders WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, orderId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setUserId(rs.getInt("user_id"));
                o.setTotalAmount(rs.getDouble("total_amount"));
                o.setStatus(rs.getString("status"));
                o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                return o;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Order> getOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setUserId(rs.getInt("user_id"));
                o.setTotalAmount(rs.getDouble("total_amount"));
                o.setStatus(rs.getString("status"));
                o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                orders.add(o);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<ReturnRequest> getAllReturns() {
        List<ReturnRequest> returns = new ArrayList<>();
        String query = "SELECT * FROM order_returns ORDER BY created_at DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                ReturnRequest r = new ReturnRequest();
                r.setId(rs.getInt("id"));
                r.setOrderId(rs.getInt("order_id"));
                r.setReason(rs.getString("reason"));
                r.setStatus(rs.getString("status"));
                r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                returns.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return returns;
    }

    public boolean updateReturnStatus(int returnId, String status) {
        String query = "UPDATE order_returns SET status = ? WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, status);
            pst.setInt(2, returnId);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Produit> getOrderItems(int orderId) {
        List<Produit> items = new ArrayList<>();
        String query = "SELECT p.*, oi.price as sold_price FROM product p " +
                       "JOIN order_items oi ON p.id = oi.product_id " +
                       "WHERE oi.order_id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, orderId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                Produit p = new Produit();
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setPrice(rs.getDouble("sold_price")); // Use the price at time of sale
                items.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public boolean createOrder(int userId, List<Produit> items, double subtotal, double tax, double fees, double stamp) {
        String orderQuery = "INSERT INTO orders (user_id, total_amount, tax, fees, stamp) VALUES (?, ?, ?, ?, ?)";
        String itemQuery = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";

        try {
            connection.setAutoCommit(false);
            try (PreparedStatement orderPst = connection.prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS)) {
                orderPst.setInt(1, userId);
                orderPst.setDouble(2, subtotal + tax + fees + stamp);
                orderPst.setDouble(3, tax);
                orderPst.setDouble(4, fees);
                orderPst.setDouble(5, stamp);
                orderPst.executeUpdate();

                ResultSet rs = orderPst.getGeneratedKeys();
                if (rs.next()) {
                    int orderId = rs.getInt(1);
                    try (PreparedStatement itemPst = connection.prepareStatement(itemQuery)) {
                        for (Produit p : items) {
                            itemPst.setInt(1, orderId);
                            itemPst.setInt(2, p.getId());
                            itemPst.setInt(3, 1); // Simulation: 1 item per product in cart
                            itemPst.setDouble(4, p.getPrice());
                            itemPst.addBatch();
                        }
                        itemPst.executeBatch();
                    }
                }
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                System.err.println("Erreur création commande : " + e.getMessage());
                return false;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Map<String, Object> getMarketStats() {
        Map<String, Object> stats = new HashMap<>();
        String query = "SELECT " +
                "(SELECT COUNT(*) FROM product) as total_products, " +
                "(SELECT COALESCE(SUM(total_amount), 0) FROM orders) as total_sales, " +
                "(SELECT COUNT(*) FROM orders) as total_orders, " +
                "(SELECT COUNT(*) FROM order_returns) as total_returns";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                stats.put("total_products", rs.getInt("total_products"));
                stats.put("total_sales", rs.getDouble("total_sales"));
                stats.put("total_orders", rs.getInt("total_orders"));
                stats.put("total_returns", rs.getInt("total_returns"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Produits les plus vendus
        List<Map<String, Object>> topProducts = new ArrayList<>();
        String topQuery = "SELECT p.name, COUNT(oi.product_id) as sales_count " +
                         "FROM product p JOIN order_items oi ON p.id = oi.product_id " +
                         "GROUP BY p.id ORDER BY sales_count DESC LIMIT 5";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(topQuery)) {
            while (rs.next()) {
                Map<String, Object> p = new HashMap<>();
                p.put("name", rs.getString("name"));
                p.put("sales", rs.getInt("sales_count"));
                topProducts.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        stats.put("top_products", topProducts);

        // Ventes par mois (6 derniers mois) - Triés par date croissante pour le graphique
        Map<String, Double> monthlySales = new LinkedHashMap<>();
        String monthQuery = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, SUM(total_amount) as total " +
                           "FROM orders " +
                           "GROUP BY month " +
                           "ORDER BY month ASC " + // Changed to ASC for chronological chart
                           "LIMIT 6";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(monthQuery)) {
            while (rs.next()) {
                monthlySales.put(rs.getString("month"), rs.getDouble("total"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        stats.put("monthly_sales", monthlySales);

        // Stats supplémentaires
        String extraQuery = "SELECT " +
                "(SELECT COUNT(*) FROM orders WHERE DATE(created_at) = CURDATE()) as sales_today, " +
                "(SELECT COUNT(*) FROM order_returns WHERE status = 'PENDING') as pending_returns";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(extraQuery)) {
            if (rs.next()) {
                stats.put("sales_today", rs.getInt("sales_today"));
                stats.put("pending_returns", rs.getInt("pending_returns"));
            }
        } catch (SQLException e) { e.printStackTrace(); }

        return stats;
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT * FROM orders ORDER BY created_at DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setUserId(rs.getInt("user_id"));
                o.setTotalAmount(rs.getDouble("total_amount"));
                o.setStatus(rs.getString("status"));
                o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                orders.add(o);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        String query = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, status);
            pst.setInt(2, orderId);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean createReturn(int orderId, String reason) {
        String query = "INSERT INTO order_returns (order_id, reason) VALUES (?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, orderId);
            pst.setString(2, reason);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur création retour : " + e.getMessage());
            return false;
        }
    }
}
