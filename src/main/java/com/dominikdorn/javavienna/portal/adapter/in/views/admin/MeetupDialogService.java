package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.MeetupImportDialog;
import com.dominikdorn.javavienna.portal.port.in.MeetupAPIService;
import com.dominikdorn.javavienna.portal.usecase.participant.GetEventByMeetupIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.participant.ImportEventUseCase;
import org.springframework.stereotype.Service;

/**
 * Service dedicated to creating Meetup-related dialogs.
 * This modular approach is better for GraalVM as it:
 * - Reduces the number of dependencies per service
 * - Makes it easier to configure reflection hints if needed
 * - Allows for better dead code elimination
 */
@Service
public class MeetupDialogService {
    
    private final MeetupAPIService meetupAPIService;
    private final GetEventByMeetupIdUseCase getEventByMeetupIdUseCase;
    private final ImportEventUseCase importEventUseCase;
    
    public MeetupDialogService(
            MeetupAPIService meetupAPIService,
            GetEventByMeetupIdUseCase getEventByMeetupIdUseCase,
            ImportEventUseCase importEventUseCase) {
        this.meetupAPIService = meetupAPIService;
        this.getEventByMeetupIdUseCase = getEventByMeetupIdUseCase;
        this.importEventUseCase = importEventUseCase;
    }
    
    public MeetupImportDialog createImportDialog(Runnable onImportComplete) {
        // Direct instantiation - no reflection
        return new MeetupImportDialog(
            meetupAPIService,
            getEventByMeetupIdUseCase,
            importEventUseCase,
            onImportComplete
        );
    }
}