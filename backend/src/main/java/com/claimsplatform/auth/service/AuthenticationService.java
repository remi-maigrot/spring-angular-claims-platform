package com.claimsplatform.auth.service;

import com.claimsplatform.security.JwtTokenService;
import com.claimsplatform.security.JwtTokenService.IssuedToken;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.repository.AppUserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final JwtTokenService tokenService;

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            AppUserRepository userRepository,
            JwtTokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public AuthenticationResult login(String email, String password) {
        String normalizedEmail = AppUser.normalizeEmail(email);
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(normalizedEmail, password));
        } catch (AuthenticationException ex) {
            // Unknown account, wrong password and disabled account all get the same answer.
            throw new BadCredentialsException("Authentication failed", ex);
        }
        AppUser user = userRepository.findByEmail(normalizedEmail).orElseThrow();
        return new AuthenticationResult(user, tokenService.issue(user));
    }

    public record AuthenticationResult(AppUser user, IssuedToken token) {}
}
