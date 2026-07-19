package com.complaintapp.utility;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/** Generates opaque, cryptographically random session tokens for the demo auth scheme. */
@Component
public class TokenGenerator {

    private static final SecureRandom RNG = new SecureRandom();
    private static final int TOKEN_BYTES = 24;

    public String newToken() {
        byte[] b = new byte[TOKEN_BYTES];
        RNG.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}
