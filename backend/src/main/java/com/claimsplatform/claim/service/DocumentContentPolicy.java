package com.claimsplatform.claim.service;

import com.claimsplatform.common.error.BusinessRuleException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Accepts only PDF, JPEG and PNG files, checked against their first bytes: the declared content type and
 * the extension both come from the client and cannot be trusted.
 */
@Component
public class DocumentContentPolicy {

    public static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;

    private static final Map<String, byte[]> SIGNATURES = Map.of(
            "application/pdf", new byte[] {0x25, 0x50, 0x44, 0x46},
            "image/png", new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47},
            "image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

    public String detectContentType(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessRuleException(
                    "EMPTY_DOCUMENT", "Le fichier %s est vide.".formatted(file.getOriginalFilename()));
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new BusinessRuleException(
                    "DOCUMENT_TOO_LARGE", "Le fichier %s dépasse 10 Mo.".formatted(file.getOriginalFilename()));
        }
        byte[] header = readHeader(file);
        return SIGNATURES.entrySet().stream()
                .filter(entry -> startsWith(header, entry.getValue()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException(
                        "UNSUPPORTED_DOCUMENT_TYPE",
                        "Le fichier %s n'est pas un PDF, un JPEG ou un PNG.".formatted(file.getOriginalFilename())));
    }

    private static byte[] readHeader(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return in.readNBytes(8);
        } catch (IOException ex) {
            throw new BusinessRuleException("UNREADABLE_DOCUMENT", "Le fichier n'a pas pu être lu.");
        }
    }

    private static boolean startsWith(byte[] header, byte[] signature) {
        return header.length >= signature.length && Arrays.equals(Arrays.copyOf(header, signature.length), signature);
    }
}
