package com.dominikdorn.javavienna.portal.usecase.admin.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.company.DisplayCompanyListAdminUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.company.dto.CompanyListAdminViewData;
import com.dominikdorn.javavienna.portal.usecase.admin.company.dto.CompanyListAdminViewData.CompanyAdminItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplayCompanyListAdminUseCaseImpl implements DisplayCompanyListAdminUseCase {
    
    private final CompanyWritePort companyWritePort;
    
    @Override
    public CompanyListAdminViewData execute(Input input) {
        // Get companies based on search term
        List<CompanyRecord> companies;
        
        if (input.searchTerm() != null && !input.searchTerm().isBlank()) {
            companies = new ArrayList<>(companyWritePort.findByNameContaining(input.searchTerm()));
        } else {
            companies = new ArrayList<>(companyWritePort.findAll());
        }
        
        // Sort by name
        companies.sort(Comparator.comparing(CompanyRecord::name));
        
        // Transform to view data with aggregated counts
        List<CompanyAdminItem> companyItems = companies.stream()
            .map(company -> {
                // Get all speaker relationships for this company
                List<SpeakerCompanyRecord> speakerRelations = 
                    companyWritePort.findSpeakerCompaniesByCompanyId(company.id());
                
                // Count current speakers (no end date)
                int currentSpeakerCount = (int) speakerRelations.stream()
                    .filter(rel -> rel.endDate() == null)
                    .count();
                
                // Total speaker count
                int totalSpeakerCount = speakerRelations.size();
                
                return new CompanyAdminItem(
                    company.id(),
                    company.name(),
                    company.description(),
                    company.logoUrl(),
                    company.logoImageUuid(),
                    company.websiteUrl(),
                    currentSpeakerCount,
                    totalSpeakerCount,
                    company.createdAt(),
                    company.updatedAt()
                );
            })
            .toList();
        
        return new CompanyListAdminViewData(companyItems, companyItems.size());
    }
}