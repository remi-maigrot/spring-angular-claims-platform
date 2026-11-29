package com.claimsplatform.user.service;

import com.claimsplatform.user.domain.Role;

public record CreateUserCommand(String email, String firstName, String lastName, Role role, String password) {}
