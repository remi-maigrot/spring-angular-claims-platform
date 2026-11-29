package com.claimsplatform.claim.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record AcceptClaimRequest(
        @NotNull(message = "Le montant des dommages retenu est obligatoire.")
        @DecimalMin(value = "0.00", message = "Le montant retenu ne peut pas être négatif.")
        @Digits(integer = 10, fraction = 2, message = "Le montant retenu est invalide.")
        BigDecimal assessedAmount,

        @Size(max = 1000, message = "Le commentaire ne peut pas dépasser 1000 caractères.")
        String comment) {}
