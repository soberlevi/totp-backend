package com.example.totpdemo.web.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Request for POST /api/totp/secret.
 * account is the identifier being bound; it appears in the
 * authenticator app as the entry label.
 */
public class CreateSecretRequest {

    @NotBlank(message = "account must not be blank")
    @Size(max = 128, message = "account is too long")
    private String account;

    public CreateSecretRequest() {
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }
}
