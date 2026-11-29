package com.claimsplatform.claim.repository;

import com.claimsplatform.claim.domain.Claim;
import jakarta.persistence.criteria.Predicate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class ClaimSpecifications {

    private ClaimSpecifications() {}

    public static Specification<Claim> matching(ClaimSearchCriteria criteria, ZoneId zone) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            var contract = root.join("contract");
            if (criteria.holderId() != null) {
                predicates.add(cb.equal(contract.get("holder").get("id"), criteria.holderId()));
            }
            if (criteria.statuses() != null && !criteria.statuses().isEmpty()) {
                predicates.add(root.get("status").in(criteria.statuses()));
            }
            if (criteria.type() != null) {
                predicates.add(cb.equal(root.get("type"), criteria.type()));
            }
            if (criteria.contractType() != null) {
                predicates.add(cb.equal(contract.get("type"), criteria.contractType()));
            }
            if (criteria.reference() != null && !criteria.reference().isBlank()) {
                predicates.add(cb.like(
                        cb.upper(root.get("reference")),
                        "%" + criteria.reference().trim().toUpperCase(Locale.ROOT) + "%"));
            }
            if (criteria.unassignedOnly()) {
                predicates.add(cb.isNull(root.get("assignedHandler")));
            } else if (criteria.assignedHandlerId() != null) {
                predicates.add(cb.equal(root.get("assignedHandler").get("id"), criteria.assignedHandlerId()));
            }
            if (criteria.declaredFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("declaredAt"),
                        criteria.declaredFrom().atStartOfDay(zone).toInstant()));
            }
            if (criteria.declaredTo() != null) {
                predicates.add(cb.lessThan(
                        root.get("declaredAt"),
                        criteria.declaredTo().plusDays(1).atStartOfDay(zone).toInstant()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
