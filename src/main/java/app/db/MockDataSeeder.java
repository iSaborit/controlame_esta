package app.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import app.model.EMessageStatus;

public class MockDataSeeder {
    public static String userIdFor(boolean isAlice) {
        return isAlice ? "iwannacontrolyou" : "pucarreglarlatevacasa";
    }

    public static void seed(Database db, boolean isAlice) throws StorageException {
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            feedData(conn, isAlice);
        } catch (SQLException e) {
            throw new StorageException("Error seeding mock data.", e);
        }
    }

    public static void feedData(Connection conn, boolean isAlice) throws SQLException {
        try {
            if (isAlice) {
                aliceVonDerLeyen(conn);
            } else {
                bobElManetes(conn);
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    private static void aliceVonDerLeyen(Connection conn) throws SQLException {
        insertUser(conn, "iwannacontrolyou", "aliceLeyend", "127.0.0.1", 5100, true);
        insertUser(conn, "pucarreglarlatevacasa", "bobManoples", "127.0.0.1", 5101, false);

        long now = System.currentTimeMillis();
        insertConversation(conn, "conv-alice-bob", "pucarreglarlatevacasa", now - 180_000L, now);
        insertMessage(conn, "msg-1", "conv-alice-bob", "iwannacontrolyou",
                "Bob, la meva casa s'està caient a trossos...", EMessageStatus.SENT, now - 180_000L);
        insertMessage(conn, "msg-2", "conv-alice-bob", "pucarreglarlatevacasa",
                "Cap problema, porto el martell i la cinta americana.", EMessageStatus.RECEIVED, now - 120_000L);
        insertMessage(conn, "msg-3", "conv-alice-bob", "iwannacontrolyou",
                "Millor que no toquis el quadre elèctric aquest cop.", EMessageStatus.SENT, now - 60_000L);
        insertMessage(conn, "msg-4", "conv-alice-bob", "pucarreglarlatevacasa", "Confia en mi, sóc el manetes.",
                EMessageStatus.RECEIVED, now);
    }

    private static void bobElManetes(Connection conn) throws SQLException {
        insertUser(conn, "iwannacontrolyou", "aliceLeyend", "127.0.0.1", 5100, false);
        insertUser(conn, "pucarreglarlatevacasa", "bobManoples", "127.0.0.1", 5101, true);

        long now = System.currentTimeMillis();
        insertConversation(conn, "conv-alice-bob", "iwannacontrolyou", now - 180_000L, now);
        insertMessage(conn, "msg-1", "conv-alice-bob", "iwannacontrolyou",
                "Bob, la meva casa s'està caient a trossos...", EMessageStatus.RECEIVED, now - 180_000L);
        insertMessage(conn, "msg-2", "conv-alice-bob", "pucarreglarlatevacasa",
                "Cap problema, porto el martell i la cinta americana.", EMessageStatus.SENT, now - 120_000L);
        insertMessage(conn, "msg-3", "conv-alice-bob", "iwannacontrolyou",
                "Millor que no toquis el quadre elèctric aquest cop.", EMessageStatus.RECEIVED, now - 60_000L);
        insertMessage(conn, "msg-4", "conv-alice-bob", "pucarreglarlatevacasa", "Confia en mi, sóc el manetes.",
                EMessageStatus.SENT, now);
    }

    private static void insertUser(Connection conn, String id, String username, String ip, int port, boolean isSelf)
            throws SQLException {
        String sql = """
                INSERT OR IGNORE INTO users (id, username, ip_address, port, last_seen, is_self)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, username);
            ps.setString(3, ip);
            ps.setInt(4, port);
            ps.setLong(5, System.currentTimeMillis());
            ps.setInt(6, isSelf ? 1 : 0);
            ps.executeUpdate();
        }
    }

    private static void insertConversation(Connection conn, String id, String peerId, long createdAt, long updatedAt)
            throws SQLException {
        String sql = """
                INSERT OR IGNORE INTO conversations (id, peer_id, created_at, updated_at)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, peerId);
            ps.setLong(3, createdAt);
            ps.setLong(4, updatedAt);
            ps.executeUpdate();
        }
    }

    private static void insertMessage(Connection conn, String id, String conversationId, String senderId,
            String content, EMessageStatus status, long timestamp) throws SQLException {
        String sql = """
                INSERT OR IGNORE INTO messages (id, conversation_id, sender_id, content, status, timestamp)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, conversationId);
            ps.setString(3, senderId);
            ps.setString(4, content);
            ps.setString(5, status.name());
            ps.setLong(6, timestamp);
            ps.executeUpdate();
        }
    }
}
