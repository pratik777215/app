package com.ees.config;
 
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
 
public class DatabaseConfig {
 
    private static final String URL      = "jdbc:mysql://localhost:3306/employee_enrollment_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "981516";
    private static DatabaseConfig instance;
    private Connection connection;
 
    private DatabaseConfig() {}
 
    public static DatabaseConfig getInstance() {
        if (instance == null) instance = new DatabaseConfig();
        return instance;
    }
 
    public Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found: " + e.getMessage());
        }
        return connection;
    }
}