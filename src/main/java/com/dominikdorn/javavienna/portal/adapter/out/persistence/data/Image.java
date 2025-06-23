package com.dominikdorn.javavienna.portal.adapter.out.persistence.data;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "images")
@Getter
@Setter
public class Image extends AbstractEntity {

    @Column(nullable = false, unique = true)
    @NotNull
    private UUID uuid;

    @Column(nullable = false)
    @NotNull
    private String originalFilename;

    @Column(nullable = false)
    @NotNull
    private String contentType;

    @Column(nullable = false)
    @NotNull
    private Long fileSize;

    @Column(nullable = false)
    @NotNull
    private Integer width;

    @Column(nullable = false)
    @NotNull
    private Integer height;

    @Column(nullable = false)
    @NotNull
    private String relativePath;

    @Column
    private String altText;

    @Column
    private String caption;

    @Column(nullable = false)
    @NotNull
    private Instant uploadedAt;

    @Column
    private String uploadedBy;

    @PrePersist
    protected void onCreate() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
        if (uploadedAt == null) {
            uploadedAt = Instant.now();
        }
    }

    public String getFilePath() {
        return relativePath;
    }

    public String getUuidPath() {
        String uuidStr = uuid.toString();
        return String.format("%s/%s/%s/%s",
                uuidStr.substring(0, 1),
                uuidStr.substring(0, 2),
                uuidStr.substring(0, 3),
                uuidStr);
    }
}