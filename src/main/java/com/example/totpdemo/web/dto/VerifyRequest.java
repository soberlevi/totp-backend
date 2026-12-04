package com.example.totpdemo.web.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * Request for POST /api/totp/verify.
 *
 * Demo shape only: the client sends the secret so this sample can
 * stay stateless. In production the secret must be looked up
 * server-side from the logged-in user's record - never accepted
 * from the client.
 */
public class VerifyRequest {

    @NotBlank(message = "secret must not be blank")
    private String secret;

    @NotBlank(message = "code must not be blank")
    @Pattern(regexp = "[0-9]{6}", message = "code must be exactly 6 digits")
    private String code;

    public VerifyRequest() {
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
