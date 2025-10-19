package com.dominikdorn.javavienna.portal.adapter.in.rest;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.dominikdorn.javavienna.portal.security.Roles;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/images")
@Slf4j
@RequiredArgsConstructor
public class ImageController {

    private final ImageServicePort imageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public ResponseEntity<?> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "altText", required = false) String altText,
            @RequestParam(value = "caption", required = false) String caption,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            String uploadedBy = userDetails != null ? userDetails.getUsername() : "anonymous";
            ImageRecord image = imageService.uploadImage(file, uploadedBy);
            
            if (altText != null || caption != null) {
                image = imageService.updateImageMetadata(image.uuid(), altText, caption);
            }
            
            return ResponseEntity.ok(Map.of(
                    "uuid", image.uuid(),
                    "url", "/api/images/" + image.uuid(),
                    "width", image.width(),
                    "height", image.height(),
                    "size", image.fileSize()
            ));
        } catch (IOException e) {
            log.error("Failed to upload image", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to upload image"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<?> getImage(@PathVariable UUID uuid) {
        try {
            ImageRecord image = imageService.findByUuid(uuid)
                    .orElseThrow(() -> new IllegalArgumentException("Image not found"));
            
            InputStream imageStream = imageService.getImageStream(uuid)
                    .orElseThrow(() -> new IllegalArgumentException("Image file not found"));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(image.contentType()));
            headers.setContentLength(image.fileSize());
            
            return new ResponseEntity<>(
                    new InputStreamResource(imageStream),
                    headers,
                    HttpStatus.OK
            );
        } catch (IOException e) {
            log.error("Failed to serve image", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{uuid}")
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public ResponseEntity<?> deleteImage(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            imageService.deleteImage(uuid);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            log.error("Failed to delete image", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete image"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{uuid}")
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public ResponseEntity<?> updateImageMetadata(
            @PathVariable UUID uuid,
            @RequestBody Map<String, String> metadata) {
        try {
            ImageRecord image = imageService.updateImageMetadata(
                    uuid,
                    metadata.get("altText"),
                    metadata.get("caption")
            );
            return ResponseEntity.ok(image);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}