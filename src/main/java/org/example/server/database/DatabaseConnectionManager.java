package org.example.server.database;

import org.example.server.config.AliyunDbConfig;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 数据库连接管理器
 * 提供数据库连接的获取和管理
 */
public class DatabaseConnectionManager {

    /**
     * 获取数据库连接
     * @return Connection 对象
     * @throws SQLException 如果连接失败
     */
    public static Connection getConnection() throws SQLException {
        return AliyunDbConfig.getConnection();
    }

    /**
     * 关闭连接
     * @param conn 要关闭的连接
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Failed to close connection: " + e.getMessage());
            }
        }
    }

    /**
     * 测试数据库连接
     * @return true 如果连接成功
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn.isValid(5); // 5秒超时
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
}
