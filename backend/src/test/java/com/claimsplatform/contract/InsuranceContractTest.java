package com.claimsplatform.contract;

import static org.assertj.core.api.Assertions.assertThat;

import com.claimsplatform.contract.domain.ContractStatus;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.contract.domain.InsuranceContract;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class InsuranceContractTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);
    private static final LocalDate END = LocalDate.of(2026, 12, 31);

    private final InsuranceContract contract = new InsuranceContract(
            "AUT-2026-000001",
            null,
            ContractType.AUTO,
            "Peugeot 208, AB-123-CD",
            START,
            END,
            new BigDecimal("15000"),
            new BigDecimal("300"));

    @Test
    void coversIncidentsWithinTheContractPeriodBoundsIncluded() {
        assertThat(contract.covers(START)).isTrue();
        assertThat(contract.covers(END)).isTrue();
        assertThat(contract.covers(START.minusDays(1))).isFalse();
        assertThat(contract.covers(END.plusDays(1))).isFalse();
    }

    @Test
    void terminationShortensTheCoveragePeriod() {
        contract.terminate(LocalDate.of(2026, 6, 30));

        assertThat(contract.coverageEnd()).isEqualTo(LocalDate.of(2026, 6, 30));
        assertThat(contract.covers(LocalDate.of(2026, 7, 1))).isFalse();
    }

    @Test
    void statusDependsOnTheBusinessDate() {
        assertThat(contract.statusOn(START.minusDays(1))).isEqualTo(ContractStatus.NOT_STARTED);
        assertThat(contract.statusOn(START)).isEqualTo(ContractStatus.ACTIVE);
        assertThat(contract.statusOn(END.plusDays(1))).isEqualTo(ContractStatus.EXPIRED);

        contract.terminate(LocalDate.of(2026, 3, 15));

        assertThat(contract.statusOn(LocalDate.of(2026, 3, 14))).isEqualTo(ContractStatus.ACTIVE);
        assertThat(contract.statusOn(LocalDate.of(2026, 3, 15))).isEqualTo(ContractStatus.TERMINATED);
    }
}
