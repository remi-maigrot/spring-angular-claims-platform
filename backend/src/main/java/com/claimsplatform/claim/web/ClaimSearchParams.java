package com.claimsplatform.claim.web;

import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.claim.domain.ClaimType;
import com.claimsplatform.contract.domain.ContractType;
import java.time.LocalDate;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;

public record ClaimSearchParams(
        Set<ClaimStatus> status,
        ClaimType type,
        ContractType contractType,
        String reference,
        Assignment assignment,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate declaredFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate declaredTo) {

    public enum Assignment {
        ALL,
        MINE,
        UNASSIGNED
    }
}
