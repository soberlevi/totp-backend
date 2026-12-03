package com.example.totpdemo.web.dto;

/**
 * Response of POST /api/totp/secret.
 * The secret is a credential: a real system shows it exactly once,
 * during binding, and afterwards keeps it server-side only.
 */
public record SecretResponse(
        String account,
        String secret,
        String otpAuthUri,
        int digits,
        int periodSeconds) {
}
