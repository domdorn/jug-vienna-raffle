package com.dominikdorn.javavienna.portal.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter.RafflePersistenceAdapter;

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
class RafflePersistenceAdapterTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private PrizeRepository prizeRepository;

    @Mock
    private PrizeTemplateRepository prizeTemplateRepository;

    @Mock
    private MeetupPort meetupPort;

    private RafflePersistenceAdapter rafflePersistenceAdapter;

    private Event testEvent;
    private Prize testPrize;
    private PrizeTemplate testPrizeTemplate;
    private Member testMember;
    private Participant testParticipant;

    @BeforeEach
    void setUp() {
        rafflePersistenceAdapter = new RafflePersistenceAdapter(
                eventRepository,
                prizeRepository,
                prizeTemplateRepository,
                meetupPort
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
        Optional<PrizeRecord> result = rafflePersistenceAdapter.getPrizeById(prizeId);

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
        List<PrizeTemplateRecord> result = rafflePersistenceAdapter.getAllPrizeTemplateRecords();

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
        List<PrizeTemplateRecord> result = rafflePersistenceAdapter.getPrizeTemplateRecordsByName(namePattern);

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
        Optional<PrizeTemplateRecord> result = rafflePersistenceAdapter.getPrizeTemplateRecordById(templateId);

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
                null, // raffle (no longer used)
                "VOUCHER123",
                LocalDate.now().plusDays(30)
        );
        when(prizeRepository.findById(1L)).thenReturn(Optional.of(testPrize));
        when(prizeRepository.save(any(Prize.class))).thenReturn(testPrize);

        // When
        PrizeRecord result = rafflePersistenceAdapter.savePrize(prizeRecord);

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
        PrizeRecord prizeRecord = EntityToDomainMapper.toPrizeRecord(testPrize);
        ParticipantRecord participantRecord = EntityToDomainMapper.toParticipantRecord(testParticipant);
        
        when(prizeRepository.findById(prizeRecord.id())).thenReturn(Optional.of(testPrize));
        when(meetupPort.markParticipantAttendedAndEnteredRaffle(participantRecord.id()))
                .thenReturn(participantRecord);
        when(prizeRepository.save(any(Prize.class))).thenReturn(testPrize);

        // When
        PrizeRecord result = rafflePersistenceAdapter.awardPrize(prizeRecord, participantRecord);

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
        rafflePersistenceAdapter.deletePrize(prizeId);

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
        rafflePersistenceAdapter.deletePrize(prizeId);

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
        PrizeTemplateRecord result = rafflePersistenceAdapter.savePrizeTemplateRecord(templateRecord);

        // Then
        assertNotNull(result);
        verify(prizeTemplateRepository).findById(1L);
        verify(prizeTemplateRepository).save(any(PrizeTemplate.class));
        assertEquals("Updated Template", testPrizeTemplate.getName());
    }
}