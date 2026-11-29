package com.claimsplatform.common.web;

import com.claimsplatform.common.error.BadRequestException;
import java.util.Set;
import org.springframework.data.domain.Pageable;

/** Sort properties end up in JPQL: only explicitly listed ones are accepted. */
public final class SortWhitelist {

    private SortWhitelist() {}

    public static Pageable check(Pageable pageable, Set<String> allowed) {
        pageable.getSort().forEach(order -> {
            if (!allowed.contains(order.getProperty())) {
                throw new BadRequestException("Tri non supporté : " + order.getProperty());
            }
        });
        return pageable;
    }
}
