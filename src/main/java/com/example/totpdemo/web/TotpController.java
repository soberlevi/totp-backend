package com.example.totpdemo.web;

import com.example.totpdemo.config.TotpProperties;
import com.example.totpdemo.service.QrCodeService;
import com.example.totpdemo.service.TotpService;
import com.example.totpdemo.web.dto.CreateSecretRequest;
import com.example.totpdemo.web.dto.SecretResponse;
import com.example.totpdemo.web.dto.VerifyRequest;
import com.example.totpdemo.web.dto.VerifyResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/totp")
public class TotpController {

    private final TotpService totpService;
    private final QrCodeService qrCodeService;
    private final TotpProperties properties;

    public TotpController(TotpService totpService,
                          QrCodeService qrCodeService,
                          TotpProperties properties) {
        this.totpService = totpService;
        this.qrCodeService = qrCodeService;
        this.properties = properties;
    }

    /**
     * Step 1 - bind: generate a secret for the account and return it
     * together with the otpauth:// URI (the QR code's text content).
     */
    @PostMapping("/secret")
    public SecretResponse createSecret(@Valid @RequestBody CreateSecretRequest request) {
        String secret = totpService.generateSecret();
        String otpAuthUri = totpService.buildOtpAuthUri(request.account(), secret);
        return new SecretResponse(
                request.account(),
                secret,
                otpAuthUri,
                properties.digits(),
                properties.periodSeconds());
    }

    /**
     * Step 2 - enroll: render the otpauth:// URI as a PNG QR code
     * for the authenticator app to scan.
     * Note the secret travels in the query string here for demo
     * simplicity; in production, bind this to the login session
     * instead of accepting a secret parameter.
     */
    @GetMapping(value = "/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrCode(@RequestParam @NotBlank String account,
                                         @RequestParam @NotBlank String secret) {
        String otpAuthUri = totpService.buildOtpAuthUri(account, secret);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(qrCodeService.mimeType()))
                .body(qrCodeService.generatePng(otpAuthUri));
    }

    /**
     * Step 3 - login: verify the 6-digit code from the app.
     */
    @PostMapping("/verify")
    public VerifyResponse verify(@Valid @RequestBody VerifyRequest request) {
        return new VerifyResponse(totpService.verify(request.secret(), request.code()));
    }
}
