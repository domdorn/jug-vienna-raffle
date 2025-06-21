package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.DisplayPrizeListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.dto.PrizeListAdminViewData;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.dto.PrizeListAdminViewData.PrizeAdminItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplayPrizeListUseCaseImpl implements DisplayPrizeListUseCase {
    
    private final PrizePort prizePort;
    private final EventDraftPort eventDraftPort;
    
    @Override
    public PrizeListAdminViewData execute(Input input) {
        // Validate input
        if (input.eventId() == null) {
            return new PrizeListAdminViewData(
                null,
                "No event specified",
                List.of(),
                0,
                0,
                0
            );
        }
        
        // Get event information
        Optional<EventDraftRecord> eventOpt = eventDraftPort.findById(input.eventId());
        String eventTitle = eventOpt.map(EventDraftRecord::title).orElse("Unknown Event");
        
        // Get prizes for the event
        List<PrizeRecord> prizes = prizePort.getPrizesForEvent(input.eventId());
        
        // Transform to view data
        List<PrizeAdminItem> prizeItems = prizes.stream()
            .map(this::toPrizeAdminItem)
            .toList();
        
        // Calculate statistics
        int totalPrizes = prizeItems.size();
        int wonPrizes = (int) prizeItems.stream().filter(PrizeAdminItem::isWon).count();
        int availablePrizes = totalPrizes - wonPrizes;
        
        return new PrizeListAdminViewData(
            input.eventId(),
            eventTitle,
            prizeItems,
            totalPrizes,
            availablePrizes,
            wonPrizes
        );
    }
    
    private PrizeAdminItem toPrizeAdminItem(PrizeRecord prize) {
        return new PrizeAdminItem(
            prize.id(),
            prize.name(),
            prize.description(),
            prize.voucherCode(),
            prize.validUntil(),
            prize.winner(),
            prize.eventId()
        );
    }
}