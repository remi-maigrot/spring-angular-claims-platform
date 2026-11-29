package com.claimsplatform.support;

import com.claimsplatform.security.JwtTokenService;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.domain.Role;
import com.claimsplatform.user.repository.AppUserRepository;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@TestComponent
public class TestFixtures {

    public static final String PASSWORD = "Correct-Horse-42";

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private final JdbcTemplate jdbcTemplate;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;

    public TestFixtures(
            JdbcTemplate jdbcTemplate,
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService tokenService) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public void deleteAll() {
        jdbcTemplate.execute("truncate table claim_document, claim_status_change, claim, insurance_contract, app_user"
                + " restart identity cascade");
    }

    public AppUser user(Role role) {
        int n = SEQUENCE.incrementAndGet();
        return userRepository.save(new AppUser(
                role.name().toLowerCase() + n + "@example.com",
                passwordEncoder.encode(PASSWORD),
                "Prénom" + n,
                "Nom" + n,
                role,
                Instant.now()));
    }

    public AppUser policyholder() {
        return user(Role.POLICYHOLDER);
    }

    public AppUser handler() {
        return user(Role.CLAIMS_HANDLER);
    }

    public AppUser admin() {
        return user(Role.ADMIN);
    }

    public String bearer(AppUser user) {
        return "Bearer " + tokenService.issue(user).value();
    }
}
