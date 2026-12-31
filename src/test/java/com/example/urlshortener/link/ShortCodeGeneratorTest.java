package com.example.urlshortener.link;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.RepeatedTest;

class ShortCodeGeneratorTest {

    private final ShortCodeGenerator generator = new ShortCodeGenerator();

    @RepeatedTest(50)
    void generatesSixToEightLettersAndDigits() {
        assertTrue(generator.generate().matches("[A-Za-z0-9]{6,8}"));
    }
}
