package org.example.server.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Simple config helper to obtain JDBC connections to the Aliyun database.
 * Reads properties from classpath resource `aliyun-db.properties`.
 */
public class AliyunDbConfig {
    private static final Properties props = new Properties();

    static {
        try (InputStream is = AliyunDbConfig.class.getClassLoader().getResourceAsStream("aliyun-db.properties")) {
            if (is != null) {
                props.load(is);
                String driver = props.getProperty("db.driver");
                if (driver != null && !driver.isBlank()) {
                    try {
                        Class.forName(driver.trim());
                    } catch (ClassNotFoundException ignored) {
                        // DriverManager may still auto-load the driver (JDBC 4)
                    }
                }
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load aliyun-db.properties: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        if (url == null || url.isBlank()) {
            throw new SQLException("Database URL not configured. Set db.url in aliyun-db.properties.");
        }

        return DriverManager.getConnection(url, username, password);
    }

    public static Properties getProperties() {
        return props;
    }
}
