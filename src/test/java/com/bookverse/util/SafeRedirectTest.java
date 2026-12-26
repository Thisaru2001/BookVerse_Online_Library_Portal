package com.bookverse.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SafeRedirectTest {

    @ParameterizedTest
    @ValueSource(strings = {"/", "/dashboard", "/books/details?id=3", "/books/search?q=a:b//c"})
    void acceptsLocalPaths(String target) {
        assertEquals(target, SafeRedirect.localPathOr(target, "/home"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "dashboard", "https://evil.example", "//evil.example",
            "/\\evil.example", "\\\\evil.example", "javascript:alert(1)", " /dashboard",
            "/\t/evil.example", "/a\r\nSet-Cookie: x=y"})
    void rejectsEverythingElse(String target) {
        assertEquals("/home", SafeRedirect.localPathOr(target, "/home"));
    }
}
