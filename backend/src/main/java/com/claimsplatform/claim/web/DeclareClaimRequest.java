package com.claimsplatform.claim.web;

import com.claimsplatform.claim.domain.ClaimType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DeclareClaimRequest(
        @NotNull(message = "Le contrat est obligatoire.") Long contractId,

        @NotNull(message = "Le type de sinistre est obligatoire.")
        ClaimType type,

        @NotNull(message = "La date du sinistre est obligatoire.")
        LocalDate incidentDate,

        @NotBlank(message = "La description est obligatoire.")
        @Size(min = 20, max = 4000, message = "La description doit contenir entre 20 et 4000 caractères.")
        String description,

        @NotNull(message = "Le montant estimé est obligatoire.")
        @DecimalMin(value = "1.00", message = "Le montant estimé doit être d'au moins 1 €.")
        @Digits(integer = 10, fraction = 2, message = "Le montant estimé est invalide.")
        BigDecimal estimatedAmount) {}
