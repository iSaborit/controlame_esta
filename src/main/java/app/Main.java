package app;

public class Main {
    public static void main(String[] args) {
        for (String arg : args) {
            if ("--cli".equals(arg)) {
                Cli.main(args);
                return;
            }
        }
        App.main(args);
    }
}
