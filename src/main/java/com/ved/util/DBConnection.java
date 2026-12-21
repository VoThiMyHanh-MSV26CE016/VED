package com.ved.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages the connection to the MySQL database.
 *
 * The default settings fit XAMPP (user root, no password). If a computer uses other settings,
 * put a file "db.properties" next to the app with the lines url=..., user=..., password=...
 * and they are used instead, so the code does not need to be changed.
 */
public class DBConnection {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String CONFIG_FILE = "db.properties";

    private static String url =
        "jdbc:mysql://localhost:3306/ved_db?useUnicode=true&characterEncoding=UTF-8";
    private static String user = "root";
    private static String password = "";

    // Runs once, when the class is first used: read db.properties if it exists
    static {
        loadConfig();
    }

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
        return DriverManager.getConnection(url, user, password);
    }

    /** Reads db.properties (optional). A missing or unreadable file keeps the defaults. */
    private static void loadConfig() {
        File file = new File(CONFIG_FILE);
        if (!file.exists()) {
            return; // normal case: use the XAMPP defaults
        }
        Properties props = new Properties();
        FileInputStream in = null;
        try {
            in = new FileInputStream(file);
            props.load(in);
            url = props.getProperty("url", url).trim();
            user = props.getProperty("user", user).trim();
            password = props.getProperty("password", password);
        } catch (IOException e) {
            System.err.println("Could not read " + CONFIG_FILE + ": " + e.getMessage());
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    // ignore
                }
            }
        }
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
                return "Wrong MySQL username or password. Check db.properties.";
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
