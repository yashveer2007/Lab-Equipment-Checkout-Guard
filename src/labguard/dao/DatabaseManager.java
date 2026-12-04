package labguard.dao;

import java.sql.*;


public class DatabaseManager {

  
    private static final String URL  = "jdbc:mysql://localhost:3306/lab_equipment_db";
    private static final String USER = "root";
    private static final String PASS = "Sqlyash280607#";   

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

 
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        try { if (rs   != null) rs.close();   } catch (SQLException ignored) {}
        try { if (stmt != null) stmt.close(); } catch (SQLException ignored) {}
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
    }

    public static void close(Connection conn, Statement stmt) {
        close(conn, stmt, null);
    }
}
