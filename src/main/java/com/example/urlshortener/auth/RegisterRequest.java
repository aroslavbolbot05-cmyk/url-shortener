package com.example.urlshortener.auth;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Data required to create an account.
 *
 * @param username unique user name
 * @param password password that satisfies the complexity rules
 */
public record RegisterRequest(
        @NotNull
        @Pattern(regexp = "[A-Za-z0-9_.-]{3,50}",
                message = "must be 3-50 characters: letters, digits, '_', '.', '-'")
        String username,

        @NotNull
        @Pattern(regexp = "(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])[!-~]{8,72}",
                message = "must be 8-72 Latin characters with a digit, "
                        + "an uppercase and a lowercase letter")
        String password) {
}
