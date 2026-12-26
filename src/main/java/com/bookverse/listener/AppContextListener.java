package com.bookverse.listener;

import com.bookverse.beans.ApplicationInfo;
import com.bookverse.dao.DatabaseConnection;
import com.bookverse.service.ServiceRegistry;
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
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Starts the application: prepares the database, publishes the {@link ServiceRegistry} in
 * application scope and runs the regular maintenance. Releases everything at shutdown.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOG = LoggerFactory.getLogger(AppContextListener.class);

    private static final int MAINTENANCE_INTERVAL_MINUTES = 10;

    private DatabaseConnection database;
    private ScheduledExecutorService maintenance;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        AppConfig config = AppConfig.load();
        database = new DatabaseConnection(config);
        // An exception here stops the deployment: without its database the portal is useless
        ServiceRegistry services =
                ServiceRegistry.create(config, database, Clock.systemDefaultZone());

        ServletContext context = event.getServletContext();
        if (config.getBoolean("security.https")) {
            // Without this setting, Tomcat adds the Secure flag to requests over HTTPS only
            context.getSessionCookieConfig().setSecure(true);
        }
        context.setAttribute(ServiceRegistry.class.getName(), services);
        // Read by pages as ${applicationScope.applicationInfo}
        context.setAttribute("applicationInfo", applicationInfo(config));
        startMaintenance(services);

        LOG.info("{} {} started at context path '{}' (database available: {})",
                config.get("app.name"), config.get("app.version"),
                context.getContextPath(), database.isAvailable());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (maintenance != null) {
            stopMaintenance();
        }
        if (database != null) {
            database.close();
        }
        deregisterDrivers();
        LOG.info("BookVerse stopped");
    }

    private static ApplicationInfo applicationInfo(AppConfig config) {
        ApplicationInfo info = new ApplicationInfo();
        info.setName(config.get("app.name"));
        info.setVersion(config.get("app.version"));
        info.setLoanDays(config.getInt("library.loan.days"));
        info.setMaxLoanDays(config.getInt("library.loan.maxDays"));
        info.setHoldDays(config.getInt("library.reservation.holdDays"));
        info.setDailyFine(config.getDecimal("library.fine.dailyRate"));
        info.setStartedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS));
        return info;
    }

    private void startMaintenance(ServiceRegistry services) {
        maintenance = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "bookverse-maintenance");
            thread.setDaemon(true);
            return thread;
        });
        maintenance.scheduleWithFixedDelay(() -> {
            try {
                int overdue = services.borrowings().markOverdueBorrowings();
                int expired = services.reservations().expireLapsedReservations();
                LOG.debug("Maintenance: {} loans overdue, {} reservations expired",
                        overdue, expired);
            } catch (RuntimeException e) {
                // An escaping exception would cancel all future runs
                LOG.error("Maintenance failed", e);
            }
        }, 0, MAINTENANCE_INTERVAL_MINUTES, TimeUnit.MINUTES);
    }

    /** Lets a running task finish, so that the database is not closed underneath it. */
    private void stopMaintenance() {
        maintenance.shutdown();
        try {
            if (!maintenance.awaitTermination(5, TimeUnit.SECONDS)) {
                maintenance.shutdownNow();
            }
        } catch (InterruptedException e) {
            maintenance.shutdownNow();
            Thread.currentThread().interrupt();
        }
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
