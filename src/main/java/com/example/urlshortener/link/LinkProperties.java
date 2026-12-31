package com.example.urlshortener.link;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Short link settings.
 *
 * @param baseUrl public address of the service
 * @param defaultTtl lifetime of a link when the client does not set one
 */
@Validated
@ConfigurationProperties("app.links")
public record LinkProperties(@NotBlank String baseUrl, @NotNull Duration defaultTtl) {
}
