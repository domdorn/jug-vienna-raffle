package com.dominikdorn.javavienna.portal.usecase.admin.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.company.CreateCompanyUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateCompanyUseCaseImpl implements CreateCompanyUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(CreateCompanyUseCaseImpl.class);
    
    private final CompanyWritePort companyWritePort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate required fields
            if (input.name() == null || input.name().trim().isEmpty()) {
                return Result.createFailure("Company name is required");
            }
            
            // Check if company with same name already exists
            var existingCompanies = companyWritePort.findByNameContaining(input.name().trim());
            if (existingCompanies.stream().anyMatch(c -> c.name().equalsIgnoreCase(input.name().trim()))) {
                return Result.createFailure("A company with this name already exists");
            }
            
            // Create new company record
            CompanyRecord newCompany = new CompanyRecord(
                null,
                input.name().trim(),
                input.logoUrl(),
                input.logoImageUuid(),
                input.websiteUrl(),
                input.description(),
                LocalDateTime.now(),
                LocalDateTime.now()
            );
            
            // Save the company
            CompanyRecord savedCompany = companyWritePort.save(newCompany);
            
            logger.info("Created new company with ID: {}", savedCompany.id());
            
            return Result.createSuccess(savedCompany);
            
        } catch (Exception e) {
            logger.error("Error creating company", e);
            return Result.createFailure("Failed to create company: " + e.getMessage());
        }
    }
}