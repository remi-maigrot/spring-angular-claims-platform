package com.claimsplatform.user.service;

import com.claimsplatform.common.error.ResourceNotFoundException;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserQueryService {

    private final AppUserRepository userRepository;

    public UserQueryService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AppUser getById(long id) {
        return userRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Utilisateur", id));
    }
}
