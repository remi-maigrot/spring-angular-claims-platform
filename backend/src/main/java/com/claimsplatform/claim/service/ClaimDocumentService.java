package com.claimsplatform.claim.service;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.domain.ClaimDocument;
import com.claimsplatform.claim.repository.ClaimDocumentRepository;
import com.claimsplatform.claim.storage.DocumentStorage;
import com.claimsplatform.claim.storage.DocumentStorageException;
import com.claimsplatform.common.error.ResourceNotFoundException;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.service.UserQueryService;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ClaimDocumentService {

    private final ClaimAccessService accessService;
    private final ClaimDocumentRepository documentRepository;
    private final DocumentStorage storage;
    private final DocumentContentPolicy contentPolicy;
    private final UserQueryService userQueryService;
    private final Clock clock;

    public ClaimDocumentService(
            ClaimAccessService accessService,
            ClaimDocumentRepository documentRepository,
            DocumentStorage storage,
            DocumentContentPolicy contentPolicy,
            UserQueryService userQueryService,
            Clock clock) {
        this.accessService = accessService;
        this.documentRepository = documentRepository;
        this.storage = storage;
        this.contentPolicy = contentPolicy;
        this.userQueryService = userQueryService;
        this.clock = clock;
    }

    @Transactional
    public List<ClaimDocument> upload(long claimId, AuthenticatedUser user, List<MultipartFile> files) {
        Claim claim = accessService.loadOwnedBy(claimId, user);
        AppUser uploader = userQueryService.getById(user.id());
        var contentTypes = files.stream().map(contentPolicy::detectContentType).toList();

        var stored = new ArrayList<ClaimDocument>();
        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);
            String key = storeRemovingOnRollback(file);
            stored.add(claim.attachDocument(
                    sanitizeFileName(file.getOriginalFilename()),
                    contentTypes.get(i),
                    file.getSize(),
                    key,
                    uploader,
                    clock.instant()));
        }
        return documentRepository.saveAll(stored);
    }

    @Transactional(readOnly = true)
    public DocumentContent download(long claimId, long documentId, AuthenticatedUser user) {
        accessService.loadForRead(claimId, user);
        ClaimDocument document = documentRepository
                .findByIdAndClaimId(documentId, claimId)
                .orElseThrow(() -> ResourceNotFoundException.of("Pièce jointe", documentId));
        return new DocumentContent(
                storage.load(document.getStorageKey()),
                document.getFileName(),
                document.getContentType(),
                document.getSizeBytes());
    }

    // The file system is not transactional: if the database insert fails, the orphan file is removed.
    private String storeRemovingOnRollback(MultipartFile file) {
        String key;
        try (InputStream in = file.getInputStream()) {
            key = storage.store(in);
        } catch (IOException ex) {
            throw new DocumentStorageException("Could not read uploaded file", ex);
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    storage.delete(key);
                }
            }
        });
        return key;
    }

    private static String sanitizeFileName(String original) {
        if (original == null || original.isBlank()) {
            return "document";
        }
        String name = Path.of(original.replace('\\', '/')).getFileName().toString();
        String cleaned = name.replaceAll("[\\p{Cntrl}\"]", "");
        return cleaned.length() > 255 ? cleaned.substring(cleaned.length() - 255) : cleaned;
    }
}
