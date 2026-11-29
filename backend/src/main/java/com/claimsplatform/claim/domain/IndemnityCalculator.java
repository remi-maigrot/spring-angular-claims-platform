package com.claimsplatform.claim.domain;

import com.claimsplatform.contract.domain.InsuranceContract;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class IndemnityCalculator {

    private IndemnityCalculator() {}

    /**
     * The deductible is subtracted from the assessed damage first, then the contract ceiling caps the result.
     * Applying the ceiling first would let the deductible lower payouts that already hit the ceiling.
     */
    public static BigDecimal indemnity(BigDecimal assessedAmount, InsuranceContract contract) {
        BigDecimal afterDeductible =
                assessedAmount.subtract(contract.getDeductible()).max(BigDecimal.ZERO);
        return afterDeductible.min(contract.getCoverageCeiling()).setScale(2, RoundingMode.HALF_UP);
    }
}
