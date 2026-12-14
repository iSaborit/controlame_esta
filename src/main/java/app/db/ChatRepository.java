package app.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import app.model.Conversation;
import app.model.EMessageStatus;
import app.model.Message;
import app.model.User;

/**
 * ChatRepository
 */
public class ChatRepository {
    private final Database db;

    public ChatRepository(Database db) {
        this.db = db;
    }

    public List<Conversation> findAllConversations() throws StorageException {
        List<Conversation> list = new ArrayList<>();
        String query = "SELECT id, peer_id, created_at, updated_at FROM conversations ORDER BY updated_at DESC";
        try (Connection conn = db.getConnection();
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                String id = rs.getString("id");
                String peerId = rs.getString("peer_id");
                long createdAt = rs.getLong("created_at");
                long updatedAt = rs.getLong("updated_at");
                list.add(new Conversation(id, peerId, createdAt, updatedAt));
            }
        } catch (SQLException e) {
            throw new StorageException("Connection to DB failed.", e);
        }

        return list;
    }

    public List<Message> findMessagesByConversation(String conversationId) throws StorageException {
        List<Message> list = new ArrayList<>();
        String query = "SELECT id, sender_id, content, status, timestamp FROM messages WHERE conversation_id = ? ORDER BY timestamp ASC";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(query);) {
            ps.setString(1, conversationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("id");
                    String senderId = rs.getString("sender_id");
                    String content = rs.getString("content");
                    String status = rs.getString("status");
                    long timestamp = rs.getLong("timestamp");
                    list.add(new Message(id, conversationId, senderId, content, status, timestamp));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error getting messages.", e);
        }
        return list;
    }

    public void saveMessage(User peer, Message message) throws StorageException {
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            saveMessageInTransaction(conn, peer, message);
        } catch (SQLException e) {
            throw new StorageException("Error saving message.", e);
        }
    }

    private void saveMessageInTransaction(Connection conn, User peer, Message message) throws SQLException {
        try {
            String convId = findConversationId(conn, peer.getId());
            if (convId == null) {
                convId = createConversation(conn, peer, message.getTimestampLong());
            }
            insertMessage(conn, convId, message);
            updateConversationTimestamp(conn, convId, message.getTimestampLong());
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    private String findConversationId(Connection conn, String peerId) throws SQLException {
        String sql = "SELECT id FROM conversations WHERE peer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, peerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("id") : null;
            }
        }
    }

    private void insertMessage(Connection conn, String convId, Message msg) throws SQLException {
        String sql = "INSERT INTO messages (id, conversation_id, sender_id, content, status, timestamp) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, msg.getId());
            ps.setString(2, convId);
            ps.setString(3, msg.getSenderId());
            ps.setString(4, msg.getContent());
            ps.setString(5, msg.getStatus().name());
            ps.setLong(6, msg.getTimestampLong());
            ps.executeUpdate();
        }
    }

    public void updateMessageStatus(String messageId, EMessageStatus status) throws StorageException {
        String sql = "UPDATE messages SET status = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, messageId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Error updating message status.", e);
        }
    }

    private String createConversation(Connection conn, User peer, long timestamp) throws SQLException {
        upsertUser(conn, peer);
        String convId = UUID.randomUUID().toString();
        String sql = "INSERT INTO conversations (id, peer_id, created_at, updated_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, convId);
            ps.setString(2, peer.getId());
            ps.setLong(3, timestamp);
            ps.setLong(4, timestamp);
            ps.executeUpdate();
        }
        return convId;
    }

    private void upsertUser(Connection conn, User peer) throws SQLException {
        String sql = """
                INSERT INTO users (id, username, ip_address, port, last_seen, is_self)
                VALUES (?, ?, ?, ?, ?, 0)
                ON CONFLICT(id) DO UPDATE SET
                    username = excluded.username,
                    ip_address = excluded.ip_address,
                    port = excluded.port,
                    last_seen = excluded.last_seen
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, peer.getId());
            ps.setString(2, peer.getUsername());
            ps.setString(3, peer.getIpAddress() != null ? peer.getIpAddress().getHostAddress() : null);
            ps.setInt(4, peer.getPort());
            ps.setLong(5, peer.getLastSeen());
            ps.executeUpdate();
        }
    }

    private void updateConversationTimestamp(Connection conn, String convId, long timestamp) throws SQLException {
        String sql = "UPDATE conversations SET updated_at = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, timestamp);
            ps.setString(2, convId);
            ps.executeUpdate();
        }
    }
}
