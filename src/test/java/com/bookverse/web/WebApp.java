package com.bookverse.web;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ExtensionContext.Store.CloseableResource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * JUnit extension that runs the complete application, with its filters, servlets and JSPs,
 * in an embedded Tomcat. All test classes share one server with an in-memory database.
 */
public final class WebApp implements BeforeAllCallback {

    private static final String DATABASE = "jdbc:h2:mem:web-tests";
    private static String baseUrl;

    @Override
    public void beforeAll(ExtensionContext context) {
        context.getRoot().getStore(Namespace.create(WebApp.class))
                .getOrComputeIfAbsent("server", key -> new Server());
    }

    static String baseUrl() {
        return baseUrl;
    }

    /** Changes the application's database directly, for states that need time to pass. */
    static void updateDatabase(String sql, Object... parameters) throws SQLException {
        try (Connection connection = DriverManager.getConnection(DATABASE + ";IFEXISTS=TRUE", "sa", "");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            statement.executeUpdate();
        }
    }

    /** Closed by JUnit after the last test class. */
    private static final class Server implements CloseableResource {

        private final Tomcat tomcat = new Tomcat();

        Server() {
            System.setProperty("bookverse.db.url", DATABASE);
            System.setProperty("bookverse.security.bcrypt.cost", "4");
            try {
                tomcat.setBaseDir(Files.createDirectories(Path.of("target/web-tests")).toString());
                tomcat.setPort(0); // Any free port
                Context context = tomcat.addWebapp("/bookverse",
                        Path.of("src/main/webapp").toAbsolutePath().toString());
                context.setTldValidation(true); // Checks our TLD against the Jakarta schema
                // Lets Tomcat find the annotated servlets, as it would inside the WAR
                StandardRoot resources = new StandardRoot(context);
                resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                        Path.of("target/classes").toAbsolutePath().toString(), "/"));
                context.setResources(resources);
                tomcat.start();
                if (!context.getState().isAvailable()) {
                    throw new IllegalStateException("The application did not start");
                }
            } catch (Exception e) {
                throw new IllegalStateException("Could not start the test server", e);
            } finally {
                System.clearProperty("bookverse.db.url");
                System.clearProperty("bookverse.security.bcrypt.cost");
            }
            baseUrl = "http://localhost:" + tomcat.getConnector().getLocalPort() + "/bookverse";
        }

        @Override
        public void close() throws LifecycleException {
            tomcat.stop();
            tomcat.destroy();
        }
    }
}
