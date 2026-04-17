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
import org.example.model.Comment;
import org.example.model.Post;

public class BlogService {
    private Connection conn;

    public BlogService() {
        this.conn = MyConnection.getInstance().getConnection();
    }

    // --- Posts ---
    public boolean addPost(Post post) {
        String sql = "INSERT INTO post (title, content, type, created_at, user_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, post.getTitre());
            ps.setString(2, post.getContenu());
            ps.setString(3, "POST");
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(5, post.getIdUtilisateur());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Tentative avec id_utilisateur si user_id échoue
            String fallback = "INSERT INTO post (title, content, type, created_at, id_utilisateur) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps2 = conn.prepareStatement(fallback)) {
                ps2.setString(1, post.getTitre());
                ps2.setString(2, post.getContenu());
                ps2.setString(3, "POST");
                ps2.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                ps2.setInt(5, post.getIdUtilisateur());
                return ps2.executeUpdate() > 0;
            } catch (SQLException e2) {
                e2.printStackTrace();
                return false;
            }
        }
    }

    public List<Post> getAllPosts() {
        List<Post> posts = new ArrayList<>();
        // On essaie d'abord avec user_id
        String sql = "SELECT p.*, u.nom FROM post p JOIN user u ON p.user_id = u.id ORDER BY p.created_at DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                posts.add(mapPost(rs, "user_id"));
            }
            return posts;
        } catch (SQLException e1) {
            // Si échec, on tente avec id_utilisateur
            String fallback = "SELECT p.*, u.nom FROM post p JOIN user u ON p.id_utilisateur = u.id ORDER BY p.created_at DESC";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(fallback)) {
                while (rs.next()) {
                    posts.add(mapPost(rs, "id_utilisateur"));
                }
                return posts;
            } catch (SQLException e2) {
                e2.printStackTrace();
            }
        }
        return posts;
    }

    private Post mapPost(ResultSet rs, String userCol) throws SQLException {
        Post p = new Post();
        p.setId(rs.getInt("id"));
        p.setIdUtilisateur(rs.getInt(userCol));
        p.setTitre(rs.getString("title"));
        p.setContenu(rs.getString("content"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) p.setDateCreation(ts.toLocalDateTime());
        p.setNomAuteur(rs.getString("nom"));
        return p;
    }

    public boolean updatePost(Post post) {
        // Tentative 1 : avec user_id
        String sql1 = "UPDATE post SET title = ?, content = ? WHERE id = ? AND user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql1)) {
            ps.setString(1, post.getTitre());
            ps.setString(2, post.getContenu());
            ps.setInt(3, post.getId());
            ps.setInt(4, post.getIdUtilisateur());
            int result = ps.executeUpdate();
            if (result > 0) return true;
        } catch (SQLException e1) {
            // Tentative 2 : avec id_utilisateur
            String sql2 = "UPDATE post SET title = ?, content = ? WHERE id = ? AND id_utilisateur = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql2)) {
                ps.setString(1, post.getTitre());
                ps.setString(2, post.getContenu());
                ps.setInt(3, post.getId());
                ps.setInt(4, post.getIdUtilisateur());
                return ps.executeUpdate() > 0;
            } catch (SQLException e2) {
                e2.printStackTrace();
            }
        }
        return false;
    }

    public boolean deletePost(int postId, int userId) {
        String[] dependencyQueries = {
            "DELETE FROM post_reaction WHERE post_id = " + postId,
            "DELETE FROM comment WHERE post_id = " + postId + " OR id_post = " + postId
        };

        try {
            conn.setAutoCommit(false);
            try (Statement st = conn.createStatement()) {
                for (String query : dependencyQueries) {
                    try { st.executeUpdate(query); } catch (SQLException e) {}
                }

                // Tentative 1 : avec user_id
                String delPost1 = "DELETE FROM post WHERE id = ? AND user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(delPost1)) {
                    ps.setInt(1, postId);
                    ps.setInt(2, userId);
                    int deleted = ps.executeUpdate();
                    if (deleted > 0) {
                        conn.commit();
                        return true;
                    }
                } catch (SQLException e) {
                    // Ignorer et tenter le fallback
                }

                // Tentative 2 : avec id_utilisateur
                String delPost2 = "DELETE FROM post WHERE id = ? AND id_utilisateur = ?";
                try (PreparedStatement ps = conn.prepareStatement(delPost2)) {
                    ps.setInt(1, postId);
                    ps.setInt(2, userId);
                    int deleted = ps.executeUpdate();
                    conn.commit();
                    return deleted > 0;
                }
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- Commentaires ---
    public boolean addComment(Comment comment) {
        String sql = "INSERT INTO comment (content, up_votes, created_at, post_id, id_utilisateur) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, comment.getContenu());
            ps.setInt(2, 0);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(4, comment.getIdPost());
            ps.setInt(5, comment.getIdUtilisateur());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Fallback si noms de colonnes différents
            String fallback = "INSERT INTO comment (content, created_at, post_id, user_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(fallback)) {
                ps.setString(1, comment.getContenu());
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                ps.setInt(3, comment.getIdPost());
                ps.setInt(4, comment.getIdUtilisateur());
                return ps.executeUpdate() > 0;
            } catch (SQLException e2) {
                e2.printStackTrace();
                return false;
            }
        }
    }

    public List<Comment> getCommentsByPost(int postId) {
        List<Comment> comments = new ArrayList<>();
        // Tentative 1 : avec post_id et user_id
        String sql1 = "SELECT c.*, u.nom FROM comment c JOIN user u ON c.user_id = u.id WHERE c.post_id = ? ORDER BY c.created_at ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql1)) {
            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    comments.add(mapComment(rs, "user_id"));
                }
                return comments;
            }
        } catch (SQLException e1) {
            // Tentative 2 : avec id_post et id_utilisateur
            String sql2 = "SELECT c.*, u.nom FROM comment c JOIN user u ON c.id_utilisateur = u.id WHERE c.id_post = ? ORDER BY c.created_at ASC";
            try (PreparedStatement ps = conn.prepareStatement(sql2)) {
                ps.setInt(1, postId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        comments.add(mapComment(rs, "id_utilisateur"));
                    }
                    return comments;
                }
            } catch (SQLException e2) {
                // Tentative 3 : mélange (post_id et id_utilisateur)
                String sql3 = "SELECT c.*, u.nom FROM comment c JOIN user u ON c.id_utilisateur = u.id WHERE c.post_id = ? ORDER BY c.created_at ASC";
                try (PreparedStatement ps = conn.prepareStatement(sql3)) {
                    ps.setInt(1, postId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            comments.add(mapComment(rs, "id_utilisateur"));
                        }
                        return comments;
                    }
                } catch (SQLException e3) {
                    e3.printStackTrace();
                }
            }
        }
        return comments;
    }

    private Comment mapComment(ResultSet rs, String userCol) throws SQLException {
        Comment c = new Comment();
        c.setId(rs.getInt("id"));
        c.setContenu(rs.getString("content"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) c.setDateCreation(ts.toLocalDateTime());
        c.setNomAuteur(rs.getString("nom"));
        c.setIdUtilisateur(rs.getInt(userCol));
        return c;
    }

    public boolean deleteComment(int commentId, int userId) {
        // Tentative 1 : avec user_id
        String sql1 = "DELETE FROM comment WHERE id = ? AND user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql1)) {
            ps.setInt(1, commentId);
            ps.setInt(2, userId);
            int result = ps.executeUpdate();
            if (result > 0) return true;
        } catch (SQLException e1) {
            // Tentative 2 : avec id_utilisateur
            String sql2 = "DELETE FROM comment WHERE id = ? AND id_utilisateur = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql2)) {
                ps.setInt(1, commentId);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e2) {
                e2.printStackTrace();
            }
        }
        return false;
    }

    public boolean updateComment(int commentId, String content, int userId) {
        // Tentative 1 : avec user_id
        String sql1 = "UPDATE comment SET content = ? WHERE id = ? AND user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql1)) {
            ps.setString(1, content);
            ps.setInt(2, commentId);
            ps.setInt(3, userId);
            int result = ps.executeUpdate();
            if (result > 0) return true;
        } catch (SQLException e1) {
            // Tentative 2 : avec id_utilisateur
            String sql2 = "UPDATE comment SET content = ? WHERE id = ? AND id_utilisateur = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql2)) {
                ps.setString(1, content);
                ps.setInt(2, commentId);
                ps.setInt(3, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e2) {
                e2.printStackTrace();
            }
        }
        return false;
    }

    public boolean deletePostAdmin(int postId) {
        String[] dependencyQueries = {
            "DELETE FROM post_reaction WHERE post_id = " + postId,
            "DELETE FROM comment WHERE post_id = " + postId + " OR id_post = " + postId
        };

        try {
            conn.setAutoCommit(false);
            try (Statement st = conn.createStatement()) {
                for (String query : dependencyQueries) {
                    try { st.executeUpdate(query); } catch (SQLException e) {}
                }

                String delPost = "DELETE FROM post WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(delPost)) {
                    ps.setInt(1, postId);
                    int deleted = ps.executeUpdate();
                    conn.commit();
                    return deleted > 0;
                }
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteCommentAdmin(int commentId) {
        String sql = "DELETE FROM comment WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, commentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePostAdmin(Post post) {
        String sql = "UPDATE post SET title = ?, content = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, post.getTitre());
            ps.setString(2, post.getContenu());
            ps.setInt(3, post.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCommentAdmin(int commentId, String content) {
        String sql = "UPDATE comment SET content = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, content);
            ps.setInt(2, commentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Comment> getAllComments() {
        List<Comment> comments = new ArrayList<>();
        String sql = "SELECT c.*, u.nom FROM comment c JOIN user u ON (c.id_utilisateur = u.id OR c.user_id = u.id) ORDER BY c.created_at DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                comments.add(mapComment(rs, rs.getMetaData().getColumnName(1).equals("user_id") ? "user_id" : "id_utilisateur"));
            }
        } catch (SQLException e) {
            // Fallback plus simple si mapComment échoue à cause du nom de colonne dynamique
            try {
                String fallback = "SELECT c.*, u.nom FROM comment c JOIN user u ON (c.id_utilisateur = u.id OR c.user_id = u.id) ORDER BY c.created_at DESC";
                try (Statement st2 = conn.createStatement();
                     ResultSet rs2 = st2.executeQuery(fallback)) {
                    while (rs2.next()) {
                        Comment c = new Comment();
                        c.setId(rs2.getInt("id"));
                        c.setContenu(rs2.getString("content"));
                        c.setNomAuteur(rs2.getString("nom"));
                        comments.add(c);
                    }
                }
            } catch (SQLException e2) {
                e2.printStackTrace();
            }
        }
        return comments;
    }

    public boolean toggleLike(int postId, int userId) {
        // Déterminer la colonne utilisateur réelle (user_id ou id_utilisateur)
        String userCol = "user_id";
        String checkSql = "SELECT id FROM post_reaction WHERE post_id = ? AND user_id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return handleLikeAction(rs, postId, userId, userCol);
            }
        } catch (SQLException e1) {
            userCol = "id_utilisateur";
            String checkSql2 = "SELECT id FROM post_reaction WHERE post_id = ? AND id_utilisateur = ?";
            try (PreparedStatement ps2 = conn.prepareStatement(checkSql2)) {
                ps2.setInt(1, postId);
                ps2.setInt(2, userId);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    return handleLikeAction(rs2, postId, userId, userCol);
                }
            } catch (SQLException e2) {
                e2.printStackTrace();
                return false;
            }
        }
    }

    private boolean handleLikeAction(ResultSet rs, int postId, int userId, String userCol) throws SQLException {
        if (rs.next()) {
            String deleteSql = "DELETE FROM post_reaction WHERE post_id = ? AND " + userCol + " = ?";
            try (PreparedStatement dps = conn.prepareStatement(deleteSql)) {
                dps.setInt(1, postId);
                dps.setInt(2, userId);
                return dps.executeUpdate() > 0;
            }
        } else {
            String insertSql = "INSERT INTO post_reaction (post_id, " + userCol + ", type, created_at) VALUES (?, ?, 'LIKE', ?)";
            try (PreparedStatement ips = conn.prepareStatement(insertSql)) {
                ips.setInt(1, postId);
                ips.setInt(2, userId);
                ips.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                return ips.executeUpdate() > 0;
            }
        }
    }

    public int getLikeCount(int postId) {
        String sql = "SELECT COUNT(*) FROM post_reaction WHERE post_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
