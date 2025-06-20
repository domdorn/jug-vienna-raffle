package com.dominikdorn.javavienna.portal.adapter.out.persistence.data;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "talk")
@Getter
@Setter
public class Talk extends AbstractEntity {

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "duration_minutes")
    private Integer durationMinutes = 45;

    @Column(name = "order_index")
    private Integer orderIndex = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "talk_speaker",
        joinColumns = @JoinColumn(name = "talk_id"),
        inverseJoinColumns = @JoinColumn(name = "speaker_id")
    )
    private Set<Speaker> speakers = new HashSet<>();

    @Size(max = 500)
    @Column(name = "slides_url")
    private String slidesUrl;

    @Size(max = 500)
    @Column(name = "source_code_url")
    private String sourceCodeUrl;

    @Size(max = 500)
    @Column(name = "video_url")
    private String videoUrl;

    @Size(max = 10)
    @Column(name = "talk_language", length = 10)
    private String talkLanguage = "en";

    @Size(max = 10)
    @Column(name = "slides_language", length = 10)
    private String slidesLanguage = "en";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public void addSpeaker(Speaker speaker) {
        speakers.add(speaker);
    }
    
    public void removeSpeaker(Speaker speaker) {
        speakers.remove(speaker);
    }
}