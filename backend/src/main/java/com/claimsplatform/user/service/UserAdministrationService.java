package com.claimsplatform.user.service;

import com.claimsplatform.common.error.BusinessRuleException;
import com.claimsplatform.common.error.ConflictException;
import com.claimsplatform.common.error.ResourceNotFoundException;
import com.claimsplatform.contract.repository.InsuranceContractRepository;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.domain.Role;
import com.claimsplatform.user.repository.AppUserRepository;
import com.claimsplatform.user.repository.UserSpecifications;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserAdministrationService {

    private static final Logger log = LoggerFactory.getLogger(UserAdministrationService.class);

    private final AppUserRepository userRepository;
    private final InsuranceContractRepository contractRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public UserAdministrationService(
            AppUserRepository userRepository,
            InsuranceContractRepository contractRepository,
            PasswordEncoder passwordEncoder,
            Clock clock) {
        this.userRepository = userRepository;
        this.contractRepository = contractRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<AppUser> search(String search, Role role, Boolean enabled, Pageable pageable) {
        return userRepository.findAll(UserSpecifications.matching(search, role, enabled), pageable);
    }

    public AppUser create(CreateUserCommand command, AuthenticatedUser admin) {
        String email = AppUser.normalizeEmail(command.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("EMAIL_ALREADY_USED", "Un compte existe déjà pour l'adresse " + email + ".");
        }
        AppUser user = userRepository.save(new AppUser(
                email,
                passwordEncoder.encode(command.password()),
                command.firstName().trim(),
                command.lastName().trim(),
                command.role(),
                clock.instant()));
        log.info("User {} created with role {} by admin {}", user.getId(), user.getRole(), admin.id());
        return user;
    }

    public AppUser update(long userId, UpdateUserCommand command, AuthenticatedUser admin) {
        AppUser user =
                userRepository.findById(userId).orElseThrow(() -> ResourceNotFoundException.of("Utilisateur", userId));
        if (user.getId() == admin.id() && (command.role() != Role.ADMIN || !command.enabled())) {
            throw new BusinessRuleException(
                    "SELF_LOCKOUT",
                    "Vous ne pouvez ni désactiver votre propre compte ni retirer votre rôle d'administrateur.");
        }
        if (user.hasRole(Role.POLICYHOLDER)
                && command.role() != Role.POLICYHOLDER
                && !contractRepository
                        .findByHolderIdOrderByStartDateDesc(userId)
                        .isEmpty()) {
            throw new BusinessRuleException(
                    "CONTRACT_HOLDER_ROLE_LOCKED",
                    "Ce compte est titulaire de contrats : son rôle d'assuré ne peut pas être changé.");
        }
        user.updateProfile(command.firstName().trim(), command.lastName().trim(), command.role());
        if (command.enabled()) {
            user.enable();
        } else {
            user.disable();
        }
        log.info(
                "User {} updated by admin {}: role {}, enabled {}",
                userId,
                admin.id(),
                command.role(),
                command.enabled());
        return user;
    }
}
