package com.claimsplatform.auth.web;

import com.claimsplatform.auth.service.AuthenticationService;
import com.claimsplatform.user.web.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthenticationService authenticationService;
    private final UserMapper userMapper;

    public AuthController(AuthenticationService authenticationService, UserMapper userMapper) {
        this.authenticationService = authenticationService;
        this.userMapper = userMapper;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Exchange credentials for an access token")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        var result = authenticationService.login(request.email(), request.password());
        return new LoginResponse(
                result.token().value(), "Bearer", result.token().expiresAt(), userMapper.toResponse(result.user()));
    }
}
