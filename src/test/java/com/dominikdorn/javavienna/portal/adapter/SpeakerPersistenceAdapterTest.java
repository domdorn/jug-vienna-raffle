package com.dominikdorn.javavienna.portal.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter.SpeakerPersistenceAdapter;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Speaker;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerBadgeRepository;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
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
class SpeakerPersistenceAdapterTest {

    @Mock
    private SpeakerRepository speakerRepository;

    @Mock
    private SpeakerBadgeRepository badgeRepository;

    @Mock
    private EntityToDomainMapper mapper;

    @InjectMocks
    private SpeakerPersistenceAdapter speakerPersistenceAdapter;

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
        
        SpeakerRecord savedRecord = new SpeakerRecord(
            2L, "John Doe", "Spring Boot expert",
            "https://example.com/john.jpg", "StartUp Inc", "CTO",
            null, null, null, null, true, now, now
        );
        
        when(mapper.toSpeakerEntity(newSpeaker)).thenReturn(savedEntity);
        when(speakerRepository.save(any(Speaker.class))).thenReturn(savedEntity);
        when(mapper.toSpeakerRecord(savedEntity)).thenReturn(savedRecord);

        // When
        SpeakerRecord result = speakerPersistenceAdapter.save(newSpeaker);

        // Then
        assertNotNull(result);
        assertEquals(2L, result.id());
        assertEquals("John Doe", result.name());
        assertEquals("Spring Boot expert", result.bio());
        assertEquals("StartUp Inc", result.company());
        verify(speakerRepository, times(1)).save(any(Speaker.class));
        verify(mapper).toSpeakerEntity(newSpeaker);
        verify(mapper).toSpeakerRecord(savedEntity);
    }

    @Test
    void testSaveExistingSpeaker() {
        // Given
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(testSpeaker));
        when(mapper.updateSpeakerEntity(testSpeaker, testSpeakerRecord)).thenReturn(testSpeaker);
        when(speakerRepository.save(any(Speaker.class))).thenReturn(testSpeaker);
        when(mapper.toSpeakerRecord(testSpeaker)).thenReturn(testSpeakerRecord);

        // When
        SpeakerRecord result = speakerPersistenceAdapter.save(testSpeakerRecord);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(testSpeakerRecord.name(), result.name());
        verify(speakerRepository, times(1)).findById(1L);
        verify(speakerRepository, times(1)).save(any(Speaker.class));
        verify(mapper).updateSpeakerEntity(testSpeaker, testSpeakerRecord);
        verify(mapper).toSpeakerRecord(testSpeaker);
    }

    @Test
    void testFindById() {
        // Given
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(testSpeaker));
        when(mapper.toSpeakerRecord(testSpeaker)).thenReturn(testSpeakerRecord);

        // When
        Optional<SpeakerRecord> result = speakerPersistenceAdapter.findById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
        assertEquals("Jane Smith", result.get().name());
        verify(speakerRepository, times(1)).findById(1L);
        verify(mapper).toSpeakerRecord(testSpeaker);
    }

    @Test
    void testFindByIdNotFound() {
        // Given
        when(speakerRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<SpeakerRecord> result = speakerPersistenceAdapter.findById(999L);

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
        
        SpeakerRecord speaker2Record = new SpeakerRecord(
            2L, "John Doe", null, null, null, null,
            null, null, null, null, true, now, now
        );
        
        when(speakerRepository.findAll()).thenReturn(Arrays.asList(testSpeaker, speaker2));
        when(mapper.toSpeakerRecord(testSpeaker)).thenReturn(testSpeakerRecord);
        when(mapper.toSpeakerRecord(speaker2)).thenReturn(speaker2Record);

        // When
        List<SpeakerRecord> result = speakerPersistenceAdapter.findAll();

        // Then
        assertEquals(2, result.size());
        assertEquals("Jane Smith", result.get(0).name());
        assertEquals("John Doe", result.get(1).name());
        verify(speakerRepository, times(1)).findAll();
        verify(mapper).toSpeakerRecord(testSpeaker);
        verify(mapper).toSpeakerRecord(speaker2);
    }

    @Test
    void testFindAllActive() {
        // Given
        when(speakerRepository.findByActiveTrue()).thenReturn(Arrays.asList(testSpeaker));
        when(mapper.toSpeakerRecord(testSpeaker)).thenReturn(testSpeakerRecord);

        // When
        List<SpeakerRecord> result = speakerPersistenceAdapter.findAllActive();

        // Then
        assertEquals(1, result.size());
        assertTrue(result.get(0).active());
        verify(speakerRepository, times(1)).findByActiveTrue();
        verify(mapper).toSpeakerRecord(testSpeaker);
    }

    @Test
    void testSearchActive() {
        // Given
        String searchTerm = "Jane";
        when(speakerRepository.searchActive(searchTerm)).thenReturn(Arrays.asList(testSpeaker));
        when(mapper.toSpeakerRecord(testSpeaker)).thenReturn(testSpeakerRecord);

        // When
        List<SpeakerRecord> result = speakerPersistenceAdapter.searchActive(searchTerm);

        // Then
        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).name());
        verify(speakerRepository, times(1)).searchActive(searchTerm);
        verify(mapper).toSpeakerRecord(testSpeaker);
    }

    @Test
    void testFindByName() {
        // Given
        when(speakerRepository.findByNameIgnoreCase("Jane Smith")).thenReturn(Optional.of(testSpeaker));
        when(mapper.toSpeakerRecord(testSpeaker)).thenReturn(testSpeakerRecord);

        // When
        Optional<SpeakerRecord> result = speakerPersistenceAdapter.findByName("Jane Smith");

        // Then
        assertTrue(result.isPresent());
        assertEquals("Jane Smith", result.get().name());
        verify(speakerRepository, times(1)).findByNameIgnoreCase("Jane Smith");
        verify(mapper).toSpeakerRecord(testSpeaker);
    }

    @Test
    void testExistsByNameAndNotId() {
        // Given
        when(speakerRepository.existsByNameIgnoreCaseAndIdNot("Jane Smith", 2L)).thenReturn(true);

        // When
        boolean result = speakerPersistenceAdapter.existsByNameAndNotId("Jane Smith", 2L);

        // Then
        assertTrue(result);
        verify(speakerRepository, times(1)).existsByNameIgnoreCaseAndIdNot("Jane Smith", 2L);
    }

    @Test
    void testExistsByNameAndNotIdWithNullId() {
        // Given
        when(speakerRepository.findByNameIgnoreCase("New Speaker")).thenReturn(Optional.empty());

        // When
        boolean result = speakerPersistenceAdapter.existsByNameAndNotId("New Speaker", null);

        // Then
        assertFalse(result);
        verify(speakerRepository, times(1)).findByNameIgnoreCase("New Speaker");
        verify(speakerRepository, never()).existsByNameIgnoreCaseAndIdNot(anyString(), anyLong());
    }

    @Test
    void testDeleteById() {
        // When
        speakerPersistenceAdapter.deleteById(1L);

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
        
        SpeakerRecord deactivatedRecord = new SpeakerRecord(
            1L, "Jane Smith", "Experienced Java developer",
            "https://example.com/jane.jpg", "Tech Corp", "Senior Engineer",
            null, null, null, null, false, now, now
        );
        
        when(mapper.toSpeakerRecord(any(Speaker.class))).thenReturn(deactivatedRecord);

        // When
        SpeakerRecord result = speakerPersistenceAdapter.deactivate(1L);

        // Then
        assertNotNull(result);
        assertFalse(result.active());
        assertEquals(1L, result.id());
        assertEquals("Jane Smith", result.name());
        verify(speakerRepository, times(1)).findById(1L);
        verify(speakerRepository, times(1)).save(argThat(speaker -> !speaker.isActive()));
        verify(mapper).toSpeakerRecord(any(Speaker.class));
    }

    @Test
    void testDeactivateNotFound() {
        // Given
        when(speakerRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            speakerPersistenceAdapter.deactivate(999L);
        });
        verify(speakerRepository, times(1)).findById(999L);
        verify(speakerRepository, never()).save(any());
    }
}