package com.ees.dao;
 
import com.ees.config.DatabaseConfig;
import com.ees.model.DocumentModel;
 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
 
public class DocumentDAO {
 
    private Connection conn() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }
 
    public boolean insert(DocumentModel d) throws SQLException {
        String sql = "INSERT INTO documents(user_id,doc_type,file_name,file_path,upload_date) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    d.getUserId());
            ps.setString(2, d.getDocType());
            ps.setString(3, d.getFileName());
            ps.setString(4, d.getFilePath());
            ps.setDate(5,   Date.valueOf(d.getUploadDate()));
            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) d.setDocId(rs.getInt(1));
                }
                return true;
            }
        }
        return false;
    }
 
    public boolean setVerified(int docId, boolean verified) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "UPDATE documents SET verified=? WHERE doc_id=?")) {
            ps.setBoolean(1, verified); ps.setInt(2, docId);
            return ps.executeUpdate() > 0;
        }
    }
 
    public boolean delete(int docId) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM documents WHERE doc_id=?")) {
            ps.setInt(1, docId); return ps.executeUpdate() > 0;
        }
    }
 
    public List<DocumentModel> getByUserId(int userId) throws SQLException {
        List<DocumentModel> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT * FROM documents WHERE user_id=? ORDER BY upload_date DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
 
    public DocumentModel getById(int docId) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM documents WHERE doc_id=?")) {
            ps.setInt(1, docId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        }
        return null;
    }
 
    private DocumentModel map(ResultSet rs) throws SQLException {
        DocumentModel d = new DocumentModel();
        d.setDocId(rs.getInt("doc_id"));
        d.setUserId(rs.getInt("user_id"));
        d.setDocType(rs.getString("doc_type"));
        d.setFileName(rs.getString("file_name"));
        d.setFilePath(rs.getString("file_path"));
        Date date = rs.getDate("upload_date");
        if (date != null) d.setUploadDate(date.toLocalDate());
        d.setVerified(rs.getBoolean("verified"));
        return d;
    }
}
 