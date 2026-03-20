package com.ees.dao;
 
import com.ees.config.DatabaseConfig;
import com.ees.model.NotificationModel;
 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
 
public class NotificationDAO {
 
    private Connection conn() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }
 
    public boolean insert(NotificationModel n) throws SQLException {
        String sql = "INSERT INTO notifications(user_id,title,message) VALUES(?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, n.getUserId()); ps.setString(2, n.getTitle()); ps.setString(3, n.getMessage());
            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) n.setNotifId(rs.getInt(1)); }
                return true;
            }
        }
        return false;
    }
 
    public boolean markAllAsRead(int userId) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "UPDATE notifications SET is_read=TRUE WHERE user_id=?")) {
            ps.setInt(1, userId); return ps.executeUpdate() > 0;
        }
    }
 
    public List<NotificationModel> getByUserId(int userId) throws SQLException {
        List<NotificationModel> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT * FROM notifications WHERE user_id=? ORDER BY created_at DESC LIMIT 50")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NotificationModel n = new NotificationModel();
                    n.setNotifId(rs.getInt("notif_id"));
                    n.setUserId(rs.getInt("user_id"));
                    n.setTitle(rs.getString("title"));
                    n.setMessage(rs.getString("message"));
                    n.setRead(rs.getBoolean("is_read"));
                    Timestamp t = rs.getTimestamp("created_at");
                    if (t != null) n.setCreatedAt(t.toLocalDateTime());
                    list.add(n);
                }
            }
        }
        return list;
    }
 
    public int countUnread(int userId) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT COUNT(*) FROM notifications WHERE user_id=? AND is_read=FALSE")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        }
        return 0;
    }
 
    /** Convenience static method to send a notification */
    public static void send(int userId, String title, String message) {
        try {
            new NotificationDAO().insert(new NotificationModel(userId, title, message));
        } catch (Exception e) {
            System.err.println("Notification failed: " + e.getMessage());
        }
    }
}