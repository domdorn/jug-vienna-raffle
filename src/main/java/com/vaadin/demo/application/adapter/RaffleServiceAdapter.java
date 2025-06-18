package com.vaadin.demo.application.adapter;

import com.vaadin.demo.application.adapter.out.persistence.data.Event;
import com.vaadin.demo.application.adapter.out.persistence.data.Participant;
import com.vaadin.demo.application.adapter.out.persistence.data.Prize;
import com.vaadin.demo.application.adapter.out.persistence.data.PrizeTemplate;
import com.vaadin.demo.application.domain.model.*;
import com.vaadin.demo.application.application.port.out.MeetupPort;
import com.vaadin.demo.application.application.port.out.RafflePort;
import com.vaadin.demo.application.adapter.out.persistence.repository.EventRepository;
import com.vaadin.demo.application.adapter.out.persistence.repository.PrizeRepository;
import com.vaadin.demo.application.adapter.out.persistence.repository.PrizeTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Adapter implementation of the RafflePort interface
 * This service is responsible for all Raffle-related operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RaffleServiceAdapter implements RafflePort {

    private final EventRepository eventRepository;
    private final PrizeRepository prizeRepository;
    private final PrizeTemplateRepository prizeTemplateRepository;
    private final MeetupPort meetupPort;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    @Transactional(readOnly = true)
    public Optional<RaffleRecord> getRaffleById(Long id) {
        // TODO: Refactor to use Event instead of Raffle
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PrizeRecord> getPrizeById(Long id) {
        return prizeRepository.findById(id).map(Mapper::toPrizeRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RaffleRecord> getRaffleByMeetupEventId(String meetupEventId) {
        // TODO: Refactor to use Event instead of Raffle
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaffleRecord> getAllRaffles() {
        // TODO: Refactor to use Event instead of Raffle
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrizeRecord> getPrizesForRaffle(RaffleRecord raffle) {
        // TODO: Refactor to use Event instead of Raffle
        return List.of();
    }



    @Override
    @Transactional(readOnly = true)
    public List<PrizeTemplateRecord> getAllPrizeTemplateRecords() {
        return prizeTemplateRepository.findAll().stream()
            .map(Mapper::toPrizeTemplateRecord)
            .collect(Collectors.toList());
    }



    @Override
    @Transactional(readOnly = true)
    public List<PrizeTemplateRecord> getPrizeTemplateRecordsByName(String namePattern) {
        return prizeTemplateRepository.findByNameContainingIgnoreCase(namePattern).stream()
            .map(Mapper::toPrizeTemplateRecord)
            .collect(Collectors.toList());
    }



    @Override
    @Transactional(readOnly = true)
    public Optional<PrizeTemplateRecord> getPrizeTemplateRecordById(Long id) {
        return prizeTemplateRepository.findById(id)
            .map(Mapper::toPrizeTemplateRecord);
    }



    @Override
    @Transactional
    public PrizeRecord createPrizeFromTemplateRecord(Long templateId, RaffleRecord raffle, String voucherCode) {
        // TODO: Refactor to use Event instead of Raffle
        // Get the template
        PrizeTemplate template = prizeTemplateRepository.findById(templateId)
            .orElseThrow(() -> new IllegalArgumentException("Prize template not found: " + templateId));

        // Create a new prize from the template
        Prize prize = template.createPrize();
        if (voucherCode != null && !voucherCode.trim().isEmpty()) {
            prize.setVoucherCode(voucherCode);
        }

        // Save and return
        Prize savedPrize = prizeRepository.save(prize);
        return Mapper.toPrizeRecord(savedPrize);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParticipantRecord> getEligibleParticipants(RaffleRecord raffle) {
        if (raffle.event() == null) {
            return List.of();
        }

        return meetupPort.getRaffleEligibleParticipants(raffle.event());
    }

    @Override
    @Transactional
    public RaffleRecord createRaffle(EventRecord eventRecord) {
        // TODO: Refactor - Events now have built-in prize functionality
        // For now, just return an empty raffle record
        return new RaffleRecord(null, eventRecord, eventRecord.meetupId(), List.of());
    }

    @Override
    @Transactional
    public RaffleRecord saveRaffle(RaffleRecord raffleRecord) {
        // TODO: Refactor - Events now have built-in prize functionality
        return raffleRecord;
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

        // Set raffle if available
        if (prizeRecord.raffle() != null && prizeRecord.raffle().id() != null) {
            Raffle raffle = raffleRepository.findById(prizeRecord.raffle().id())
                .orElseThrow(() -> new IllegalArgumentException("Raffle not found: " + prizeRecord.raffle().id()));
            // TODO: Update to use Event instead of Raffle
            // prize.setRaffle(raffle);
        }

        // Winner is handled separately in awardPrize method

        Prize savedPrize = prizeRepository.save(prize);
        return Mapper.toPrizeRecord(savedPrize);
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
        return Mapper.toPrizeTemplateRecord(savedTemplate);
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
        return Mapper.toPrizeRecord(savedPrize);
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