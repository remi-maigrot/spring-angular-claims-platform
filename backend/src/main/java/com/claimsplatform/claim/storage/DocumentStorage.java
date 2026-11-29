package com.claimsplatform.claim.storage;

import java.io.InputStream;
import org.springframework.core.io.Resource;

/** Binary content of claim documents. Metadata lives in the database, content behind this port. */
public interface DocumentStorage {

    String store(InputStream content);

    Resource load(String storageKey);

    void delete(String storageKey);
}
