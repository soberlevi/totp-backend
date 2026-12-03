package com.example.totpdemo.web.dto;

/** Response of POST /api/totp/verify. */
public record VerifyResponse(boolean valid) {
}
