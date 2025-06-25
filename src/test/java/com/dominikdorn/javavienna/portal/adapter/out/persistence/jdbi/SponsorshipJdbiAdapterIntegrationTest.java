package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class SponsorshipJdbiAdapterIntegrationTest extends BaseJdbiIntegrationTest {
    
    @Autowired
    private SponsorshipJdbiAdapter sponsorshipAdapter;
    
    @Autowired
    private CompanyWriteJdbiAdapter companyAdapter;
    
    private Long company1Id;
    private Long company2Id;
    private Long company3Id;
    
    @BeforeEach
    void setUp() {
        clearDatabase();
        
        // Create test companies
        CompanyRecord company1 = companyAdapter.save(new CompanyRecord(
            null, "Gold Sponsor Corp", null, null, "https://goldsponsor.com", 
            "Premium sponsor", LocalDateTime.now(), LocalDateTime.now()
        ));
        company1Id = company1.id();
        
        CompanyRecord company2 = companyAdapter.save(new CompanyRecord(
            null, "Silver Sponsor Inc", null, null, "https://silversponsor.com", 
            "Regular sponsor", LocalDateTime.now(), LocalDateTime.now()
        ));
        company2Id = company2.id();
        
        CompanyRecord company3 = companyAdapter.save(new CompanyRecord(
            null, "Bronze Sponsor Ltd", null, null, "https://bronzesponsor.com", 
            "Basic sponsor", LocalDateTime.now(), LocalDateTime.now()
        ));
        company3Id = company3.id();
    }
    
    @Test
    void save_shouldCreateNewSponsorship() {
        // Given
        LocalDate fromDate = LocalDate.now();
        LocalDate toDate = LocalDate.now().plusYears(1);
        SponsorshipRecord sponsorship = SponsorshipRecord.createNew(
            company1Id, fromDate, toDate, "GOLD", "Annual gold sponsorship"
        );
        
        // When
        SponsorshipRecord saved = sponsorshipAdapter.save(sponsorship);
        
        // Then
        assertThat(saved.id()).isNotNull();
        assertThat(saved.companyId()).isEqualTo(company1Id);
        assertThat(saved.fromDate()).isEqualTo(fromDate);
        assertThat(saved.toDate()).isEqualTo(toDate);
        assertThat(saved.sponsorshipLevel()).isEqualTo("GOLD");
        assertThat(saved.notes()).isEqualTo("Annual gold sponsorship");
    }
    
    @Test
    void save_shouldCreateOpenEndedSponsorship() {
        // Given
        LocalDate fromDate = LocalDate.now();
        SponsorshipRecord sponsorship = SponsorshipRecord.createNew(
            company2Id, fromDate, null, "SILVER", "Open-ended sponsorship"
        );
        
        // When
        SponsorshipRecord saved = sponsorshipAdapter.save(sponsorship);
        
        // Then
        assertThat(saved.id()).isNotNull();
        assertThat(saved.toDate()).isNull();
    }
    
    @Test
    void save_shouldUpdateExistingSponsorship() {
        // Given
        SponsorshipRecord sponsorship = sponsorshipAdapter.save(
            SponsorshipRecord.createNew(company1Id, LocalDate.now(), 
                LocalDate.now().plusMonths(6), "BRONZE", "Initial sponsorship")
        );
        
        // When
        SponsorshipRecord updated = new SponsorshipRecord(
            sponsorship.id(),
            sponsorship.companyId(),
            sponsorship.fromDate(),
            LocalDate.now().plusYears(1),
            "GOLD",
            "Upgraded sponsorship",
            sponsorship.createdAt(),
            LocalDateTime.now()
        );
        SponsorshipRecord result = sponsorshipAdapter.save(updated);
        
        // Then
        assertThat(result.id()).isEqualTo(sponsorship.id());
        assertThat(result.toDate()).isEqualTo(LocalDate.now().plusYears(1));
        assertThat(result.sponsorshipLevel()).isEqualTo("GOLD");
        assertThat(result.notes()).isEqualTo("Upgraded sponsorship");
    }
    
    @Test
    void findById_shouldReturnSponsorship() {
        // Given
        SponsorshipRecord sponsorship = sponsorshipAdapter.save(
            SponsorshipRecord.createNew(company1Id, LocalDate.now(), 
                LocalDate.now().plusMonths(3), "SILVER", "Test sponsorship")
        );
        
        // When
        Optional<SponsorshipRecord> found = sponsorshipAdapter.findById(sponsorship.id());
        
        // Then
        assertThat(found).isPresent();
        assertThat(found.get().companyId()).isEqualTo(company1Id);
        assertThat(found.get().sponsorshipLevel()).isEqualTo("SILVER");
    }
    
    @Test
    void findAll_shouldReturnAllSponsorships() {
        // Given
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now(), LocalDate.now().plusYears(1), "GOLD", null
        ));
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company2Id, LocalDate.now(), LocalDate.now().plusMonths(6), "SILVER", null
        ));
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company3Id, LocalDate.now().minusYears(1), LocalDate.now().minusMonths(1), "BRONZE", null
        ));
        
        // When
        List<SponsorshipRecord> all = sponsorshipAdapter.findAll();
        
        // Then
        assertThat(all).hasSize(3);
    }
    
    @Test
    void findByCompanyId_shouldReturnCompanySponsorships() {
        // Given
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now().minusYears(2), LocalDate.now().minusYears(1), "BRONZE", "Past"
        ));
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(6), "SILVER", "Current"
        ));
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company2Id, LocalDate.now(), LocalDate.now().plusYears(1), "GOLD", "Other company"
        ));
        
        // When
        List<SponsorshipRecord> company1Sponsorships = sponsorshipAdapter.findByCompanyId(company1Id);
        
        // Then
        assertThat(company1Sponsorships).hasSize(2);
        assertThat(company1Sponsorships).allMatch(s -> s.companyId().equals(company1Id));
    }
    
    @Test
    void findActiveByCompanyIdAndDate_shouldReturnActiveSponsorships() {
        // Given
        LocalDate checkDate = LocalDate.now();
        
        // Past sponsorship
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now().minusYears(2), LocalDate.now().minusMonths(1), "BRONZE", "Past"
        ));
        
        // Current sponsorship
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(6), "SILVER", "Current"
        ));
        
        // Future sponsorship
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now().plusMonths(1), LocalDate.now().plusYears(1), "GOLD", "Future"
        ));
        
        // When
        List<SponsorshipRecord> active = sponsorshipAdapter.findActiveByCompanyIdAndDate(company1Id, checkDate);
        
        // Then
        assertThat(active).hasSize(1);
        assertThat(active.get(0).notes()).isEqualTo("Current");
    }
    
    @Test
    void findCurrentSponsors_shouldReturnCurrentSponsorships() {
        // Given
        // Past sponsorship
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now().minusYears(2), LocalDate.now().minusMonths(1), "BRONZE", "Past"
        ));
        
        // Current sponsorships
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company2Id, LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(6), "SILVER", "Current"
        ));
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company3Id, LocalDate.now(), null, "GOLD", "Open-ended"
        ));
        
        // When
        List<SponsorshipRecord> current = sponsorshipAdapter.findCurrentSponsors();
        
        // Then
        assertThat(current).hasSize(2);
        assertThat(current).noneMatch(s -> s.notes() != null && s.notes().equals("Past"));
    }
    
    @Test
    void findPastSponsors_shouldReturnPastSponsorships() {
        // Given
        // Past sponsorships
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now().minusYears(2), LocalDate.now().minusYears(1), "BRONZE", "Past 1"
        ));
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company2Id, LocalDate.now().minusMonths(6), LocalDate.now().minusMonths(1), "SILVER", "Past 2"
        ));
        
        // Current sponsorship
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company3Id, LocalDate.now(), LocalDate.now().plusYears(1), "GOLD", "Current"
        ));
        
        // When
        List<SponsorshipRecord> past = sponsorshipAdapter.findPastSponsors();
        
        // Then
        assertThat(past).hasSize(2);
        assertThat(past).allMatch(s -> s.toDate() != null && s.toDate().isBefore(LocalDate.now()));
    }
    
    @Test
    void findAllSponsoredCompanyIds_shouldReturnUniqueCompanyIds() {
        // Given
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now().minusYears(2), LocalDate.now().minusYears(1), "BRONZE", null
        ));
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company1Id, LocalDate.now(), LocalDate.now().plusYears(1), "GOLD", null
        ));
        sponsorshipAdapter.save(SponsorshipRecord.createNew(
            company2Id, LocalDate.now(), LocalDate.now().plusMonths(6), "SILVER", null
        ));
        
        // When
        List<Long> companyIds = sponsorshipAdapter.findAllSponsoredCompanyIds();
        
        // Then
        assertThat(companyIds).containsExactlyInAnyOrder(company1Id, company2Id);
    }
    
    @Test
    void deleteById_shouldDeleteSponsorship() {
        // Given
        SponsorshipRecord sponsorship = sponsorshipAdapter.save(
            SponsorshipRecord.createNew(company1Id, LocalDate.now(), 
                LocalDate.now().plusMonths(3), "BRONZE", "To delete")
        );
        
        // When
        sponsorshipAdapter.deleteById(sponsorship.id());
        
        // Then
        Optional<SponsorshipRecord> found = sponsorshipAdapter.findById(sponsorship.id());
        assertThat(found).isEmpty();
    }
    
    @Test
    void isActive_shouldCorrectlyDetermineActiveStatus() {
        // Given
        SponsorshipRecord past = SponsorshipRecord.createNew(
            company1Id, LocalDate.now().minusYears(1), LocalDate.now().minusMonths(1), "BRONZE", null
        );
        SponsorshipRecord current = SponsorshipRecord.createNew(
            company2Id, LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(1), "SILVER", null
        );
        SponsorshipRecord openEnded = SponsorshipRecord.createNew(
            company3Id, LocalDate.now().minusMonths(1), null, "GOLD", null
        );
        
        // Then
        assertThat(past.isActive()).isFalse();
        assertThat(current.isActive()).isTrue();
        assertThat(openEnded.isActive()).isTrue();
    }
}