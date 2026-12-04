package com.example.totpdemo;

import io.github.soberlevi.totp.Enrollment;
import io.github.soberlevi.totp.TotpSdk;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Plain usage checks against the SDK itself (no Spring context):
 * TotpSdk.create() is the same default instance the starter
 * auto-configures as a bean. Algorithm-level RFC 6238 vectors are
 * covered by the SDK repository's own tests.
 */
class TotpSdkUsageTest {

    private final TotpSdk totpSdk = TotpSdk.create();

    @Test
    void generateReturnsSecretUriAndQrPng() {
        Enrollment enrollment = totpSdk.generate("user@example.com");

        assertEquals("user@example.com", enrollment.accountInfo());
        // 10 raw secret bytes Base32-encode to exactly 16 characters.
        assertEquals(16, enrollment.secret().length());

        String uri = enrollment.otpAuthUri();
        assertTrue(uri.startsWith("otpauth://totp/user%40example.com"));
        assertTrue(uri.contains("secret=" + enrollment.secret()));
        // No issuer: the account info alone labels the entry.
        assertFalse(uri.contains("issuer"));
        assertTrue(uri.contains("algorithm=SHA1&digits=6&period=30"));

        byte[] png = enrollment.qrPng();
        assertTrue(png.length > 0);
        assertEquals((byte) 0x89, png[0]);
        assertEquals((byte) 'P', png[1]);
        assertEquals((byte) 'N', png[2]);
        assertEquals((byte) 'G', png[3]);
    }

    @Test
    void stepwiseGenerationWorksToo() {
        String secret = totpSdk.generateSecret();
        String uri = totpSdk.buildOtpAuthUri("user@example.com", secret);
        assertTrue(uri.contains("secret=" + secret));
        assertTrue(totpSdk.generateQrPng(uri).length > 0);
        assertTrue(totpSdk.generateQrPng("user@example.com", secret).length > 0);
    }

    @Test
    void verifyRejectsWrongCode() {
        Enrollment enrollment = totpSdk.generate("user@example.com");
        assertFalse(totpSdk.verify(enrollment.secret(), "000000"));
    }
}
