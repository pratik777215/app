package com.ees.dao;
 
import com.ees.config.DatabaseConfig;
import com.ees.model.SalarySlipModel;
import com.ees.model.UserModel;
 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
 
public class SalaryDAO {
 
    private static final int WORKING_DAYS = 26;
 
    private Connection conn() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }
 
    // ---- Deductions ----
 
    public boolean recordLeaveDeduction(int userId, int leaveId,
                                         int days, double baseSalary, String month) throws SQLException {
        double daily  = baseSalary / WORKING_DAYS;
        double amount = daily * days;
        String sql = "INSERT INTO salary_deductions(user_id,leave_id,deduction_month,days_deducted,amount_deducted,reason) " +
                     "VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setInt(2, leaveId); ps.setString(3, month);
            ps.setInt(4, days);   ps.setDouble(5, amount);
            ps.setString(6, "Leave deduction (" + days + " day(s))");
            return ps.executeUpdate() > 0;
        }
    }
 
    public double getTotalDeduction(int userId, String month) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT COALESCE(SUM(amount_deducted),0) FROM salary_deductions WHERE user_id=? AND deduction_month=?")) {
            ps.setInt(1, userId); ps.setString(2, month);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getDouble(1); }
        }
        return 0.0;
    }
 
    public List<String[]> getDeductionHistory(int userId) throws SQLException {
        List<String[]> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT deduction_month,days_deducted,amount_deducted,reason " +
                "FROM salary_deductions WHERE user_id=? ORDER BY deduction_month DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new String[]{
                    rs.getString("deduction_month"),
                    String.valueOf(rs.getInt("days_deducted")),
                    String.format("Rs. %,.2f", rs.getDouble("amount_deducted")),
                    rs.getString("reason")
                });
            }
        }
        return list;
    }
 
    // ---- Salary Slips ----
 
    /** Generate (or regenerate) a monthly slip for one employee */
    public SalarySlipModel generateSlip(UserModel u, String month) throws SQLException {
        AttendanceDAO att = new AttendanceDAO();
        int[] counts  = att.countByMonth(u.getUserId(), month);
        int present   = counts[0], absent = counts[1], late = counts[2], halfday = counts[3];
        int effPresent = present + late + (int) Math.round(halfday * 0.5);
 
        double leaveDeduct   = getTotalDeduction(u.getUserId(), month);
        double daily         = u.getSalary() / WORKING_DAYS;
        double absDeduct     = absent * daily;
        double totalDeduct   = leaveDeduct + absDeduct;
        double netSalary     = Math.max(0, u.getSalary() - totalDeduct);
 
        String upsert = "INSERT INTO salary_slips(user_id,slip_month,base_salary,total_deduction," +
                        "net_salary,working_days,days_present,days_absent) VALUES(?,?,?,?,?,?,?,?) " +
                        "ON DUPLICATE KEY UPDATE base_salary=VALUES(base_salary)," +
                        "total_deduction=VALUES(total_deduction),net_salary=VALUES(net_salary)," +
                        "working_days=VALUES(working_days),days_present=VALUES(days_present)," +
                        "days_absent=VALUES(days_absent),generated_at=NOW()";
        try (PreparedStatement ps = conn().prepareStatement(upsert)) {
            ps.setInt(1, u.getUserId()); ps.setString(2, month);
            ps.setDouble(3, u.getSalary()); ps.setDouble(4, totalDeduct);
            ps.setDouble(5, netSalary);     ps.setInt(6, WORKING_DAYS);
            ps.setInt(7, effPresent);       ps.setInt(8, absent);
            ps.executeUpdate();
        }
 
        SalarySlipModel slip = new SalarySlipModel();
        slip.setUserId(u.getUserId());
        slip.setEmployeeName(u.getFullName());
        slip.setEmployeePosition(u.getPosition());
        slip.setEmployeeDepartment(u.getDepartment());
        slip.setSlipMonth(month);
        slip.setBaseSalary(u.getSalary());
        slip.setTotalDeduction(totalDeduct);
        slip.setNetSalary(netSalary);
        slip.setWorkingDays(WORKING_DAYS);
        slip.setDaysPresent(effPresent);
        slip.setDaysAbsent(absent);
        return slip;
    }
 
    public SalarySlipModel getSlip(int userId, String month) throws SQLException {
        String sql = "SELECT ss.*,u.first_name,u.last_name,u.position,u.department " +
                     "FROM salary_slips ss JOIN users u ON ss.user_id=u.user_id " +
                     "WHERE ss.user_id=? AND ss.slip_month=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setString(2, month);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapSlip(rs); }
        }
        return null;
    }
 
    public List<SalarySlipModel> getSlipHistory(int userId) throws SQLException {
        String sql = "SELECT ss.*,u.first_name,u.last_name,u.position,u.department " +
                     "FROM salary_slips ss JOIN users u ON ss.user_id=u.user_id " +
                     "WHERE ss.user_id=? ORDER BY ss.slip_month DESC";
        List<SalarySlipModel> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapSlip(rs)); }
        }
        return list;
    }
 
    public List<SalarySlipModel> getAllSlipsForMonth(String month) throws SQLException {
        String sql = "SELECT ss.*,u.first_name,u.last_name,u.position,u.department " +
                     "FROM salary_slips ss JOIN users u ON ss.user_id=u.user_id " +
                     "WHERE ss.slip_month=? ORDER BY u.first_name";
        List<SalarySlipModel> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, month);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapSlip(rs)); }
        }
        return list;
    }
 
    private SalarySlipModel mapSlip(ResultSet rs) throws SQLException {
        SalarySlipModel s = new SalarySlipModel();
        s.setSlipId(rs.getInt("slip_id"));
        s.setUserId(rs.getInt("user_id"));
        s.setSlipMonth(rs.getString("slip_month"));
        s.setBaseSalary(rs.getDouble("base_salary"));
        s.setTotalDeduction(rs.getDouble("total_deduction"));
        s.setNetSalary(rs.getDouble("net_salary"));
        s.setWorkingDays(rs.getInt("working_days"));
        s.setDaysPresent(rs.getInt("days_present"));
        s.setDaysAbsent(rs.getInt("days_absent"));
        Timestamp t = rs.getTimestamp("generated_at");
        if (t != null) s.setGeneratedAt(t.toLocalDateTime());
        try {
            s.setEmployeeName(rs.getString("first_name") + " " + rs.getString("last_name"));
            s.setEmployeePosition(rs.getString("position"));
            s.setEmployeeDepartment(rs.getString("department"));
        } catch (SQLException ignored) {}
        return s;
    }
}