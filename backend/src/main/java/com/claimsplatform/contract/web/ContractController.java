package com.claimsplatform.contract.web;

import com.claimsplatform.contract.service.ContractQueryService;
import com.claimsplatform.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contracts")
@Tag(name = "Contracts")
public class ContractController {

    private final ContractQueryService contractQueryService;
    private final ContractMapper contractMapper;
    private final Clock clock;

    public ContractController(ContractQueryService contractQueryService, ContractMapper contractMapper, Clock clock) {
        this.contractQueryService = contractQueryService;
        this.contractMapper = contractMapper;
        this.clock = clock;
    }

    @GetMapping
    @PreAuthorize("hasRole('POLICYHOLDER')")
    @Operation(summary = "Contracts held by the authenticated policyholder")
    public List<ContractResponse> myContracts(AuthenticatedUser user) {
        LocalDate today = LocalDate.now(clock);
        return contractQueryService.contractsOf(user.id()).stream()
                .map(contract -> contractMapper.toResponse(contract, today))
                .toList();
    }
}
