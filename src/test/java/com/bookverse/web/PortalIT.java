package com.bookverse.web;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Year;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exercises the packaged WAR on the Tomcat instance started by the Maven build. */
class PortalIT {

    private static final String BASE_URL = System.getProperty("bookverse.baseUrl");

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private HttpResponse<String> send(String method, String path)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(30))
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void welcomePageLeadsToRenderedHomePage() throws Exception {
        HttpResponse<String> response = send("GET", "/");

        assertEquals(200, response.statusCode());
        assertTrue(response.uri().getPath().endsWith("/home"));
        assertEquals("text/html;charset=utf-8", response.headers()
                .firstValue("Content-Type").orElseThrow().toLowerCase().replace(" ", ""));
        String body = response.body();
        assertTrue(body.contains("<title>Home | BookVerse</title>"), body);
        assertTrue(body.contains("Atomic Habits"), body);
        // Written by the custom tag <bv:currentYear/>
        assertTrue(body.contains("&copy; " + Year.now().getValue()), body);
        // No tag or expression may reach the browser unprocessed
        assertFalse(body.contains("${") || body.contains("<c:") || body.contains("<bv:") || body.contains("<t:"), body);
    }

    @Test
    void unknownPathShowsNotFoundPage() throws Exception {
        HttpResponse<String> response = send("GET", "/no-such-page");

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("/bookverse/no-such-page"), response.body());
        assertTrue(response.body().contains("Page not found | BookVerse"), response.body());
    }

    @Test
    void unsupportedMethodShowsDefaultErrorPage() throws Exception {
        HttpResponse<String> response = send("POST", "/home");

        assertEquals(405, response.statusCode());
        assertTrue(response.body().contains("Error 405"), response.body());
    }

    @Test
    void viewsAreNotDirectlyAccessible() throws Exception {
        assertEquals(404, send("GET", "/WEB-INF/views/index.jsp").statusCode());
    }

    @Test
    void demoMemberCanLogIn() throws Exception {
        HttpRequest login = HttpRequest.newBuilder(URI.create(BASE_URL + "/login"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "email=nimal%40bookverse.test&password=Member%40123"))
                .build();
        // Without a cookie store the redirect to the dashboard would not be authenticated
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(login, HttpResponse.BodyHandlers.ofString());

        assertEquals(302, response.statusCode());
        assertEquals("/bookverse/dashboard",
                response.headers().firstValue("Location").orElseThrow());
        String cookie = response.headers().firstValue("Set-Cookie").orElseThrow();
        assertTrue(cookie.contains("HttpOnly") && cookie.contains("SameSite=Lax"), cookie);
    }

    @Test
    void demonstrationsWorkInThePackagedApplication() throws Exception {
        HttpClient admin = HttpClient.newBuilder().cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NORMAL).build();
        admin.send(HttpRequest.newBuilder(URI.create(BASE_URL + "/login"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "email=admin%40bookverse.test&password=Admin%40123"))
                .build(), HttpResponse.BodyHandlers.ofString());
        Map<String, String> expected = Map.of(
                "/admin/jsp-demo", "Suggested by Library Administrator",
                "/admin/jsp-demo?example=forward", "Reached by a forward",
                "/admin/el-demo", "30.00",
                "/admin/jstl-demo", "q=C%23+%26+Java",
                "/admin/custom-tag-demo", "(direct parent: CategoryTag)",
                "/admin/bean-scope-demo", "Page scope: not visible");
        for (Map.Entry<String, String> page : expected.entrySet()) {
            HttpResponse<String> response = admin.send(
                    HttpRequest.newBuilder(URI.create(BASE_URL + page.getKey()))
                            .timeout(Duration.ofSeconds(30)).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, response.statusCode(), page.getKey());
            assertTrue(response.body().contains(page.getValue()), response.body());
        }
    }

    @Test
    void staticAssetsAreServed() throws Exception {
        assertEquals(200, send("GET", "/assets/css/main.css").statusCode());
        assertEquals(200, send("GET", "/assets/js/main.js").statusCode());
        assertEquals(200, send("GET", "/assets/images/logo.svg").statusCode());
    }
}
