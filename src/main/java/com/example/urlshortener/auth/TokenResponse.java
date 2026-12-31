package com.example.urlshortener.auth;

/**
 * Issued access token.
 *
 * @param token signed JWT
 * @param tokenType value to use in the Authorization header
 * @param expiresInSeconds token lifetime
 */
public record TokenResponse(String token, String tokenType, long expiresInSeconds) {
}
