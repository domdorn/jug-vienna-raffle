package com.dominikdorn.javavienna.portal.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter.TalkPersistenceAdapter;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Speaker;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Talk;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.EventRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.TalkRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.TalkResourceRepository;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TalkPersistenceAdapterTest {

    @Mock
    private TalkRepository talkRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private SpeakerRepository speakerRepository;

    @Mock
    private TalkResourceRepository talkResourceRepository;

    @Mock
    private EntityToDomainMapper mapper;

    @InjectMocks
    private TalkPersistenceAdapter talkPersistenceAdapter;

    private Talk testTalk;
    private Event testEvent;
    private Speaker testSpeaker1;
    private Speaker testSpeaker2;
    private TalkRecord testTalkRecord;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        
        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setTitle("JUG Vienna Meetup");
        testEvent.setStartDateTime(OffsetDateTime.now().plusDays(7));
        
        testSpeaker1 = new Speaker();
        testSpeaker1.setId(1L);
        testSpeaker1.setName("Jane Smith");
        testSpeaker1.setActive(true);
        
        testSpeaker2 = new Speaker();
        testSpeaker2.setId(2L);
        testSpeaker2.setName("John Doe");
        testSpeaker2.setActive(true);
        
        testTalk = new Talk();
        testTalk.setId(1L);
        testTalk.setTitle("Introduction to Spring Boot");
        testTalk.setDescription("A comprehensive overview");
        testTalk.setDurationMinutes(45);
        testTalk.setOrderIndex(1);
        testTalk.setEvent(testEvent);
        testTalk.setSpeakers(new HashSet<>(Arrays.asList(testSpeaker1)));
        testTalk.setResources(new HashSet<>());
        testTalk.setCreatedAt(now);
        testTalk.setUpdatedAt(now);
        
        testTalkRecord = new TalkRecord(
            1L, "Introduction to Spring Boot", "A comprehensive overview",
            45, 1, Arrays.asList(1L), "en", "en", now, now, Collections.emptyList()
        );
    }

    @Test
    void testSaveNewTalk() {
        // Given
        Long eventId = 1L;
        TalkRecord newTalk = TalkRecord.createNew(
            "Microservices Architecture", "Building scalable systems",
            60, null, Arrays.asList(1L, 2L)
        );
        
        Talk newTalkEntity = new Talk();
        newTalkEntity.setTitle("Microservices Architecture");
        newTalkEntity.setDescription("Building scalable systems");
        newTalkEntity.setDurationMinutes(60);
        newTalkEntity.setSpeakers(new HashSet<>());
        newTalkEntity.setResources(new HashSet<>());
        
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(testEvent));
        when(mapper.toTalkEntity(newTalk)).thenReturn(newTalkEntity);
        when(talkRepository.findMaxOrderIndexByEventId(eventId)).thenReturn(2);
        when(speakerRepository.findAllById(Arrays.asList(1L, 2L)))
            .thenReturn(Arrays.asList(testSpeaker1, testSpeaker2));
        
        Talk savedTalk = new Talk();
        savedTalk.setId(2L);
        savedTalk.setTitle("Microservices Architecture");
        savedTalk.setDescription("Building scalable systems");
        savedTalk.setDurationMinutes(60);
        savedTalk.setOrderIndex(3);
        savedTalk.setSpeakers(new HashSet<>(Arrays.asList(testSpeaker1, testSpeaker2)));
        savedTalk.setResources(new HashSet<>());
        savedTalk.setCreatedAt(now);
        savedTalk.setUpdatedAt(now);
        
        TalkRecord savedTalkRecord = new TalkRecord(
            2L, "Microservices Architecture", "Building scalable systems",
            60, 3, Arrays.asList(1L, 2L), "en", "en", now, now, Collections.emptyList()
        );
        
        when(talkRepository.save(any(Talk.class))).thenReturn(savedTalk);
        when(mapper.toTalkRecord(savedTalk)).thenReturn(savedTalkRecord);

        // When
        TalkRecord result = talkPersistenceAdapter.save(newTalk, eventId);

        // Then
        assertNotNull(result);
        assertEquals(2L, result.id());
        assertEquals("Microservices Architecture", result.title());
        assertEquals(60, result.durationMinutes());
        assertEquals(2, result.speakerIds().size());
        verify(eventRepository, times(1)).findById(eventId);
        verify(talkRepository, times(1)).findMaxOrderIndexByEventId(eventId);
        verify(talkRepository, times(1)).save(any(Talk.class));
        verify(mapper).toTalkEntity(newTalk);
        verify(mapper).toTalkRecord(savedTalk);
    }

    @Test
    void testSaveNewTalkWithNoOrderIndex() {
        // Given
        Long eventId = 1L;
        TalkRecord newTalk = TalkRecord.createNew(
            "First Talk", "Description", 30, 0, Collections.emptyList()
        );
        
        Talk newTalkEntity = new Talk();
        newTalkEntity.setTitle("First Talk");
        newTalkEntity.setDescription("Description");
        newTalkEntity.setDurationMinutes(30);
        newTalkEntity.setOrderIndex(0);
        newTalkEntity.setSpeakers(new HashSet<>());
        newTalkEntity.setResources(new HashSet<>());
        
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(testEvent));
        when(mapper.toTalkEntity(newTalk)).thenReturn(newTalkEntity);
        when(talkRepository.findMaxOrderIndexByEventId(eventId)).thenReturn(null);
        
        Talk savedTalk = new Talk();
        savedTalk.setId(3L);
        savedTalk.setTitle("First Talk");
        savedTalk.setOrderIndex(1);
        savedTalk.setResources(new HashSet<>());
        savedTalk.setCreatedAt(now);
        savedTalk.setUpdatedAt(now);
        
        TalkRecord savedTalkRecord = new TalkRecord(
            3L, "First Talk", "Description", 30, 1, Collections.emptyList(),
            "en", "en", now, now, Collections.emptyList()
        );
        
        when(talkRepository.save(any(Talk.class))).thenReturn(savedTalk);
        when(mapper.toTalkRecord(savedTalk)).thenReturn(savedTalkRecord);

        // When
        TalkRecord result = talkPersistenceAdapter.save(newTalk, eventId);

        // Then
        assertNotNull(result);
        assertEquals(3L, result.id());
        verify(talkRepository, times(1)).save(argThat(talk -> talk.getOrderIndex() == 1));
        verify(mapper).toTalkEntity(newTalk);
        verify(mapper).toTalkRecord(savedTalk);
    }

    @Test
    void testSaveExistingTalk() {
        // Given
        Long eventId = 1L;
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(testEvent));
        when(talkRepository.findById(1L)).thenReturn(Optional.of(testTalk));
        when(mapper.updateTalkEntity(testTalk, testTalkRecord)).thenReturn(testTalk);
        when(speakerRepository.findAllById(Arrays.asList(1L))).thenReturn(Arrays.asList(testSpeaker1));
        when(talkRepository.save(any(Talk.class))).thenReturn(testTalk);
        when(mapper.toTalkRecord(testTalk)).thenReturn(testTalkRecord);

        // When
        TalkRecord result = talkPersistenceAdapter.save(testTalkRecord, eventId);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(talkRepository, times(1)).findById(1L);
        verify(talkRepository, times(1)).save(any(Talk.class));
        verify(mapper).updateTalkEntity(testTalk, testTalkRecord);
        verify(mapper).toTalkRecord(testTalk);
    }

    @Test
    void testSaveWithInvalidEventDraft() {
        // Given
        Long invalidEventDraftId = 999L;
        TalkRecord newTalk = TalkRecord.createNew("Talk", "Description", 30, 1, null);
        
        when(eventRepository.findById(invalidEventDraftId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            talkPersistenceAdapter.save(newTalk, invalidEventDraftId);
        });
        verify(eventRepository, times(1)).findById(invalidEventDraftId);
        verify(talkRepository, never()).save(any());
    }

    @Test
    void testFindById() {
        // Given
        when(talkRepository.findById(1L)).thenReturn(Optional.of(testTalk));
        when(mapper.toTalkRecord(testTalk)).thenReturn(testTalkRecord);

        // When
        Optional<TalkRecord> result = talkPersistenceAdapter.findById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
        assertEquals("Introduction to Spring Boot", result.get().title());
        verify(talkRepository, times(1)).findById(1L);
        verify(mapper).toTalkRecord(testTalk);
    }

    @Test
    void testFindByEventDraftId() {
        // Given
        Talk talk2 = new Talk();
        talk2.setId(2L);
        talk2.setTitle("Second Talk");
        talk2.setOrderIndex(2);
        talk2.setSpeakers(new HashSet<>());
        talk2.setCreatedAt(now);
        talk2.setUpdatedAt(now);
        
        TalkRecord talk2Record = new TalkRecord(
            2L, "Second Talk", null, 0, 2, Collections.emptyList(),
            "en", "en", now, now, Collections.emptyList()
        );
        
        when(talkRepository.findByEventIdWithSpeakers(1L))
            .thenReturn(Arrays.asList(testTalk, talk2));
        when(mapper.toTalkRecord(testTalk)).thenReturn(testTalkRecord);
        when(mapper.toTalkRecord(talk2)).thenReturn(talk2Record);

        // When
        List<TalkRecord> result = talkPersistenceAdapter.findByEventId(1L);

        // Then
        assertEquals(2, result.size());
        assertEquals("Introduction to Spring Boot", result.get(0).title());
        assertEquals("Second Talk", result.get(1).title());
        verify(talkRepository, times(1)).findByEventIdWithSpeakers(1L);
        verify(mapper).toTalkRecord(testTalk);
        verify(mapper).toTalkRecord(talk2);
    }

    @Test
    void testFindBySpeakerId() {
        // Given
        when(talkRepository.findBySpeakerId(1L)).thenReturn(Arrays.asList(testTalk));
        when(mapper.toTalkRecord(testTalk)).thenReturn(testTalkRecord);

        // When
        List<TalkRecord> result = talkPersistenceAdapter.findBySpeakerId(1L);

        // Then
        assertEquals(1, result.size());
        assertEquals("Introduction to Spring Boot", result.get(0).title());
        verify(talkRepository, times(1)).findBySpeakerId(1L);
        verify(mapper).toTalkRecord(testTalk);
    }

    @Test
    void testDeleteById() {
        // When
        talkPersistenceAdapter.deleteById(1L);

        // Then
        verify(talkRepository, times(1)).deleteById(1L);
    }

    @Test
    void testReorderTalks() {
        // Given
        Long eventId = 1L;
        List<Long> newOrder = Arrays.asList(2L, 1L, 3L);
        
        Talk talk1 = new Talk();
        talk1.setId(1L);
        talk1.setOrderIndex(1);
        
        Talk talk2 = new Talk();
        talk2.setId(2L);
        talk2.setOrderIndex(2);
        
        Talk talk3 = new Talk();
        talk3.setId(3L);
        talk3.setOrderIndex(3);
        
        when(talkRepository.findByEventIdOrderByOrderIndex(eventId))
            .thenReturn(Arrays.asList(talk1, talk2, talk3));

        // When
        talkPersistenceAdapter.reorderTalks(eventId, newOrder);

        // Then
        verify(talkRepository, times(3)).save(any(Talk.class));
        verify(talkRepository).save(argThat(talk -> talk.getId() == 2L && talk.getOrderIndex() == 1));
        verify(talkRepository).save(argThat(talk -> talk.getId() == 1L && talk.getOrderIndex() == 2));
        verify(talkRepository).save(argThat(talk -> talk.getId() == 3L && talk.getOrderIndex() == 3));
    }

    @Test
    void testUpdateSpeakers() {
        // Given
        Long talkId = 1L;
        List<Long> newSpeakerIds = Arrays.asList(2L);
        
        TalkRecord updatedTalkRecord = new TalkRecord(
            1L, "Introduction to Spring Boot", "A comprehensive overview",
            45, 1, Arrays.asList(2L), "en", "en", now, now, Collections.emptyList()
        );
        
        when(talkRepository.findById(talkId)).thenReturn(Optional.of(testTalk));
        when(speakerRepository.findAllById(newSpeakerIds)).thenReturn(Arrays.asList(testSpeaker2));
        when(talkRepository.save(any(Talk.class))).thenReturn(testTalk);
        when(mapper.toTalkRecord(testTalk)).thenReturn(updatedTalkRecord);

        // When
        TalkRecord result = talkPersistenceAdapter.updateSpeakers(talkId, newSpeakerIds);

        // Then
        assertNotNull(result);
        verify(talkRepository, times(1)).findById(talkId);
        verify(speakerRepository, times(1)).findAllById(newSpeakerIds);
        verify(talkRepository, times(1)).save(argThat(talk -> {
            return talk.getSpeakers().size() == 1 && 
                   talk.getSpeakers().contains(testSpeaker2);
        }));
        verify(mapper).toTalkRecord(testTalk);
    }

    @Test
    void testUpdateSpeakersWithEmptyList() {
        // Given
        Long talkId = 1L;
        
        TalkRecord updatedTalkRecord = new TalkRecord(
            1L, "Introduction to Spring Boot", "A comprehensive overview",
            45, 1, Collections.emptyList(), "en", "en", now, now, Collections.emptyList()
        );
        
        when(talkRepository.findById(talkId)).thenReturn(Optional.of(testTalk));
        when(talkRepository.save(any(Talk.class))).thenReturn(testTalk);
        when(mapper.toTalkRecord(testTalk)).thenReturn(updatedTalkRecord);

        // When
        TalkRecord result = talkPersistenceAdapter.updateSpeakers(talkId, Collections.emptyList());

        // Then
        assertNotNull(result);
        verify(talkRepository, times(1)).save(argThat(talk -> talk.getSpeakers().isEmpty()));
        verify(mapper).toTalkRecord(testTalk);
    }

    @Test
    void testUpdateSpeakersForNonExistentTalk() {
        // Given
        Long invalidTalkId = 999L;
        
        when(talkRepository.findById(invalidTalkId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            talkPersistenceAdapter.updateSpeakers(invalidTalkId, Arrays.asList(1L));
        });
        verify(talkRepository, times(1)).findById(invalidTalkId);
        verify(talkRepository, never()).save(any());
    }
}