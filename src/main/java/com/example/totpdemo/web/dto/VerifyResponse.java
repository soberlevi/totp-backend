package com.example.totpdemo.web.dto;

/** Response of POST /api/totp/verify. */
public class VerifyResponse {

    private final boolean valid;

    public VerifyResponse(boolean valid) {
        this.valid = valid;
    }

    public boolean isValid() {
        return valid;
    }
}
