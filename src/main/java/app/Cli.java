package app;

import app.controller.ContactController;
import app.controller.LoginController;
import app.model.ContactListModel;
import app.model.UserProfileModel;
import app.network.protocol.MessageType;
import app.network.NetworkManager;
import app.network.handler.HandlerRegistry;
import app.network.handler.MessageHandler;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import app.view.cli.CliContactListView;
import app.view.cli.CliLoginView;

public class Cli {
    private CliLoginView loginView;
    private LoginController loginController;

    private CliContactListView contactView;
    private ContactController contactController;
    private ContactListModel contactListModel;
    private UserProfileModel userModel;

    public void start() {
        AppConfig config = AppConfig.defaults();
        this.userModel = new UserProfileModel();
        this.contactListModel = new ContactListModel();
        NetworkManager networkManager = new NetworkManager(config);

        this.loginView = new CliLoginView();
        this.contactView = new CliContactListView();
        contactListModel.addObserver(this.contactView);

        loginController = new LoginController(loginView, userModel, networkManager);
        this.contactController = new ContactController(contactView, contactListModel, userModel, networkManager);

        // Flow: network -> controller -> model -> view (no direct network -> model)
        networkManager.addNetworkListener(loginController);
        networkManager.addNetworkListener(contactController);
        Map<MessageType, MessageHandler> handlers = HandlerRegistry.build(this.contactController, networkManager,
                userModel, contactListModel);
        networkManager.registerAllHandlers(handlers);

        networkManager.startListening();
        loginPhase();
        chatPhase();
        return;
    }

    private boolean loginPhase() {
        loginView.showWelcome();

        while (true) {
            String u = loginView.getUsernameInput();
            if (u == null) {
                return false;
            }

            CompletableFuture<Boolean> attempt = new CompletableFuture<>();
            loginController.setOnLoginSuccess(() -> attempt.complete(true));
            loginController.setOnLoginError(() -> attempt.complete(false));

            loginController.handleLoginSubmit(u);

            if (attempt.join()) {
                return true;
            }
        }
    }

    private void chatPhase() {
        while (true) {
            contactView.welcomeMessage();
            Optional<String[]> line = contactView.getOptions();
            if (line.isEmpty()) {
                continue;
            }
            String[] cmd = line.get();
            switch (cmd[0].toLowerCase()) {
                case "h", "help" -> contactView.helpMessage();
                case "list", "ls" -> contactView.showContacts(contactListModel.getContacts());
                case "info" -> contactView.showUserInfo(userModel.getCurrentUser());
                case "q", "quit", "exit" -> {
                    contactController.handleLogout();
                    contactView.exitMessage();
                    System.exit(0);
                }
                case "logout" -> {
                    contactController.handleLogout();
                    contactView.clearError();
                    if (!loginPhase()) {
                        return;
                    }
                }
                case "rename" -> {
                    if (cmd.length == 2) {
                        try {
                            contactController.handleChangeUsername(cmd[1]);
                            contactView.renameUsernameMessage(cmd[1]);
                        } catch (app.model.InvalidUsernameException e) {
                            // Error already shown on contactView
                        }
                    } else {
                        contactView.warn("Rename usage:\n\t> rename <new_username>");
                    }
                }
                default -> contactView.warn("Unknown command.");
            }
        }
    }

    public static void main(String[] args) {
        new Cli().start();
    }
}
