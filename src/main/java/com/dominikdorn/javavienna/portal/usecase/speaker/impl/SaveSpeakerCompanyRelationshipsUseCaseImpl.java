package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyPort;
import com.dominikdorn.javavienna.portal.usecase.speaker.SaveSpeakerCompanyRelationshipsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class SaveSpeakerCompanyRelationshipsUseCaseImpl implements SaveSpeakerCompanyRelationshipsUseCase {
    
    private final CompanyPort companyPort;
    
    @Override
    public void execute(Input input) {
        if (input.speakerId() == null || input.relationships() == null) {
            return;
        }
        
        // Get existing relationships
        List<SpeakerCompanyRecord> existingRelationships = companyPort.findSpeakerCompaniesBySpeakerId(input.speakerId());
        
        // Track which relationships to keep
        Set<Long> relationshipsToKeep = new HashSet<>();
        
        // Save or update relationships
        for (SpeakerCompanyRecord relationship : input.relationships()) {
            SpeakerCompanyRecord toSave = new SpeakerCompanyRecord(
                relationship.id(),
                input.speakerId(),
                relationship.companyId(),
                relationship.startDate(),
                relationship.endDate(),
                relationship.jobTitle(),
                relationship.current(),
                relationship.createdAt(),
                relationship.updatedAt()
            );
            
            SpeakerCompanyRecord saved = companyPort.saveSpeakerCompany(toSave);
            if (saved.id() != null) {
                relationshipsToKeep.add(saved.id());
            }
        }
        
        // Delete relationships that are no longer present
        for (SpeakerCompanyRecord existing : existingRelationships) {
            if (existing.id() != null && !relationshipsToKeep.contains(existing.id())) {
                companyPort.deleteSpeakerCompany(existing.id());
            }
        }
    }
}