package com.example.totpdemo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Typed mapping of the totp.* block in application.yml.
 * Defaults match the file, so the app also runs with no config at all.
 */
@ConfigurationProperties(prefix = "totp")
public record TotpProperties(
        @DefaultValue("6") int digits,
        @DefaultValue("30") int periodSeconds,
        @DefaultValue("1") int allowedDiscrepancy,
        @DefaultValue("20") int secretBytes,
        @DefaultValue("256") int qrSize) {
}
