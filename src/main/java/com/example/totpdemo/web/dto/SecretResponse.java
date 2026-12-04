package com.example.totpdemo.web.dto;

/**
 * Response of POST /api/totp/secret.
 * The secret is a credential: a real system shows it exactly once,
 * during binding, and afterwards keeps it server-side only.
 */
public class SecretResponse {

    private final String account;
    private final String secret;
    private final String otpAuthUri;
    private final int digits;
    private final int periodSeconds;

    public SecretResponse(String account, String secret, String otpAuthUri,
                          int digits, int periodSeconds) {
        this.account = account;
        this.secret = secret;
        this.otpAuthUri = otpAuthUri;
        this.digits = digits;
        this.periodSeconds = periodSeconds;
    }

    public String getAccount() {
        return account;
    }

    public String getSecret() {
        return secret;
    }

    public String getOtpAuthUri() {
        return otpAuthUri;
    }

    public int getDigits() {
        return digits;
    }

    public int getPeriodSeconds() {
        return periodSeconds;
    }
}
