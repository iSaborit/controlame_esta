package app.network.handler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import app.model.User;
import app.network.NetworkListener;
import app.network.protocol.MessageEnvelope;
import app.network.protocol.MessageType;
import app.network.protocol.Payload;
import java.net.InetSocketAddress;
import org.junit.Test;

public class PresenceAnnounceHandlerTest {

    private static class MockNetworkListener implements NetworkListener {
        User announcedUser;

        @Override
        public void onPeerAnnounced(User user) {
            this.announcedUser = user;
        }

        @Override
        public void onPeerRenamed(String userId, String newName) {}

        @Override
        public void onPeerDisconnected(String userId) {}

        @Override
        public void onUsernameCheckResult(boolean available) {}
    }

    @Test
    public void handleValidPresenceAnnounceNotifiesListener() {
        MockNetworkListener mockListener = new MockNetworkListener();
        PresenceAnnounceHandler handler = new PresenceAnnounceHandler(mockListener);

        MessageEnvelope msg = new MessageEnvelope(
                1,
                "1.0",
                MessageType.PRESENCE_ANNOUNCE,
                "uuid-123",
                1L,
                null,
                1000L,
                new Payload("alice", null, null, null, null));
        InetSocketAddress from = new InetSocketAddress("127.0.0.1", 5050);

        handler.handle(msg, from);

        assertNotNull(mockListener.announcedUser);
        assertEquals("uuid-123", mockListener.announcedUser.getId());
        assertEquals("alice", mockListener.announcedUser.getUsername());
        assertEquals(5050, mockListener.announcedUser.getPort());
    }

    @Test
    public void handleNullPayloadDoesNotNotifyListener() {
        MockNetworkListener mockListener = new MockNetworkListener();
        PresenceAnnounceHandler handler = new PresenceAnnounceHandler(mockListener);

        MessageEnvelope msg = new MessageEnvelope(
                1,
                "1.0",
                MessageType.PRESENCE_ANNOUNCE,
                "uuid-123",
                1L,
                null,
                1000L,
                null);
        InetSocketAddress from = new InetSocketAddress("127.0.0.1", 5050);

        handler.handle(msg, from);

        assertNull(mockListener.announcedUser);
    }
}
