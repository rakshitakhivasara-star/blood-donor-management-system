package com.blooddonor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DBConnection {
    public static Connection getConnection() {
        Connection con = null;
        try {
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/blood_donor?createDatabaseIfNotExist=true",
                    "root",
                    "Rakshu18."
            );
            setupTables(con);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return con;
    }

    private static void setupTables(Connection con) {
        try (Statement st = con.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(50) NOT NULL, " +
                    "role VARCHAR(20) DEFAULT 'user')");

            st.execute("CREATE TABLE IF NOT EXISTS donors (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "age INT, " +
                    "gender VARCHAR(20), " +
                    "blood_group VARCHAR(10), " +
                    "city VARCHAR(100), " +
                    "contact VARCHAR(20), " +
                    "status VARCHAR(30), " +
                    "last_donation DATE, " +
                    "next_eligible DATE)");

            st.execute("CREATE TABLE IF NOT EXISTS blood_requests (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "patient_name VARCHAR(100), " +
                    "blood_group VARCHAR(10), " +
                    "city VARCHAR(100), " +
                    "contact VARCHAR(20), " +
                    "urgency VARCHAR(30), " +
                    "status VARCHAR(30) DEFAULT 'Pending', " +
                    "request_date DATE)");

            st.execute("CREATE TABLE IF NOT EXISTS camps (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "camp_name VARCHAR(200), " +
                    "organizer VARCHAR(100), " +
                    "location VARCHAR(200), " +
                    "camp_date DATE, " +
                    "status VARCHAR(30) DEFAULT 'Upcoming')");

            // Automatically inject a root administrator if they don't already exist
            st.execute("INSERT IGNORE INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin')");

        } catch (Exception e) {
            System.err.println("Error setting up DB tables: " + e.getMessage());
        }
    }
}