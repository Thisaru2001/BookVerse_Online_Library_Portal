package com.bookverse.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ExtensionContext.Store.CloseableResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * JUnit extension that runs the complete application, with its filters, servlets and JSPs,
 * in an embedded Tomcat. All test classes share one server with an in-memory database.
 */
public final class WebApp implements BeforeAllCallback {

    private static final String DATABASE = "jdbc:h2:mem:web-tests";
    /** Message of the error at /test-failure, with details that users must not see. */
    static final String FAILURE = "Connection to jdbc:h2:mem:secret with password top-secret failed";

    /** Compiles the JSP named by the parameter page. */
    static final String PRECOMPILE = "/test-precompile";

    private static String baseUrl;
    private static Context sharedContext;

    @Override
    public void beforeAll(ExtensionContext context) {
        context.getRoot().getStore(Namespace.create(WebApp.class))
                .getOrComputeIfAbsent("server", key -> {
                    Server server = new Server(DATABASE, "web-tests");
                    baseUrl = server.url();
                    sharedContext = server.context;
                    return server;
                });
    }

    static String baseUrl() {
        return baseUrl;
    }

    static int sessionTimeoutMinutes() {
        return sharedContext.getSessionTimeout();
    }

    /** Lets a session time out after one second instead of the configured time, and waits. */
    static void letSessionExpire(String id) throws Exception {
        sharedContext.getManager().findSession(id).setMaxInactiveInterval(1);
        Thread.sleep(2100); // The server counts whole seconds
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

    /** Returns the single value that a query finds in the application's database, as text. */
    static String queryDatabase(String sql, Object... parameters) throws SQLException {
        try (Connection connection = DriverManager.getConnection(DATABASE + ";IFEXISTS=TRUE", "sa", "");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new AssertionError("No row for " + sql);
                }
                return result.getString(1);
            }
        }
    }

    /** Closed by JUnit after the last test class. */
    static final class Server implements CloseableResource {

        private final Tomcat tomcat = new Tomcat();
        private final Context context;

        Server(String database, String folder) {
            System.setProperty("bookverse.db.url", database);
            System.setProperty("bookverse.security.bcrypt.cost", "4");
            try {
                tomcat.setBaseDir(Files.createDirectories(Path.of("target", folder)).toString());
                tomcat.setPort(0); // Any free port
                context = tomcat.addWebapp("/bookverse",
                        Path.of("src/main/webapp").toAbsolutePath().toString());
                // Fails like an unexpected bug, to show what users see of it
                Tomcat.addServlet(context, "failure", new HttpServlet() {
                    @Override
                    protected void doGet(HttpServletRequest request, HttpServletResponse response) {
                        throw new IllegalStateException(FAILURE);
                    }
                }).addMapping("/test-failure");
                // Pages below WEB-INF can only be reached by a forward. The JSP specification
                // reserves this parameter for compiling a page without executing it
                Tomcat.addServlet(context, "precompile", new HttpServlet() {
                    @Override
                    protected void doGet(HttpServletRequest request, HttpServletResponse response)
                            throws ServletException, IOException {
                        request.getRequestDispatcher(request.getParameter("page")
                                + "?jsp_precompile=true").forward(request, response);
                    }
                }).addMapping(PRECOMPILE);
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
        }

        String url() {
            return "http://localhost:" + tomcat.getConnector().getLocalPort() + "/bookverse";
        }

        @Override
        public void close() throws LifecycleException {
            tomcat.stop();
            tomcat.destroy();
        }
    }
}
