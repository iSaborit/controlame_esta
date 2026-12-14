package app.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the local SQLite database connection and schema initialization.
 */
public class Database {
    private static final String SCHEMA_PATH = "/db/schema.sql";
    private final String jdbcUrl;

    public Database(String userId) {
        String safeId = userId.replaceAll("[^a-zA-Z0-9._-]", "_");
        this.jdbcUrl = "jdbc:sqlite:chat_" + safeId + ".db";
    }

    /**
     * Initializes WAL mode and executes the idempotent schema script.
     */
    public void init() throws SQLException, IOException {
        String schemaSql = loadSchema();
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA journal_mode = WAL;");
            for (String query : schemaSql.split(";")) {
                String trimmed = query.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    /**
     * Opens a new SQLite connection with foreign keys enabled.
     */
    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    private String loadSchema() throws IOException {
        try (InputStream in = Database.class.getResourceAsStream(SCHEMA_PATH)) {
            if (in == null) {
                throw new IOException("Schema resource not found: " + SCHEMA_PATH);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
