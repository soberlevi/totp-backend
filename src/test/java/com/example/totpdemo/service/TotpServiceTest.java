package com.example.totpdemo.service;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;
import com.example.totpdemo.config.TotpProperties;
import org.apache.commons.codec.binary.Base32;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end checks against the official RFC 6238 test vectors.
 * The secret GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ is the Base32 form of
 * the ASCII string "12345678901234567890"; at T = 59s (counter 1)
 * its 8-digit code is 94287082, i.e. the 6-digit code 287082.
 */
class TotpServiceTest {

    private static final String RFC_SECRET = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";

    private final TotpProperties properties =
            new TotpProperties(6, 30, 1, 20, 256);

    private TotpService service() throws Exception {
        TimeBasedOneTimePasswordGenerator generator = new TimeBasedOneTimePasswordGenerator(
                Duration.ofSeconds(properties.periodSeconds()),
                properties.digits(),
                TimeBasedOneTimePasswordGenerator.TOTP_ALGORITHM_HMAC_SHA1);
        return new TotpService(generator, Clock.systemUTC(), properties);
    }

    @Test
    void currentCodeMatchesRfc6238Vector() throws Exception {
        assertEquals("287082", service().currentCode(RFC_SECRET, Instant.ofEpochSecond(59)));
    }

    @Test
    void verifyAcceptsCodeOnePeriodLater() throws Exception {
        // The code for T=59 checked at T=89: one period apart,
        // still inside the +/-1 tolerance window.
        assertTrue(service().verify(RFC_SECRET, "287082", Instant.ofEpochSecond(89)));
    }

    @Test
    void verifyRejectsWrongAndExpiredCodes() throws Exception {
        assertFalse(service().verify(RFC_SECRET, "000000", Instant.ofEpochSecond(59)));
        // Two periods apart: outside the tolerance window.
        assertFalse(service().verify(RFC_SECRET, "287082", Instant.ofEpochSecond(119)));
    }

    @Test
    void generatedSecretIsConfiguredSize() throws Exception {
        String secret = service().generateSecret();
        // 20 raw bytes Base32-encode to exactly 32 characters.
        assertEquals(32, secret.length());
        assertEquals(20, new Base32().decode(secret).length);
    }

    @Test
    void otpAuthUriHasExpectedShape() throws Exception {
        String uri = service().buildOtpAuthUri("user@example.com", RFC_SECRET);
        assertTrue(uri.startsWith("otpauth://totp/user%40example.com"));
        assertTrue(uri.contains("secret=" + RFC_SECRET));
        assertFalse(uri.contains("issuer"));
        assertTrue(uri.contains("algorithm=SHA1&digits=6&period=30"));
    }

    @Test
    void qrPngHasPngMagicBytes() throws Exception {
        QrCodeService qrCodeService = new QrCodeService(properties);
        byte[] png = qrCodeService.generatePng(
                service().buildOtpAuthUri("user@example.com", RFC_SECRET));
        assertTrue(png.length > 0);
        assertEquals((byte) 0x89, png[0]);
        assertEquals((byte) 'P', png[1]);
        assertEquals((byte) 'N', png[2]);
        assertEquals((byte) 'G', png[3]);
    }
}
