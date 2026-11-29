package com.claimsplatform.followup.service;

import com.claimsplatform.claim.domain.Claim;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
class LoggingPolicyholderNotifier implements PolicyholderNotifier {

    private static final Logger log = LoggerFactory.getLogger(LoggingPolicyholderNotifier.class);

    @Override
    public void documentsReminder(Claim claim) {
        log.info(
                "Documents reminder for claim {} sent to {}",
                claim.getReference(),
                claim.getContract().getHolder().getEmail());
    }
}
