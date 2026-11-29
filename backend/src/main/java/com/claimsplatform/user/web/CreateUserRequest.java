package com.claimsplatform.user.web;

import com.claimsplatform.user.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "L'email est obligatoire.") @Email(message = "Format d'email invalide.") @Size(max = 254)
        String email,

        @NotBlank(message = "Le prénom est obligatoire.") @Size(max = 80)
        String firstName,

        @NotBlank(message = "Le nom est obligatoire.") @Size(max = 80)
        String lastName,

        @NotNull(message = "Le rôle est obligatoire.") Role role,

        @NotNull(message = "Le mot de passe initial est obligatoire.")
        @Size(min = 12, max = 128, message = "Le mot de passe doit contenir entre 12 et 128 caractères.")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).*$",
                message = "Le mot de passe doit contenir au moins une lettre et un chiffre.")
        String password) {}
