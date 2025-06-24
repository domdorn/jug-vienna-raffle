package com.dominikdorn.javavienna.portal.usecase.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.usecase.company.GetAllCompaniesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAllCompaniesUseCaseImpl implements GetAllCompaniesUseCase {
    
    private final CompanyWritePort companyWritePort;
    
    @Override
    public List<CompanyRecord> execute() {
        return companyWritePort.findAll();
    }
}