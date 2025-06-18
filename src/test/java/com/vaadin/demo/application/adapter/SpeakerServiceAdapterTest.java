package com.vaadin.demo.application.adapter;

import com.vaadin.demo.application.adapter.out.persistence.data.Speaker;
import com.vaadin.demo.application.adapter.out.persistence.repository.SpeakerRepository;
import com.vaadin.demo.application.domain.model.SpeakerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpeakerServiceAdapterTest {

    @Mock
    private SpeakerRepository speakerRepository;

    @InjectMocks
    private SpeakerServiceAdapter speakerServiceAdapter;

    private Speaker testSpeaker;
    private SpeakerRecord testSpeakerRecord;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        
        testSpeaker = new Speaker();
        testSpeaker.setId(1L);
        testSpeaker.setName("Jane Smith");
        testSpeaker.setBio("Experienced Java developer");
        testSpeaker.setProfilePicUrl("https://example.com/jane.jpg");
        testSpeaker.setCompany("Tech Corp");
        testSpeaker.setTitle("Senior Engineer");
        testSpeaker.setActive(true);
        testSpeaker.setCreatedAt(now);
        testSpeaker.setUpdatedAt(now);
        
        testSpeakerRecord = new SpeakerRecord(
            1L, "Jane Smith", "Experienced Java developer",
            "https://example.com/jane.jpg", "Tech Corp", "Senior Engineer",
            null, null, null, null, true, now, now
        );
    }

    @Test
    void testSaveNewSpeaker() {
        // Given
        SpeakerRecord newSpeaker = SpeakerRecord.createNew(
            "John Doe", "Spring Boot expert", "https://example.com/john.jpg",
            "StartUp Inc", "CTO"
        );
        
        Speaker savedEntity = new Speaker();
        savedEntity.setId(2L);
        savedEntity.setName("John Doe");
        savedEntity.setBio("Spring Boot expert");
        savedEntity.setProfilePicUrl("https://example.com/john.jpg");
        savedEntity.setCompany("StartUp Inc");
        savedEntity.setTitle("CTO");
        savedEntity.setActive(true);
        savedEntity.setCreatedAt(now);
        savedEntity.setUpdatedAt(now);
        
        when(speakerRepository.save(any(Speaker.class))).thenReturn(savedEntity);

        // When
        SpeakerRecord result = speakerServiceAdapter.save(newSpeaker);

        // Then
        assertNotNull(result);
        assertEquals(2L, result.id());
        assertEquals("John Doe", result.name());
        assertEquals("Spring Boot expert", result.bio());
        assertEquals("StartUp Inc", result.company());
        verify(speakerRepository, times(1)).save(any(Speaker.class));
    }

    @Test
    void testSaveExistingSpeaker() {
        // Given
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(testSpeaker));
        when(speakerRepository.save(any(Speaker.class))).thenReturn(testSpeaker);

        // When
        SpeakerRecord result = speakerServiceAdapter.save(testSpeakerRecord);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(testSpeakerRecord.name(), result.name());
        verify(speakerRepository, times(1)).findById(1L);
        verify(speakerRepository, times(1)).save(any(Speaker.class));
    }

    @Test
    void testFindById() {
        // Given
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(testSpeaker));

        // When
        Optional<SpeakerRecord> result = speakerServiceAdapter.findById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
        assertEquals("Jane Smith", result.get().name());
        verify(speakerRepository, times(1)).findById(1L);
    }

    @Test
    void testFindByIdNotFound() {
        // Given
        when(speakerRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<SpeakerRecord> result = speakerServiceAdapter.findById(999L);

        // Then
        assertFalse(result.isPresent());
        verify(speakerRepository, times(1)).findById(999L);
    }

    @Test
    void testFindAll() {
        // Given
        Speaker speaker2 = new Speaker();
        speaker2.setId(2L);
        speaker2.setName("John Doe");
        speaker2.setActive(true);
        speaker2.setCreatedAt(now);
        speaker2.setUpdatedAt(now);
        
        when(speakerRepository.findAll()).thenReturn(Arrays.asList(testSpeaker, speaker2));

        // When
        List<SpeakerRecord> result = speakerServiceAdapter.findAll();

        // Then
        assertEquals(2, result.size());
        assertEquals("Jane Smith", result.get(0).name());
        assertEquals("John Doe", result.get(1).name());
        verify(speakerRepository, times(1)).findAll();
    }

    @Test
    void testFindAllActive() {
        // Given
        when(speakerRepository.findByActiveTrue()).thenReturn(Arrays.asList(testSpeaker));

        // When
        List<SpeakerRecord> result = speakerServiceAdapter.findAllActive();

        // Then
        assertEquals(1, result.size());
        assertTrue(result.get(0).active());
        verify(speakerRepository, times(1)).findByActiveTrue();
    }

    @Test
    void testSearchActive() {
        // Given
        String searchTerm = "Jane";
        when(speakerRepository.searchActive(searchTerm)).thenReturn(Arrays.asList(testSpeaker));

        // When
        List<SpeakerRecord> result = speakerServiceAdapter.searchActive(searchTerm);

        // Then
        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).name());
        verify(speakerRepository, times(1)).searchActive(searchTerm);
    }

    @Test
    void testFindByName() {
        // Given
        when(speakerRepository.findByNameIgnoreCase("Jane Smith")).thenReturn(Optional.of(testSpeaker));

        // When
        Optional<SpeakerRecord> result = speakerServiceAdapter.findByName("Jane Smith");

        // Then
        assertTrue(result.isPresent());
        assertEquals("Jane Smith", result.get().name());
        verify(speakerRepository, times(1)).findByNameIgnoreCase("Jane Smith");
    }

    @Test
    void testExistsByNameAndNotId() {
        // Given
        when(speakerRepository.existsByNameIgnoreCaseAndIdNot("Jane Smith", 2L)).thenReturn(true);

        // When
        boolean result = speakerServiceAdapter.existsByNameAndNotId("Jane Smith", 2L);

        // Then
        assertTrue(result);
        verify(speakerRepository, times(1)).existsByNameIgnoreCaseAndIdNot("Jane Smith", 2L);
    }

    @Test
    void testExistsByNameAndNotIdWithNullId() {
        // Given
        when(speakerRepository.findByNameIgnoreCase("New Speaker")).thenReturn(Optional.empty());

        // When
        boolean result = speakerServiceAdapter.existsByNameAndNotId("New Speaker", null);

        // Then
        assertFalse(result);
        verify(speakerRepository, times(1)).findByNameIgnoreCase("New Speaker");
        verify(speakerRepository, never()).existsByNameIgnoreCaseAndIdNot(anyString(), anyLong());
    }

    @Test
    void testDeleteById() {
        // When
        speakerServiceAdapter.deleteById(1L);

        // Then
        verify(speakerRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeactivate() {
        // Given
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(testSpeaker));
        when(speakerRepository.save(any(Speaker.class))).thenAnswer(invocation -> {
            Speaker saved = invocation.getArgument(0);
            return saved;
        });

        // When
        SpeakerRecord result = speakerServiceAdapter.deactivate(1L);

        // Then
        assertNotNull(result);
        assertFalse(result.active());
        assertEquals(1L, result.id());
        assertEquals("Jane Smith", result.name());
        verify(speakerRepository, times(1)).findById(1L);
        verify(speakerRepository, times(1)).save(argThat(speaker -> !speaker.isActive()));
    }

    @Test
    void testDeactivateNotFound() {
        // Given
        when(speakerRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            speakerServiceAdapter.deactivate(999L);
        });
        verify(speakerRepository, times(1)).findById(999L);
        verify(speakerRepository, never()).save(any());
    }
}