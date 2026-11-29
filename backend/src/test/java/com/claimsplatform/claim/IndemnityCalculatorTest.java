package com.claimsplatform.claim;

import static org.assertj.core.api.Assertions.assertThat;

import com.claimsplatform.claim.domain.IndemnityCalculator;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.contract.domain.InsuranceContract;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class IndemnityCalculatorTest {

    private final InsuranceContract contract = new InsuranceContract(
            "HAB-2026-000001",
            null,
            ContractType.HOME,
            "Maison, Nantes",
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31),
            new BigDecimal("20000.00"),
            new BigDecimal("300.00"));

    @ParameterizedTest(name = "assessed {0} -> indemnity {1}")
    @CsvSource({
        "1500.00, 1200.00", // deductible subtracted
        "300.00, 0.00", // damage equal to the deductible
        "120.00, 0.00", // never negative
        "20300.00, 20000.00", // exactly at the ceiling once the deductible is applied
        "45000.00, 20000.00", // capped by the ceiling, deductible does not lower a capped payout
        "1234.565, 934.57" // rounded to the cent
    })
    void appliesDeductibleThenCeiling(String assessed, String expected) {
        assertThat(IndemnityCalculator.indemnity(new BigDecimal(assessed), contract))
                .isEqualByComparingTo(expected);
    }
}
