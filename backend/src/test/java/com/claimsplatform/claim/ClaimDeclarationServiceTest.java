package com.claimsplatform.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.claim.domain.ClaimType;
import com.claimsplatform.claim.repository.ClaimRepository;
import com.claimsplatform.claim.service.ClaimDeclarationService;
import com.claimsplatform.claim.service.DeclareClaimCommand;
import com.claimsplatform.common.error.BusinessRuleException;
import com.claimsplatform.common.error.ResourceNotFoundException;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.contract.domain.InsuranceContract;
import com.claimsplatform.contract.repository.InsuranceContractRepository;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.domain.Role;
import com.claimsplatform.user.service.UserQueryService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ClaimDeclarationServiceTest {

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);
    private static final long HOLDER_ID = 42L;

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private InsuranceContractRepository contractRepository;

    @Mock
    private UserQueryService userQueryService;

    private ClaimDeclarationService service;
    private AppUser holder;
    private InsuranceContract contract;
    private final AuthenticatedUser caller =
            new AuthenticatedUser(HOLDER_ID, "claire.dubois@example.com", Role.POLICYHOLDER);

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atTime(10, 0).atZone(PARIS).toInstant(), PARIS);
        service = new ClaimDeclarationService(claimRepository, contractRepository, userQueryService, clock);
        holder = new AppUser(
                "claire.dubois@example.com", "{noop}x", "Claire", "Dubois", Role.POLICYHOLDER, Instant.EPOCH);
        ReflectionTestUtils.setField(holder, "id", HOLDER_ID);
        contract = new InsuranceContract(
                "AUT-2026-000101",
                holder,
                ContractType.AUTO,
                "Peugeot 308, FG-215-RT",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31),
                new BigDecimal("25000"),
                new BigDecimal("300"));
        when(contractRepository.findById(7L)).thenReturn(Optional.of(contract));
    }

    @Test
    void declaresAClaimInDeclaredStatusWithAnInitialHistoryEntry() {
        when(userQueryService.getById(HOLDER_ID)).thenReturn(holder);
        when(claimRepository.nextReferenceNumber()).thenReturn(57L);
        when(claimRepository.save(any(Claim.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Claim claim = service.declare(caller, command(ClaimType.COLLISION, TODAY.minusDays(2)));

        assertThat(claim.getReference()).isEqualTo("SIN-2026-000057");
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.DECLARED);
        assertThat(claim.getStatusHistory()).singleElement().satisfies(change -> {
            assertThat(change.getFromStatus()).isNull();
            assertThat(change.getToStatus()).isEqualTo(ClaimStatus.DECLARED);
            assertThat(change.getChangedBy()).isSameAs(holder);
        });
    }

    @Test
    void refusesADeclarationOnATerminatedContract() {
        contract.terminate(TODAY.minusDays(10));

        assertRuleViolation(command(ClaimType.COLLISION, TODAY.minusDays(20)), "CONTRACT_TERMINATED");
    }

    @Test
    void refusesAnIncidentBeforeTheCoverageStarted() {
        assertRuleViolation(command(ClaimType.COLLISION, LocalDate.of(2025, 12, 31)), "INCIDENT_OUTSIDE_COVERAGE");
    }

    @Test
    void refusesAnIncidentDatedInTheFuture() {
        assertRuleViolation(command(ClaimType.COLLISION, TODAY.plusDays(1)), "INCIDENT_IN_FUTURE");
    }

    @Test
    void refusesAClaimTypeThatTheContractDoesNotCover() {
        assertRuleViolation(command(ClaimType.WATER_DAMAGE, TODAY.minusDays(1)), "CLAIM_TYPE_NOT_COVERED");
    }

    @Test
    void hidesContractsHeldBySomeoneElse() {
        var intruder = new AuthenticatedUser(99L, "thomas.girard@example.com", Role.POLICYHOLDER);

        assertThatThrownBy(() -> service.declare(intruder, command(ClaimType.COLLISION, TODAY.minusDays(1))))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(claimRepository, never()).save(any());
    }

    private void assertRuleViolation(DeclareClaimCommand command, String expectedCode) {
        assertThatThrownBy(() -> service.declare(caller, command))
                .isInstanceOfSatisfying(
                        BusinessRuleException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(expectedCode));
        verify(claimRepository, never()).save(any());
    }

    private static DeclareClaimCommand command(ClaimType type, LocalDate incidentDate) {
        return new DeclareClaimCommand(
                7L, type, incidentDate, "Choc arrière à un feu rouge, constat amiable signé.", new BigDecimal("1800"));
    }
}
