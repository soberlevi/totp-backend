package com.example.totpdemo.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request for POST /api/totp/verify.
 *
 * Demo shape only: the client sends the secret so this sample can
 * stay stateless. In production the secret must be looked up
 * server-side from the logged-in user's record - never accepted
 * from the client.
 */
public record VerifyRequest(
        @NotBlank(message = "secret must not be blank")
        String secret,

        @NotBlank(message = "code must not be blank")
        @Pattern(regexp = "[0-9]{6}", message = "code must be exactly 6 digits")
        String code) {
}
