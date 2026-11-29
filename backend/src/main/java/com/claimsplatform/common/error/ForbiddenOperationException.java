package com.claimsplatform.common.error;

/** The caller is authenticated and may see the resource, but this particular operation is not theirs to do. */
public class ForbiddenOperationException extends RuntimeException {

    private final String code;

    public ForbiddenOperationException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
