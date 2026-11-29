package com.claimsplatform.common.error;

/**
 * A request that is well-formed but violates a business rule. The code is part of the API contract:
 * clients rely on it rather than on the human-readable message.
 */
public class BusinessRuleException extends RuntimeException {

    private final String code;

    public BusinessRuleException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
