package com.dominikdorn.javavienna.portal.usecase.cfp.impl;

import com.dominikdorn.javavienna.portal.usecase.cfp.DisplayCfpProposalGridUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplayCfpProposalGridUseCaseImpl implements DisplayCfpProposalGridUseCase {
    
    @Override
    public Result execute(Input input) {
        // TODO: Implement actual data fetching
        // For now, return empty data to make it compile
        
        List<EventDateColumn> eventDates = Arrays.asList(
            new EventDateColumn(1L, LocalDate.now().plusMonths(1), "TechHub Vienna", false),
            new EventDateColumn(2L, LocalDate.now().plusMonths(2), "Impact Hub", false),
            new EventDateColumn(3L, LocalDate.now().plusMonths(3), "WeXelerate", true)
        );
        
        List<ProposalGridData> proposals = new ArrayList<>();
        
        return new Result(proposals, eventDates);
    }
}