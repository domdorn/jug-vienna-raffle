package com.dominikdorn.javavienna.portal.usecase.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.company.DisplayCompanyListWithStatsUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyListWithStatsViewData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisplayCompanyListWithStatsUseCaseImplTest {
    
    @Mock
    private CompanyWritePort companyWritePort;
    
    @Mock
    private TalkWritePort talkWritePort;
    
    @Mock
    private SponsorshipPort sponsorshipPort;
    
    private DisplayCompanyListWithStatsUseCaseImpl useCase;
    
    @BeforeEach
    void setUp() {
        useCase = new DisplayCompanyListWithStatsUseCaseImpl(
            companyWritePort,
            talkWritePort,
            sponsorshipPort
        );
    }
    
    @Test
    void shouldCountUniqueTalksCorrectlyWhenMultipleSpeakersFromSameCompanyInSameTalk() {
        // Given
        CompanyRecord companyA = createCompany(1L, "Company A");
        CompanyRecord companyB = createCompany(2L, "Company B");
        
        // Company A has two speakers: s1 and s2
        SpeakerCompanyRecord s1AtCompanyA = createSpeakerCompany(1L, 1L, 1L);
        SpeakerCompanyRecord s2AtCompanyA = createSpeakerCompany(2L, 2L, 1L);
        
        // Company B has one speaker: s3
        SpeakerCompanyRecord s3AtCompanyB = createSpeakerCompany(3L, 3L, 2L);
        
        // Talk 1 has speakers s1 and s2 (both from Company A)
        TalkRecord talk1 = createTalk(1L, "Talk 1", List.of(1L, 2L));
        
        // Talk 2 has speaker s2 (from Company A)
        TalkRecord talk2 = createTalk(2L, "Talk 2", List.of(2L));
        
        // Talk 3 has speaker s3 (from Company B)
        TalkRecord talk3 = createTalk(3L, "Talk 3", List.of(3L));
        
        // Setup mocks
        when(companyWritePort.findAll()).thenReturn(List.of(companyA, companyB));
        when(companyWritePort.findSpeakerCompaniesByCompanyId(1L)).thenReturn(List.of(s1AtCompanyA, s2AtCompanyA));
        when(companyWritePort.findSpeakerCompaniesByCompanyId(2L)).thenReturn(List.of(s3AtCompanyB));
        
        // Speaker 1 has talk1
        when(talkWritePort.findBySpeakerId(1L)).thenReturn(List.of(talk1));
        // Speaker 2 has talk1 and talk2
        when(talkWritePort.findBySpeakerId(2L)).thenReturn(List.of(talk1, talk2));
        // Speaker 3 has talk3
        when(talkWritePort.findBySpeakerId(3L)).thenReturn(List.of(talk3));
        
        when(sponsorshipPort.findCurrentSponsors()).thenReturn(List.of());
        when(sponsorshipPort.findByCompanyId(1L)).thenReturn(List.of());
        when(sponsorshipPort.findByCompanyId(2L)).thenReturn(List.of());
        
        // When
        CompanyListWithStatsViewData result = useCase.execute(
            new DisplayCompanyListWithStatsUseCase.Input(false)
        );
        
        // Then
        assertThat(result.companies()).hasSize(2);
        
        // Company A should have 2 unique talks (talk1 and talk2), not 3
        CompanyListWithStatsViewData.CompanyWithStats companyAStats = result.companies().stream()
            .filter(c -> c.id().equals(1L))
            .findFirst()
            .orElseThrow();
        
        assertThat(companyAStats.totalTalkCount()).isEqualTo(2);
        assertThat(companyAStats.totalSpeakerCount()).isEqualTo(2);
        
        // Company B should have 1 talk
        CompanyListWithStatsViewData.CompanyWithStats companyBStats = result.companies().stream()
            .filter(c -> c.id().equals(2L))
            .findFirst()
            .orElseThrow();
        
        assertThat(companyBStats.totalTalkCount()).isEqualTo(1);
        assertThat(companyBStats.totalSpeakerCount()).isEqualTo(1);
    }
    
    @Test
    void shouldHandleEmptyTalkLists() {
        // Given
        CompanyRecord company = createCompany(1L, "Company with no talks");
        SpeakerCompanyRecord speaker = createSpeakerCompany(1L, 1L, 1L);
        
        when(companyWritePort.findAll()).thenReturn(List.of(company));
        when(companyWritePort.findSpeakerCompaniesByCompanyId(1L)).thenReturn(List.of(speaker));
        when(talkWritePort.findBySpeakerId(1L)).thenReturn(List.of());
        when(sponsorshipPort.findCurrentSponsors()).thenReturn(List.of());
        when(sponsorshipPort.findByCompanyId(1L)).thenReturn(List.of());
        
        // When
        CompanyListWithStatsViewData result = useCase.execute(
            new DisplayCompanyListWithStatsUseCase.Input(false)
        );
        
        // Then
        assertThat(result.companies()).hasSize(1);
        assertThat(result.companies().get(0).totalTalkCount()).isEqualTo(0);
    }
    
    @Test
    void shouldSortCompaniesByCurrentSponsorThenTalkCountThenName() {
        // Given
        CompanyRecord companyA = createCompany(1L, "Alpha Company");
        CompanyRecord companyB = createCompany(2L, "Beta Company");
        CompanyRecord companyC = createCompany(3L, "Gamma Company");
        CompanyRecord companyD = createCompany(4L, "Delta Company");
        
        when(companyWritePort.findAll()).thenReturn(List.of(companyA, companyB, companyC, companyD));
        
        // Setup empty speaker lists for simplicity
        when(companyWritePort.findSpeakerCompaniesByCompanyId(1L)).thenReturn(List.of());
        when(companyWritePort.findSpeakerCompaniesByCompanyId(2L)).thenReturn(List.of());
        when(companyWritePort.findSpeakerCompaniesByCompanyId(3L)).thenReturn(List.of());
        when(companyWritePort.findSpeakerCompaniesByCompanyId(4L)).thenReturn(List.of());
        
        // Company B is current sponsor
        SponsorshipRecord sponsorshipB = createSponsorship(2L, 2L);
        when(sponsorshipPort.findCurrentSponsors()).thenReturn(List.of(sponsorshipB));
        
        when(sponsorshipPort.findByCompanyId(1L)).thenReturn(List.of());
        when(sponsorshipPort.findByCompanyId(2L)).thenReturn(List.of(sponsorshipB));
        when(sponsorshipPort.findByCompanyId(3L)).thenReturn(List.of());
        when(sponsorshipPort.findByCompanyId(4L)).thenReturn(List.of());
        
        // When
        CompanyListWithStatsViewData result = useCase.execute(
            new DisplayCompanyListWithStatsUseCase.Input(false)
        );
        
        // Then - Beta should be first (current sponsor), then alphabetically
        assertThat(result.companies()).hasSize(4);
        assertThat(result.companies().get(0).name()).isEqualTo("Beta Company");
        assertThat(result.companies().get(1).name()).isEqualTo("Alpha Company");
        assertThat(result.companies().get(2).name()).isEqualTo("Delta Company");
        assertThat(result.companies().get(3).name()).isEqualTo("Gamma Company");
    }
    
    @Test
    void shouldFilterBySponsorshipWhenRequested() {
        // Given
        CompanyRecord companySponsor = createCompany(1L, "Sponsor Company");
        CompanyRecord companyNonSponsor = createCompany(2L, "Non-Sponsor Company");
        
        when(companyWritePort.findAll()).thenReturn(List.of(companySponsor, companyNonSponsor));
        when(companyWritePort.findSpeakerCompaniesByCompanyId(1L)).thenReturn(List.of());
        
        SponsorshipRecord pastSponsorship = createSponsorship(1L, 1L);
        when(sponsorshipPort.findByCompanyId(1L)).thenReturn(List.of(pastSponsorship));
        when(sponsorshipPort.findByCompanyId(2L)).thenReturn(List.of());
        when(sponsorshipPort.findCurrentSponsors()).thenReturn(List.of());
        
        // When
        CompanyListWithStatsViewData result = useCase.execute(
            new DisplayCompanyListWithStatsUseCase.Input(true)
        );
        
        // Then
        assertThat(result.companies()).hasSize(1);
        assertThat(result.companies().get(0).name()).isEqualTo("Sponsor Company");
    }
    
    @Test
    void shouldCountCurrentAndTotalSpeakersCorrectly() {
        // Given
        CompanyRecord company = createCompany(1L, "Company");
        
        // Two current speakers (no end date)
        SpeakerCompanyRecord currentSpeaker1 = createSpeakerCompany(1L, 1L, 1L);
        SpeakerCompanyRecord currentSpeaker2 = createSpeakerCompany(2L, 2L, 1L);
        
        // One past speaker (has end date)
        SpeakerCompanyRecord pastSpeaker = new SpeakerCompanyRecord(
            3L, 3L, 1L, 
            LocalDate.now().minusYears(2), 
            LocalDate.now().minusYears(1),
            "Developer",
            false,
            LocalDateTime.now().minusYears(2), 
            LocalDateTime.now()
        );
        
        when(companyWritePort.findAll()).thenReturn(List.of(company));
        when(companyWritePort.findSpeakerCompaniesByCompanyId(1L))
            .thenReturn(List.of(currentSpeaker1, currentSpeaker2, pastSpeaker));
        
        // No talks for simplicity
        when(talkWritePort.findBySpeakerId(1L)).thenReturn(List.of());
        when(talkWritePort.findBySpeakerId(2L)).thenReturn(List.of());
        when(talkWritePort.findBySpeakerId(3L)).thenReturn(List.of());
        
        when(sponsorshipPort.findCurrentSponsors()).thenReturn(List.of());
        when(sponsorshipPort.findByCompanyId(1L)).thenReturn(List.of());
        
        // When
        CompanyListWithStatsViewData result = useCase.execute(
            new DisplayCompanyListWithStatsUseCase.Input(false)
        );
        
        // Then
        assertThat(result.companies()).hasSize(1);
        assertThat(result.companies().get(0).currentSpeakerCount()).isEqualTo(2);
        assertThat(result.companies().get(0).totalSpeakerCount()).isEqualTo(3);
    }
    
    private CompanyRecord createCompany(Long id, String name) {
        return new CompanyRecord(
            id,
            name,
            null, // logoUrl
            null, // logoImageUuid
            "https://example.com",
            "Description of " + name,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    private SpeakerCompanyRecord createSpeakerCompany(Long id, Long speakerId, Long companyId) {
        return new SpeakerCompanyRecord(
            id,
            speakerId,
            companyId,
            LocalDate.now().minusYears(1),
            null, // No end date means current speaker
            "Developer",
            true,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    private TalkRecord createTalk(Long id, String title, List<Long> speakerIds) {
        return new TalkRecord(
            id,
            title,
            "Description",
            60,
            1,
            speakerIds,
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of()
        );
    }
    
    private SponsorshipRecord createSponsorship(Long id, Long companyId) {
        return new SponsorshipRecord(
            id,
            companyId,
            LocalDate.now().minusMonths(6),
            LocalDate.now().plusMonths(6),
            "Gold",
            "Active sponsorship",
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
}