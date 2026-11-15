package app;

import app.controller.ContactController;
import app.controller.LoginController;
import app.model.ContactListModel;
import app.model.UserProfileModel;
import app.network.protocol.MessageType;
import app.network.NetworkManager;
import app.network.handler.HandlerRegistry;
import app.network.handler.MessageHandler;
import app.view.ContactListView;
import app.view.LoginView;
import java.util.Map;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        int port = 5000;
        var unnamedArgs = getParameters().getUnnamed();
        if (!unnamedArgs.isEmpty()) {
            try {
                port = Integer.parseInt(unnamedArgs.get(0).trim());
            } catch (NumberFormatException ignored) {}
        } else {
            String portProp = System.getProperty("port");
            if (portProp != null && !portProp.trim().isEmpty()) {
                try {
                    port = Integer.parseInt(portProp.trim());
                } catch (NumberFormatException ignored) {}
            }
        }

        AppConfig config = new AppConfig(port, 1500, 3000);
        UserProfileModel userModel = new UserProfileModel();
        ContactListModel contactListModel = new ContactListModel();
        NetworkManager networkManager = new NetworkManager(config, Platform::runLater);

        LoginView loginView = new LoginView();
        ContactListView contactView = new ContactListView();
        contactListModel.addObserver(contactView);

        LoginController loginController = new LoginController(loginView, userModel, networkManager);
        ContactController contactController = new ContactController(contactView, contactListModel, userModel, networkManager);

        // Flow: network -> controller -> model -> view (no direct network -> model)
        networkManager.addNetworkListener(loginController);
        networkManager.addNetworkListener(contactController);
        Map<MessageType, MessageHandler> handlers = HandlerRegistry.build(contactController, networkManager,
                userModel, contactListModel);
        networkManager.registerAllHandlers(handlers);

        loginView.setOnLoginSubmit(loginController::handleLoginSubmit);
        contactView.setOnChangeUsername(contactController::handleChangeUsername);

        contactView.setOnLogout(() -> {
            contactController.handleLogout();
            contactView.clearError();
            loginView.clearError();
            loginView.showView();
            primaryStage.getScene().setRoot(loginView.getRoot());
        });

        loginController.setOnLoginSuccess(() -> {
            primaryStage.getScene().setRoot(contactView.getRoot());

        });

        networkManager.startListening();

        primaryStage.setScene(new Scene(loginView.getRoot(), 300, 150));
        primaryStage.setTitle("Login");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
