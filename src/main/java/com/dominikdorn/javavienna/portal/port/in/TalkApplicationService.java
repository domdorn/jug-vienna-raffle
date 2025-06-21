package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;

import java.util.List;

/**
 * Application service for managing talks.
 * This service handles all operations related to talks in the admin interface.
 */
public interface TalkApplicationService {

    /**
     * Get talks by speaker ID
     * Still used by CompaniesView and CompanyDetailDialog
     */
    List<TalkRecord> getTalksBySpeakerId(Long speakerId);

    /**
     * Get the event ID for a talk
     * Still used by CompanyDetailDialog
     */
    Long getEventIdForTalk(Long talkId);
}