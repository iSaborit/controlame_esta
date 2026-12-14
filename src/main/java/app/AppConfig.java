package app;

public class AppConfig {
    private final int port;
    private final long usernameCheckTimeoutMs; // 3 seconds maximum asked
    private final long discoveryTimeoutMs; // 5 seconds maximum asked
    private final String mockMode;

    public AppConfig(int port, long usernameCheckTimeoutMs, long discoveryTimeoutMs) {
        this(port, usernameCheckTimeoutMs, discoveryTimeoutMs, null);
    }

    public AppConfig(int port, long usernameCheckTimeoutMs, long discoveryTimeoutMs, String mockMode) {
        this.port = port;
        this.usernameCheckTimeoutMs = usernameCheckTimeoutMs;
        this.discoveryTimeoutMs = discoveryTimeoutMs;
        this.mockMode = mockMode;
    }

    public static AppConfig defaults() {
        String mockMode = parseMockMode(System.getProperty("mock"));
        int port = defaultPortFor(mockMode);
        String portProp = System.getProperty("port");
        if (portProp != null && !portProp.trim().isEmpty()) {
            try {
                port = Integer.parseInt(portProp.trim());
            } catch (NumberFormatException ignored) {}
        }
        return new AppConfig(port, 1500, 3000, mockMode);
    }

    private static String parseMockMode(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().toLowerCase();
        if ("alice".equals(normalized) || "bob".equals(normalized)) {
            return normalized;
        }
        return null;
    }

    private static int defaultPortFor(String mockMode) {
        if ("alice".equals(mockMode)) {
            return 5100;
        }
        if ("bob".equals(mockMode)) {
            return 5101;
        }
        return 5000;
    }

    public int getPort() {
        return port;
    }

    public long getUsernameCheckTimeoutMs() {
        return usernameCheckTimeoutMs;
    }

    public long getDiscoveryTimeoutMs() {
        return this.discoveryTimeoutMs;
    }

    public String getMockMode() {
        return mockMode;
    }
}
