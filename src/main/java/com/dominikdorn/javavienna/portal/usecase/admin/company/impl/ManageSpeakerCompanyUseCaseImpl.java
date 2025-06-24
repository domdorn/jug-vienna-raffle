package com.dominikdorn.javavienna.portal.usecase.admin.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.company.ManageSpeakerCompanyUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ManageSpeakerCompanyUseCaseImpl implements ManageSpeakerCompanyUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(ManageSpeakerCompanyUseCaseImpl.class);
    
    private final CompanyWritePort companyWritePort;
    private final SpeakerWritePort speakerWritePort;
    
    @Override
    public Result execute(Input input) {
        try {
            return switch (input.action()) {
                case ADD -> handleAdd(input);
                case UPDATE -> handleUpdate(input);
                case REMOVE -> handleRemove(input);
            };
        } catch (Exception e) {
            logger.error("Error managing speaker-company relationship", e);
            return Result.createFailure("Failed to manage speaker-company relationship: " + e.getMessage());
        }
    }
    
    private Result handleAdd(Input input) {
        // Validate inputs
        if (input.speakerId() == null) {
            return Result.createFailure("Speaker ID is required");
        }
        if (input.companyId() == null) {
            return Result.createFailure("Company ID is required");
        }
        
        // Check if speaker exists
        var speaker = speakerWritePort.findById(input.speakerId());
        if (speaker.isEmpty()) {
            return Result.createFailure("Speaker not found with ID: " + input.speakerId());
        }
        
        // Check if company exists
        var company = companyWritePort.findById(input.companyId());
        if (company.isEmpty()) {
            return Result.createFailure("Company not found with ID: " + input.companyId());
        }
        
        // Check for overlapping relationships
        var existingRelations = companyWritePort.findSpeakerCompaniesBySpeakerId(input.speakerId());
        for (var relation : existingRelations) {
            if (relation.companyId().equals(input.companyId()) && hasOverlap(relation, input.startDate(), input.endDate())) {
                return Result.createFailure("Speaker already has an overlapping relationship with this company");
            }
        }
        
        // Create new relationship
        SpeakerCompanyRecord newRelation = SpeakerCompanyRecord.createNew(
            input.speakerId(),
            input.companyId(),
            input.startDate(),
            input.endDate(),
            input.jobTitle(),
            input.endDate() == null // current if no end date
        );
        
        SpeakerCompanyRecord saved = companyWritePort.saveSpeakerCompany(newRelation);
        
        logger.info("Added speaker {} to company {} with job title: {}", 
            input.speakerId(), input.companyId(), input.jobTitle());
        
        return Result.createSuccess(saved);
    }
    
    private Result handleUpdate(Input input) {
        if (input.speakerCompanyId() == null) {
            return Result.createFailure("Speaker-company relationship ID is required");
        }
        
        // Find existing relationship
        // TODO: Add a findSpeakerCompanyById method to avoid this inefficient lookup
        var allRelations = companyWritePort.findSpeakerCompaniesBySpeakerId(input.speakerId() != null ? input.speakerId() : 0L);
        var existingRelation = allRelations.stream()
            .filter(r -> r.id() != null && r.id().equals(input.speakerCompanyId()))
            .findFirst();
            
        if (existingRelation.isEmpty()) {
            return Result.createFailure("Speaker-company relationship not found");
        }
        
        var existing = existingRelation.get();
        
        // Create updated record
        SpeakerCompanyRecord updated = new SpeakerCompanyRecord(
            existing.id(),
            existing.speakerId(),
            existing.companyId(),
            input.startDate() != null ? input.startDate() : existing.startDate(),
            input.endDate(),
            input.jobTitle() != null ? input.jobTitle() : existing.jobTitle(),
            input.endDate() == null, // current if no end date
            existing.createdAt(),
            java.time.LocalDateTime.now()
        );
        
        SpeakerCompanyRecord saved = companyWritePort.saveSpeakerCompany(updated);
        
        logger.info("Updated speaker-company relationship ID: {}", input.speakerCompanyId());
        
        return Result.createSuccess(saved);
    }
    
    private Result handleRemove(Input input) {
        if (input.speakerCompanyId() == null) {
            return Result.createFailure("Speaker-company relationship ID is required");
        }
        
        companyWritePort.deleteSpeakerCompany(input.speakerCompanyId());
        
        logger.info("Removed speaker-company relationship ID: {}", input.speakerCompanyId());
        
        return Result.createSuccess();
    }
    
    private boolean hasOverlap(SpeakerCompanyRecord existing, java.time.LocalDate newStart, java.time.LocalDate newEnd) {
        // If either relationship is open-ended (no end date), check if they overlap
        if (existing.endDate() == null || newEnd == null) {
            // If both are open-ended, they definitely overlap
            if (existing.endDate() == null && newEnd == null) {
                return true;
            }
            // If existing is open-ended, new must start after existing starts to not overlap
            if (existing.endDate() == null) {
                return newStart == null || !newStart.isAfter(existing.startDate());
            }
            // If new is open-ended, existing must end before new starts to not overlap
            return existing.endDate() == null || !existing.endDate().isBefore(newStart);
        }
        
        // Both have end dates, check for overlap
        return !(newEnd.isBefore(existing.startDate()) || newStart.isAfter(existing.endDate()));
    }
}