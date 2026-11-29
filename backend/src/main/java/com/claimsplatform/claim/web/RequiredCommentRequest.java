package com.claimsplatform.claim.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequiredCommentRequest(
        @NotBlank(message = "Un commentaire est obligatoire.")
        @Size(max = 1000, message = "Le commentaire ne peut pas dépasser 1000 caractères.")
        String comment) {}
