package com.bookverse.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

import java.nio.charset.StandardCharsets;

/** Hashes and verifies passwords with BCrypt, which salts every hash. */
public final class PasswordHasher {

    /** BCrypt cannot process longer passwords. */
    public static final int MAX_BYTES = 72;

    private final int cost;

    public PasswordHasher(int cost) {
        this.cost = cost;
    }

    public String hash(String password) {
        return BCrypt.withDefaults().hashToString(cost, password.toCharArray());
    }

    public boolean matches(String password, String hash) {
        return password != null && fits(password)
                && BCrypt.verifyer().verify(password.toCharArray(), hash).verified;
    }

    /** Tells whether a password is short enough for BCrypt. */
    public static boolean fits(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES;
    }
}
