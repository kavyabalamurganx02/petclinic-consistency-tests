package com.portfolio.petclinic.utils;

import com.portfolio.petclinic.models.Owner;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Creates test data. Every owner gets a random last name, so a test can always
 * find "its own" owner even though the database already holds other owners.
 */
public final class TestDataFactory {

    private TestDataFactory() {
        // Utility class.
    }

    /**
     * The app only accepts letters in names and exactly 10 digits in the telephone number,
     * so the values below follow those rules.
     */
    public static Owner randomOwner() {
        return new Owner(
                "Auto" + randomLetters(6),
                "Test" + randomLetters(8),
                randomDigits(3) + " Practice Street",
                "Testville",
                randomDigits(10));
    }

    /** Text of exactly this many letters, e.g. to test a length limit. */
    public static String randomLetters(int length) {
        StringBuilder text = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            text.append((char) ('a' + ThreadLocalRandom.current().nextInt(26)));
        }
        return text.toString();
    }

    /** Text of exactly this many digits. */
    public static String randomDigits(int length) {
        StringBuilder text = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            text.append((char) ('0' + ThreadLocalRandom.current().nextInt(10)));
        }
        return text.toString();
    }
}