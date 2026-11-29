package com.claimsplatform.common.error;

import java.net.URI;

final class ProblemTypes {

    private static final String BASE = "https://claims-platform.example/problems/";

    static final URI NOT_FOUND = URI.create(BASE + "not-found");
    static final URI VALIDATION = URI.create(BASE + "validation-error");
    static final URI BUSINESS_RULE = URI.create(BASE + "business-rule-violation");
    static final URI CONFLICT = URI.create(BASE + "conflict");
    static final URI UNAUTHORIZED = URI.create(BASE + "unauthorized");
    static final URI FORBIDDEN = URI.create(BASE + "forbidden");
    static final URI INTERNAL = URI.create(BASE + "internal-error");

    private ProblemTypes() {}
}
