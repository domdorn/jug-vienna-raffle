package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.ImportParticipantsFromCsvUseCase;

@Service
@Transactional
public class ImportParticipantsFromCsvUseCaseImpl implements ImportParticipantsFromCsvUseCase {

  private final MeetupPort meetupPort;

  public ImportParticipantsFromCsvUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public Result execute(Input input) {
    try {
      int importedCount =
          meetupPort.importParticipantsFromCsv(
              input.event(),
              input.csvData(),
              input.idColumn(),
              input.nameColumn(),
              input.emailColumn(),
              input.skipDuplicates());
      return Result.success(importedCount);
    } catch (Exception e) {
      return Result.failure(e.getMessage());
    }
  }
}
