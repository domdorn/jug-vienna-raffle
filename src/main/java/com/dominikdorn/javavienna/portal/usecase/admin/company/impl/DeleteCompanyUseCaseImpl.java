package com.dominikdorn.javavienna.portal.usecase.admin.company.impl;

import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.company.DeleteCompanyUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeleteCompanyUseCaseImpl implements DeleteCompanyUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(DeleteCompanyUseCaseImpl.class);
    
    private final CompanyWritePort companyWritePort;
    
    @Override
    public Result execute(Long companyId) {
        try {
            if (companyId == null) {
                return Result.createFailure("Company ID is required");
            }
            
            // Check if company exists
            var company = companyWritePort.findById(companyId);
            if (company.isEmpty()) {
                return Result.createFailure("Company not found with ID: " + companyId);
            }
            
            // Check if company has any speaker relationships
            var speakerRelations = companyWritePort.findSpeakerCompaniesByCompanyId(companyId);
            if (!speakerRelations.isEmpty()) {
                return Result.createFailure("Cannot delete company with existing speaker relationships. " +
                    "Please remove all speaker associations first.");
            }
            
            // Delete the company
            companyWritePort.deleteById(companyId);
            
            logger.info("Deleted company with ID: {}", companyId);
            
            return Result.createSuccess();
            
        } catch (Exception e) {
            logger.error("Error deleting company with ID: {}", companyId, e);
            return Result.createFailure("Failed to delete company: " + e.getMessage());
        }
    }
}