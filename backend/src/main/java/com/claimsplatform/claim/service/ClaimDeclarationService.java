package com.claimsplatform.claim.service;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.repository.ClaimRepository;
import com.claimsplatform.common.error.BusinessRuleException;
import com.claimsplatform.common.error.ResourceNotFoundException;
import com.claimsplatform.contract.domain.InsuranceContract;
import com.claimsplatform.contract.repository.InsuranceContractRepository;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.service.UserQueryService;
import java.time.Clock;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimDeclarationService {

    private static final Logger log = LoggerFactory.getLogger(ClaimDeclarationService.class);

    private final ClaimRepository claimRepository;
    private final InsuranceContractRepository contractRepository;
    private final UserQueryService userQueryService;
    private final Clock clock;

    public ClaimDeclarationService(
            ClaimRepository claimRepository,
            InsuranceContractRepository contractRepository,
            UserQueryService userQueryService,
            Clock clock) {
        this.claimRepository = claimRepository;
        this.contractRepository = contractRepository;
        this.userQueryService = userQueryService;
        this.clock = clock;
    }

    @Transactional
    public Claim declare(AuthenticatedUser policyholder, DeclareClaimCommand command) {
        InsuranceContract contract = contractRepository
                .findById(command.contractId())
                .filter(c -> c.isHeldBy(policyholder.id()))
                .orElseThrow(() -> ResourceNotFoundException.of("Contrat", command.contractId()));
        LocalDate today = LocalDate.now(clock);
        checkCoverage(contract, command, today);

        Claim claim = Claim.declare(
                nextReference(today),
                contract,
                command.type(),
                command.incidentDate(),
                command.description().trim(),
                command.estimatedAmount(),
                userQueryService.getById(policyholder.id()),
                clock.instant());
        Claim saved = claimRepository.save(claim);
        log.info("Claim {} declared on contract {}", saved.getReference(), contract.getContractNumber());
        return saved;
    }

    private static void checkCoverage(InsuranceContract contract, DeclareClaimCommand command, LocalDate today) {
        if (contract.isTerminatedOn(today)) {
            throw new BusinessRuleException(
                    "CONTRACT_TERMINATED",
                    "Le contrat %s est résilié depuis le %s : aucune déclaration n'est possible."
                            .formatted(contract.getContractNumber(), contract.getTerminatedOn()));
        }
        if (command.incidentDate().isAfter(today)) {
            throw new BusinessRuleException(
                    "INCIDENT_IN_FUTURE", "La date du sinistre ne peut pas être dans le futur.");
        }
        if (!contract.covers(command.incidentDate())) {
            throw new BusinessRuleException(
                    "INCIDENT_OUTSIDE_COVERAGE",
                    "La date du sinistre est hors de la période de couverture du contrat (du %s au %s)."
                            .formatted(contract.getStartDate(), contract.coverageEnd()));
        }
        if (!command.type().isCoveredBy(contract.getType())) {
            throw new BusinessRuleException(
                    "CLAIM_TYPE_NOT_COVERED", "Ce type de sinistre n'est pas couvert par ce contrat.");
        }
    }

    private String nextReference(LocalDate today) {
        return "SIN-%d-%06d".formatted(today.getYear(), claimRepository.nextReferenceNumber());
    }
}
