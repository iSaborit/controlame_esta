package app.controller;

import static org.junit.Assert.fail;

import java.net.InetSocketAddress;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import app.model.ContactListModel;
import app.model.ContactListModelTest;
import app.model.InvalidUsernameException;
import app.model.User;
import app.model.UserProfileModel;
import app.network.NetworkListener;
import app.network.NetworkService;
import app.network.protocol.Payload.PeerInfo;
import app.view.IContactListView;

import static org.junit.Assert.*;

public class ContactControllerTest {

    private MockContactListView mockView;
    private MockNetworkService mockNet;
    private UserProfileModel userModel;
    private ContactController controller;
    private ContactListModel contactListModel;

    @Before
    public void setUp() {
        mockView = new MockContactListView();
        mockNet = new MockNetworkService();
        userModel = new UserProfileModel();
        userModel.setCurrentUser(new User("id-1", "old_username", null));
        userModel.setConnected(true);
        contactListModel = new ContactListModel();
        controller = new ContactController(mockView, contactListModel, userModel, mockNet);
    }

    @Test
    public void changeUsernameUpdatesModelAndNotifiesNetwork() {
        try {
            controller.handleChangeUsername("new_username");
            controller.onUsernameCheckResult(true);
        } catch (InvalidUsernameException e) {
            fail("Unexpected InvalidUsernameException: " + e.getMessage());
        }

        assertEquals("new_username", mockNet.checkingUsernameUniquenessOf);
        assertEquals("old_username", mockNet.sentOldUsername);
        assertEquals("new_username", mockNet.sentNewUsername);
        assertEquals("new_username", userModel.getCurrentUser().getUsername());
    }

    @Test
    public void disconnectNotifiesNetworkAndUpdatesView() {
        // TODO: mock IContactListView and NetworkService, verify disconnect flow
    }

    private class MockContactListView implements IContactListView {

        @Override
        public void showError(String message) {
        }

        @Override
        public void clearError() {
        }

    }

    private class MockNetworkService implements NetworkService {
        String checkingUsernameUniquenessOf = null;
        String pendingUsernameToChange;
        String sentOldUsername;
        String sentNewUsername;

        @Override
        public void checkUsernameUniqueness(String username) {
            this.checkingUsernameUniquenessOf = username;
            this.pendingUsernameToChange = username;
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
            this.sentOldUsername = oldUsername;
            this.sentNewUsername = newUsername;
            try {
                user.setUsername(newUsername);
            } catch (InvalidUsernameException e) {
                fail("Unexpected InvalidUsernameException: " + e.getMessage());
            }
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
                List<PeerInfo> peers) {
        }

        @Override
        public void onPresenceAck(Long inReplyTo, List<User> users) {
        }

        @Override
        public int getPort() {
            return 0;
        }

    }

}
