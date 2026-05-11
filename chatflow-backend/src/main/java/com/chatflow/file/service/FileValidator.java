package com.chatflow.file.service;

import com.chatflow.common.exception.FileException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class FileValidator {

    private final long maxSizeBytes;
    private final Set<String> allowedTypes;

    public FileValidator(
            @Value("${chatflow.file.max-size-bytes}") long maxSizeBytes,
            @Value("${chatflow.file.allowed-types}") String allowedTypesStr
    ) {
        this.maxSizeBytes = maxSizeBytes;
        this.allowedTypes = Arrays.stream(allowedTypesStr.split(","))
            .map(String::trim)
            .map(String::toLowerCase)
            .collect(Collectors.toSet());
        log.info("FileValidator initialized with max size: {} bytes, allowed types: {}", maxSizeBytes, allowedTypes);
    }

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw FileException.emptyFile();
        }

        // Validar tamano
        if (file.getSize() > maxSizeBytes) {
            throw FileException.fileTooLarge(maxSizeBytes);
        }

        // Validar tipo MIME
        String contentType = file.getContentType();
        if (contentType == null || !allowedTypes.contains(contentType.toLowerCase())) {
            throw FileException.invalidFileType(contentType);
        }
    }

    public void validateImage(MultipartFile file) {
        validate(file);

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw FileException.invalidFileType(contentType);
        }
    }

    public boolean isImage(String contentType) {
        return contentType != null && contentType.startsWith("image/");
    }
}
