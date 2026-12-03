package com.example.totpdemo;

import com.example.totpdemo.config.TotpProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(TotpProperties.class)
public class TotpDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(TotpDemoApplication.class, args);
    }
}
