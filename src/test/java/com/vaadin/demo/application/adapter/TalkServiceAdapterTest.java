package com.vaadin.demo.application.adapter;

import com.vaadin.demo.application.adapter.out.persistence.data.EventDraft;
import com.vaadin.demo.application.adapter.out.persistence.data.Speaker;
import com.vaadin.demo.application.adapter.out.persistence.data.Talk;
import com.vaadin.demo.application.adapter.out.persistence.repository.EventDraftRepository;
import com.vaadin.demo.application.adapter.out.persistence.repository.SpeakerRepository;
import com.vaadin.demo.application.adapter.out.persistence.repository.TalkRepository;
import com.vaadin.demo.application.domain.model.TalkRecord;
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
class TalkServiceAdapterTest {

    @Mock
    private TalkRepository talkRepository;

    @Mock
    private EventDraftRepository eventDraftRepository;

    @Mock
    private SpeakerRepository speakerRepository;

    @InjectMocks
    private TalkServiceAdapter talkServiceAdapter;

    private Talk testTalk;
    private EventDraft testEventDraft;
    private Speaker testSpeaker1;
    private Speaker testSpeaker2;
    private TalkRecord testTalkRecord;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        
        testEventDraft = new EventDraft();
        testEventDraft.setId(1L);
        testEventDraft.setTitle("JUG Vienna Meetup");
        testEventDraft.setStartDateTime(OffsetDateTime.now().plusDays(7));
        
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
        testTalk.setEventDraft(testEventDraft);
        testTalk.setSpeakers(new HashSet<>(Arrays.asList(testSpeaker1)));
        testTalk.setCreatedAt(now);
        testTalk.setUpdatedAt(now);
        
        testTalkRecord = new TalkRecord(
            1L, "Introduction to Spring Boot", "A comprehensive overview",
            45, 1, Arrays.asList(1L), now, now
        );
    }

    @Test
    void testSaveNewTalk() {
        // Given
        Long eventDraftId = 1L;
        TalkRecord newTalk = TalkRecord.createNew(
            "Microservices Architecture", "Building scalable systems",
            60, null, Arrays.asList(1L, 2L)
        );
        
        when(eventDraftRepository.findById(eventDraftId)).thenReturn(Optional.of(testEventDraft));
        when(talkRepository.findMaxOrderIndexByEventDraftId(eventDraftId)).thenReturn(2);
        when(speakerRepository.findAllById(Arrays.asList(1L, 2L)))
            .thenReturn(Arrays.asList(testSpeaker1, testSpeaker2));
        
        Talk savedTalk = new Talk();
        savedTalk.setId(2L);
        savedTalk.setTitle("Microservices Architecture");
        savedTalk.setDescription("Building scalable systems");
        savedTalk.setDurationMinutes(60);
        savedTalk.setOrderIndex(3);
        savedTalk.setSpeakers(new HashSet<>(Arrays.asList(testSpeaker1, testSpeaker2)));
        savedTalk.setCreatedAt(now);
        savedTalk.setUpdatedAt(now);
        
        when(talkRepository.save(any(Talk.class))).thenReturn(savedTalk);

        // When
        TalkRecord result = talkServiceAdapter.save(newTalk, eventDraftId);

        // Then
        assertNotNull(result);
        assertEquals(2L, result.id());
        assertEquals("Microservices Architecture", result.title());
        assertEquals(60, result.durationMinutes());
        assertEquals(2, result.speakerIds().size());
        verify(eventDraftRepository, times(1)).findById(eventDraftId);
        verify(talkRepository, times(1)).findMaxOrderIndexByEventDraftId(eventDraftId);
        verify(talkRepository, times(1)).save(any(Talk.class));
    }

    @Test
    void testSaveNewTalkWithNoOrderIndex() {
        // Given
        Long eventDraftId = 1L;
        TalkRecord newTalk = TalkRecord.createNew(
            "First Talk", "Description", 30, 0, Collections.emptyList()
        );
        
        when(eventDraftRepository.findById(eventDraftId)).thenReturn(Optional.of(testEventDraft));
        when(talkRepository.findMaxOrderIndexByEventDraftId(eventDraftId)).thenReturn(null);
        
        Talk savedTalk = new Talk();
        savedTalk.setId(3L);
        savedTalk.setTitle("First Talk");
        savedTalk.setOrderIndex(1);
        savedTalk.setCreatedAt(now);
        savedTalk.setUpdatedAt(now);
        
        when(talkRepository.save(any(Talk.class))).thenReturn(savedTalk);

        // When
        TalkRecord result = talkServiceAdapter.save(newTalk, eventDraftId);

        // Then
        assertNotNull(result);
        assertEquals(3L, result.id());
        verify(talkRepository, times(1)).save(argThat(talk -> talk.getOrderIndex() == 1));
    }

    @Test
    void testSaveExistingTalk() {
        // Given
        Long eventDraftId = 1L;
        when(eventDraftRepository.findById(eventDraftId)).thenReturn(Optional.of(testEventDraft));
        when(talkRepository.findById(1L)).thenReturn(Optional.of(testTalk));
        when(speakerRepository.findAllById(Arrays.asList(1L))).thenReturn(Arrays.asList(testSpeaker1));
        when(talkRepository.save(any(Talk.class))).thenReturn(testTalk);

        // When
        TalkRecord result = talkServiceAdapter.save(testTalkRecord, eventDraftId);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(talkRepository, times(1)).findById(1L);
        verify(talkRepository, times(1)).save(any(Talk.class));
    }

    @Test
    void testSaveWithInvalidEventDraft() {
        // Given
        Long invalidEventDraftId = 999L;
        TalkRecord newTalk = TalkRecord.createNew("Talk", "Description", 30, 1, null);
        
        when(eventDraftRepository.findById(invalidEventDraftId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            talkServiceAdapter.save(newTalk, invalidEventDraftId);
        });
        verify(eventDraftRepository, times(1)).findById(invalidEventDraftId);
        verify(talkRepository, never()).save(any());
    }

    @Test
    void testFindById() {
        // Given
        when(talkRepository.findById(1L)).thenReturn(Optional.of(testTalk));

        // When
        Optional<TalkRecord> result = talkServiceAdapter.findById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
        assertEquals("Introduction to Spring Boot", result.get().title());
        verify(talkRepository, times(1)).findById(1L);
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
        
        when(talkRepository.findByEventDraftIdWithSpeakers(1L))
            .thenReturn(Arrays.asList(testTalk, talk2));

        // When
        List<TalkRecord> result = talkServiceAdapter.findByEventDraftId(1L);

        // Then
        assertEquals(2, result.size());
        assertEquals("Introduction to Spring Boot", result.get(0).title());
        assertEquals("Second Talk", result.get(1).title());
        verify(talkRepository, times(1)).findByEventDraftIdWithSpeakers(1L);
    }

    @Test
    void testFindBySpeakerId() {
        // Given
        when(talkRepository.findBySpeakerId(1L)).thenReturn(Arrays.asList(testTalk));

        // When
        List<TalkRecord> result = talkServiceAdapter.findBySpeakerId(1L);

        // Then
        assertEquals(1, result.size());
        assertEquals("Introduction to Spring Boot", result.get(0).title());
        verify(talkRepository, times(1)).findBySpeakerId(1L);
    }

    @Test
    void testDeleteById() {
        // When
        talkServiceAdapter.deleteById(1L);

        // Then
        verify(talkRepository, times(1)).deleteById(1L);
    }

    @Test
    void testReorderTalks() {
        // Given
        Long eventDraftId = 1L;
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
        
        when(talkRepository.findByEventDraftIdOrderByOrderIndex(eventDraftId))
            .thenReturn(Arrays.asList(talk1, talk2, talk3));

        // When
        talkServiceAdapter.reorderTalks(eventDraftId, newOrder);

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
        
        when(talkRepository.findById(talkId)).thenReturn(Optional.of(testTalk));
        when(speakerRepository.findAllById(newSpeakerIds)).thenReturn(Arrays.asList(testSpeaker2));
        when(talkRepository.save(any(Talk.class))).thenReturn(testTalk);

        // When
        TalkRecord result = talkServiceAdapter.updateSpeakers(talkId, newSpeakerIds);

        // Then
        assertNotNull(result);
        verify(talkRepository, times(1)).findById(talkId);
        verify(speakerRepository, times(1)).findAllById(newSpeakerIds);
        verify(talkRepository, times(1)).save(argThat(talk -> {
            return talk.getSpeakers().size() == 1 && 
                   talk.getSpeakers().contains(testSpeaker2);
        }));
    }

    @Test
    void testUpdateSpeakersWithEmptyList() {
        // Given
        Long talkId = 1L;
        
        when(talkRepository.findById(talkId)).thenReturn(Optional.of(testTalk));
        when(talkRepository.save(any(Talk.class))).thenReturn(testTalk);

        // When
        TalkRecord result = talkServiceAdapter.updateSpeakers(talkId, Collections.emptyList());

        // Then
        assertNotNull(result);
        verify(talkRepository, times(1)).save(argThat(talk -> talk.getSpeakers().isEmpty()));
    }

    @Test
    void testUpdateSpeakersForNonExistentTalk() {
        // Given
        Long invalidTalkId = 999L;
        
        when(talkRepository.findById(invalidTalkId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            talkServiceAdapter.updateSpeakers(invalidTalkId, Arrays.asList(1L));
        });
        verify(talkRepository, times(1)).findById(invalidTalkId);
        verify(talkRepository, never()).save(any());
    }
}