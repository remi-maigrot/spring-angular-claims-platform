package com.claimsplatform.user.web;

import com.claimsplatform.user.domain.Role;
import java.time.Instant;

public record UserResponse(
        Long id, String email, String firstName, String lastName, Role role, boolean enabled, Instant createdAt) {}
