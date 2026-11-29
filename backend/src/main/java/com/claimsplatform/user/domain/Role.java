package com.claimsplatform.user.domain;

public enum Role {
    POLICYHOLDER,
    CLAIMS_HANDLER,
    ADMIN;

    public String authority() {
        return "ROLE_" + name();
    }
}
