package com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Prize;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.PrizeTemplate;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.EventRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.PrizeRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.PrizeTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Adapter implementation of the PrizePort interface
 * This service is responsible for all Prize-related operations
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PrizePersistenceAdapter implements PrizePort {

    private final EventRepository eventRepository;
    private final PrizeRepository prizeRepository;
    private final PrizeTemplateRepository prizeTemplateRepository;
    private final MeetupPort meetupPort;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");


    @Override
    @Transactional(readOnly = true)
    public Optional<PrizeRecord> getPrizeById(Long id) {
        return prizeRepository.findById(id).map(EntityToDomainMapper::toPrizeRecord);
    }



    @Override
    @Transactional(readOnly = true)
    public List<PrizeRecord> getPrizesForEvent(Long eventId) {
        if (eventId == null) {
            return List.of();
        }
        
        return prizeRepository.findByEventId(eventId).stream()
            .map(EntityToDomainMapper::toPrizeRecord)
            .collect(Collectors.toList());
    }



    @Override
    @Transactional(readOnly = true)
    public List<PrizeTemplateRecord> getAllPrizeTemplateRecords() {
        return prizeTemplateRepository.findAll().stream()
            .map(EntityToDomainMapper::toPrizeTemplateRecord)
            .collect(Collectors.toList());
    }



    @Override
    @Transactional(readOnly = true)
    public List<PrizeTemplateRecord> getPrizeTemplateRecordsByName(String namePattern) {
        return prizeTemplateRepository.findByNameContainingIgnoreCase(namePattern).stream()
            .map(EntityToDomainMapper::toPrizeTemplateRecord)
            .collect(Collectors.toList());
    }



    @Override
    @Transactional(readOnly = true)
    public Optional<PrizeTemplateRecord> getPrizeTemplateRecordById(Long id) {
        return prizeTemplateRepository.findById(id)
            .map(EntityToDomainMapper::toPrizeTemplateRecord);
    }



    @Override
    @Transactional
    public PrizeRecord createPrizeFromTemplateForEvent(Long templateId, Long eventId, String voucherCode) {
        // Get the template
        PrizeTemplate template = prizeTemplateRepository.findById(templateId)
            .orElseThrow(() -> new IllegalArgumentException("Prize template not found: " + templateId));

        // Get the event
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        // Create a new prize from the template
        Prize prize = template.createPrize();
        prize.setEvent(event);
        if (voucherCode != null && !voucherCode.trim().isEmpty()) {
            prize.setVoucherCode(voucherCode);
        }

        // Save and return
        Prize savedPrize = prizeRepository.save(prize);
        return EntityToDomainMapper.toPrizeRecord(savedPrize);
    }


    @Override
    @Transactional
    public PrizeRecord savePrize(PrizeRecord prizeRecord) {
        // Find existing prize or create a new one
        Prize prize = prizeRecord.id() != null
            ? prizeRepository.findById(prizeRecord.id())
                .orElseThrow(() -> new IllegalArgumentException("Prize not found: " + prizeRecord.id()))
            : new Prize();

        // Update fields
        prize.setName(prizeRecord.name());
        prize.setDescription(prizeRecord.description());
        prize.setTemplateText(prizeRecord.templateText());
        prize.setVoucherCode(prizeRecord.voucherCode());
        prize.setValidUntil(prizeRecord.validUntil());

        // Set the event from the eventId
        if (prizeRecord.eventId() != null) {
            // Find the event entity
            Event event = eventRepository.findById(prizeRecord.eventId())
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + prizeRecord.eventId()));
            prize.setEvent(event);
        } else {
            // This is a critical error - prizes must be associated with an event
            throw new IllegalArgumentException("Prize must be associated with an event");
        }

        // Winner is handled separately in awardPrize method

        Prize savedPrize = prizeRepository.save(prize);
        return EntityToDomainMapper.toPrizeRecord(savedPrize);
    }

     @Override
    @Transactional
    public PrizeTemplateRecord savePrizeTemplateRecord(PrizeTemplateRecord prizeTemplateRecord) {
        // Find existing template or create a new one
        PrizeTemplate template = prizeTemplateRecord.id() != null
            ? prizeTemplateRepository.findById(prizeTemplateRecord.id())
                .orElseThrow(() -> new IllegalArgumentException("Prize template not found: " + prizeTemplateRecord.id()))
            : new PrizeTemplate();

        // Update fields
        template.setName(prizeTemplateRecord.name());
        template.setDescription(prizeTemplateRecord.description());
        template.setTemplateText(prizeTemplateRecord.templateText());
        template.setVoucherCode(prizeTemplateRecord.voucherCode());
        template.setValidUntil(prizeTemplateRecord.validUntil());

        PrizeTemplate savedTemplate = prizeTemplateRepository.save(template);
        return EntityToDomainMapper.toPrizeTemplateRecord(savedTemplate);
    }

    @Override
    @Transactional
    public PrizeRecord awardPrize(PrizeRecord prizeRecord, ParticipantRecord participantRecord) {
        // Find the actual entities
        Prize prize = prizeRepository.findById(prizeRecord.id())
            .orElseThrow(() -> new IllegalArgumentException("Prize not found: " + prizeRecord.id()));

        // Get participant by ID
        ParticipantRecord updatedParticipant = meetupPort.markParticipantAttendedAndEnteredRaffle(participantRecord.id());

        // The MeetupPort has already updated the participant in the database
        // Now we just need to get a reference to it
        Participant participant = new Participant();
        participant.setId(updatedParticipant.id());

        // Set the winner
        prize.setWinner(participant);
        prize.setWinnerName(updatedParticipant.member() != null ? updatedParticipant.member().name() : null);

        // Update the template text with winner name if applicable
        if (prize.getTemplateText() != null) {
            // TODO: Get raffle date from Event
            String raffleDate = "";

            String processedText = prize.processTemplateText(
                raffleDate,
                updatedParticipant.member() != null ? updatedParticipant.member().name() : null,
                prize.getVoucherCode()
            );
            prize.setTemplateText(processedText);
        }

        Prize savedPrize = prizeRepository.save(prize);
        return EntityToDomainMapper.toPrizeRecord(savedPrize);
    }

    @Override
    @Transactional
    public void deletePrize(Long prizeId) {
        // Find the prize first to handle relationships properly
        Prize prize = prizeRepository.findById(prizeId)
            .orElseThrow(() -> new IllegalArgumentException("Prize not found: " + prizeId));
        
        // If there's a winner, clear the relationship first
        if (prize.getWinner() != null) {
            Participant winner = prize.getWinner();
            // Clear the bidirectional relationship
            prize.setWinner(null);
            winner.setWonPrize(null);
            // Save the prize first to clear the foreign key
            prizeRepository.save(prize);
        }
        
        // Now we can safely delete the prize
        prizeRepository.deleteById(prizeId);
    }

    @Override
    @Transactional
    public void deletePrizeTemplate(Long templateId) {
        // Check if it's a Prize in template mode or a PrizeTemplate
        if (prizeRepository.existsById(templateId)) {
            prizeRepository.deleteById(templateId);
        } else if (prizeTemplateRepository.existsById(templateId)) {
            prizeTemplateRepository.deleteById(templateId);
        } else {
            throw new IllegalArgumentException("Prize template not found: " + templateId);
        }
    }
}