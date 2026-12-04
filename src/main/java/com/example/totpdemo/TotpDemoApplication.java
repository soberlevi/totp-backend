package com.example.totpdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. The TotpSdk bean comes from the totp-sdk starter's
 * auto-configuration (io.github.soberlevi:totp-sdk-spring-boot-starter);
 * no TOTP configuration is needed here.
 */
@SpringBootApplication
public class TotpDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(TotpDemoApplication.class, args);
    }
}
