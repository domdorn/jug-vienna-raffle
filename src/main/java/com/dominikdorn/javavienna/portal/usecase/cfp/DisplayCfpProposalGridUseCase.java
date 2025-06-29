package com.dominikdorn.javavienna.portal.usecase.cfp;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface DisplayCfpProposalGridUseCase {
    Result execute(Input input);
    
    record Input(
        String searchTerm,
        String statusFilter
    ) {}
    
    record Result(
        List<ProposalGridData> proposals,
        List<EventDateColumn> eventDates
    ) {}
    
    record ProposalGridData(
        Long proposalId,
        String talkTitle,
        String speakerName,
        String companyName,
        String status,
        Integer durationMinutes,
        Integer notificationDays,
        Map<Long, Boolean> availability,  // eventDateId -> isAvailable
        Set<Long> scheduledDateIds        // IDs of dates where this talk is scheduled
    ) {}
    
    record EventDateColumn(
        Long id,
        LocalDate date,
        String venueName,
        boolean isConfirmed
    ) {}
}