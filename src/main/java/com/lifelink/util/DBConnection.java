
package com.lifelink.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralized JDBC connection utility backed by a connection pool.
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
    private static final HikariDataSource POOL;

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

        POOL = createPool();
    }

    // Private constructor
    private DBConnection() {
    }

    private static HikariDataSource createPool() {

        HikariConfig config = new HikariConfig();

        config.setPoolName("LifeLink");
        config.setDriverClassName(DRIVER);
        config.setJdbcUrl(URL);
        config.setUsername(USERNAME);
        config.setPassword(PASSWORD);

        config.setMaximumPoolSize(5);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(10_000);

        // Replace connections before a cloud database drops them as idle
        config.setMaxLifetime(15 * 60_000);

        // Let the app start, and recover later, if the database is down
        config.setInitializationFailTimeout(-1);

        return new HikariDataSource(config);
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
     * Borrows a connection from the pool.
     * Callers must close it (try-with-resources) to return it to the pool.
     */
    public static Connection getConnection()
            throws SQLException {

        return POOL.getConnection();
    }

    /**
     * Closes every pooled connection when the application stops.
     */
    static void closePool() {
        POOL.close();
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
