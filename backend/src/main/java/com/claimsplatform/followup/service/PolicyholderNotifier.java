package com.claimsplatform.followup.service;

import com.claimsplatform.claim.domain.Claim;

/** Outbound channel towards policyholders. Email or SMS delivery is out of scope; see the README. */
public interface PolicyholderNotifier {

    void documentsReminder(Claim claim);
}
