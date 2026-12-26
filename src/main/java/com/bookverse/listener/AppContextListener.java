package com.bookverse.listener;

import com.bookverse.dao.DatabaseManager;
import com.bookverse.service.PortalInfoService;
import com.bookverse.util.AppConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;

/**
 * Composition root: creates the shared objects at startup, publishes the services
 * in application scope, and releases resources at shutdown.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOG = LoggerFactory.getLogger(AppContextListener.class);

    private DatabaseManager database;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        AppConfig config = AppConfig.load();
        database = new DatabaseManager(config);

        ServletContext context = event.getServletContext();
        context.setAttribute(PortalInfoService.class.getName(),
                new PortalInfoService(config, database));

        LOG.info("{} {} started at context path '{}' (database available: {})",
                config.get("app.name"), config.get("app.version"),
                context.getContextPath(), database.isAvailable());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (database != null) {
            database.close();
        }
        deregisterDrivers();
        LOG.info("BookVerse stopped");
    }

    /** Drivers loaded from WEB-INF/lib would otherwise leak this class loader on redeploy. */
    private void deregisterDrivers() {
        ClassLoader webappLoader = getClass().getClassLoader();
        for (Driver driver : Collections.list(DriverManager.getDrivers())) {
            if (driver.getClass().getClassLoader() == webappLoader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    LOG.warn("Could not deregister JDBC driver {}", driver, e);
                }
            }
        }
    }
}
