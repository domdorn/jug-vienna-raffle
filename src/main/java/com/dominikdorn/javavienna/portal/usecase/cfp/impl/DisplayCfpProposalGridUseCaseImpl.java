package com.dominikdorn.javavienna.portal.usecase.cfp.impl;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.usecase.cfp.DisplayCfpProposalGridUseCase;

@Service
@Transactional(readOnly = true)
public class DisplayCfpProposalGridUseCaseImpl implements DisplayCfpProposalGridUseCase {

  private final Clock clock;

  public DisplayCfpProposalGridUseCaseImpl(Clock clock) {
    this.clock = clock;
  }

  @Override
  public Result execute(Input input) {
    // TODO: Implement actual data fetching
    // For now, return empty data to make it compile

    List<EventDateColumn> eventDates =
        Arrays.asList(
            new EventDateColumn(1L, LocalDate.now(clock).plusMonths(1), "TechHub Vienna", false),
            new EventDateColumn(2L, LocalDate.now(clock).plusMonths(2), "Impact Hub", false),
            new EventDateColumn(3L, LocalDate.now(clock).plusMonths(3), "WeXelerate", true));

    List<ProposalGridData> proposals = new ArrayList<>();

    return new Result(proposals, eventDates);
  }
}
