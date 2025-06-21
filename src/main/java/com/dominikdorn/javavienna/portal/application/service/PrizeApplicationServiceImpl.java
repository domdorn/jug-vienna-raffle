package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.port.in.PrizeApplicationService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Application service that uses the RafflePort
 * This service acts as a façade between the UI layer and the domain layer
 */
@Service
public class PrizeApplicationServiceImpl implements PrizeApplicationService {

    private final PrizePort prizePort;
    private final MeetupPort meetupPort;

    public PrizeApplicationServiceImpl(PrizePort prizePort, MeetupPort meetupPort) {
        this.prizePort = prizePort;
        this.meetupPort = meetupPort;
    }


    /**
     * Get a prize by ID
     */
    @Override
    public Optional<PrizeRecord> getPrizeById(Long id) {
        return prizePort.getPrizeById(id);
    }



    /**
     * Get prizes for an event by event ID
     */
    @Override
    public List<PrizeRecord> getPrizesForEvent(Long eventId) {
        return prizePort.getPrizesForEvent(eventId);
    }

    /**
     * Get all prize templates as PrizeTemplateRecord objects
     */
    @Override
    public List<PrizeTemplateRecord> getAllPrizeTemplateRecords() {
        return prizePort.getAllPrizeTemplateRecords();
    }


    /**
     * Create a new prize from a template for an event
     */
    @Override
    public PrizeRecord createPrizeFromTemplateForEvent(Long templateId, Long eventId,
        String voucherCode) {
        return prizePort.createPrizeFromTemplateForEvent(templateId, eventId, voucherCode);
    }


    /**
     * Save a prize form for an event
     * This converts the form data to a domain record and saves it
     */
    @Override
    public PrizeFormRecord savePrizeFormForEvent(PrizeFormRecord prizeForm, Long eventId) {
        PrizeRecord prizeRecord = prizeForm.toPrizeRecord(eventId);
        PrizeRecord savedPrize = prizePort.savePrize(prizeRecord);
        return PrizeFormRecord.fromPrizeRecord(savedPrize);
    }


    /**
     * Save a prize template record
     */
    @Override
    public PrizeTemplateRecord savePrizeTemplateRecord(PrizeTemplateRecord prizeTemplate) {
        return prizePort.savePrizeTemplateRecord(prizeTemplate);
    }

    /**
     * Award a prize to a participant
     */
    @Override
    public PrizeRecord awardPrize(PrizeRecord prize, ParticipantRecord participant) {
        return prizePort.awardPrize(prize, participant);
    }

    /**
     * Delete a prize
     */
    @Override
    public void deletePrize(Long prizeId) {
        prizePort.deletePrize(prizeId);
    }

    /**
     * Delete a prize template
     */
    @Override
    public void deletePrizeTemplate(Long templateId) {
        prizePort.deletePrizeTemplate(templateId);
    }
}