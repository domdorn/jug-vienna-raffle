package com.dominikdorn.javavienna.portal.usecase.admin.company;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for deleting a company.
 * Note: Companies with existing speaker relationships cannot be deleted.
 */
public interface DeleteCompanyUseCase extends UseCase<Long, DeleteCompanyUseCase.Result> {
    
    record Result(
        boolean success,
        String errorMessage
    ) {
        public static Result createSuccess() {
            return new Result(true, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, errorMessage);
        }
    }
}