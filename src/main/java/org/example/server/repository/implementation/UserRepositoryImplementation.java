package org.example.server.repository.implementation;

import org.example.server.database.DatabaseConnectionManager;
import org.example.server.domain.User;
import org.example.server.repository.UserRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class UserRepositoryImplementation implements UserRepository {
    private static final String INSERT_USER = "INSERT INTO users (user_id, username, email, phone, password, status, created_at, last_seen, avatar) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_USER = "UPDATE users SET username=?, email=?, phone=?, password=?, status=?, last_seen=?, avatar=? WHERE user_id=?";
    private static final String SELECT_USER = "SELECT * FROM users WHERE user_id=?";
    private static final String SELECT_BY_USERNAME = "SELECT * FROM users WHERE username=?";
    private static final String SELECT_BY_EMAIL = "SELECT * FROM users WHERE email=?";
    private static final String SELECT_BY_PHONE = "SELECT * FROM users WHERE phone=?";
    private static final String EXISTS_BY_ID = "SELECT 1 FROM users WHERE user_id=?";
    private static final String EXISTS_BY_USERNAME = "SELECT 1 FROM users WHERE username=?";
    private static final String DELETE_USER = "DELETE FROM users WHERE user_id=?";
    private static final String INSERT_FRIEND = "INSERT INTO user_friends (user_id, friend_id) VALUES (?, ?)";
    private static final String DELETE_FRIEND = "DELETE FROM user_friends WHERE user_id=? AND friend_id=?";
    private static final String SELECT_FRIENDS = "SELECT friend_id FROM user_friends WHERE user_id=?";
    private static final String INSERT_GROUP = "INSERT INTO user_groups (group_id, group_name) VALUES (?, ?) ON DUPLICATE KEY UPDATE group_name=VALUES(group_name)";
    private static final String INSERT_GROUP_MEMBER = "INSERT INTO user_group_members (group_id, user_id) VALUES (?, ?)";
    private static final String DELETE_GROUP_MEMBER = "DELETE FROM user_group_members WHERE group_id=? AND user_id=?";
    private static final String SELECT_GROUPS = "SELECT g.group_name FROM user_groups g JOIN user_group_members gm ON g.group_id = gm.group_id WHERE gm.user_id=?";

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User(
                rs.getString("user_id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : LocalDateTime.now()
        );
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setStatus(rs.getString("status") != null ? User.UserStatus.valueOf(rs.getString("status")) : User.UserStatus.OFFLINE);
        Timestamp lastSeenTs = rs.getTimestamp("last_seen");
        user.setLastSeen(lastSeenTs != null ? lastSeenTs.toLocalDateTime() : null);
        user.setAvatar(rs.getString("avatar"));
        return user;
    }

    @Override
    public User save(User user) {
        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            if (existsById(user.getUserId())) {
                try (PreparedStatement ps = conn.prepareStatement(UPDATE_USER)) {
                    ps.setString(1, user.getUsername());
                    ps.setString(2, user.getEmail());
                    ps.setString(3, user.getPhone());
                    ps.setString(4, user.getPassword());
                    ps.setString(5, user.getStatus() != null ? user.getStatus().name() : null);
                    ps.setTimestamp(6, user.getLastSeen() != null ? Timestamp.valueOf(user.getLastSeen()) : null);
                    ps.setString(7, user.getAvatar());
                    ps.setString(8, user.getUserId());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(INSERT_USER)) {
                    ps.setString(1, user.getUserId());
                    ps.setString(2, user.getUsername());
                    ps.setString(3, user.getEmail());
                    ps.setString(4, user.getPhone());
                    ps.setString(5, user.getPassword());
                    ps.setString(6, user.getStatus() != null ? user.getStatus().name() : User.UserStatus.OFFLINE.name());
                    ps.setTimestamp(7, user.getCreatedAt() != null ? Timestamp.valueOf(user.getCreatedAt()) : Timestamp.valueOf(LocalDateTime.now()));
                    ps.setTimestamp(8, user.getLastSeen() != null ? Timestamp.valueOf(user.getLastSeen()) : null);
                    ps.setString(9, user.getAvatar());
                    ps.executeUpdate();
                }
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user", e);
        }
    }

    @Override
    public Optional<User> findById(String id) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(SELECT_USER)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by id", e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(SELECT_BY_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by username", e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(SELECT_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by email", e);
        }
    }

    @Override
    public Optional<User> findByPhoneNumber(String phoneNumber) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(SELECT_BY_PHONE)) {
            ps.setString(1, phoneNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by phone", e);
        }
    }

    @Override
    public List<User> findUsersByIds(Collection<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new ArrayList<>();
        }
        String placeholders = String.join(",", userIds.stream().map(id -> "?").toList());
        String sql = "SELECT * FROM users WHERE user_id IN (" + placeholders + ")";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            for (String id : userIds) {
                ps.setString(idx++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<User> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find users by ids", e);
        }
    }

    @Override
    public boolean existsById(String id) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(EXISTS_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check user existence", e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(EXISTS_BY_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check username existence", e);
        }
    }

    @Override
    public void updateUsername(String id, String newUsername) {
        String sql = "UPDATE users SET username=? WHERE user_id=?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newUsername);
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update username", e);
        }
    }

    @Override
    public void updatePassword(String id, String newPassword) {
        String sql = "UPDATE users SET password=? WHERE user_id=?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update password", e);
        }
    }

    @Override
    public void updateStatus(String userId, User.UserStatus status) {
        String sql = "UPDATE users SET status=? WHERE user_id=?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status != null ? status.name() : null);
            ps.setString(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update status", e);
        }
    }

    @Override
    public void updateAvatar(String id, String avatar) {
        String sql = "UPDATE users SET avatar=? WHERE user_id=?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, avatar);
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update avatar", e);
        }
    }

    @Override
    public void deleteById(String id) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement deleteFriends = conn.prepareStatement("DELETE FROM user_friends WHERE user_id=? OR friend_id=?"); PreparedStatement deleteGroupMembers = conn.prepareStatement("DELETE FROM user_group_members WHERE user_id=?")) {
            deleteFriends.setString(1, id);
            deleteFriends.setString(2, id);
            deleteFriends.executeUpdate();

            deleteGroupMembers.setString(1, id);
            deleteGroupMembers.executeUpdate();

            try (PreparedStatement deleteUser = conn.prepareStatement(DELETE_USER)) {
                deleteUser.setString(1, id);
                deleteUser.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user", e);
        }
    }

    @Override
    public boolean addFriend(String userId, String friendId) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(INSERT_FRIEND)) {
            ps.setString(1, userId);
            ps.setString(2, friendId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
                return false;
            }
            throw new RuntimeException("Failed to add friend", e);
        }
    }

    @Override
    public boolean removeFriend(String userId, String friendId) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(DELETE_FRIEND)) {
            ps.setString(1, userId);
            ps.setString(2, friendId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove friend", e);
        }
    }

    @Override
    public List<String> getFriends(String userId) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(SELECT_FRIENDS)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> friends = new ArrayList<>();
                while (rs.next()) friends.add(rs.getString("friend_id"));
                return friends;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get friends", e);
        }
    }

    @Override
    public boolean addGroup(String groupId, String groupName) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(INSERT_GROUP)) {
            ps.setString(1, groupId);
            ps.setString(2, groupName);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add group", e);
        }
    }

    @Override
    public boolean removeGroup(String groupId, String groupName) {
        String sql = "DELETE FROM user_groups WHERE group_id=?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement deleteMembers = conn.prepareStatement("DELETE FROM user_group_members WHERE group_id=?"); PreparedStatement deleteGroup = conn.prepareStatement(sql)) {
            deleteMembers.setString(1, groupId);
            deleteMembers.executeUpdate();

            deleteGroup.setString(1, groupId);
            return deleteGroup.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove group", e);
        }
    }

    @Override
    public List<String> getGroups(String userId) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(SELECT_GROUPS)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> groups = new ArrayList<>();
                while (rs.next()) groups.add(rs.getString("group_name"));
                return groups;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get groups", e);
        }
    }
}
