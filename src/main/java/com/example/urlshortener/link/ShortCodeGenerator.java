package com.example.urlshortener.link;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

/**
 * Generates random codes of 6-8 letters and digits.
 */
@Component
public class ShortCodeGenerator {

    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int MIN_LENGTH = 6;
    private static final int MAX_LENGTH = 8;

    private final SecureRandom random = new SecureRandom();

    public String generate() {
        int length = random.nextInt(MIN_LENGTH, MAX_LENGTH + 1);
        StringBuilder code = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}
