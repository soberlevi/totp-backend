package com.example.totpdemo.service;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;
import com.example.totpdemo.config.TotpProperties;
import org.apache.commons.codec.binary.Base32;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;

/**
 * Thin business wrapper around java-otp (com.eatthepath:java-otp).
 *
 * The library deliberately does exactly one thing: generate and
 * validate HOTP/TOTP codes from a {@link SecretKey} and a timestamp.
 * Everything around it lives here, and only here:
 *   - secret generation: JDK {@link KeyGenerator} + Commons Codec Base32
 *   - otpauth:// URI assembly (the QR code's text content)
 *   - the +/- allowedDiscrepancy verify window (the library validates
 *     a single timestamp only; clock-skew tolerance is the caller's job)
 */
@Service
public class TotpService {

    private final TimeBasedOneTimePasswordGenerator generator;
    private final Clock clock;
    private final TotpProperties properties;

    public TotpService(TimeBasedOneTimePasswordGenerator generator,
                       Clock clock,
                       TotpProperties properties) {
        this.generator = generator;
        this.clock = clock;
        this.properties = properties;
    }

    /**
     * Generate a fresh secret, returned in the Base32 form
     * authenticator apps expect. A real system encrypts this, stores
     * it on the user record, and generates it exactly once, at
     * binding time.
     */
    public String generateSecret() {
        try {
            KeyGenerator keyGenerator =
                    KeyGenerator.getInstance(TimeBasedOneTimePasswordGenerator.TOTP_ALGORITHM_HMAC_SHA1);
            keyGenerator.init(properties.secretBytes() * 8);
            byte[] rawKey = keyGenerator.generateKey().getEncoded();
            // Base32 with padding stripped: the form apps display/accept.
            return new Base32().encodeToString(rawKey).replace("=", "");
        } catch (NoSuchAlgorithmException e) {
            // HmacSHA1 is guaranteed to exist on every JVM.
            throw new IllegalStateException("HmacSHA1 KeyGenerator unavailable", e);
        }
    }

    /**
     * Build the otpauth:// URI (the QR code's text content).
     * Format: otpauth://totp/{account}?secret=...
     * &algorithm=SHA1&digits=6&period=30 — the label is just the
     * account; there is no issuer, so the account alone identifies
     * the entry in the authenticator app.
     */
    public String buildOtpAuthUri(String account, String secret) {
        return "otpauth://totp/" + urlEncode(account)
                + "?secret=" + secret
                + "&algorithm=SHA1"
                + "&digits=" + properties.digits()
                + "&period=" + properties.periodSeconds();
    }

    /**
     * The code for the current moment. For debugging/demos only:
     * a real login flow never exposes this, it only verifies.
     */
    public String currentCode(String secret) {
        return currentCode(secret, clock.instant());
    }

    /** The code for an arbitrary moment (used by the RFC vector tests). */
    public String currentCode(String secret, Instant timestamp) {
        try {
            // Locale.ROOT pins ASCII digits: the default locale can
            // render numbers with non-ASCII digits on some systems.
            return generator.generateOneTimePasswordString(secretKey(secret), timestamp, Locale.ROOT);
        } catch (InvalidKeyException e) {
            throw new IllegalStateException("Failed to generate code", e);
        }
    }

    /** Verify a code the user read from their authenticator app, at the current time. */
    public boolean verify(String secret, String code) {
        return verify(secret, code, clock.instant());
    }

    /**
     * Verify at an arbitrary moment, accepting the codes of the
     * neighbouring +/- allowedDiscrepancy periods as well, to absorb
     * clock skew between server and phone.
     */
    public boolean verify(String secret, String code, Instant timestamp) {
        SecretKey key = secretKey(secret);
        try {
            for (int offset = -properties.allowedDiscrepancy();
                 offset <= properties.allowedDiscrepancy(); offset++) {
                Instant candidate = timestamp.plusSeconds((long) offset * properties.periodSeconds());
                if (generator.validateOneTimePassword(key, candidate, code)) {
                    return true;
                }
            }
            return false;
        } catch (InvalidKeyException e) {
            throw new IllegalStateException("Failed to verify code", e);
        }
    }

    /** Decode a Base32 secret back into the raw key java-otp works on. */
    private SecretKey secretKey(String base32Secret) {
        byte[] rawKey = new Base32().decode(base32Secret);
        if (rawKey.length == 0) {
            throw new IllegalArgumentException("secret is not valid Base32");
        }
        return new SecretKeySpec(rawKey, generator.getAlgorithm());
    }

    private static String urlEncode(String value) {
        // URLEncoder is form encoding: spaces become '+', but a URI
        // wants %20 — fix that one difference up.
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
