package com.ees.dao;
 
import com.ees.config.DatabaseConfig;
import com.ees.model.LeaveRequestModel;
 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
 
public class LeaveRequestDAO {
 
    private Connection conn() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }
 
    public boolean insert(LeaveRequestModel lr) throws SQLException {
        String sql = "INSERT INTO leave_requests(user_id,leave_type,start_date,end_date,reason) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    lr.getUserId());
            ps.setString(2, lr.getLeaveType());
            ps.setDate(3,   Date.valueOf(lr.getStartDate()));
            ps.setDate(4,   Date.valueOf(lr.getEndDate()));
            ps.setString(5, lr.getReason());
            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) lr.setLeaveId(rs.getInt(1));
                }
                return true;
            }
        }
        return false;
    }
 
    /** Admin approves and an auto-generated letter is saved */
    public boolean approveWithLetter(int leaveId, int reviewedBy, String letter) throws SQLException {
        String sql = "UPDATE leave_requests SET status='Approved',reviewed_by=?,leave_letter=? WHERE leave_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, reviewedBy); ps.setString(2, letter); ps.setInt(3, leaveId);
            return ps.executeUpdate() > 0;
        }
    }
 
    public boolean reject(int leaveId, int reviewedBy) throws SQLException {
        String sql = "UPDATE leave_requests SET status='Rejected',reviewed_by=? WHERE leave_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, reviewedBy); ps.setInt(2, leaveId);
            return ps.executeUpdate() > 0;
        }
    }
 
    public LeaveRequestModel getById(int leaveId) throws SQLException {
        String sql = "SELECT lr.*,u.first_name,u.last_name,u.position,u.department " +
                     "FROM leave_requests lr JOIN users u ON lr.user_id=u.user_id WHERE lr.leave_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, leaveId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        }
        return null;
    }
 
    public List<LeaveRequestModel> getByUserId(int userId) throws SQLException {
        String sql = "SELECT lr.*,u.first_name,u.last_name,u.position,u.department " +
                     "FROM leave_requests lr JOIN users u ON lr.user_id=u.user_id " +
                     "WHERE lr.user_id=? ORDER BY lr.created_at DESC";
        return query(sql, userId);
    }
 
    public List<LeaveRequestModel> getAll() throws SQLException {
        String sql = "SELECT lr.*,u.first_name,u.last_name,u.position,u.department " +
                     "FROM leave_requests lr JOIN users u ON lr.user_id=u.user_id " +
                     "ORDER BY lr.created_at DESC";
        List<LeaveRequestModel> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }
 
    public List<LeaveRequestModel> getPending() throws SQLException {
        String sql = "SELECT lr.*,u.first_name,u.last_name,u.position,u.department " +
                     "FROM leave_requests lr JOIN users u ON lr.user_id=u.user_id " +
                     "WHERE lr.status='Pending' ORDER BY lr.created_at DESC";
        List<LeaveRequestModel> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }
 
    private List<LeaveRequestModel> query(String sql, int param) throws SQLException {
        List<LeaveRequestModel> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
 
    private LeaveRequestModel map(ResultSet rs) throws SQLException {
        LeaveRequestModel lr = new LeaveRequestModel();
        lr.setLeaveId(rs.getInt("leave_id"));
        lr.setUserId(rs.getInt("user_id"));
        lr.setLeaveType(rs.getString("leave_type"));
        Date sd = rs.getDate("start_date"), ed = rs.getDate("end_date");
        if (sd != null) lr.setStartDate(sd.toLocalDate());
        if (ed != null) lr.setEndDate(ed.toLocalDate());
        lr.setReason(rs.getString("reason"));
        lr.setStatus(rs.getString("status"));
        lr.setReviewedBy(rs.getInt("reviewed_by"));
        lr.setLeaveLetterContent(rs.getString("leave_letter"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) lr.setCreatedAt(ca.toLocalDateTime());
        try {
            String fn = rs.getString("first_name"), ln = rs.getString("last_name");
            if (fn != null) lr.setEmployeeName(fn + " " + ln);
            lr.setEmployeePosition(rs.getString("position"));
            lr.setEmployeeDepartment(rs.getString("department"));
        } catch (SQLException ignored) {}
        return lr;
    }
}