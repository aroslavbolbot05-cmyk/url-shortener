package com.example.urlshortener.link;

import com.example.urlshortener.common.ApiException;
import com.example.urlshortener.user.User;
import com.example.urlshortener.user.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Management of the links that belong to a user.
 */
@Service
@Transactional
public class LinkService {

    private static final int MAX_GENERATION_ATTEMPTS = 10;

    private final ShortLinkRepository linkRepository;
    private final UserRepository userRepository;
    private final ShortCodeGenerator codeGenerator;
    private final UrlValidator urlValidator;
    private final LinkProperties properties;
    private final Clock clock;

    public LinkService(
            ShortLinkRepository linkRepository,
            UserRepository userRepository,
            ShortCodeGenerator codeGenerator,
            UrlValidator urlValidator,
            LinkProperties properties,
            Clock clock) {
        this.linkRepository = linkRepository;
        this.userRepository = userRepository;
        this.codeGenerator = codeGenerator;
        this.urlValidator = urlValidator;
        this.properties = properties;
        this.clock = clock;
    }

    public LinkResponse create(String username, CreateLinkRequest request) {
        requireValidUrl(request.originalUrl());
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Unknown user"));
        Instant now = now();
        Instant expiresAt = request.expiresAt() == null
                ? now.plus(properties.defaultTtl())
                : request.expiresAt();
        ShortLink link = new ShortLink(
                generateUniqueCode(), request.originalUrl(), now, expiresAt, owner);
        return toResponse(linkRepository.save(link), now);
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> findAll(String username) {
        Instant now = now();
        return linkRepository.findAllByOwnerUsernameOrderByCreatedAtDesc(username).stream()
                .map(link -> toResponse(link, now))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> findActive(String username) {
        Instant now = now();
        return linkRepository
                .findAllByOwnerUsernameAndExpiresAtAfterOrderByCreatedAtDesc(username, now)
                .stream()
                .map(link -> toResponse(link, now))
                .toList();
    }

    @Transactional(readOnly = true)
    public LinkResponse findOne(String username, String shortCode) {
        return toResponse(getOwnLink(username, shortCode), now());
    }

    public LinkResponse update(String username, String shortCode, UpdateLinkRequest request) {
        requireValidUrl(request.originalUrl());
        ShortLink link = getOwnLink(username, shortCode);
        link.setOriginalUrl(request.originalUrl());
        if (request.expiresAt() != null) {
            link.setExpiresAt(request.expiresAt());
        }
        return toResponse(link, now());
    }

    public void delete(String username, String shortCode) {
        linkRepository.delete(getOwnLink(username, shortCode));
    }

    private ShortLink getOwnLink(String username, String shortCode) {
        // Links of other users are reported as missing, so their existence is not disclosed.
        return linkRepository.findByShortCodeAndOwnerUsername(shortCode, username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Link not found"));
    }

    private void requireValidUrl(String url) {
        if (!urlValidator.isValid(url)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST, "originalUrl must be a valid http or https URL");
        }
    }

    private String generateUniqueCode() {
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String code = codeGenerator.generate();
            if (!linkRepository.existsByShortCode(code)) {
                return code;
            }
        }
        throw new ApiException(
                HttpStatus.SERVICE_UNAVAILABLE, "Could not generate a unique short code");
    }

    private Instant now() {
        // PostgreSQL stores microseconds.
        return clock.instant().truncatedTo(ChronoUnit.MICROS);
    }

    private LinkResponse toResponse(ShortLink link, Instant now) {
        return new LinkResponse(
                link.getShortCode(),
                properties.baseUrl() + "/" + link.getShortCode(),
                link.getOriginalUrl(),
                link.getCreatedAt(),
                link.getExpiresAt(),
                link.getClickCount(),
                !link.isExpired(now),
                link.getOwner().getUsername());
    }
}
