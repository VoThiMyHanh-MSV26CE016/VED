package com.ved.util;

import java.sql.Connection;
import java.sql.DriverManager;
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

    /** Turns a technical error into a message the user can understand. */
    public static String getFriendlyMessage(SQLException e) {
        String msg = (e.getMessage() == null) ? "" : e.getMessage();
        String state = (e.getSQLState() == null) ? "" : e.getSQLState();

        if (msg.contains("driver not found")) {
            return msg;
        }
        if (e.getErrorCode() == 1049) {
            return "Database ved_db does not exist. Please create it first.";
        }
        if (e.getErrorCode() == 1045) {
            return "Wrong MySQL username or password.";
        }
        if (state.startsWith("08")) {
            return "Cannot connect to MySQL. Please start MySQL in XAMPP.";
        }
        return "Database error: " + msg;
    }
}