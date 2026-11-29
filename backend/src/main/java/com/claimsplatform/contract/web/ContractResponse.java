package com.claimsplatform.contract.web;

import com.claimsplatform.contract.domain.ContractStatus;
import com.claimsplatform.contract.domain.ContractType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractResponse(
        Long id,
        String contractNumber,
        ContractType type,
        String insuredObject,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate terminatedOn,
        LocalDate coverageEnd,
        BigDecimal coverageCeiling,
        BigDecimal deductible,
        ContractStatus status) {}
