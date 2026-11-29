package com.claimsplatform.claim.service;

import org.springframework.core.io.Resource;

public record DocumentContent(Resource resource, String fileName, String contentType, long sizeBytes) {}
