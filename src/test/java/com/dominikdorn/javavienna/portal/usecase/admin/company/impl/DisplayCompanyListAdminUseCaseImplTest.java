package com.dominikdorn.javavienna.portal.usecase.admin.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.company.DisplayCompanyListAdminUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.company.dto.CompanyListAdminViewData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisplayCompanyListAdminUseCaseImplTest {

    @Mock
    private CompanyWritePort companyWritePort;
    
    private DisplayCompanyListAdminUseCaseImpl useCase;
    
    @BeforeEach
    void setUp() {
        useCase = new DisplayCompanyListAdminUseCaseImpl(companyWritePort);
    }
    
    @Test
    void shouldHandleImmutableListFromCompanyPort() {
        // Given
        CompanyRecord company1 = createCompany(1L, "Zebra Technologies");
        CompanyRecord company2 = createCompany(2L, "Apple Inc.");
        
        // Return an immutable list (List.of() returns an immutable list)
        when(companyWritePort.findAll()).thenReturn(List.of(company1, company2));
        when(companyWritePort.findSpeakerCompaniesByCompanyId(anyLong())).thenReturn(List.of());
        
        // When & Then - should not throw UnsupportedOperationException
        assertThatNoException().isThrownBy(() -> {
            CompanyListAdminViewData result = useCase.execute(
                new DisplayCompanyListAdminUseCase.Input(null)
            );
            
            // Verify the results are sorted by name
            assertThat(result.companies()).hasSize(2);
            assertThat(result.companies().get(0).name()).isEqualTo("Apple Inc.");
            assertThat(result.companies().get(1).name()).isEqualTo("Zebra Technologies");
        });
    }
    
    @Test
    void shouldHandleImmutableListFromSearch() {
        // Given
        CompanyRecord company1 = createCompany(1L, "Tech Corp");
        CompanyRecord company2 = createCompany(2L, "Tech Solutions");
        
        // Return an immutable list
        when(companyWritePort.findByNameContaining("Tech")).thenReturn(List.of(company2, company1));
        when(companyWritePort.findSpeakerCompaniesByCompanyId(anyLong())).thenReturn(List.of());
        
        // When & Then - should not throw UnsupportedOperationException
        assertThatNoException().isThrownBy(() -> {
            CompanyListAdminViewData result = useCase.execute(
                new DisplayCompanyListAdminUseCase.Input("Tech")
            );
            
            // Verify the results are sorted by name
            assertThat(result.companies()).hasSize(2);
            assertThat(result.companies().get(0).name()).isEqualTo("Tech Corp");
            assertThat(result.companies().get(1).name()).isEqualTo("Tech Solutions");
        });
    }
    
    @Test
    void shouldHandleEmptySearch() {
        // Given
        when(companyWritePort.findAll()).thenReturn(List.of());
        
        // When
        CompanyListAdminViewData result = useCase.execute(
            new DisplayCompanyListAdminUseCase.Input(null)
        );
        
        // Then
        assertThat(result.companies()).isEmpty();
        assertThat(result.totalCount()).isEqualTo(0);
    }
    
    @Test
    void shouldHandleBlankSearchTerm() {
        // Given
        CompanyRecord company = createCompany(1L, "Test Company");
        when(companyWritePort.findAll()).thenReturn(List.of(company));
        when(companyWritePort.findSpeakerCompaniesByCompanyId(1L)).thenReturn(List.of());
        
        // When
        CompanyListAdminViewData result = useCase.execute(
            new DisplayCompanyListAdminUseCase.Input("   ")
        );
        
        // Then
        assertThat(result.companies()).hasSize(1);
        assertThat(result.companies().get(0).name()).isEqualTo("Test Company");
    }
    
    private CompanyRecord createCompany(Long id, String name) {
        return new CompanyRecord(
            id,
            name,
            "https://logo.url/" + id,
            null, // logoImageUuid
            "https://website.url/" + id,
            "Description for " + name,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
}