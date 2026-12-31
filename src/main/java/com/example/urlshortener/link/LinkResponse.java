package com.example.urlshortener.link;

import java.time.Instant;

/**
 * Short link as returned by the API.
 */
public record LinkResponse(
        String shortCode,
        String shortUrl,
        String originalUrl,
        Instant createdAt,
        Instant expiresAt,
        long clickCount,
        boolean active,
        String createdBy) {
}
