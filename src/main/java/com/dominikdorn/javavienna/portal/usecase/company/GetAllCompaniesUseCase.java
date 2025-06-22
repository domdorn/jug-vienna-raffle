package com.dominikdorn.javavienna.portal.usecase.company;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;

import java.util.List;

public interface GetAllCompaniesUseCase {
    
    List<CompanyRecord> execute();
}