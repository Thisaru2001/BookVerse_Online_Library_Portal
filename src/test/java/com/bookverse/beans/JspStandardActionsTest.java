package com.bookverse.beans;

import jakarta.servlet.ServletContext;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs src/test/webapp/beans.jsp in Tomcat's own JSP engine, to prove that the beans work
 * with jsp:useBean, jsp:setProperty and jsp:getProperty.
 */
class JspStandardActionsTest {

    @TempDir
    Path baseDir;

    @Test
    void beansWorkWithStandardActions() throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(baseDir.toString());
        tomcat.setPort(0); // Any free port
        tomcat.getConnector();
        Context context = tomcat.addWebapp("", Path.of("src/test/webapp").toAbsolutePath().toString());
        try {
            tomcat.start();
            ServletContext application = context.getServletContext();
            application.setAttribute("sampleDate", LocalDate.of(2026, 1, 15));
            application.setAttribute("sampleDateTime", LocalDateTime.of(2026, 1, 15, 10, 30));
            application.setAttribute("sampleAmount", new BigDecimal("12.50"));

            HttpResponse<String> response = HttpClient.newHttpClient().send(
                    HttpRequest.newBuilder(URI.create("http://localhost:"
                                    + tomcat.getConnector().getLocalPort()
                                    + "/beans.jsp?author=Joshua%20Bloch"))
                            .timeout(Duration.ofSeconds(30)).build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode(), response.body());
            List<String> output = response.body().lines().filter(line -> !line.isBlank()).toList();
            assertEquals(List.of(
                    "title=Java Programming",
                    "totalCopies=5",
                    "available=true",
                    "author=Joshua Bloch",
                    "el=Java Programming true",
                    "errors.isbn=is required",
                    "fullName=Nimal Perera",
                    "role=MEMBER",
                    "reservationDate=2026-01-15T10:30",
                    "dueDate=2026-01-15",
                    "fineAmount=12.50",
                    "active=true",
                    "name=Science"), output);
        } finally {
            tomcat.stop();
            tomcat.destroy();
        }
    }
}
