package com.ees.dao;
 
import com.ees.config.DatabaseConfig;
import com.ees.model.AttendanceModel;
 
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
 
public class AttendanceDAO {
 
    private Connection conn() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }
 
    /** Insert or update (upsert) attendance for a given employee + date */
    public boolean markAttendance(AttendanceModel a) throws SQLException {
        String sql = "INSERT INTO attendance(user_id,attendance_date,status,marked_by) " +
                     "VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE status=VALUES(status),marked_by=VALUES(marked_by)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, a.getUserId());
            ps.setDate(2, Date.valueOf(a.getAttendanceDate()));
            ps.setString(3, a.getStatus());
            ps.setInt(4, a.getMarkedBy());
            return ps.executeUpdate() > 0;
        }
    }
 
    public List<AttendanceModel> getByUserId(int userId) throws SQLException {
        String sql = "SELECT a.*,u.first_name,u.last_name FROM attendance a " +
                     "JOIN users u ON a.user_id=u.user_id WHERE a.user_id=? ORDER BY a.attendance_date DESC";
        List<AttendanceModel> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
 
    public List<AttendanceModel> getByUserAndMonth(int userId, String month) throws SQLException {
        String sql = "SELECT a.*,u.first_name,u.last_name FROM attendance a " +
                     "JOIN users u ON a.user_id=u.user_id " +
                     "WHERE a.user_id=? AND DATE_FORMAT(a.attendance_date,'%Y-%m')=? ORDER BY a.attendance_date DESC";
        List<AttendanceModel> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setString(2, month);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
 
    public List<AttendanceModel> getByDate(LocalDate date) throws SQLException {
        String sql = "SELECT a.*,u.first_name,u.last_name FROM attendance a " +
                     "JOIN users u ON a.user_id=u.user_id WHERE a.attendance_date=? ORDER BY u.first_name";
        List<AttendanceModel> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
 
    /** Returns integer[]{present, absent, late, halfday} for a user in a given month */
    public int[] countByMonth(int userId, String month) throws SQLException {
        String sql = "SELECT status,COUNT(*) cnt FROM attendance " +
                     "WHERE user_id=? AND DATE_FORMAT(attendance_date,'%Y-%m')=? GROUP BY status";
        int[] counts = {0, 0, 0, 0}; // present, absent, late, halfday
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setString(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    switch (rs.getString("status")) {
                        case "Present":  counts[0] = rs.getInt("cnt"); break;
                        case "Absent":   counts[1] = rs.getInt("cnt"); break;
                        case "Late":     counts[2] = rs.getInt("cnt"); break;
                        case "Half-Day": counts[3] = rs.getInt("cnt"); break;
                    }
                }
            }
        }
        return counts;
    }
 
    public double getOverallPercent(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) total, SUM(status='Present') present FROM attendance WHERE user_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total"), present = rs.getInt("present");
                    return total == 0 ? 0.0 : Math.round(present * 1000.0 / total) / 10.0;
                }
            }
        }
        return 0.0;
    }
 
    private AttendanceModel map(ResultSet rs) throws SQLException {
        AttendanceModel a = new AttendanceModel();
        a.setAttendanceId(rs.getInt("attendance_id"));
        a.setUserId(rs.getInt("user_id"));
        a.setStatus(rs.getString("status"));
        a.setMarkedBy(rs.getInt("marked_by"));
        Date d = rs.getDate("attendance_date");
        if (d != null) a.setAttendanceDate(d.toLocalDate());
        Timestamp t = rs.getTimestamp("created_at");
        if (t != null) a.setCreatedAt(t.toLocalDateTime());
        try {
            String fn = rs.getString("first_name"), ln = rs.getString("last_name");
            if (fn != null) a.setEmployeeName(fn + " " + ln);
        } catch (SQLException ignored) {}
        return a;
    }
}