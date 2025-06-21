package com.dominikdorn.javavienna.portal.usecase.admin.company;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.company.dto.CompanyListAdminViewData;

/**
 * Use case for displaying the list of companies in the admin interface.
 * Provides aggregated data including speaker counts and relationships.
 */
public interface DisplayCompanyListAdminUseCase extends UseCase<DisplayCompanyListAdminUseCase.Input, CompanyListAdminViewData> {
    
    record Input(
        String searchTerm
    ) {}
}