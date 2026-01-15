package org.example.repository.aliDatabaseImpl;

import org.example.domain.Friendship;
import org.example.repository.FriendshipRepository;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class FriendshipRepositoryAli implements FriendshipRepository {
    private static final String PROPS = "aliyun-db.properties";

    private static Properties loadProps() {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(PROPS)) {
            if (in == null) {
                throw new RuntimeException("Cannot find " + PROPS + " on classpath");
            }
            Properties p = new Properties();
            p.load(in);
            return p;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load " + PROPS, e);
        }
    }

    private static Connection getConnection() throws SQLException {
        Properties props = loadProps();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.username");
        String password = props.getProperty("db.password");
        String driver = props.getProperty("db.driver");
        if (url == null) {
            throw new RuntimeException("db.url not configured in " + PROPS);
        }
        if (driver != null && !driver.trim().isEmpty()) {
            try {
                Class.forName(driver.trim());
            } catch (ClassNotFoundException ignored) {
                // If driver class not found, let DriverManager try with JDBC URL; warn silently
            }
        }
        return DriverManager.getConnection(url, user, password);
    }

    private Friendship mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String userId = rs.getString("user_id");
        String friendId = rs.getString("friend_id");
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();

        Friendship.FriendshipStatus status = null;
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            try {
                status = Friendship.FriendshipStatus.valueOf(statusStr);
            } catch (IllegalArgumentException ignored) {
            }
        }

        String alias = null;
        try {
            alias = rs.getString("alias");
        } catch (SQLException ignored) {
        }
        boolean isStarred = false;
        boolean isMuted = false;
        try {
            isStarred = rs.getBoolean("is_starred");
        } catch (SQLException ignored) {
        }
        try {
            isMuted = rs.getBoolean("is_muted");
        } catch (SQLException ignored) {
        }

        Friendship.FriendshipBuilder builder = Friendship.builder()
                .id(id)
                .userId(userId)
                .friendId(friendId)
                .createdAt(createdAt)
                .status(status)
                .alias(alias)
                .isStarred(isStarred)
                .isMuted(isMuted);

        return builder.build();
    }

    @Override
    public Friendship save(Friendship friendship) {
        String sql = "INSERT INTO friendships (id, user_id, friend_id, status, created_at, alias, is_starred, is_muted) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE user_id=VALUES(user_id), friend_id=VALUES(friend_id), status=VALUES(status), " +
                "created_at=VALUES(created_at), alias=VALUES(alias), is_starred=VALUES(is_starred), is_muted=VALUES(is_muted)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, friendship.getId());
            ps.setString(2, friendship.getUserId());
            ps.setString(3, friendship.getFriendId());
            ps.setString(4, friendship.getStatus() != null ? friendship.getStatus().name() : null);
            LocalDateTime ca = friendship.getCreatedAt() != null ? friendship.getCreatedAt() : LocalDateTime.now();
            ps.setTimestamp(5, Timestamp.valueOf(ca));
            ps.setString(6, friendship.getAlias());
            ps.setBoolean(7, friendship.isStarred());
            ps.setBoolean(8, friendship.isMuted());

            ps.executeUpdate();
            return friendship;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save friendship", e);
        }
    }

    @Override
    public Optional<Friendship> findById(String id) {
        String sql = "SELECT * FROM friendships WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                } else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find friendship by id", e);
        }
    }

    @Override
    public Optional<Friendship> findByUserAndFriend(String userId, String friendId) {
        String sql = "SELECT * FROM friendships WHERE user_id = ? AND friend_id = ? LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, friendId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                } else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find friendship by user and friend", e);
        }
    }

    @Override
    public List<Friendship> findByUserId(String userId, Friendship.FriendshipStatus status) {
        String base = "SELECT * FROM friendships WHERE user_id = ?";
        String sql = status != null ? base + " AND status = ? ORDER BY created_at DESC" : base + " ORDER BY created_at DESC";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            if (status != null) {
                ps.setString(2, status.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Friendship> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find friendships by user id", e);
        }
    }

    @Override
    public void updateStatus(String id, Friendship.FriendshipStatus status) {
        String sql = "UPDATE friendships SET status = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status != null ? status.name() : null);
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update friendship status", e);
        }
    }

    @Override
    public void deleteById(String id) {
        String sql = "DELETE FROM friendships WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete friendship", e);
        }
    }
}
