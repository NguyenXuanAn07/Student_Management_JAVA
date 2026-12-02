package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConfig {
    private static final Properties props = new Properties();

    static {
        // Load properties khi class được load lần đầu
        try (InputStream is = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null)
                throw new RuntimeException("Khong tim thay file db.properties trong classpath. " +
                        "Hay copy db.properties.example thanh db.properties va dien thong tin.");
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Loi doc db.properties: " + e.getMessage(), e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.username"),
                props.getProperty("db.password"));
    }

    public static void testConnection() {
        System.out.println("Dang kiem tra ket noi database...");
        try (Connection conn = getConnection()) {
            String dbName = conn.getCatalog();
            String version;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT VERSION()")) {
                version = rs.next() ? rs.getString(1) : "unknown";
            }
            System.out.printf("Ket noi thanh cong!%n Database: %s%n Version : %s%n", dbName, version);
        } catch (SQLException e) {
            System.err.println("Ket noi that bai: " + e.getMessage());
            throw new RuntimeException("Khong the ket noi database", e);
        }
    }
}