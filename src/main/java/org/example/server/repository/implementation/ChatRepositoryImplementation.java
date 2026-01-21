package org.example.server.repository.implementation;

import org.example.server.database.DatabaseConnectionManager;
import org.example.server.domain.Chat;
import org.example.server.repository.ChatRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class ChatRepositoryImplementation implements ChatRepository {

    // SQL statements - simple schema assumed
    private static final String INSERT_CHAT = "INSERT INTO chats(chat_id, type, name, avatar, creator_id, created_at, last_message_id, priority) VALUES (?,?,?,?,?,?,?,?)";
    private static final String UPDATE_CHAT = "UPDATE chats SET type=?, name=?, avatar=?, creator_id=?, created_at=?, last_message_id=?, priority=? WHERE chat_id=?";
    private static final String SELECT_CHAT = "SELECT chat_id, type, name, avatar, creator_id, created_at, last_message_id, priority FROM chats WHERE chat_id=?";
    private static final String SELECT_MEMBERS = "SELECT user_id FROM chat_members WHERE chat_id=?";
    private static final String SELECT_CHATS_BY_MEMBER = "SELECT c.chat_id, c.type, c.name, c.avatar, c.creator_id, c.created_at, c.last_message_id, c.priority FROM chats c JOIN chat_members m ON c.chat_id = m.chat_id WHERE m.user_id = ?";
    private static final String INSERT_MEMBER = "INSERT INTO chat_members(chat_id, user_id) VALUES (?,?)";
    private static final String DELETE_MEMBER = "DELETE FROM chat_members WHERE chat_id=? AND user_id=?";
    private static final String COUNT_MEMBER = "SELECT COUNT(1) FROM chat_members WHERE chat_id=? AND user_id=?";
    private static final String UPDATE_LAST_MESSAGE = "UPDATE chats SET last_message_id=? WHERE chat_id=?";
    private static final String DELETE_CHAT_MEMBERS = "DELETE FROM chat_members WHERE chat_id=?";
    private static final String DELETE_CHAT = "DELETE FROM chats WHERE chat_id=?";

    public ChatRepositoryImplementation() {
        // ensure driver is loaded if necessary (for MySQL example)
        try {
            // Try MySQL driver first; if not present it's fine - DriverManager will locate any driver on classpath
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) { }
    }

    @Override
    public Chat save(Chat chat) {
        // try update first; if no rows updated, insert
        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            // attempt update
            try (PreparedStatement ps = conn.prepareStatement(UPDATE_CHAT)) {
                ps.setString(1, chat.getType().name());
                ps.setString(2, chat.getName());
                ps.setString(3, chat.getAvatar());
                ps.setString(4, chat.getCreatorId());
                ps.setTimestamp(5, chat.getCreatedAt() == null ? new Timestamp(System.currentTimeMillis()) : Timestamp.valueOf(chat.getCreatedAt()));
                ps.setString(6, chat.getLastMessageId());
                ps.setShort(7, chat.getSettings() != null ? chat.getSettings().getPriority() : 0);
                ps.setString(8, chat.getChatId());
                int updated = ps.executeUpdate();
                if (updated > 0) {
                    // update members: simple strategy - delete existing and re-insert
                    replaceMembers(conn, chat);
                    return chat;
                }
            }

            // insert
            try (PreparedStatement ps = conn.prepareStatement(INSERT_CHAT)) {
                ps.setString(1, chat.getChatId());
                ps.setString(2, chat.getType().name());
                ps.setString(3, chat.getName());
                ps.setString(4, chat.getAvatar());
                ps.setString(5, chat.getCreatorId());
                ps.setTimestamp(6, chat.getCreatedAt() == null ? new Timestamp(System.currentTimeMillis()) : Timestamp.valueOf(chat.getCreatedAt()));
                ps.setString(7, chat.getLastMessageId());
                ps.setShort(8, chat.getSettings() != null ? chat.getSettings().getPriority() : 0);
                ps.executeUpdate();
            }

            replaceMembers(conn, chat);
            return chat;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save chat: " + e.getMessage(), e);
        }
    }

    private void replaceMembers(Connection conn, Chat chat) throws SQLException {
        // delete existing members then insert current set
        try (PreparedStatement del = conn.prepareStatement(DELETE_CHAT_MEMBERS)) {
            del.setString(1, chat.getChatId());
            del.executeUpdate();
        }
        Set<String> members = chat.getMemberIds();
        if (members == null || members.isEmpty()) return;
        try (PreparedStatement ins = conn.prepareStatement(INSERT_MEMBER)) {
            for (String member : members) {
                ins.setString(1, chat.getChatId());
                ins.setString(2, member);
                try {
                    ins.executeUpdate();
                } catch (SQLException ex) {
                    // ignore duplicate inserts or other member-level issues
                }
            }
        }
    }

    @Override
    public Optional<Chat> findById(String chatId) {
        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(SELECT_CHAT)) {
                ps.setString(1, chatId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return Optional.empty();
                    String id = rs.getString("chat_id");
                    Chat.ChatType type = Chat.ChatType.valueOf(rs.getString("type"));
                    String name = rs.getString("name");
                    String avatar = rs.getString("avatar");
                    String creatorId = rs.getString("creator_id");
                    Timestamp createdTs = rs.getTimestamp("created_at");
                    LocalDateTime createdAt = createdTs == null ? null : createdTs.toLocalDateTime();
                    String lastMessageId = rs.getString("last_message_id");
                    short priority = 0;
                    try { priority = rs.getShort("priority"); } catch (SQLException ignored) {}

                    Chat.ChatSettings settings = new Chat.ChatSettings.Builder().withPriority(priority).build();
                    Chat chat = new Chat(id, type, name, avatar, creatorId, settings);
                    chat.setCreatedAt(createdAt);
                    chat.setLastMessageId(lastMessageId == null ? "" : lastMessageId);

                    // members
                    try (PreparedStatement mps = conn.prepareStatement(SELECT_MEMBERS)) {
                        mps.setString(1, chatId);
                        try (ResultSet mrs = mps.executeQuery()) {
                            while (mrs.next()) {
                                String userId = mrs.getString("user_id");
                                chat.addMemberId(userId);
                            }
                        }
                    }
                    return Optional.of(chat);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find chat by id: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Chat> findByMemberId(String userId) {
        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(SELECT_CHATS_BY_MEMBER)) {
                ps.setString(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    List<Chat> list = new ArrayList<>();
                    while (rs.next()) {
                        String id = rs.getString("chat_id");
                        Chat.ChatType type = Chat.ChatType.valueOf(rs.getString("type"));
                        String name = rs.getString("name");
                        String avatar = rs.getString("avatar");
                        String creatorId = rs.getString("creator_id");
                        Timestamp createdTs = rs.getTimestamp("created_at");
                        LocalDateTime createdAt = createdTs == null ? null : createdTs.toLocalDateTime();
                        String lastMessageId = rs.getString("last_message_id");
                        short priority = 0;
                        try { priority = rs.getShort("priority"); } catch (SQLException ignored) {}

                        Chat.ChatSettings settings = new Chat.ChatSettings.Builder().withPriority(priority).build();
                        Chat chat = new Chat(id, type, name, avatar, creatorId, settings);
                        chat.setCreatedAt(createdAt);
                        chat.setLastMessageId(lastMessageId == null ? "" : lastMessageId);

                        // fetch members for each chat
                        try (PreparedStatement mps = conn.prepareStatement(SELECT_MEMBERS)) {
                            mps.setString(1, id);
                            try (ResultSet mrs = mps.executeQuery()) {
                                while (mrs.next()) {
                                    chat.addMemberId(mrs.getString("user_id"));
                                }
                            }
                        }

                        list.add(chat);
                    }
                    return list;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find chats by member id: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateLastMessage(String chatId, String messageId) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement ps = conn.prepareStatement(UPDATE_LAST_MESSAGE)) {
            ps.setString(1, messageId);
            ps.setString(2, chatId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update last message: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(String chatId) {
        if (chatId == null || chatId.isBlank()) return;

        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            // 1) delete members first (avoid FK constraint issues)
            try (PreparedStatement ps = conn.prepareStatement(DELETE_CHAT_MEMBERS)) {
                ps.setString(1, chatId);
                ps.executeUpdate();
            }

            // 2) delete chat
            try (PreparedStatement ps = conn.prepareStatement(DELETE_CHAT)) {
                ps.setString(1, chatId);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete chat by id: " + chatId, e);
        }
    }

    @Override
    public void addMember(String chatId, String userId) {
        if (chatId == null || chatId.isBlank() || userId == null || userId.isBlank()) return;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_MEMBER)) {
            ps.setString(1, chatId);
            ps.setString(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            // for coursework: ignore duplicate member inserts
            // (MySQL duplicate key -> SQLState 23000), otherwise rethrow
            if (!"23000".equals(e.getSQLState())) {
                throw new RuntimeException("Failed to add member to chat: " + chatId, e);
            }
        }
    }

    @Override
    public void removeMember(String chatId, String userId) {
        if (chatId == null || chatId.isBlank() || userId == null || userId.isBlank()) return;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_MEMBER)) {
            ps.setString(1, chatId);
            ps.setString(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove member from chat: " + chatId, e);
        }
    }

    @Override
    public boolean isMember(String chatId, String userId) {
        if (chatId == null || chatId.isBlank() || userId == null || userId.isBlank()) return false;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_MEMBER)) {
            ps.setString(1, chatId);
            ps.setString(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check member in chat: " + chatId, e);
        }
    }
}
