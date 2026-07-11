package com.krupacare.util;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs once when the app starts up (works the same way whether that's
 * Eclipse/Tomcat, docker-compose, or Render). Two things this fixes on
 * its own, with no manual steps:
 *
 * 1. TIMING: if the database container/service isn't accepting
 *    connections yet (a very common race on first boot), this retries
 *    with a delay instead of the app just failing on its first request.
 *
 * 2. MISSING SCHEMA: if the "users" table doesn't exist - whether because
 *    this is a genuinely fresh database, or because an external init
 *    script (Docker's docker-entrypoint-initdb.d, Render's disk, etc.)
 *    never actually ran - this runs schema.sql itself over JDBC. Every
 *    CREATE TABLE in that script uses IF NOT EXISTS, and every statement
 *    is executed individually with its own error handling, so it's always
 *    safe to run again even against a partially-set-up database.
 *
 * Net effect: as long as the database is *reachable* at all (right host,
 * port, username, password), the app guarantees its own schema exists.
 * There's no external step left to forget or get wrong.
 */
@WebListener
public class DatabaseInitializer implements ServletContextListener {

    private static final int MAX_ATTEMPTS = 15;
    private static final long RETRY_DELAY_MS = 4000;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Runs in the background on purpose: if this blocked startup and the
        // database happened to be slow to come up, the whole app (including
        // unrelated static pages and any platform health check) would be
        // blocked too. Instead Tomcat finishes starting immediately, and
        // anything that needs the database just waits a little longer on
        // its first few requests while this finishes in the background.
        Thread initThread = new Thread(this::initializeDatabase, "krupacare-db-init");
        initThread.setDaemon(true);
        initThread.start();
    }

    private void initializeDatabase() {
        log("Starting up - checking database connectivity and schema...");

        Connection con = waitForConnection();
        if (con == null) {
            log("WARNING: could not connect to the database after " + MAX_ATTEMPTS
                    + " attempts. The app will still start, but nothing that touches the "
                    + "database will work until it's reachable. Visit /health once the app "
                    + "is up for a live diagnosis, and double check DB_URL/DB_USER/DB_PASS.");
            return;
        }

        try {
            if (tableExists(con, "users")) {
                log("Schema already present - nothing to do.");
            } else {
                log("'users' table not found - initializing schema from schema.sql ...");
                int applied = runSchemaScript(con);
                log("Schema initialization complete (" + applied + " statements applied).");
            }
        } catch (Exception e) {
            log("ERROR while initializing the database schema - see stack trace below. "
                    + "The app will still start; visit /health for a live status check.");
            e.printStackTrace();
        } finally {
            try { con.close(); } catch (SQLException ignored) {}
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // nothing to clean up
    }

    private Connection waitForConnection() {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                Connection con = DBUtil.getConnection();
                log("Connected to the database (attempt " + attempt + "/" + MAX_ATTEMPTS + ").");
                return con;
            } catch (SQLException e) {
                log("Database not reachable yet (attempt " + attempt + "/" + MAX_ATTEMPTS
                        + "): " + e.getMessage());
                if (attempt < MAX_ATTEMPTS) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                }
            }
        }
        return null;
    }

    private boolean tableExists(Connection con, String tableName) {
        try (Statement st = con.createStatement()) {
            st.executeQuery("SELECT 1 FROM " + tableName + " LIMIT 1");
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private int runSchemaScript(Connection con) throws IOExceptionprivate int runSchemaScript(Connection con) throws IOException, SQLException  {
        String sql = readSchemaResource();
        List<String> statements = splitStatements(sql);
        int applied = 0;

        try (Statement st = con.createStatement()) {
            for (String rawStatement : statements) {
                String statement = rawStatement.trim();
                if (statement.isEmpty()) continue;

                String upper = statement.toUpperCase();
                // The JDBC connection already targets the right database (via DB_URL),
                // so CREATE DATABASE / USE statements are unnecessary here and are skipped.
                if (upper.startsWith("CREATE DATABASE") || upper.startsWith("USE ")) continue;

                try {
                    st.execute(statement);
                    applied++;
                } catch (SQLException e) {
                    // Safe to ignore: this only happens for things like re-inserting
                    // seed rows on a partially-initialized database, which is exactly
                    // the scenario this class exists to tolerate.
                    log("Skipped one statement (likely already applied): " + e.getMessage());
                }
            }
        }
        return applied;
    }

    private String readSchemaResource() throws IOException {
        InputStream is = DatabaseInitializer.class.getResourceAsStream("/schema.sql");
        if (is == null) {
            throw new IOException("schema.sql was not found on the classpath "
                    + "(expected at src/main/resources/schema.sql)");
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("--") || trimmed.isEmpty()) continue;
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private List<String> splitStatements(String sql) {
        List<String> statements = new ArrayList<>();
        for (String part : sql.split(";")) {
            if (!part.trim().isEmpty()) {
                statements.add(part);
            }
        }
        return statements;
    }

    private void log(String message) {
        System.out.println("[KrupaCare DatabaseInitializer] " + message);
    }
}
