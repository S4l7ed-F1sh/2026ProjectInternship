package org.example.server.database;

import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库健康检查器
 * 检查数据库连接和基本表的存在性
 */
@Component
public class DatabaseHealthChecker {

    /**
     * 执行健康检查
     * @return true 如果数据库健康
     */
    public boolean checkHealth() {
        try (Connection conn = DatabaseConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {

            // 检查连接
            if (!conn.isValid(5)) {
                return false;
            }

            // 检查基本表是否存在
            return checkTablesExist(stmt);

        } catch (SQLException e) {
            System.err.println("Database health check failed: " + e.getMessage());
            return false;
        }
    }

    private boolean checkTablesExist(Statement stmt) throws SQLException {
        // 检查主要表是否存在
        String[] tables = {"users", "chats", "chat_members", "messages", "friendships"};

        for (String table : tables) {
            try (ResultSet rs = stmt.executeQuery("SELECT 1 FROM " + table + " LIMIT 1")) {
                // 如果查询成功，表存在
            } catch (SQLException e) {
                // 表不存在或查询失败
                System.err.println("Table " + table + " does not exist or is not accessible: " + e.getMessage());
                return false;
            }
        }

        return true;
    }

    /**
     * 获取数据库状态信息
     * @return 状态字符串
     */
    public String getStatus() {
        boolean healthy = checkHealth();
        return healthy ? "Database is healthy" : "Database is unhealthy";
    }
}
