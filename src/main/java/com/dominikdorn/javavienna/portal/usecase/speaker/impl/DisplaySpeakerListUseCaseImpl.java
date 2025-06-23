package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.usecase.VoidInput;
import com.dominikdorn.javavienna.portal.usecase.speaker.DisplaySpeakerListUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerListViewData;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerListViewData.SpeakerCard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplaySpeakerListUseCaseImpl implements DisplaySpeakerListUseCase {
    
    private final SpeakerPort speakerPort;
    private final CompanyPort companyPort;
    
    @Override
    public SpeakerListViewData execute(VoidInput input) {
        // Get all active speakers
        List<SpeakerRecord> speakers = speakerPort.findAll().stream()
            .filter(s -> Boolean.TRUE.equals(s.active()))
            .sorted(Comparator.comparing(SpeakerRecord::name))
            .toList();
        
        // Collect all speaker IDs to batch fetch company relationships
        List<Long> speakerIds = speakers.stream()
            .map(SpeakerRecord::id)
            .toList();
        
        // Batch fetch current companies for all speakers
        Map<Long, SpeakerCompanyRecord> currentCompaniesBySpeakerId = new HashMap<>();
        for (Long speakerId : speakerIds) {
            companyPort.findCurrentCompanyBySpeakerId(speakerId)
                .ifPresent(sc -> currentCompaniesBySpeakerId.put(speakerId, sc));
        }
        
        // Fetch all company records
        Set<Long> companyIds = currentCompaniesBySpeakerId.values().stream()
            .map(SpeakerCompanyRecord::companyId)
            .collect(Collectors.toSet());
        
        Map<Long, CompanyRecord> companiesById = new HashMap<>();
        for (Long companyId : companyIds) {
            companyPort.findById(companyId)
                .ifPresent(c -> companiesById.put(companyId, c));
        }
        
        // Transform to view data
        List<SpeakerCard> speakerCards = speakers.stream()
            .map(speaker -> {
                // Get current company info
                String companyName = null;
                String jobTitle = null;
                
                SpeakerCompanyRecord currentCompany = currentCompaniesBySpeakerId.get(speaker.id());
                if (currentCompany != null) {
                    CompanyRecord company = companiesById.get(currentCompany.companyId());
                    if (company != null) {
                        companyName = company.name();
                        jobTitle = currentCompany.jobTitle();
                    }
                }
                
                boolean hasSocialLinks = (speaker.twitterHandle() != null && !speaker.twitterHandle().isEmpty()) ||
                    (speaker.githubHandle() != null && !speaker.githubHandle().isEmpty()) ||
                    (speaker.websiteUrl() != null && !speaker.websiteUrl().isEmpty()) ||
                    (speaker.linkedinUrl() != null && !speaker.linkedinUrl().isEmpty());
                
                return new SpeakerCard(
                    speaker.id(),
                    speaker.name(),
                    speaker.profilePicUrl(),
                    speaker.profileImageUuid(),
                    speaker.bio(),
                    companyName,
                    jobTitle,
                    speaker.twitterHandle(),
                    speaker.githubHandle(),
                    speaker.websiteUrl(),
                    speaker.linkedinUrl(),
                    (speaker.profileImageUuid() != null) || (speaker.profilePicUrl() != null && !speaker.profilePicUrl().isEmpty()),
                    hasSocialLinks
                );
            })
            .toList();
        
        return new SpeakerListViewData(speakerCards, speakerCards.size());
    }
}