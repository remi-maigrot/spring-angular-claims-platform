package com.claimsplatform.user.web;

import com.claimsplatform.user.domain.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "Le prénom est obligatoire.") @Size(max = 80)
        String firstName,

        @NotBlank(message = "Le nom est obligatoire.") @Size(max = 80)
        String lastName,

        @NotNull(message = "Le rôle est obligatoire.") Role role,
        boolean enabled) {}
