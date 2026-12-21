package com.ved.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Manages the connection to the MySQL database.
 */
public class DBConnection {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL =
        "jdbc:mysql://localhost:3306/ved_db?useUnicode=true&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Only static methods are used, so no objects are needed
    private DBConnection() {
    }

    /** Opens a new connection (JDBC step 1 and step 2). */
    public static Connection getConnection() throws SQLException {
        // Step 1: load the driver
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found. Check pom.xml and rebuild.");
        }
        // Step 2: open the connection
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Closes a result set, a statement and a connection. Any of them may be null. */
    public static void close(ResultSet rs, PreparedStatement ps, Connection conn) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            // Nothing more we can do; keep closing the others
        }
        close(ps, conn);
    }

    /** Closes a statement and a connection. Any of them may be null. */
    public static void close(PreparedStatement ps, Connection conn) {
        try {
            if (ps != null) {
                ps.close();
            }
        } catch (SQLException e) {
            // Nothing more we can do; keep closing the connection
        }
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            // Nothing more we can do
        }
    }

    /** Turns a technical error into a message the user can understand. */
    public static String getFriendlyMessage(SQLException e) {
        String msg = (e.getMessage() == null) ? "" : e.getMessage();
        String state = (e.getSQLState() == null) ? "" : e.getSQLState();

        if (msg.contains("driver not found")) {
            return msg;
        }
        switch (e.getErrorCode()) {
            case 1049:
                return "Database ved_db does not exist. Please create it first.";
            case 1045:
                return "Wrong MySQL username or password.";
            case 1062:
                return "This word already exists in this dictionary direction.";
            case 1406:
                return "Some data is too long.";
            case 3819:
            case 4025:
                return "Some data is not valid.";
            default:
                break;
        }
        if (state.startsWith("08")) {
            return "Cannot connect to MySQL. Please start MySQL in XAMPP.";
        }
        return "Database error: " + msg;
    }
}
