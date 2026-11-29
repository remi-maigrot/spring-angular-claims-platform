package com.claimsplatform.user.service;

import com.claimsplatform.user.domain.Role;

public record UpdateUserCommand(String firstName, String lastName, Role role, boolean enabled) {}
