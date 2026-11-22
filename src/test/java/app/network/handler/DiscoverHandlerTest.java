package app.network.handler;

import app.model.ContactListModel;
import app.model.User;
import app.model.UserProfileModel;
import app.network.NetworkListener;
import app.network.NetworkService;
import app.network.protocol.MessageEnvelope;
import app.network.protocol.MessageType;
import app.network.protocol.Payload;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.List;

import static org.junit.Assert.*;

public class DiscoverHandlerTest {
    private MockNetworkService mockNet;
    private UserProfileModel userModel;
    private ContactListModel contactModel;
    private MockNetworkListener mockListener;
    private DiscoverHandler handler;

    @Before
    public void setUp() throws Exception {
        mockNet = new MockNetworkService();
        userModel = new UserProfileModel();
        contactModel = new ContactListModel();
        mockListener = new MockNetworkListener();
        handler = new DiscoverHandler(mockNet, userModel, contactModel, mockListener);

        User me = new User("me-1", "alice", InetAddress.getByName("127.0.0.1"));
        me.setPort(5000);
        userModel.setCurrentUser(me);
        userModel.setConnected(true);
    }

    @Test
    public void ignoresDiscoverWhenDisconnected() throws Exception {
        userModel.setConnected(false);
        MessageEnvelope msg = new MessageEnvelope(1, "id-1", MessageType.DISCOVER_CONTACTS_REQ, "peer-1", 10L, null, 0L,
                Payload.discover("bob"));
        InetSocketAddress from = new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 5001);

        handler.handle(msg, from);

        assertNull(mockNet.lastAckTo);
        assertNull(mockListener.announcedUser);
    }

    @Test
    public void ignoresDiscoverFromSelf() throws Exception {
        MessageEnvelope msg = new MessageEnvelope(1, "id-2", MessageType.DISCOVER_CONTACTS_REQ, "me-1", 10L, null, 0L,
                Payload.discover("alice"));
        InetSocketAddress from = new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 5000);

        handler.handle(msg, from);

        assertNull(mockNet.lastAckTo);
        assertNull(mockListener.announcedUser);
    }

    @Test
    public void sendsPresenceAckWithSelfAndContactsAndAnnouncesSender() throws Exception {
        User bob = new User("peer-2", "bob", InetAddress.getByName("127.0.0.1"));
        bob.setPort(5002);
        contactModel.addContact(bob);

        MessageEnvelope msg = new MessageEnvelope(1, "id-3", MessageType.DISCOVER_CONTACTS_REQ, "peer-3", 42L, null, 0L,
                Payload.discover("charlie"));
        InetSocketAddress from = new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 5003);

        handler.handle(msg, from);

        assertEquals(from, mockNet.lastAckTo);
        assertEquals(42L, mockNet.lastAckSeq);
        assertEquals("me-1", mockNet.lastResponderId);
        assertEquals("alice", mockNet.lastResponderUsername);
        assertNotNull(mockNet.lastPeers);
        assertEquals(2, mockNet.lastPeers.size());

        assertNotNull(mockListener.announcedUser);
        assertEquals("peer-3", mockListener.announcedUser.getId());
        assertEquals("charlie", mockListener.announcedUser.getUsername());
        assertEquals(5003, mockListener.announcedUser.getPort());
    }

    private static class MockNetworkListener implements NetworkListener {
        User announcedUser;

        @Override
        public void onPeerAnnounced(User peer) {
            this.announcedUser = peer;
        }

        @Override
        public void onPeerRenamed(String userId, String newName) {
        }

        @Override
        public void onPeerDisconnected(String userId) {
        }

        @Override
        public void onUsernameCheckResult(boolean available) {
        }
    }

    private static class MockNetworkService implements NetworkService {
        String lastResponderId;
        String lastResponderUsername;
        InetSocketAddress lastAckTo;
        long lastAckSeq;
        List<Payload.PeerInfo> lastPeers;

        @Override
        public void sendPresenceAck(String responderId, String username, InetSocketAddress to, long forSeq,
                List<Payload.PeerInfo> peers) {
            this.lastResponderId = responderId;
            this.lastResponderUsername = username;
            this.lastAckTo = to;
            this.lastAckSeq = forSeq;
            this.lastPeers = peers;
        }

        @Override
        public void checkUsernameUniqueness(String username) {
        }

        @Override
        public void startPresenceBroadcast(User localUser) {
        }

        @Override
        public void sendDiscoverRequest(String localUserId) {
        }

        @Override
        public void sendDiscoverRequest(String localUserId, String username) {
        }

        @Override
        public void sendUsernameChange(User user, String oldUsername, String newUsername) {
        }

        @Override
        public void sendDisconnect(User localUser) {
        }

        @Override
        public void startListening() {
        }

        @Override
        public void stopListening() {
        }

        @Override
        public void addNetworkListener(NetworkListener listener) {
        }

        @Override
        public void removeNetworkListener(NetworkListener listener) {
        }

        @Override
        public void onUsernameTaken(String username, Long inReplyTo) {
        }

        @Override
        public void sendUsernameTaken(InetSocketAddress to, long forSeq, String requestedUsername, String by,
                String responderId) {
        }

        @Override
        public void onPresenceAck(Long inReplyTo, List<User> users) {
        }

        @Override
        public int getPort() {
            return 5000;
        }
    }
}
