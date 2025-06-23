package com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Image;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.ImageRepository;
import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.port.out.ImagePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ImagePersistenceAdapter implements ImagePort {
    
    private final ImageRepository imageRepository;
    
    @Override
    public ImageRecord save(ImageRecord imageRecord) {
        log.debug("Saving image: {}", imageRecord.uuid());
        
        Image entity = new Image();
        entity.setUuid(imageRecord.uuid());
        entity.setOriginalFilename(imageRecord.originalFilename());
        entity.setContentType(imageRecord.contentType());
        entity.setFileSize(imageRecord.fileSize());
        entity.setWidth(imageRecord.width());
        entity.setHeight(imageRecord.height());
        entity.setRelativePath(imageRecord.relativePath());
        entity.setAltText(imageRecord.altText());
        entity.setCaption(imageRecord.caption());
        entity.setUploadedBy(imageRecord.uploadedBy());
        
        Image saved = imageRepository.save(entity);
        log.info("Saved image with id: {}", saved.getId());
        
        return mapToRecord(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<ImageRecord> findByUuid(UUID uuid) {
        log.debug("Finding image by UUID: {}", uuid);
        return imageRepository.findByUuid(uuid)
            .map(this::mapToRecord);
    }
    
    @Override
    public void deleteByUuid(UUID uuid) {
        log.info("Deleting image with UUID: {}", uuid);
        imageRepository.findByUuid(uuid).ifPresent(image -> {
            imageRepository.delete(image);
        });
    }
    
    @Override
    public ImageRecord update(ImageRecord imageRecord) {
        log.debug("Updating image: {}", imageRecord.uuid());
        
        Image entity = imageRepository.findByUuid(imageRecord.uuid())
            .orElseThrow(() -> new IllegalArgumentException("Image not found: " + imageRecord.uuid()));
        
        // Update only the fields that can be changed
        entity.setAltText(imageRecord.altText());
        entity.setCaption(imageRecord.caption());
        
        Image saved = imageRepository.save(entity);
        log.info("Updated image with id: {}", saved.getId());
        
        return mapToRecord(saved);
    }
    
    private ImageRecord mapToRecord(Image image) {
        return new ImageRecord(
            image.getId(),
            image.getUuid(),
            image.getOriginalFilename(),
            image.getContentType(),
            image.getFileSize(),
            image.getWidth(),
            image.getHeight(),
            image.getRelativePath(),
            image.getAltText(),
            image.getCaption(),
            image.getUploadedAt(),
            image.getUploadedBy()
        );
    }
}