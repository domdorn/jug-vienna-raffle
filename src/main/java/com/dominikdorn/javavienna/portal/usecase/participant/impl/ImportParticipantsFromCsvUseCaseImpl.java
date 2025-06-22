package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.ImportParticipantsFromCsvUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ImportParticipantsFromCsvUseCaseImpl implements ImportParticipantsFromCsvUseCase {
    
    private final MeetupPort meetupPort;
    
    @Override
    public Result execute(Input input) {
        try {
            int importedCount = meetupPort.importParticipantsFromCsv(
                input.event(),
                input.csvData(),
                input.idColumn(),
                input.nameColumn(),
                input.emailColumn(),
                input.skipDuplicates()
            );
            return Result.success(importedCount);
        } catch (Exception e) {
            return Result.failure(e.getMessage());
        }
    }
}