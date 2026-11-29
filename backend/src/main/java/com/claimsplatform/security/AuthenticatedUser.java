package com.claimsplatform.security;

import com.claimsplatform.user.domain.Role;

/** Identity extracted from the access token, injected into controller methods. */
public record AuthenticatedUser(long id, String email, Role role) {

    public boolean is(Role expected) {
        return role == expected;
    }
}
