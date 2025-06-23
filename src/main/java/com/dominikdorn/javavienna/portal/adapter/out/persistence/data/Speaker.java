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
@Table(name = "speaker")
@Getter
@Setter
public class Speaker extends AbstractEntity {

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "profile_pic_url")
    private String profilePicUrl;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_image_id")
    private Image profileImage;

    @Size(max = 255)
    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Size(max = 100)
    @Column(name = "twitter_handle")
    private String twitterHandle;

    @Size(max = 100)
    @Column(name = "github_handle")
    private String githubHandle;

    @Size(max = 255)
    @Column(name = "website_url")
    private String websiteUrl;

    @Column(nullable = false)
    private boolean active = true;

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

    @OneToMany(mappedBy = "speaker", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<SpeakerCompany> companyHistory = new HashSet<>();

    @ManyToMany
    @JoinTable(
        name = "speaker_speaker_badge",
        joinColumns = @JoinColumn(name = "speaker_id"),
        inverseJoinColumns = @JoinColumn(name = "speaker_badge_id")
    )
    private Set<SpeakerBadge> badges = new HashSet<>();
}