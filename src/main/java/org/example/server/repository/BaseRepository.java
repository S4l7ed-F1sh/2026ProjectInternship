package org.example.server.repository;

import org.example.server.database.DatabaseConnectionManager;

import java.sql.*;
import java.util.Optional;

/**
 * 抽象基类 BaseRepository，封装通用 CRUD 操作
 */
public abstract class BaseRepository<T> {

    protected Connection getConnection() throws SQLException {
        return DatabaseConnectionManager.getConnection();
    }

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    public Optional<T> findById(String id, String tableName, String idColumn) {
        String sql = "SELECT * FROM " + tableName + " WHERE " + idColumn + " = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding by ID", e);
        }
        return Optional.empty();
    }

    public T save(T entity, String tableName, String insertSql, String updateSql) {
        // 简化实现，实际需要根据实体调整
        String sql = insertSql; // 示例
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            // 设置参数
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving entity", e);
        }
        return entity;
    }

    public void deleteById(String id, String tableName, String idColumn) {
        String sql = "DELETE FROM " + tableName + " WHERE " + idColumn + " = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting by ID", e);
        }
    }
}
