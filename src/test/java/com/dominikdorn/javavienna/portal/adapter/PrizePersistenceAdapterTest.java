package com.dominikdorn.javavienna.portal.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter.PrizePersistenceAdapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Member;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Prize;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.PrizeTemplate;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.EventRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.PrizeRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.PrizeTemplateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrizePersistenceAdapterTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private PrizeRepository prizeRepository;

    @Mock
    private PrizeTemplateRepository prizeTemplateRepository;

    @Mock
    private MeetupPort meetupPort;

    private PrizePersistenceAdapter prizePersistenceAdapter;
    
    private final EntityToDomainMapper mapper = new EntityToDomainMapper();

    private Event testEvent;
    private Prize testPrize;
    private PrizeTemplate testPrizeTemplate;
    private Member testMember;
    private Participant testParticipant;

    @BeforeEach
    void setUp() {
        prizePersistenceAdapter = new PrizePersistenceAdapter(
                eventRepository,
                prizeRepository,
                prizeTemplateRepository,
                meetupPort,
                mapper
        );

        // Create test data
        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setMeetupId("event123");
        testEvent.setTitle("Test Event");
        testEvent.setDescription("Test Description");
        testEvent.setStartDateTime(OffsetDateTime.now());
        testEvent.setMeetupEventUrl("http://test.url");

        testMember = new Member();
        testMember.setId(1L);
        testMember.setMeetupId("member123");
        testMember.setName("John Doe");
        testMember.setEmail("john@example.com");

        testParticipant = new Participant();
        testParticipant.setId(1L);
        testParticipant.setEvent(testEvent);
        testParticipant.setMember(testMember);
        testParticipant.setRsvpId("rsvp123");
        testParticipant.setRsvpStatus(Participant.RSVPStatus.YES);
        testParticipant.setAttendanceStatus(Participant.AttendanceStatus.UNKNOWN);
        testParticipant.setIsOrganizer(false);
        testParticipant.setHasEnteredRaffle(false);

        testPrize = new Prize();
        testPrize.setId(1L);
        testPrize.setName("Test Prize");
        testPrize.setDescription("Test Prize Description");
        testPrize.setEvent(testEvent);
        testPrize.setWinner(null);

        testPrizeTemplate = new PrizeTemplate();
        testPrizeTemplate.setId(1L);
        testPrizeTemplate.setName("Test Template");
        testPrizeTemplate.setDescription("Test Template Description");
        testPrizeTemplate.setValidUntil(LocalDate.now().plusDays(30));
    }

    @Test
    void getPrizeByIdShouldReturnMappedPrize() {
        // Given
        Long prizeId = 1L;
        when(prizeRepository.findById(prizeId)).thenReturn(Optional.of(testPrize));

        // When
        Optional<PrizeRecord> result = prizePersistenceAdapter.getPrizeById(prizeId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testPrize.getId(), result.get().id());
        assertEquals(testPrize.getName(), result.get().name());
        verify(prizeRepository).findById(prizeId);
    }

    @Test
    void getAllPrizeTemplateRecordsShouldReturnAllTemplates() {
        // Given
        when(prizeTemplateRepository.findAll()).thenReturn(List.of(testPrizeTemplate));

        // When
        List<PrizeTemplateRecord> result = prizePersistenceAdapter.getAllPrizeTemplateRecords();

        // Then
        assertEquals(1, result.size());
        assertEquals(testPrizeTemplate.getId(), result.get(0).id());
        assertEquals(testPrizeTemplate.getName(), result.get(0).name());
        verify(prizeTemplateRepository).findAll();
    }

    @Test
    void getPrizeTemplateRecordsByNameShouldReturnMatchingTemplates() {
        // Given
        String namePattern = "Test";
        when(prizeTemplateRepository.findByNameContainingIgnoreCase(namePattern))
                .thenReturn(List.of(testPrizeTemplate));

        // When
        List<PrizeTemplateRecord> result = prizePersistenceAdapter.getPrizeTemplateRecordsByName(namePattern);

        // Then
        assertEquals(1, result.size());
        assertEquals(testPrizeTemplate.getId(), result.get(0).id());
        verify(prizeTemplateRepository).findByNameContainingIgnoreCase(namePattern);
    }

    @Test
    void getPrizeTemplateRecordByIdShouldReturnTemplate() {
        // Given
        Long templateId = 1L;
        when(prizeTemplateRepository.findById(templateId)).thenReturn(Optional.of(testPrizeTemplate));

        // When
        Optional<PrizeTemplateRecord> result = prizePersistenceAdapter.getPrizeTemplateRecordById(templateId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testPrizeTemplate.getId(), result.get().id());
        verify(prizeTemplateRepository).findById(templateId);
    }

    @Test
    void savePrizeShouldUpdateAndSavePrize() {
        // Given
        PrizeRecord prizeRecord = new PrizeRecord(
                1L,
                "Updated Prize",
                "Updated Description",
                "Template Text",
                null, // winner
                1L, // eventId
                "VOUCHER123",
                LocalDate.now().plusDays(30)
        );
        when(prizeRepository.findById(1L)).thenReturn(Optional.of(testPrize));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(prizeRepository.save(any(Prize.class))).thenReturn(testPrize);

        // When
        PrizeRecord result = prizePersistenceAdapter.savePrize(prizeRecord);

        // Then
        assertNotNull(result);
        verify(prizeRepository).findById(1L);
        verify(prizeRepository).save(any(Prize.class));
        assertEquals("Updated Prize", testPrize.getName());
        assertEquals("Updated Description", testPrize.getDescription());
    }

    @Test
    void awardPrizeShouldSetWinnerAndUpdatePrize() {
        // Given
        PrizeRecord prizeRecord = mapper.toPrizeRecord(testPrize);
        ParticipantRecord participantRecord = mapper.toParticipantRecord(testParticipant);
        
        when(prizeRepository.findById(prizeRecord.id())).thenReturn(Optional.of(testPrize));
        when(meetupPort.markParticipantAttendedAndEnteredRaffle(participantRecord.id()))
                .thenReturn(participantRecord);
        when(prizeRepository.save(any(Prize.class))).thenReturn(testPrize);

        // When
        PrizeRecord result = prizePersistenceAdapter.awardPrize(prizeRecord, participantRecord);

        // Then
        assertNotNull(result);
        verify(prizeRepository).findById(prizeRecord.id());
        verify(meetupPort).markParticipantAttendedAndEnteredRaffle(participantRecord.id());
        verify(prizeRepository).save(any(Prize.class));
        assertEquals(participantRecord.member().name(), testPrize.getWinnerName());
    }

    @Test
    void deletePrizeShouldRemovePrize() {
        // Given
        Long prizeId = 1L;
        when(prizeRepository.findById(prizeId)).thenReturn(Optional.of(testPrize));

        // When
        prizePersistenceAdapter.deletePrize(prizeId);

        // Then
        verify(prizeRepository).findById(prizeId);
        verify(prizeRepository).deleteById(prizeId);
    }

    @Test
    void deletePrizeWithWinnerShouldClearRelationshipFirst() {
        // Given
        Long prizeId = 1L;
        testPrize.setWinner(testParticipant);
        testParticipant.setWonPrize(testPrize);
        when(prizeRepository.findById(prizeId)).thenReturn(Optional.of(testPrize));
        when(prizeRepository.save(any(Prize.class))).thenReturn(testPrize);

        // When
        prizePersistenceAdapter.deletePrize(prizeId);

        // Then
        verify(prizeRepository).findById(prizeId);
        verify(prizeRepository).save(any(Prize.class)); // To clear the relationship
        verify(prizeRepository).deleteById(prizeId);
        assertNull(testPrize.getWinner());
        assertNull(testParticipant.getWonPrize());
    }

    @Test
    void savePrizeTemplateRecordShouldUpdateAndSaveTemplate() {
        // Given
        PrizeTemplateRecord templateRecord = new PrizeTemplateRecord(
                1L,
                "Updated Template",
                "Updated Description",
                "Template Text",
                "VOUCHER",
                LocalDate.now().plusDays(60)
        );
        when(prizeTemplateRepository.findById(1L)).thenReturn(Optional.of(testPrizeTemplate));
        when(prizeTemplateRepository.save(any(PrizeTemplate.class))).thenReturn(testPrizeTemplate);

        // When
        PrizeTemplateRecord result = prizePersistenceAdapter.savePrizeTemplateRecord(templateRecord);

        // Then
        assertNotNull(result);
        verify(prizeTemplateRepository).findById(1L);
        verify(prizeTemplateRepository).save(any(PrizeTemplate.class));
        assertEquals("Updated Template", testPrizeTemplate.getName());
    }
    
    @Test
    void duplicatePrizeShouldCreateNewPrizeWithoutWinner() {
        // Given
        Prize originalPrize = new Prize();
        originalPrize.setId(1L);
        originalPrize.setName("Original Prize");
        originalPrize.setDescription("Original Description");
        originalPrize.setTemplateText("Original Template");
        originalPrize.setVoucherCode("ORIGINAL123");
        originalPrize.setValidUntil(LocalDate.now().plusDays(30));
        originalPrize.setEvent(testEvent);
        originalPrize.setWinner(testParticipant); // Original has a winner
        
        PrizeRecord duplicateRecord = new PrizeRecord(
            null, // New ID
            "Original Prize (Copy)",
            "Original Description",
            "Original Template",
            null, // No winner for duplicate
            1L, // Same event
            "ORIGINAL123",
            LocalDate.now().plusDays(30)
        );
        
        Prize savedDuplicate = new Prize();
        savedDuplicate.setId(2L); // New ID assigned
        savedDuplicate.setName("Original Prize (Copy)");
        savedDuplicate.setDescription("Original Description");
        savedDuplicate.setTemplateText("Original Template");
        savedDuplicate.setVoucherCode("ORIGINAL123");
        savedDuplicate.setValidUntil(LocalDate.now().plusDays(30));
        savedDuplicate.setEvent(testEvent);
        savedDuplicate.setWinner(null); // No winner
        
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(prizeRepository.save(any(Prize.class))).thenReturn(savedDuplicate);
        
        // When
        PrizeRecord result = prizePersistenceAdapter.savePrize(duplicateRecord);
        
        // Then
        assertNotNull(result);
        assertEquals(2L, result.id());
        assertEquals("Original Prize (Copy)", result.name());
        assertNull(result.winner()); // Ensure no winner in duplicate
        assertEquals(1L, result.eventId());
        verify(prizeRepository).save(argThat(prize -> 
            prize.getWinner() == null && 
            "Original Prize (Copy)".equals(prize.getName())
        ));
    }
}