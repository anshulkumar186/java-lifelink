
package com.lifelink.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralized JDBC connection utility.
 *
 * Configuration priority:
 * 1. Environment variables
 * 2. JVM system properties
 * 3. External properties file
 * 4. Local classpath db.properties
 */
public final class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";

    private static final String DRIVER;
    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {

        Properties props = new Properties();

        String externalConfig = getSetting(
                "LIFELINK_CONFIG_FILE",
                "lifelink.config.file"
        );

        // Load external configuration if specified
        if (externalConfig != null) {

            try (InputStream is = new FileInputStream(externalConfig)) {

                props.load(is);

            } catch (IOException e) {

                throw new ExceptionInInitializerError(
                        "Failed to load external DB config: "
                                + e.getMessage()
                );
            }

        } else {

            // db.properties is optional.
            // Render environment variables can be used without this file.

            try (InputStream is = DBConnection.class
                    .getClassLoader()
                    .getResourceAsStream(PROPERTIES_FILE)) {

                if (is != null) {
                    props.load(is);
                }

            } catch (IOException e) {

                throw new ExceptionInInitializerError(
                        "Failed to load db.properties: "
                                + e.getMessage()
                );
            }
        }

        // Load database driver
        DRIVER = props.getProperty(
                "db.driver",
                "com.mysql.cj.jdbc.Driver"
        ).trim();

        // Resolve database configuration
        URL = resolve(
                "LIFELINK_DB_URL",
                "lifelink.db.url",
                props,
                "db.url"
        );

        USERNAME = resolve(
                "LIFELINK_DB_USER",
                "lifelink.db.user",
                props,
                "db.username"
        );

        PASSWORD = resolve(
                "LIFELINK_DB_PASSWORD",
                "lifelink.db.password",
                props,
                "db.password"
        );

        // Validate configuration
        if (URL.isBlank()
                || USERNAME.isBlank()
                || PASSWORD.isBlank()) {

            throw new ExceptionInInitializerError(
                    "Database configuration is incomplete. "
                            + "Check Render environment variables."
            );
        }

        // Load JDBC driver
        try {

            Class.forName(DRIVER);

        } catch (ClassNotFoundException e) {

            throw new ExceptionInInitializerError(
                    "MySQL JDBC driver not found: " + DRIVER
            );
        }
    }

    // Private constructor
    private DBConnection() {
    }

    /**
     * Reads environment variables first,
     * then JVM system properties.
     */
    private static String getSetting(
            String envKey,
            String sysPropKey
    ) {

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

    /**
     * Resolves configuration using priority order.
     */
    private static String resolve(
            String envKey,
            String sysPropKey,
            Properties props,
            String propKey
    ) {

        String override = getSetting(envKey, sysPropKey);

        if (override != null) {
            return override;
        }

        String propVal = props.getProperty(propKey);

        return propVal == null ? "" : propVal.trim();
    }

    /**
     * Opens a new JDBC connection.
     */
    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );
    }

    /**
     * Safely rolls back a transaction.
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

