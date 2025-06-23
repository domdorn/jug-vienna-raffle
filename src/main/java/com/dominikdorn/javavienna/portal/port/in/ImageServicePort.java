package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;

public interface ImageServicePort {
    
    ImageRecord uploadImage(MultipartFile file, String uploadedBy) throws IOException;
    
    ImageRecord uploadImage(InputStream inputStream, String originalFilename, String contentType, String uploadedBy) throws IOException;
    
    Optional<ImageRecord> findByUuid(UUID uuid);
    
    Optional<byte[]> getImageData(UUID uuid) throws IOException;
    
    Optional<InputStream> getImageStream(UUID uuid) throws IOException;
    
    void deleteImage(UUID uuid) throws IOException;
    
    ImageRecord updateImageMetadata(UUID uuid, String altText, String caption);
    
    String getImagePath(UUID uuid);
    
    ImageRecord saveImage(InputStream inputStream, String filename, String contentType, long fileSize) throws IOException;
    
    ImageRecord getImage(UUID uuid) throws IOException;
}