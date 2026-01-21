package org.example.server.repository.implementation;

import org.example.server.database.DatabaseConnectionManager;
import org.example.server.domain.Message;
import org.example.server.repository.MessageRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MessageRepositoryImplementation implements MessageRepository {

    private Message mapRow(ResultSet rs) throws SQLException {
        String messageId = rs.getString("message_id");
        String senderId = rs.getString("sender_id");
        String chatId = rs.getString("chat_id");
        String typeStr = rs.getString("type");
        Message.MessageType type = null;
        if (typeStr != null) {
            try { type = Message.MessageType.valueOf(typeStr); } catch (IllegalArgumentException ignored) {}
        }
        String content = rs.getString("content");
        Timestamp ts = rs.getTimestamp("timestamp");
        LocalDateTime timestamp = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        String statusStr = rs.getString("status");
        Message.MessageStatus status = null;
        if (statusStr != null) {
            try { status = Message.MessageStatus.valueOf(statusStr); } catch (IllegalArgumentException ignored) {}
        }
        String parentId = rs.getString("parent_id");

        return Message.builder()
                .messageId(messageId)
                .senderId(senderId)
                .chatId(chatId)
                .type(type)
                .content(content)
                .timestamp(timestamp)
                .status(status)
                .parentId(parentId)
                .build();
    }

    @Override
    public Message save(Message message) {
        String sql = "INSERT INTO messages (message_id, sender_id, chat_id, type, content, timestamp, status, parent_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE sender_id=VALUES(sender_id), chat_id=VALUES(chat_id), type=VALUES(type), " +
                "content=VALUES(content), timestamp=VALUES(timestamp), status=VALUES(status), parent_id=VALUES(parent_id)";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, message.getMessageId());
            ps.setString(2, message.getSenderId());
            ps.setString(3, message.getChatId());
            ps.setString(4, message.getType() != null ? message.getType().name() : null);
            ps.setString(5, message.getContent());
            LocalDateTime ts = message.getTimestamp() != null ? message.getTimestamp() : LocalDateTime.now();
            ps.setTimestamp(6, Timestamp.valueOf(ts));
            ps.setString(7, message.getStatus() != null ? message.getStatus().name() : null);
            ps.setString(8, message.getParentId());
            ps.executeUpdate();
            return message;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save message", e);
        }
    }

    @Override
    public Optional<Message> findById(String messageId) {
        String sql = "SELECT * FROM messages WHERE message_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, messageId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find message by id", e);
        }
    }

    @Override
    public List<Message> findByChatId(String chatId) {
        String sql = "SELECT * FROM messages WHERE chat_id = ? ORDER BY timestamp ASC";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, chatId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Message> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find messages by chat id", e);
        }
    }

    @Override
    public List<Message> findBySenderId(String senderId, int limit, int offset) {
        String sql = "SELECT * FROM messages WHERE sender_id = ? ORDER BY timestamp DESC LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, senderId);
            ps.setInt(2, Math.max(0, limit));
            ps.setInt(3, Math.max(0, offset));
            try (ResultSet rs = ps.executeQuery()) {
                List<Message> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find messages by sender id", e);
        }
    }

    @Override
    public void updateStatus(String messageId, Message.MessageStatus status) {
        String sql = "UPDATE messages SET status = ? WHERE message_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status != null ? status.name() : null);
            ps.setString(2, messageId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update message status", e);
        }
    }

    @Override
    public void deleteById(String messageId) {
        String sql = "DELETE FROM messages WHERE message_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, messageId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete message", e);
        }
    }

    @Override
    public long countByChatId(String chatId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE chat_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, chatId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
                return 0L;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count messages by chat id", e);
        }
    }

    @Override
    public void markAsDelivered(String messageId, String userId) {
        String sql = "INSERT INTO message_deliveries (message_id, user_id, delivered_at) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE delivered_at = VALUES(delivered_at)";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, messageId);
            ps.setString(2, userId);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to mark message as delivered", e);
        }
    }

    @Override
    public void markAsRead(String messageId, String userId) {
        String sql = "INSERT INTO message_reads (message_id, user_id, read_at) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE read_at = VALUES(read_at)";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, messageId);
            ps.setString(2, userId);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to mark message as read", e);
        }
    }
}
