package app.view.cli;

import app.model.ContactListObserver;
import app.model.User;
import app.view.IContactListView;

import java.util.Optional;

public class CliContactListView implements ContactListObserver, IContactListView {
    private CliConsole cli;

    public CliContactListView () {
        cli = new CliConsole(System.in, System.out, System.err);
    }

    public void welcomeMessage() {
        cli.info("Press h to see the available commands.");
    }

    public void helpMessage() {
        cli.info("Available commands:");
        cli.println("\trename <new_username>");
        cli.println("\tlist");
        cli.println("\tinfo");
        cli.println("\tlogout");
        cli.println("\texit");
        cli.println("\thelp");
        cli.println("");
    }

    public void warn(String message) {
        cli.warn(message);
    }

    public Optional<String[]> getOptions() {
        String input = cli.readLine("> ");
        if (input == null || input.trim().isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(input.split("\\s+"));
    }

    @Override
    public void onContactAdded(User user) {
        cli.println("User has joined: " + user.getUsername());
    }

    @Override
    public void onContactUpdated(User user) {
        cli.println("User has changed username: " + user.getUsername());
    }

    @Override
    public void onContactRemoved(User user) {
        cli.println("User has disconnected: " + user.getUsername());
    }

    @Override
    public void showError(String message) {
        cli.error(message, null);
    }

    @Override
    public void clearError() {
        // No-op in CLI: errors are printed once to stderr
    }

    public void exitMessage() {
        cli.info("Exiting...");
    }

    public void renameUsernameMessage(String newUsername) {
        cli.info("Renamed to: " + newUsername + ".");
    }

    public void showContacts(java.util.List<User> contacts) {
        if (contacts == null || contacts.isEmpty()) {
            cli.info("No users online.");
            return;
        }
        cli.info("Online users (" + contacts.size() + "):");
        for (User u : contacts) {
            cli.println("\t- " + u.getUsername());
        }
    }

    public void showUserInfo(User user) {
        if (user == null) {
            cli.warn("Not logged in.");
            return;
        }
        cli.info("Your profile:");
        cli.println("\tUsername: " + user.getUsername());
        cli.println("\tID:       " + user.getId());
        cli.println("\tPort:     " + user.getPort());
    }
}
