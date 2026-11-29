package com.claimsplatform.security;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.time.Duration;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class JwtPropertiesTest {

    @Test
    void rejectsKeysShorterThan256Bits() {
        String shortKey = Base64.getEncoder().encodeToString(new byte[31]);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new JwtProperties(shortKey, "claims-platform", Duration.ofHours(1)));
    }

    @Test
    void acceptsA256BitKey() {
        String key = Base64.getEncoder().encodeToString(new byte[32]);

        assertThatNoException().isThrownBy(() -> new JwtProperties(key, "claims-platform", Duration.ofHours(1)));
    }
}
