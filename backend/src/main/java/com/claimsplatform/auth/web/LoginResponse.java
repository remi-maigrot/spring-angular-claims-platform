package com.claimsplatform.auth.web;

import com.claimsplatform.user.web.UserResponse;
import java.time.Instant;

public record LoginResponse(String accessToken, String tokenType, Instant expiresAt, UserResponse user) {}
