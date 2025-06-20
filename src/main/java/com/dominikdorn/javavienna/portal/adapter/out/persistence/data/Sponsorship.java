package com.dominikdorn.javavienna.portal.adapter.out.persistence.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "sponsorship")
@Getter
@Setter
public class Sponsorship extends AbstractEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Column(name = "from_date", nullable = false)
    private LocalDate fromDate;
    
    @Column(name = "to_date")
    private LocalDate toDate;
    
    @Column(name = "sponsorship_level")
    private String sponsorshipLevel;
    
    @Column(name = "notes")
    private String notes;
}