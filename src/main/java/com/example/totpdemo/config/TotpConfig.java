package com.example.totpdemo.config;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;

/**
 * Assembles the java-otp generator and the clock as Spring beans.
 * java-otp has no Spring Boot starter; this one bean is the whole
 * integration. Business code depends on the generator + Clock, so
 * tests can pin the clock to an RFC 6238 test-vector timestamp.
 */
@Configuration
public class TotpConfig {

    @Bean
    public TimeBasedOneTimePasswordGenerator totpGenerator(TotpProperties properties)
            throws NoSuchAlgorithmException {
        // The authenticator-app convention: HMAC-SHA1, 6 digits, 30s step
        return new TimeBasedOneTimePasswordGenerator(
                Duration.ofSeconds(properties.periodSeconds()),
                properties.digits(),
                TimeBasedOneTimePasswordGenerator.TOTP_ALGORITHM_HMAC_SHA1);
    }

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
