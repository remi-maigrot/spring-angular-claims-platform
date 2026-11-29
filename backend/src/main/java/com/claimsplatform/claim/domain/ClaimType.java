package com.claimsplatform.claim.domain;

import com.claimsplatform.contract.domain.ContractType;
import java.util.EnumSet;
import java.util.Set;

public enum ClaimType {
    COLLISION(ContractType.AUTO),
    VEHICLE_THEFT(ContractType.AUTO),
    VANDALISM(ContractType.AUTO),
    GLASS_BREAKAGE(ContractType.AUTO, ContractType.HOME),
    FIRE(ContractType.AUTO, ContractType.HOME),
    WATER_DAMAGE(ContractType.HOME),
    BURGLARY(ContractType.HOME),
    STORM(ContractType.HOME);

    private final Set<ContractType> coveredBy;

    ClaimType(ContractType first, ContractType... others) {
        this.coveredBy = EnumSet.of(first, others);
    }

    public boolean isCoveredBy(ContractType contractType) {
        return coveredBy.contains(contractType);
    }
}
