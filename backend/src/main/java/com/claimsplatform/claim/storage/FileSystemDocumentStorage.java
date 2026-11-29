package com.claimsplatform.claim.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class FileSystemDocumentStorage implements DocumentStorage {

    private static final Pattern STORAGE_KEY =
            Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

    private final Path root;

    public FileSystemDocumentStorage(@Value("${claims.documents.storage-dir}") Path root) throws IOException {
        this.root = Files.createDirectories(root).toAbsolutePath().normalize();
    }

    @Override
    public String store(InputStream content) {
        String key = UUID.randomUUID().toString();
        try {
            Files.copy(content, resolve(key));
            return key;
        } catch (IOException ex) {
            throw new DocumentStorageException("Could not store document " + key, ex);
        }
    }

    @Override
    public Resource load(String storageKey) {
        return new FileSystemResource(resolve(storageKey));
    }

    @Override
    public void delete(String storageKey) {
        try {
            Files.deleteIfExists(resolve(storageKey));
        } catch (IOException ex) {
            throw new DocumentStorageException("Could not delete document " + storageKey, ex);
        }
    }

    // Keys are generated here, but a strict format check keeps any tampered key from escaping the root folder.
    private Path resolve(String storageKey) {
        if (!STORAGE_KEY.matcher(storageKey).matches()) {
            throw new IllegalArgumentException("Invalid storage key");
        }
        return root.resolve(storageKey);
    }
}
