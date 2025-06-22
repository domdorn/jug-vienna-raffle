package com.dominikdorn.javavienna.portal.usecase.participant;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;

import java.util.List;
import java.util.Map;

public interface ImportParticipantsFromCsvUseCase {
    
    Result execute(Input input);
    
    record Input(
        EventRecord event,
        List<Map<String, String>> csvData,
        String idColumn,
        String nameColumn,
        String emailColumn,
        boolean skipDuplicates
    ) {}
    
    record Result(
        boolean success,
        int importedCount,
        String errorMessage
    ) {
        public static Result success(int importedCount) {
            return new Result(true, importedCount, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, 0, errorMessage);
        }
    }
}