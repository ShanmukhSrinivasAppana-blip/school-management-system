package com.school.config;

import com.school.exception.DataAccessException;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Central database connection manager.
 * Provides connections, tests connectivity, and initializes schemas and seed data.
 */
public final class DBConnection {
    private static final Logger LOGGER = Logger.getLogger(DBConnection.class.getName());

    private DBConnection() {
        // Utility / singleton pattern
    }

    /**
     * Obtains a new database connection based on the active DBConfig.
     *
     * @return active java.sql.Connection
     * @throws DataAccessException if connection fails
     */
    public static Connection getConnection() {
        DBConfig config = DBConfig.getInstance();
        try {
            Class.forName(config.getActiveDriver());
            return DriverManager.getConnection(
                    config.getActiveUrl(),
                    config.getActiveUser(),
                    config.getActivePassword()
            );
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "JDBC Driver not found: " + config.getActiveDriver(), e);
            throw new DataAccessException("Database driver class not found: " + config.getActiveDriver(), e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to connect to database: " + config.getActiveUrl(), e);
            throw new DataAccessException("Could not connect to database: " + e.getMessage(), e);
        }
    }

    /**
     * Tests if a connection can be successfully established.
     *
     * @return true if successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "Connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Initializes the database schema and seeds initial data if required.
     */
    public static synchronized void initializeDatabase() {
        LOGGER.info("Checking database initialization...");
        try (Connection conn = getConnection()) {
            boolean needsInit = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    if (count == 0) {
                        needsInit = true;
                    }
                }
            } catch (SQLException ex) {
                // Table does not exist yet
                needsInit = true;
            }

            if (needsInit) {
                LOGGER.info("Database tables empty or missing. Executing schema.sql and seed.sql...");
                executeSqlScript(conn, "schema.sql");
                executeSqlScript(conn, "seed.sql");
                LOGGER.info("Database successfully initialized and seeded!");
            } else {
                LOGGER.info("Database already initialized with existing data.");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize database", e);
            throw new DataAccessException("Database initialization failed: " + e.getMessage(), e);
        }
    }

    /**
     * Executes a SQL script file from the classpath line by line.
     */
    public static void executeSqlScript(Connection conn, String scriptPath) {
        try (InputStream is = DBConnection.class.getClassLoader().getResourceAsStream(scriptPath)) {
            if (is == null) {
                throw new DataAccessException("SQL script file not found on classpath: " + scriptPath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                 Statement stmt = conn.createStatement()) {

                StringBuilder sqlBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("//")) {
                        continue;
                    }
                    sqlBuilder.append(line).append("\n");
                    if (trimmed.endsWith(";")) {
                        String sql = sqlBuilder.toString().trim();
                        // Remove trailing semicolon
                        sql = sql.substring(0, sql.length() - 1).trim();
                        if (!sql.isEmpty()) {
                            try {
                                stmt.execute(sql);
                            } catch (SQLException ex) {
                                LOGGER.log(Level.WARNING, "Error executing script statement: " + sql + " -> " + ex.getMessage());
                            }
                        }
                        sqlBuilder.setLength(0);
                    }
                }
            }
        } catch (Exception e) {
            throw new DataAccessException("Error executing script: " + scriptPath, e);
        }
    }
}
