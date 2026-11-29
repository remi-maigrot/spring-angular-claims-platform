package com.claimsplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ClaimsPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClaimsPlatformApplication.class, args);
    }
}
