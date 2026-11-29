package com.claimsplatform.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.util.Base64;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(
        @NotBlank String secret,
        @NotBlank String issuer,
        @NotNull Duration ttl) {

    private static final int MIN_HMAC_SHA256_KEY_BYTES = 32;

    public JwtProperties {
        if (secret != null
                && !secret.isBlank()
                && Base64.getDecoder().decode(secret).length < MIN_HMAC_SHA256_KEY_BYTES) {
            throw new IllegalArgumentException("security.jwt.secret must be a Base64 encoded key of at least 256 bits");
        }
    }

    public byte[] secretBytes() {
        return Base64.getDecoder().decode(secret);
    }
}
