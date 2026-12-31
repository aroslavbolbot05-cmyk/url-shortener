package com.example.urlshortener.link;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

/**
 * New short link.
 *
 * @param originalUrl address to redirect to
 * @param expiresAt optional expiration time
 */
public record CreateLinkRequest(@NotBlank String originalUrl, @Future Instant expiresAt) {
}
