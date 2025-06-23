package com.dominikdorn.javavienna.portal.domain.model;

import java.time.Instant;
import java.util.UUID;

public record ImageRecord(
        Long id,
        UUID uuid,
        String originalFilename,
        String contentType,
        Long fileSize,
        Integer width,
        Integer height,
        String relativePath,
        String altText,
        String caption,
        Instant uploadedAt,
        String uploadedBy
) {
    public String getFileExtension() {
        if (originalFilename != null && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }
        return "";
    }

    public boolean isImage() {
        return contentType != null && contentType.startsWith("image/");
    }
}