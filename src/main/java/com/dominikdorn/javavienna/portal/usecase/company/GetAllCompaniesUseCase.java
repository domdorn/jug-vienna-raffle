package com.dominikdorn.javavienna.portal.usecase.company;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;

public interface GetAllCompaniesUseCase {

  List<CompanyRecord> execute();
}
