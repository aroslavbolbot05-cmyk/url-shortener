package com.example.urlshortener.link;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UrlValidatorTest {

    private final UrlValidator validator = new UrlValidator();

    @ParameterizedTest
    @ValueSource(strings = {
        "https://example.com",
        "http://sub.example.co.uk:8080/path?q=1#top",
        "https://приклад.укр/шлях",
        "http://localhost:3000",
        "http://127.0.0.1",
        "http://[::1]:80/"
    })
    void acceptsValidUrls(String url) {
        assertTrue(validator.isValid(url));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "example.com",
        "ftp://example.com",
        "javascript:alert(1)",
        "http://",
        "http://no-dot",
        "http://exa mple.com",
        "http://example.com:99999",
        "http://-bad.com"
    })
    void rejectsInvalidUrls(String url) {
        assertFalse(validator.isValid(url));
    }

    @Test
    void rejectsMissingAndTooLongUrls() {
        assertFalse(validator.isValid(null));
        assertFalse(validator.isValid("https://example.com/" + "a".repeat(2048)));
    }
}
