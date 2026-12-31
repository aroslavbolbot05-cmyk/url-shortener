package com.example.urlshortener.redirect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.urlshortener.common.ApiException;
import com.example.urlshortener.link.ShortLink;
import com.example.urlshortener.link.ShortLinkRepository;
import com.example.urlshortener.user.User;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class RedirectServiceTest {

    private static final Instant NOW = Instant.parse("2027-01-01T00:00:00Z");

    @Mock
    private ShortLinkRepository linkRepository;

    private RedirectService service;

    @BeforeEach
    void setUp() {
        service = new RedirectService(linkRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void activeLinkIsResolvedAndCounted() {
        when(linkRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(link(NOW.plusSeconds(1))));

        assertEquals(URI.create("https://example.com"), service.resolve("abc123"));
        verify(linkRepository).incrementClickCount("abc123");
    }

    @Test
    void expiredLinkIsNotCounted() {
        when(linkRepository.findByShortCode("abc123")).thenReturn(Optional.of(link(NOW)));

        ApiException exception =
                assertThrows(ApiException.class, () -> service.resolve("abc123"));

        assertEquals(HttpStatus.GONE, exception.getStatus());
        verify(linkRepository, never()).incrementClickCount(anyString());
    }

    private static ShortLink link(Instant expiresAt) {
        return new ShortLink(
                "abc123", "https://example.com", NOW.minusSeconds(60), expiresAt,
                new User("alice", "hash"));
    }
}
