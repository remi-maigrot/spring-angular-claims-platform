package com.claimsplatform.support;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.domain.ClaimType;
import com.claimsplatform.claim.repository.ClaimRepository;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.contract.domain.InsuranceContract;
import com.claimsplatform.contract.repository.InsuranceContractRepository;
import com.claimsplatform.security.JwtTokenService;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.domain.Role;
import com.claimsplatform.user.repository.AppUserRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

@TestComponent
public class TestFixtures {

    public static final String PASSWORD = "Correct-Horse-42";

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private final JdbcTemplate jdbcTemplate;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;
    private final InsuranceContractRepository contractRepository;
    private final ClaimRepository claimRepository;
    private final TransactionTemplate transactionTemplate;

    public TestFixtures(
            JdbcTemplate jdbcTemplate,
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService tokenService,
            InsuranceContractRepository contractRepository,
            ClaimRepository claimRepository,
            TransactionTemplate transactionTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.contractRepository = contractRepository;
        this.claimRepository = claimRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public void deleteAll() {
        jdbcTemplate.execute("truncate table claim_document, claim_status_change, claim, insurance_contract, app_user"
                + " restart identity cascade");
    }

    public AppUser user(Role role) {
        int n = SEQUENCE.incrementAndGet();
        return userRepository.save(new AppUser(
                role.name().toLowerCase() + n + "@example.com",
                passwordEncoder.encode(PASSWORD),
                "Prénom" + n,
                "Nom" + n,
                role,
                Instant.now()));
    }

    public AppUser policyholder() {
        return user(Role.POLICYHOLDER);
    }

    public AppUser handler() {
        return user(Role.CLAIMS_HANDLER);
    }

    public AppUser admin() {
        return user(Role.ADMIN);
    }

    public String bearer(AppUser user) {
        return "Bearer " + tokenService.issue(user).value();
    }

    /** Active contract started a year ago, ceiling 20 000 €, deductible 300 €. */
    public InsuranceContract contract(AppUser holder, ContractType type) {
        int n = SEQUENCE.incrementAndGet();
        LocalDate today = LocalDate.now();
        return contractRepository.save(new InsuranceContract(
                "%s-TEST-%05d".formatted(type == ContractType.AUTO ? "AUT" : "HAB", n),
                holder,
                type,
                type == ContractType.AUTO ? "Renault Mégane, AA-%03d-BB".formatted(n) : "Appartement T2, Lille",
                today.minusYears(1),
                today.plusYears(1),
                new BigDecimal("20000.00"),
                new BigDecimal("300.00")));
    }

    public InsuranceContract save(InsuranceContract contract) {
        return contractRepository.save(contract);
    }

    public Claim declaredClaim(InsuranceContract contract) {
        int n = SEQUENCE.incrementAndGet();
        ClaimType type = contract.getType() == ContractType.AUTO ? ClaimType.COLLISION : ClaimType.WATER_DAMAGE;
        return claimRepository.save(Claim.declare(
                "SIN-TEST-%06d".formatted(n),
                contract,
                type,
                LocalDate.now().minusDays(3),
                "Dommages constatés au retour de congés, détail dans le constat joint.",
                new BigDecimal("1500.00"),
                contract.getHolder(),
                Instant.now()));
    }

    /** Claim whose documents were requested {@code daysAgo} days ago by {@code handler}. */
    public Claim claimWaitingForDocuments(InsuranceContract contract, AppUser handler, int daysAgo) {
        long claimId = declaredClaim(contract).getId();
        Claim claim = transactionTemplate.execute(status -> {
            Claim managed = claimRepository.findWithContractById(claimId).orElseThrow();
            managed.assignTo(handler, Instant.now());
            managed.requestDocuments(handler, "Merci de transmettre le constat amiable.", Instant.now());
            return managed;
        });
        backdateStatusChange(claimId, daysAgo);
        return claim;
    }

    public void backdateStatusChange(long claimId, int daysAgo) {
        jdbcTemplate.update(
                "update claim set status_changed_at = now() - make_interval(days => ?) where id = ?", daysAgo, claimId);
    }

    public Claim reload(long claimId) {
        return claimRepository.findWithContractById(claimId).orElseThrow();
    }

    public JdbcTemplate jdbc() {
        return jdbcTemplate;
    }
}
