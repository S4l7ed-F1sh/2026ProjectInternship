package org.example.server.database;

import org.example.server.config.AliyunDbConfig;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库初始化器
 * 执行 schema.sql 来初始化数据库表结构
 */
@Component
public class DatabaseInitializer {

    @PostConstruct
    public void initializeDatabase() {
        try {
            String schemaSql = loadSchemaSql();
            executeSchema(schemaSql);
            System.out.println("Database schema initialized successfully.");
        } catch (Exception e) {
            System.err.println("Failed to initialize database schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String loadSchemaSql() throws IOException {
        ClassPathResource resource = new ClassPathResource("db/schema.sql");
        StringBuilder sql = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sql.append(line).append("\n");
            }
        }
        return sql.toString();
    }

    private void executeSchema(String schemaSql) throws SQLException {
        try (Connection conn = AliyunDbConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            // 分割 SQL 语句（假设用 ; 分隔）
            String[] statements = schemaSql.split(";");
            for (String sql : statements) {
                sql = sql.trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql);
                }
            }
        }
    }
}
