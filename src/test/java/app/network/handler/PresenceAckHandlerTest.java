package app.network.handler;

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

public class PresenceAckHandlerTest {
    private MockNetworkService mockNet;
    private UserProfileModel userModel;
    private PresenceAckHandler handler;

    @Before
    public void setUp() throws Exception {
        mockNet = new MockNetworkService();
        userModel = new UserProfileModel();
        handler = new PresenceAckHandler(mockNet, userModel);

        User me = new User("me-1", "alice", InetAddress.getByName("127.0.0.1"));
        me.setPort(5000);
        userModel.setCurrentUser(me);
        userModel.setConnected(true);
    }

    @Test
    public void ignoresAckWithoutInReplyToOrPeers() throws Exception {
        MessageEnvelope msg = new MessageEnvelope(1, "id-1", MessageType.PRESENCE_ACK, "peer-1", 10L, null, 0L,
                new Payload(null, null, null, null, List.of()));
        InetSocketAddress from = new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 5001);

        handler.handle(msg, from);

        assertNull(mockNet.lastUsers);
    }

    @Test
    public void forwardsValidPeersExcludingSelf() throws Exception {
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        Payload.PeerInfo selfInfo = new Payload.PeerInfo("me-1", "alice", 100L, localhost, 5000);
        Payload.PeerInfo senderInfo = new Payload.PeerInfo("peer-1", "bob", 200L, localhost, 5001);
        Payload.PeerInfo otherInfo = new Payload.PeerInfo("peer-2", "charlie", 300L, localhost, 5002);

        MessageEnvelope msg = new MessageEnvelope(1, "id-2", MessageType.PRESENCE_ACK, "peer-1", 10L, 99L, 0L,
                new Payload(null, null, null, null, List.of(selfInfo, senderInfo, otherInfo)));
        InetSocketAddress from = new InetSocketAddress(localhost, 5001);

        handler.handle(msg, from);

        assertEquals(Long.valueOf(99L), mockNet.lastInReplyTo);
        assertNotNull(mockNet.lastUsers);
        assertEquals(2, mockNet.lastUsers.size());
        assertEquals("bob", mockNet.lastUsers.get(0).getUsername());
        assertEquals("charlie", mockNet.lastUsers.get(1).getUsername());
    }

    private static class MockNetworkService implements NetworkService {
        Long lastInReplyTo;
        List<User> lastUsers;

        @Override
        public void onPresenceAck(Long inReplyTo, List<User> users) {
            this.lastInReplyTo = inReplyTo;
            this.lastUsers = users;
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
        public void sendPresenceAck(String responderId, String username, InetSocketAddress to, long forSeq,
                List<Payload.PeerInfo> peers) {
        }

        @Override
        public int getPort() {
            return 5000;
        }
    }
}
