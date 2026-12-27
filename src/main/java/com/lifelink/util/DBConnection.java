package com.lifelink.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralized JDBC connection utility with clean separation between local and production config.
 * Precedence order (highest to lowest):
 *   1. Environment variables: LIFELINK_DB_URL, LIFELINK_DB_USER, LIFELINK_DB_PASSWORD
 *   2. JVM system properties: -Dlifelink.db.url, -Dlifelink.db.user, -Dlifelink.db.password
 *   3. External properties file specified by LIFELINK_CONFIG_FILE or -Dlifelink.config.file
 *   4. Local classpath resource: db.properties
 */
public final class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final String DRIVER;
    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        String externalConfig = getSetting("LIFELINK_CONFIG_FILE", "lifelink.config.file");

        if (externalConfig != null) {
            try (InputStream is = new FileInputStream(externalConfig)) {
                props.load(is);
            } catch (IOException e) {
                throw new ExceptionInInitializerError(
                        "Failed to load external DB config '" + externalConfig + "': " + e.getMessage());
            }
        } else {
            try (InputStream is = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
                if (is == null) {
                    throw new IllegalStateException(
                            "Missing " + PROPERTIES_FILE + " on classpath and no LIFELINK_CONFIG_FILE specified.");
                }
                props.load(is);
            } catch (IOException e) {
                throw new ExceptionInInitializerError("Failed to load " + PROPERTIES_FILE + ": " + e.getMessage());
            }
        }

        DRIVER = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver").trim();
        URL = resolve("LIFELINK_DB_URL", "lifelink.db.url", props, "db.url");
        USERNAME = resolve("LIFELINK_DB_USER", "lifelink.db.user", props, "db.username");
        PASSWORD = resolve("LIFELINK_DB_PASSWORD", "lifelink.db.password", props, "db.password");

        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL JDBC driver not found: " + DRIVER);
        }
    }

    private DBConnection() {
        // Utility class
    }

    private static String getSetting(String envKey, String sysPropKey) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty(sysPropKey);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        return null;
    }

    private static String resolve(String envKey, String sysPropKey, Properties props, String propKey) {
        String override = getSetting(envKey, sysPropKey);
        if (override != null) {
            return override;
        }
        String propVal = props.getProperty(propKey);
        return propVal == null ? "" : propVal.trim();
    }

    /**
     * Opens and returns a new JDBC connection to the LifeLink MySQL database.
     * Callers must close it using try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * Safely rolls back a transaction without masking the original exception.
     */
    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Ignore secondary rollback failure
            }
        }
    }
}
