package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Compiles every JSP on the server, also those that no other test requests. */
@ExtendWith(WebApp.class)
class JspCompilationTest {

    private static final Path WEBAPP = Path.of("src/main/webapp");

    @Test
    void everyJspCompiles() throws Exception {
        List<String> pages;
        try (Stream<Path> files = Files.walk(WEBAPP)) {
            pages = files.map(file -> "/" + WEBAPP.relativize(file).toString().replace('\\', '/'))
                    .filter(name -> name.endsWith(".jsp")).toList();
        }
        assertTrue(pages.size() > 30, pages.toString());
        for (String page : pages) {
            Page result = new Browser().get(WebApp.PRECOMPILE + "?page=" + Browser.encode(page));
            assertEquals(200, result.status(), page);
            assertEquals("", result.body(), page + " was executed instead of only compiled");
        }
    }
}
