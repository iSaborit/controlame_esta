package app.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.UUID;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.model.Conversation;
import app.model.EMessageStatus;
import app.model.Message;

public class MockDataSeederTest {
    private String testDbId;
    private Database db;
    private ChatRepository repo;

    @Before
    public void setUp() throws Exception {
        testDbId = "test_" + UUID.randomUUID().toString();
        db = new Database(testDbId);
        db.init();
        repo = new ChatRepository(db);
    }

    @After
    public void tearDown() throws Exception {
        for (String suffix : new String[]{"", "-wal", "-shm"}) {
            Files.deleteIfExists(Path.of("chat_" + testDbId + ".db" + suffix));
        }
    }

    @Test
    public void seedAsAlicePersistsUsersConversationAndMessages() throws Exception {
        MockDataSeeder.seed(db, true);

        assertEquals(1, queryIsSelf("iwannacontrolyou"));
        assertEquals(0, queryIsSelf("pucarreglarlatevacasa"));
        assertEquals("pucarreglarlatevacasa", querySinglePeerId());

        List<Conversation> conversations = repo.findAllConversations();
        assertEquals(1, conversations.size());

        List<Message> messages = repo.findMessagesByConversation("conv-alice-bob");
        assertEquals(4, messages.size());
        assertEquals(EMessageStatus.SENT, messages.get(0).getStatus());
        assertEquals(EMessageStatus.RECEIVED, messages.get(1).getStatus());
        assertEquals(EMessageStatus.SENT, messages.get(2).getStatus());
        assertEquals(EMessageStatus.RECEIVED, messages.get(3).getStatus());
        assertTrue(messages.get(0).getTimestampLong() < messages.get(3).getTimestampLong());
    }

    @Test
    public void seedAsBobFlipsSelfAndMessageStatuses() throws Exception {
        MockDataSeeder.seed(db, false);

        assertEquals(0, queryIsSelf("iwannacontrolyou"));
        assertEquals(1, queryIsSelf("pucarreglarlatevacasa"));
        assertEquals("iwannacontrolyou", querySinglePeerId());

        List<Message> messages = repo.findMessagesByConversation("conv-alice-bob");
        assertEquals(4, messages.size());
        assertEquals(EMessageStatus.RECEIVED, messages.get(0).getStatus());
        assertEquals(EMessageStatus.SENT, messages.get(1).getStatus());
        assertEquals(EMessageStatus.RECEIVED, messages.get(2).getStatus());
        assertEquals(EMessageStatus.SENT, messages.get(3).getStatus());
    }

    @Test
    public void seedIsIdempotent() throws Exception {
        MockDataSeeder.seed(db, true);
        MockDataSeeder.seed(db, true);

        assertEquals(2, queryCount("users"));
        assertEquals(1, queryCount("conversations"));
        assertEquals(4, queryCount("messages"));
    }

    private int queryIsSelf(String userId) throws Exception {
        try (Connection conn = db.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT is_self FROM users WHERE id = ?")) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue("Expected user " + userId + " to exist", rs.next());
                return rs.getInt("is_self");
            }
        }
    }

    private String querySinglePeerId() throws Exception {
        try (Connection conn = db.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT peer_id FROM conversations");
                ResultSet rs = ps.executeQuery()) {
            assertTrue("Expected conversation to exist", rs.next());
            return rs.getString("peer_id");
        }
    }

    private int queryCount(String table) throws Exception {
        try (Connection conn = db.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM " + table);
                ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            return rs.getInt(1);
        }
    }
}
