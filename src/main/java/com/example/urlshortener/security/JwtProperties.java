package com.example.urlshortener.security;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * JWT settings.
 *
 * @param secret HMAC key, at least 32 characters
 * @param ttl token lifetime
 */
@Validated
@ConfigurationProperties("app.jwt")
public record JwtProperties(@NotNull @Size(min = 32) String secret, @NotNull Duration ttl) {
}
