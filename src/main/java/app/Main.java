package app;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        boolean isCli = false;
        List<String> remaining = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if ("--cli".equals(arg)) {
                isCli = true;
                remaining.add(arg);
            } else if (arg.startsWith("-Dmock=")) {
                System.setProperty("mock", arg.substring("-Dmock=".length()));
            } else if (arg.startsWith("--mock=")) {
                System.setProperty("mock", arg.substring("--mock=".length()));
            } else if (("-m".equals(arg) || "--mock".equals(arg)) && i + 1 < args.length) {
                System.setProperty("mock", args[++i]);
            } else if (arg.startsWith("-Dport=")) {
                System.setProperty("port", arg.substring("-Dport=".length()));
            } else if (arg.startsWith("--port=")) {
                System.setProperty("port", arg.substring("--port=".length()));
            } else if (("-p".equals(arg) || "--port".equals(arg)) && i + 1 < args.length) {
                System.setProperty("port", args[++i]);
            } else {
                remaining.add(arg);
            }
        }

        String[] filteredArgs = remaining.toArray(new String[0]);
        if (isCli) {
            Cli.main(filteredArgs);
            return;
        }
        App.main(filteredArgs);
    }
}
