package app.controller;

import app.model.User;
import app.model.UserProfileModel;
import app.network.NetworkListener;
import app.network.NetworkService;
import app.network.protocol.Payload;
import app.view.ILoginView;
import org.junit.Before;
import org.junit.Test;

import java.net.InetSocketAddress;
import java.util.List;

import static org.junit.Assert.*;

public class LoginControllerTest {
    private MockLoginView mockView;
    private MockNetworkService mockNet;
    private UserProfileModel userModel;
    private LoginController controller;

    @Before
    public void setUp() {
        mockView = new MockLoginView();
        mockNet = new MockNetworkService();
        userModel = new UserProfileModel();
        controller = new LoginController(mockView, userModel, mockNet);
    }

    @Test
    public void loginWithInvalidUsernameShowsError() {
        controller.handleLoginSubmit("invalid user!");

        assertEquals("Invalid username.", mockView.lastError);
        assertNull(mockNet.lastCheckedUsername);
    }

    @Test
    public void loginWithValidUsernameStartsNetworkCheck() {
        controller.handleLoginSubmit("alice");

        assertTrue(mockView.submitDisabled);
        assertEquals("alice", mockNet.lastCheckedUsername);
    }

    private static class MockLoginView implements ILoginView {
        String lastError;
        boolean errorCleared;
        boolean submitDisabled;
        boolean hidden;

        @Override
        public void clearError() {
            this.errorCleared = true;
            this.lastError = null;
        }

        @Override
        public void hideView() {
            this.hidden = true;
        }

        @Override
        public void setSubmitDisabled(boolean disabled) {
            this.submitDisabled = disabled;
        }

        @Override
        public void showError(String message) {
            this.lastError = message;
        }
    }

    private static class MockNetworkService implements NetworkService {
        String lastCheckedUsername;
        User broadcastUser;
        String discoverUserId;
        String discoverUsername;
        int port = 5000;

        @Override
        public void checkUsernameUniqueness(String username) {
            this.lastCheckedUsername = username;
        }

        @Override
        public void startPresenceBroadcast(User localUser) {
            this.broadcastUser = localUser;
        }

        @Override
        public void sendDiscoverRequest(String localUserId) {
            this.discoverUserId = localUserId;
        }

        @Override
        public void sendDiscoverRequest(String localUserId, String username) {
            this.discoverUserId = localUserId;
            this.discoverUsername = username;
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
        public void onPresenceAck(Long inReplyTo, List<User> users) {
        }

        @Override
        public int getPort() {
            return port;
        }
    }
}
