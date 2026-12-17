package com.ved;

import com.ved.util.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class VED {

    public static void main(String[] args) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            System.out.println("Connected successfully!");
        } catch (SQLException e) {
            System.out.println(DBConnection.getFriendlyMessage(e));
        } finally {
            // Always close the connection, error or not
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Could not close the connection.");
            }
        }
    }
}