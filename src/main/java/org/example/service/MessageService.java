package org.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.example.database.MySqlConnection;

public class MessageService {

    private final Connection connection;

    public MessageService() {
        Connection conn = null;
        try {
            conn = MySqlConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.connection = conn;
    }

    public boolean sendMessage(int senderId, int receiverId, String content) {
        return sendMessage(senderId, receiverId, content, "text");
    }

    public boolean sendMessage(int senderId, int receiverId, String content, String type) {
        String query = "INSERT INTO messages (sender_id, receiver_id, content, type) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, senderId);
            pst.setInt(2, receiverId);
            pst.setString(3, content);
            pst.setString(4, type);
            pst.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String[]> getMessagesDetailed(int user1, int user2) {
        List<String[]> messages = new ArrayList<>();
        String query = "SELECT id, sender_id, content, type, created_at FROM messages " +
                       "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " +
                       "ORDER BY created_at ASC";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, user1);
            pst.setInt(2, user2);
            pst.setInt(3, user2);
            pst.setInt(4, user1);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                messages.add(new String[]{
                    String.valueOf(rs.getInt("sender_id")),
                    rs.getString("content"),
                    rs.getString("type"),
                    rs.getString("created_at"),
                    String.valueOf(rs.getInt("id"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    public List<String[]> getConversations(int userId) {
        List<String[]> conversations = new ArrayList<>();
        String query = "SELECT " +
                       "    CASE WHEN sender_id = ? THEN receiver_id ELSE sender_id END as other_user_id, " +
                       "    MAX(created_at) as last_date, " +
                       "    (SELECT content FROM messages m2 WHERE " +
                       "        ((m2.sender_id = ? AND m2.receiver_id = other_user_id) OR (m2.sender_id = other_user_id AND m2.receiver_id = ?)) " +
                       "        ORDER BY created_at DESC LIMIT 1) as last_content, " +
                       "    (SELECT type FROM messages m3 WHERE " +
                       "        ((m3.sender_id = ? AND m3.receiver_id = other_user_id) OR (m3.sender_id = other_user_id AND m3.receiver_id = ?)) " +
                       "        ORDER BY created_at DESC LIMIT 1) as last_type, " +
                       "    (SELECT COUNT(*) FROM messages m4 WHERE m4.receiver_id = ? AND m4.sender_id = other_user_id AND m4.is_read = 0) as unread_count " +
                       "FROM messages " +
                       "WHERE sender_id = ? OR receiver_id = ? " +
                       "GROUP BY other_user_id " +
                       "ORDER BY last_date DESC";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, userId);
            pst.setInt(2, userId);
            pst.setInt(3, userId);
            pst.setInt(4, userId);
            pst.setInt(5, userId);
            pst.setInt(6, userId);
            pst.setInt(7, userId);
            pst.setInt(8, userId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                conversations.add(new String[]{
                    String.valueOf(rs.getInt("other_user_id")),
                    rs.getString("last_content"),
                    rs.getString("last_type"),
                    rs.getString("last_date"),
                    String.valueOf(rs.getInt("unread_count"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conversations;
    }

    public int getUnreadCount(int userId) {
        String query = "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND is_read = 0";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void markAsRead(int receiverId, int senderId) {
        String query = "UPDATE messages SET is_read = 1 WHERE receiver_id = ? AND sender_id = ? AND is_read = 0";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, receiverId);
            pst.setInt(2, senderId);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
