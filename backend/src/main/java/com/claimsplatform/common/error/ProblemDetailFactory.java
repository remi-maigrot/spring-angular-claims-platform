package com.claimsplatform.common.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

public final class ProblemDetailFactory {

    private ProblemDetailFactory() {}

    public static ProblemDetail unauthorized() {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Authentification requise.");
        problem.setType(ProblemTypes.UNAUTHORIZED);
        problem.setTitle("Non authentifié");
        return problem;
    }

    public static ProblemDetail forbidden() {
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "Vous n'avez pas les droits nécessaires pour cette opération.");
        problem.setType(ProblemTypes.FORBIDDEN);
        problem.setTitle("Accès refusé");
        return problem;
    }
}
