/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package School_Management;

import java.sql.*;

public class ConnectionClass {

    private static final String URL = "jdbc:sqlserver://DESKTOP-6IIQBBR\\SQLEXPRESS;databaseName=schoolmanagementsystems;encrypt=false";
    private static final String USER = "sa";
    private static final String PASS = "mohsin";

    // Always create a new connection when requested
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("SQL Server JDBC Driver not found. Add the driver jar to classpath.");
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Optional test
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Connection successful!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
