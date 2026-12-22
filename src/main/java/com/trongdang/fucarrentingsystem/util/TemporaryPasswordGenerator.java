package com.trongdang.fucarrentingsystem.util;

import java.security.SecureRandom;

/** Random password for accounts created by an admin. */
public final class TemporaryPasswordGenerator {
    public static final int LENGTH = 12;

    /** No 0/O, 1/l/I, so the password is easy to read out to the customer. */
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private TemporaryPasswordGenerator() {
    }

    public static String generate() {
        StringBuilder password = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            password.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return password.toString();
    }
}
