package com.dominikdorn.javavienna.portal.usecase.admin.company;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

import java.time.LocalDate;

/**
 * Use case for managing speaker-company relationships.
 * Handles adding, updating, and removing speakers from companies.
 */
public interface ManageSpeakerCompanyUseCase extends UseCase<ManageSpeakerCompanyUseCase.Input, ManageSpeakerCompanyUseCase.Result> {
    
    record Input(
        Action action,
        Long speakerCompanyId, // For update/delete operations
        Long speakerId,        // For add operations
        Long companyId,        // For add operations
        String jobTitle,
        LocalDate startDate,
        LocalDate endDate
    ) {
        public static Input add(Long speakerId, Long companyId, String jobTitle, LocalDate startDate, LocalDate endDate) {
            return new Input(Action.ADD, null, speakerId, companyId, jobTitle, startDate, endDate);
        }
        
        public static Input update(Long speakerCompanyId, String jobTitle, LocalDate startDate, LocalDate endDate) {
            return new Input(Action.UPDATE, speakerCompanyId, null, null, jobTitle, startDate, endDate);
        }
        
        public static Input remove(Long speakerCompanyId) {
            return new Input(Action.REMOVE, speakerCompanyId, null, null, null, null, null);
        }
    }
    
    enum Action {
        ADD,
        UPDATE,
        REMOVE
    }
    
    record Result(
        boolean success,
        SpeakerCompanyRecord speakerCompany,
        String errorMessage
    ) {
        public static Result createSuccess(SpeakerCompanyRecord speakerCompany) {
            return new Result(true, speakerCompany, null);
        }
        
        public static Result createSuccess() {
            return new Result(true, null, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}