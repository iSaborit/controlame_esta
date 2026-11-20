package app.view.cli;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class CliConsole {
    private final PrintStream out;
    private final PrintStream err;
    private final BufferedReader in;
    private volatile boolean promptActive = false;
    private volatile String currentPrompt = "";

    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String RED    = "\u001B[31m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN   = "\u001B[36m";


    public CliConsole(InputStream in, PrintStream out, PrintStream err) {
        this.in = new BufferedReader(new InputStreamReader(in,
                StandardCharsets.UTF_8));
        this.out = out;
        this.err = err;
    }

    public String readLine(String prompt) {
        synchronized (this) {
            currentPrompt = prompt;
            promptActive = true;
            out.print(prompt);
            out.flush();
        }
        try {
            return in.readLine(); // returns null on EOF (Ctrl+D)
        } catch (IOException e) {
            error("Failed to read input", e);
            return null;
        } finally {
            synchronized (this) {
                promptActive = false;
            }
        }
    }

    private synchronized void printAsyncSafe(PrintStream stream, String line) {
        if (promptActive) {
            out.print("\r\033[K");
            out.flush();
        }
        stream.println(line);
        stream.flush();
        if (promptActive) {
            out.print(currentPrompt);
            out.flush();
        }
    }

    public void success(String message) {
        printAsyncSafe(out, GREEN + message + RESET);
    }

    public void info(String message) {
        printAsyncSafe(out, CYAN + message + RESET);
    }


    public void warn(String message) {
        printAsyncSafe(err, YELLOW + "WARNING: " + message + RESET);
    }

    public void error(String message, Exception e) {
        if (e == null) {
            printAsyncSafe(err, RED + BOLD + "ERROR: " + RESET + RED + message + RESET);
        } else {
            printAsyncSafe(err, RED + BOLD + "ERROR: " + RESET + RED + message + RESET + CYAN + e + RESET);
        }

    }

    public void println(String message) {
        printAsyncSafe(out, message);
    }

    public void printf(String format, Object... args) {
        out.printf(format, args);
    }

}

