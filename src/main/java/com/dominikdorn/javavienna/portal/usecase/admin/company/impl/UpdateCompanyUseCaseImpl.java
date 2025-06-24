package com.dominikdorn.javavienna.portal.usecase.admin.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.company.UpdateCompanyUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateCompanyUseCaseImpl implements UpdateCompanyUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(UpdateCompanyUseCaseImpl.class);
    
    private final CompanyWritePort companyWritePort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate ID
            if (input.id() == null) {
                return Result.createFailure("Company ID is required");
            }
            
            // Validate required fields
            if (input.name() == null || input.name().trim().isEmpty()) {
                return Result.createFailure("Company name is required");
            }
            
            // Check if company exists
            var existingCompany = companyWritePort.findById(input.id());
            if (existingCompany.isEmpty()) {
                return Result.createFailure("Company not found with ID: " + input.id());
            }
            
            // Check if another company with same name exists
            var companiesWithName = companyWritePort.findByNameContaining(input.name().trim());
            boolean nameConflict = companiesWithName.stream()
                .anyMatch(c -> c.name().equalsIgnoreCase(input.name().trim()) && !c.id().equals(input.id()));
            
            if (nameConflict) {
                return Result.createFailure("Another company with this name already exists");
            }
            
            // Create updated company record
            CompanyRecord updatedCompany = new CompanyRecord(
                input.id(),
                input.name().trim(),
                input.logoUrl(),
                input.logoImageUuid(),
                input.websiteUrl(),
                input.description(),
                existingCompany.get().createdAt(),
                LocalDateTime.now()
            );
            
            // Save the updated company
            CompanyRecord savedCompany = companyWritePort.update(updatedCompany);
            
            logger.info("Updated company with ID: {}", savedCompany.id());
            
            return Result.createSuccess(savedCompany);
            
        } catch (Exception e) {
            logger.error("Error updating company", e);
            return Result.createFailure("Failed to update company: " + e.getMessage());
        }
    }
}