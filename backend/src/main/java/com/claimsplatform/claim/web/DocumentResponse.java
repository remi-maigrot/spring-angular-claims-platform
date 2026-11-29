package com.claimsplatform.claim.web;

import com.claimsplatform.user.web.UserReference;
import java.time.Instant;

public record DocumentResponse(
        Long id, String fileName, String contentType, long sizeBytes, Instant uploadedAt, UserReference uploadedBy) {}
