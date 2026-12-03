package com.example.totpdemo.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request for POST /api/totp/secret.
 * account is the identifier being bound; it appears in the
 * authenticator app as the entry label.
 */
public record CreateSecretRequest(
        @NotBlank(message = "account must not be blank")
        @Size(max = 128, message = "account is too long")
        String account) {
}
