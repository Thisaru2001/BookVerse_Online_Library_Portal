package com.bookverse.web;

import java.io.IOException;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** One visitor with their own cookies. Redirects are not followed, so tests can check them. */
final class Browser {

    static final String PASSWORD = "Member@123";

    private final CookieManager cookies = new CookieManager();
    private final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();

    private String token;
    private String tokenSession;

    record Page(int status, String body, String location, HttpHeaders headers) {

        String header(String name) {
            return headers.firstValue(name).orElse(null);
        }

        void assertShows(String... texts) {
            assertEquals(200, status, body);
            for (String text : texts) {
                assertTrue(body.contains(text), () -> "Missing \"" + text + "\" in " + body);
            }
        }

        void assertRedirectsTo(String path) {
            assertEquals(302, status, body);
            assertEquals("/bookverse" + path, location);
        }

        /** Returns the first group of the pattern, for example the id in a hidden field. */
        String find(String regex) {
            return Browser.find(body, regex);
        }
    }

    static String find(String text, String regex) {
        Matcher matcher = Pattern.compile(regex, Pattern.DOTALL).matcher(text);
        assertTrue(matcher.find(), () -> "No match for " + regex + " in " + text);
        return matcher.group(1);
    }

    static Browser admin() throws Exception {
        Browser browser = new Browser();
        browser.logIn("admin@bookverse.test", "Admin@123").assertRedirectsTo("/admin/dashboard");
        return browser;
    }

    /** Registers a new member and logs in, so that tests do not influence each other. */
    static Browser newMember(String email) throws Exception {
        Browser browser = new Browser();
        browser.post("/register", "fullName", "Test Member", "email", email,
                "password", PASSWORD, "confirmPassword", PASSWORD).assertRedirectsTo("/login");
        browser.logIn(email, PASSWORD).assertRedirectsTo("/dashboard");
        return browser;
    }

    static String newEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    Page logIn(String email, String password) throws Exception {
        return post("/login", "email", email, "password", password);
    }

    /** Requests a page; headers are given as name, value, name, value and so on. */
    Page get(String path, String... headers) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(uri(path)).GET();
        for (int i = 0; i < headers.length; i += 2) {
            request.header(headers[i], headers[i + 1]);
        }
        return send(request);
    }

    /**
     * Submits a form as a real browser does, with the token of the session. The fields are
     * given as name, value, name, value and so on.
     */
    Page post(String path, String... fields) throws IOException, InterruptedException {
        String[] complete = Arrays.copyOf(fields, fields.length + 2);
        complete[fields.length] = "csrfToken";
        complete[fields.length + 1] = token();
        return postWithoutToken(path, complete);
    }

    /** Returns the token of the current session. A new session needs a new one. */
    String token() throws IOException, InterruptedException {
        if (token == null || !sessionId().equals(tokenSession)) {
            token = get("/register").find("name=\"csrfToken\" value=\"([^\"]+)\"");
            tokenSession = sessionId();
        }
        return token;
    }

    /** Submits exactly the given fields, as a forged form would. */
    Page postWithoutToken(String path, String... fields) throws IOException, InterruptedException {
        StringBuilder form = new StringBuilder();
        for (int i = 0; i < fields.length; i += 2) {
            form.append(i == 0 ? "" : "&").append(encode(fields[i]))
                    .append('=').append(encode(fields[i + 1]));
        }
        return send(HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form.toString())));
    }

    private String sessionId() {
        return cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> cookie.getName().equals("JSESSIONID"))
                .map(HttpCookie::getValue).findFirst().orElse("");
    }

    /** Returns a valid due date for a loan. */
    static String dueDate() {
        return LocalDate.now().plusDays(14).toString();
    }

    HttpCookie sessionCookie() {
        return cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> cookie.getName().equals("JSESSIONID"))
                .findFirst().orElseThrow();
    }

    void useSessionId(String id) {
        sessionCookie().setValue(id);
    }

    static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    private static URI uri(String path) {
        return URI.create(WebApp.baseUrl() + path);
    }

    private Page send(HttpRequest.Builder request) throws IOException, InterruptedException {
        HttpResponse<String> response = client.send(
                request.timeout(Duration.ofSeconds(30)).build(),
                HttpResponse.BodyHandlers.ofString());
        return new Page(response.statusCode(), response.body(),
                response.headers().firstValue("Location").orElse(null),
                response.headers());
    }
}
