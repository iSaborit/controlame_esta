package app.controller;

import app.model.User;
import app.model.UserProfileModel;
import app.model.UsernameValidator;
import app.network.NetworkListener;
import app.network.NetworkService;
import app.view.ILoginView;

import java.util.UUID;

public class LoginController implements NetworkListener {
    private ILoginView loginView;
    private UserProfileModel userModel;
    private NetworkService networkService;
    private String pendingUsername;

    private boolean loginPending;

    private Runnable onLoginSuccess;
    private Runnable onLoginError;

    public LoginController(ILoginView loginView, UserProfileModel userModel, NetworkService networkService) {
        this.loginView = loginView;
        this.userModel = userModel;
        this.networkService = networkService;
    }

    public void setOnLoginSuccess(Runnable r) {
        this.onLoginSuccess = r;
    }

    public void setOnLoginError(Runnable r) {
        this.onLoginError = r;
    }

    public void handleLoginSubmit(String requestedUsername) {
        // validate locally, then networkService.checkUsernameUniqueness(...)
        if (!UsernameValidator.isValid(requestedUsername)) {
            loginView.showError("Invalid username.");
            if (onLoginError != null) {
                this.onLoginError.run();
            }
            return;
        }

        this.pendingUsername = requestedUsername;
        loginView.clearError();
        loginView.setSubmitDisabled(true); // while waiting for answer

        this.loginPending = true;
        networkService.checkUsernameUniqueness(requestedUsername);
    }

    public void onUsernameValidated(String username) {
        User me = new User(UUID.randomUUID().toString(), username, null);
        me.setPort(this.networkService.getPort());
        this.userModel.setCurrentUser(me);
        this.userModel.setConnected(true);

        this.networkService.startPresenceBroadcast(me);
        this.networkService.sendDiscoverRequest(me.getId(), me.getUsername());

        loginView.hideView(); // redondant?
        assert this.onLoginSuccess != null : "onLoginSuccess must not be null";
        this.onLoginSuccess.run();
    }

    public void onUsernameRejected(String reason) {
        if (onLoginError != null) {
            this.onLoginError.run();
        }
        loginView.showError(reason);
    }

    @Override
    public void onPeerAnnounced(User user) {
        // LAYOUT ONLY: not used during login
    }

    @Override
    public void onPeerRenamed(String userId, String newName) {
        // LAYOUT ONLY: not used during login
    }

    @Override
    public void onPeerDisconnected(String userId) {
        // LAYOUT ONLY: not used during login
    }

    @Override
    public void onUsernameCheckResult(boolean available) {
        if (!this.loginPending)
            return; // ignore no-login requests (e.g. rename request)
        this.loginPending = false;

        loginView.setSubmitDisabled(false); // re-activate button

        if (available) {
            this.onUsernameValidated(pendingUsername);
        } else {
            this.onUsernameRejected("Username is already in use.");
        }
    }
}
