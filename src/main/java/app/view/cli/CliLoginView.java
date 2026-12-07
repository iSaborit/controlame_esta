package app.view.cli;

import app.view.ILoginView;

public class CliLoginView implements ILoginView {
    private final CliConsole cli;

    public CliLoginView() {
        this(new CliConsole(System.in, System.out, System.err));
    }

    public CliLoginView(CliConsole cli) {
        this.cli = cli;
    }

    public void showWelcome() {
        cli.println(CliConsole.CYAN + CliConsole.BOLD
                + "=== Welcome to Controlame Esta, where Ursula cannot control. ===" + CliConsole.RESET);
        cli.println("Enter your username: ");
    }

    public String getUsernameInput() {
        return cli.readLine("");
    }

    @Override
    public void showError(String message) {
        cli.error(message, null);
    }

    @Override
    public void clearError() {
        // No-op in CLI: errors are printed once to stderr
    }

    @Override
    public void setSubmitDisabled(boolean disabled) {
        // No-op in CLI: no submit button state
    }

    @Override
    public void hideView() {
        cli.println("Login successful.");
    }
}
