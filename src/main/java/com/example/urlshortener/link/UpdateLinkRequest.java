package com.example.urlshortener.link;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

/**
 * Changes of an existing short link.
 *
 * @param originalUrl new address to redirect to
 * @param expiresAt new expiration time, or null to keep the current one
 */
public record UpdateLinkRequest(@NotBlank String originalUrl, @Future Instant expiresAt) {
}
