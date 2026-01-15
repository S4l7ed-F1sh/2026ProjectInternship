package org.example.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Simple config helper to obtain JDBC connections to the Aliyun database.
 * Reads properties from classpath resource `aliyun-db.properties`.
 * Also supports environment variables ALIYUN_DB_URL, ALIYUN_DB_USERNAME, ALIYUN_DB_PASSWORD as fallback.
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
                        Class.forName(driver);
                    } catch (ClassNotFoundException ignored) {
                        // driver not on classpath; DriverManager may still find it if provided via JDBC 4 auto-load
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

        // fallback to environment variables if properties are not set
        if (url == null || url.isBlank()) {
            url = System.getenv("ALIYUN_DB_URL");
        }
        if (username == null || username.isBlank()) {
            username = System.getenv("ALIYUN_DB_USERNAME");
        }
        if (password == null) {
            password = System.getenv("ALIYUN_DB_PASSWORD");
        }

        if (url == null || url.isBlank()) {
            throw new SQLException("Database URL not configured. Set db.url in aliyun-db.properties or ALIYUN_DB_URL env var.");
        }

        return DriverManager.getConnection(url, username, password);
    }

    public static Properties getProperties() {
        return props;
    }
}

