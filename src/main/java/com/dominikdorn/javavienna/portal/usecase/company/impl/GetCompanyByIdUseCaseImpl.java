package com.dominikdorn.javavienna.portal.usecase.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyByIdUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetCompanyByIdUseCaseImpl implements GetCompanyByIdUseCase {
    
    private final CompanyWritePort companyWritePort;
    
    @Override
    public CompanyRecord execute(Input input) {
        return companyWritePort.findById(input.companyId())
            .orElseThrow(() -> new IllegalArgumentException("Company not found: " + input.companyId()));
    }
}