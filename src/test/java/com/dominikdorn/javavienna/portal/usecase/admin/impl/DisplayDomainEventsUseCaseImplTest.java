package com.dominikdorn.javavienna.portal.usecase.admin.impl;

import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;
import com.dominikdorn.javavienna.portal.port.out.DomainEventPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisplayDomainEventsUseCaseImplTest {
    
    @Mock
    private DomainEventPort domainEventPort;
    
    private DisplayDomainEventsUseCaseImpl useCase;
    
    @BeforeEach
    void setUp() {
        useCase = new DisplayDomainEventsUseCaseImpl(domainEventPort);
    }
    
    @Test
    void findRecent_shouldDelegateToPort() {
        // Arrange
        int limit = 50;
        List<DomainEventRecord> expectedEvents = Arrays.asList(
            new DomainEventRecord(
                1L,
                DomainEventRecord.EventTypes.SPEAKER_CREATED,
                DomainEventRecord.AggregateTypes.SPEAKER,
                "123",
                Map.of("name", "John Doe"),
                null,
                "user1",
                OffsetDateTime.now()
            ),
            new DomainEventRecord(
                2L,
                DomainEventRecord.EventTypes.TALK_CREATED,
                DomainEventRecord.AggregateTypes.TALK,
                "456",
                Map.of("title", "Hexagonal Architecture"),
                null,
                "user2",
                OffsetDateTime.now()
            )
        );
        
        when(domainEventPort.findRecent(eq(limit))).thenReturn(expectedEvents);
        
        // Act
        List<DomainEventRecord> result = useCase.findRecent(limit);
        
        // Assert
        assertThat(result).isEqualTo(expectedEvents);
        verify(domainEventPort).findRecent(limit);
    }
    
    @Test
    void findRecent_withZeroLimit_shouldThrowException() {
        // Act & Assert
        assertThatThrownBy(() -> useCase.findRecent(0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Limit must be greater than 0");
    }
    
    @Test
    void findRecent_withNegativeLimit_shouldThrowException() {
        // Act & Assert
        assertThatThrownBy(() -> useCase.findRecent(-10))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Limit must be greater than 0");
    }
}