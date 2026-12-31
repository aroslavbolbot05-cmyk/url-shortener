package com.example.urlshortener.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.urlshortener.common.ApiException;
import com.example.urlshortener.user.User;
import com.example.urlshortener.user.UserRepository;
import java.time.Clock;
import java.time.Duration;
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
class LinkServiceTest {

    private static final Instant NOW = Instant.parse("2027-01-01T00:00:00Z");

    @Mock
    private ShortLinkRepository linkRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ShortCodeGenerator codeGenerator;

    private LinkService service;

    @BeforeEach
    void setUp() {
        service = new LinkService(
                linkRepository,
                userRepository,
                codeGenerator,
                new UrlValidator(),
                new LinkProperties("http://short.test", Duration.ofDays(30)),
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createRetriesOnCollisionAndAppliesDefaultLifetime() {
        when(userRepository.findByUsername("alice"))
                .thenReturn(Optional.of(new User("alice", "hash")));
        when(codeGenerator.generate()).thenReturn("taken1", "free123");
        when(linkRepository.existsByShortCode("taken1")).thenReturn(true);
        when(linkRepository.existsByShortCode("free123")).thenReturn(false);
        when(linkRepository.save(any(ShortLink.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LinkResponse response = service.create(
                "alice", new CreateLinkRequest("https://example.com", null));

        assertEquals("http://short.test/free123", response.shortUrl());
        assertEquals(NOW.plus(Duration.ofDays(30)), response.expiresAt());
    }

    @Test
    void createFailsWhenNoFreeCodeIsFound() {
        when(userRepository.findByUsername("alice"))
                .thenReturn(Optional.of(new User("alice", "hash")));
        when(codeGenerator.generate()).thenReturn("taken1");
        when(linkRepository.existsByShortCode("taken1")).thenReturn(true);
        CreateLinkRequest request = new CreateLinkRequest("https://example.com", null);

        ApiException exception =
                assertThrows(ApiException.class, () -> service.create("alice", request));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatus());
    }

    @Test
    void updateChangesAddressAndExpiration() {
        ShortLink link = new ShortLink(
                "abc123", "https://old.example.com", NOW, NOW.plusSeconds(60),
                new User("alice", "hash"));
        when(linkRepository.findByShortCodeAndOwnerUsername("abc123", "alice"))
                .thenReturn(Optional.of(link));
        Instant newExpiration = NOW.plusSeconds(120);

        LinkResponse response = service.update(
                "alice", "abc123",
                new UpdateLinkRequest("https://new.example.com", newExpiration));

        assertEquals("https://new.example.com", response.originalUrl());
        assertEquals(newExpiration, response.expiresAt());
    }
}
