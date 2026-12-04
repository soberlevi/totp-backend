package com.example.totpdemo.web;

import com.example.totpdemo.web.dto.CreateSecretRequest;
import com.example.totpdemo.web.dto.SecretResponse;
import com.example.totpdemo.web.dto.VerifyRequest;
import com.example.totpdemo.web.dto.VerifyResponse;
import io.github.soberlevi.totp.Enrollment;
import io.github.soberlevi.totp.TotpSdk;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Thin REST layer over the TOTP SDK (io.github.soberlevi:totp-sdk-spring-boot-starter).
 * All generation/verification logic lives in the SDK; parameters are the
 * fixed authenticator convention: HMAC-SHA1, 6 digits, 30-second period.
 */
@Validated
@RestController
@RequestMapping("/api/totp")
public class TotpController {

    private static final int DIGITS = 6;
    private static final int PERIOD_SECONDS = 30;

    private final TotpSdk totpSdk;

    public TotpController(TotpSdk totpSdk) {
        this.totpSdk = totpSdk;
    }

    /**
     * Step 1 - bind: one SDK call generates the secret, the otpauth://
     * URI (the QR code's text content) and the QR image together.
     * Account info must not contain a colon (the SDK rejects it, since
     * authenticator apps would split the display name there).
     */
    @PostMapping("/secret")
    public SecretResponse createSecret(@Valid @RequestBody CreateSecretRequest request) {
        Enrollment enrollment = totpSdk.generate(request.getAccount());
        return new SecretResponse(
                enrollment.accountInfo(),
                enrollment.secret(),
                enrollment.otpAuthUri(),
                DIGITS,
                PERIOD_SECONDS);
    }

    /**
     * Step 2 - enroll: render the QR code PNG for the authenticator app.
     * Note the secret travels in the query string here for demo
     * simplicity; in production, bind this to the login session
     * instead of accepting a secret parameter.
     */
    @GetMapping(value = "/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrCode(@RequestParam @NotBlank String account,
                                         @RequestParam @NotBlank String secret) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(totpSdk.generateQrPng(account, secret));
    }

    /**
     * Step 3 - login: verify the 6-digit code from the app
     * (the SDK allows +/- 1 period of clock skew).
     */
    @PostMapping("/verify")
    public VerifyResponse verify(@Valid @RequestBody VerifyRequest request) {
        return new VerifyResponse(totpSdk.verify(request.getSecret(), request.getCode()));
    }
}
