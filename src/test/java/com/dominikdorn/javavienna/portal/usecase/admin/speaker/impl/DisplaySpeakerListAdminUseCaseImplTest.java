package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.DisplaySpeakerListAdminUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.dto.SpeakerListAdminViewData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisplaySpeakerListAdminUseCaseImplTest {

    @Mock
    private SpeakerWritePort speakerWritePort;
    
    @Mock
    private CompanyWritePort companyWritePort;
    
    @Mock
    private SpeakerBadgePort speakerBadgePort;
    
    @Mock
    private TalkWritePort talkWritePort;
    
    private DisplaySpeakerListAdminUseCaseImpl useCase;
    
    @BeforeEach
    void setUp() {
        useCase = new DisplaySpeakerListAdminUseCaseImpl(speakerWritePort, companyWritePort, speakerBadgePort, talkWritePort);
    }
    
    @Test
    void shouldHandleImmutableListFromSpeakerPort() {
        // Given
        SpeakerRecord speaker1 = createSpeaker(1L, "Zara Smith");
        SpeakerRecord speaker2 = createSpeaker(2L, "Alice Johnson");
        
        // Return an immutable list (List.of() returns an immutable list)
        when(speakerWritePort.findAll()).thenReturn(List.of(speaker1, speaker2));
        
        // When & Then - should not throw UnsupportedOperationException
        assertThatNoException().isThrownBy(() -> {
            SpeakerListAdminViewData result = useCase.execute(
                new DisplaySpeakerListAdminUseCase.Input(null, false)
            );
            
            // Verify the results are sorted by name
            assertThat(result.speakers()).hasSize(2);
            assertThat(result.speakers().get(0).name()).isEqualTo("Alice Johnson");
            assertThat(result.speakers().get(1).name()).isEqualTo("Zara Smith");
        });
    }
    
    @Test
    void shouldHandleImmutableListFromSpeakerPortForActiveOnly() {
        // Given
        SpeakerRecord speaker1 = createSpeaker(1L, "Bob Wilson");
        SpeakerRecord speaker2 = createSpeaker(2L, "Anna Davis");
        
        // Return an immutable list
        when(speakerWritePort.findAllActive()).thenReturn(List.of(speaker1, speaker2));
        
        // When & Then - should not throw UnsupportedOperationException
        assertThatNoException().isThrownBy(() -> {
            SpeakerListAdminViewData result = useCase.execute(
                new DisplaySpeakerListAdminUseCase.Input(null, true)
            );
            
            // Verify the results are sorted by name
            assertThat(result.speakers()).hasSize(2);
            assertThat(result.speakers().get(0).name()).isEqualTo("Anna Davis");
            assertThat(result.speakers().get(1).name()).isEqualTo("Bob Wilson");
        });
    }
    
    @Test
    void shouldHandleImmutableListFromSearchActive() {
        // Given
        SpeakerRecord speaker1 = createSpeaker(1L, "John Doe");
        SpeakerRecord speaker2 = createSpeaker(2L, "Jane Doe");
        
        // Return an immutable list
        when(speakerWritePort.searchActive("Doe")).thenReturn(List.of(speaker1, speaker2));
        
        // When & Then - should not throw UnsupportedOperationException
        assertThatNoException().isThrownBy(() -> {
            SpeakerListAdminViewData result = useCase.execute(
                new DisplaySpeakerListAdminUseCase.Input("Doe", true)
            );
            
            // Verify the results are sorted by name
            assertThat(result.speakers()).hasSize(2);
            assertThat(result.speakers().get(0).name()).isEqualTo("Jane Doe");
            assertThat(result.speakers().get(1).name()).isEqualTo("John Doe");
        });
    }
    
    @Test
    void shouldHandleSearchInAllSpeakers() {
        // Given
        SpeakerRecord speaker1 = createSpeaker(1L, "John Doe", "Expert in Java");
        SpeakerRecord speaker2 = createSpeaker(2L, "Jane Smith", "Python developer");
        SpeakerRecord speaker3 = createSpeaker(3L, "Bob Wilson", "Expert in JavaScript");
        
        // Return an immutable list
        when(speakerWritePort.findAll()).thenReturn(List.of(speaker1, speaker2, speaker3));
        
        // When - search for "Expert"
        SpeakerListAdminViewData result = useCase.execute(
            new DisplaySpeakerListAdminUseCase.Input("Expert", false)
        );
        
        // Then - should only include speakers with "Expert" in name or bio
        assertThat(result.speakers()).hasSize(2);
        assertThat(result.speakers())
            .extracting(SpeakerListAdminViewData.SpeakerAdminItem::name)
            .containsExactly("Bob Wilson", "John Doe"); // Sorted by name
    }
    
    private SpeakerRecord createSpeaker(Long id, String name) {
        return createSpeaker(id, name, null);
    }
    
    private SpeakerRecord createSpeaker(Long id, String name, String bio) {
        return new SpeakerRecord(
            id,
            name,
            bio,
            null, // profilePicUrl
            null, // profileImageUuid
            null, // linkedinUrl
            null, // twitterHandle
            null, // githubHandle
            null, // websiteUrl
            true, // active
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
}