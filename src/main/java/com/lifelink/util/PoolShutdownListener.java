package com.lifelink.util;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Closes the database connection pool when Tomcat stops or redeploys the application.
 */
@WebListener
public class PoolShutdownListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        DBConnection.closePool();
    }
}
