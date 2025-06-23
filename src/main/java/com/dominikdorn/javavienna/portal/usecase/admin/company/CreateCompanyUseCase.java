package com.dominikdorn.javavienna.portal.usecase.admin.company;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;
import java.util.UUID;

/**
 * Use case for creating a new company.
 */
public interface CreateCompanyUseCase extends UseCase<CreateCompanyUseCase.Input, CreateCompanyUseCase.Result> {
    
    record Input(
        String name,
        String description,
        String logoUrl,
        UUID logoImageUuid,
        String websiteUrl
    ) {}
    
    record Result(
        boolean success,
        CompanyRecord company,
        String errorMessage
    ) {
        public static Result createSuccess(CompanyRecord company) {
            return new Result(true, company, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}