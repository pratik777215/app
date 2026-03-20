package com.ees.dao;
 
import com.ees.config.DatabaseConfig;
import com.ees.model.UserModel;
 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
 
public class UserDAO {
 
    private Connection conn() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }
 
    public boolean insert(UserModel u) throws SQLException {
        String sql = "INSERT INTO users (first_name,last_name,email,phone,address," +
                     "password,role,department,position,salary,status) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,  u.getFirstName());
            ps.setString(2,  u.getLastName());
            ps.setString(3,  u.getEmail());
            ps.setString(4,  u.getPhone());
            ps.setString(5,  u.getAddress());
            ps.setString(6,  u.getPassword());
            ps.setString(7,  u.getRole());
            ps.setString(8,  u.getDepartment());
            ps.setString(9,  u.getPosition());
            ps.setDouble(10, u.getSalary());
            ps.setString(11, u.getStatus());
            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) u.setUserId(rs.getInt(1));
                }
                return true;
            }
        }
        return false;
    }
 
    public boolean update(UserModel u) throws SQLException {
        String sql = "UPDATE users SET first_name=?,last_name=?,phone=?,address=?," +
                     "department=?,position=?,role=?,status=?,salary=?,updated_at=NOW() WHERE user_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, u.getFirstName());
            ps.setString(2, u.getLastName());
            ps.setString(3, u.getPhone());
            ps.setString(4, u.getAddress());
            ps.setString(5, u.getDepartment());
            ps.setString(6, u.getPosition());
            ps.setString(7, u.getRole());
            ps.setString(8, u.getStatus());
            ps.setDouble(9, u.getSalary());
            ps.setInt(10,   u.getUserId());
            return ps.executeUpdate() > 0;
        }
    }
 
    public boolean updateStatus(int userId, String status) throws SQLException {
        String sql = "UPDATE users SET status=?,updated_at=NOW() WHERE user_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status); ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
 
    public boolean delete(int userId) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM users WHERE user_id=?")) {
            ps.setInt(1, userId); return ps.executeUpdate() > 0;
        }
    }
 
    public UserModel authenticate(String email, String password) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT * FROM users WHERE email=? AND password=?")) {
            ps.setString(1, email); ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }
 
    public UserModel findByEmail(String email) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM users WHERE email=?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        }
        return null;
    }
 
    public UserModel findById(int id) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM users WHERE user_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        }
        return null;
    }
 
    public List<UserModel> search(String kw) throws SQLException {
        String s = "%" + kw + "%";
        List<UserModel> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT * FROM users WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ?")) {
            ps.setString(1,s); ps.setString(2,s); ps.setString(3,s);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
 
    public List<UserModel> getAll() throws SQLException {
        List<UserModel> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users ORDER BY created_at DESC")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }
 
    public int countAll() throws SQLException {
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users WHERE role!='Admin'")) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
 
    public int countByStatus(String status) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT COUNT(*) FROM users WHERE status=? AND role!='Admin'")) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        }
        return 0;
    }
 
    private UserModel map(ResultSet rs) throws SQLException {
        UserModel u = new UserModel();
        u.setUserId(rs.getInt("user_id"));
        u.setFirstName(rs.getString("first_name"));
        u.setLastName(rs.getString("last_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setAddress(rs.getString("address"));
        u.setPassword(rs.getString("password"));
        u.setRole(rs.getString("role"));
        u.setDepartment(rs.getString("department"));
        u.setPosition(rs.getString("position"));
        u.setSalary(rs.getDouble("salary"));
        u.setStatus(rs.getString("status"));
        u.setProfileImage(rs.getString("profile_image"));
        Timestamp t = rs.getTimestamp("created_at");
        if (t != null) u.setCreatedAt(t.toLocalDateTime());
        return u;
    }
}