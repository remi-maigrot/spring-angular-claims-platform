package com.claimsplatform.claim.domain;

/** Operations the current user may perform on a claim; the client uses them to show or hide commands. */
public enum ClaimAction {
    UPLOAD_DOCUMENTS,
    SUBMIT_DOCUMENTS,
    ASSIGN,
    REQUEST_DOCUMENTS,
    ACCEPT,
    APPROVE_ACCEPTANCE,
    REJECT,
    MARK_INDEMNIFIED,
    CLOSE
}
