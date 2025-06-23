package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.usecase.speaker.CheckSpeakerNameExistsUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.SaveSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetAllActiveSpeakersUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.UpdateSpeakerBadgesUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakersByIdsUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.company.ManageSpeakerCompanyUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompaniesForSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetAllCompaniesUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.DisplaySpeakerBadgeListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.GetBadgesForSpeakerUseCase;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

/**
 * Service dedicated to creating TalkDialog instances.
 * This modular approach is better for GraalVM as it:
 * - Reduces the number of dependencies per service
 * - Makes it easier to configure reflection hints if needed
 * - Allows for better dead code elimination
 */
@Component
public class TalkDialogService {
    
    private final CheckSpeakerNameExistsUseCase checkSpeakerNameExistsUseCase;
    private final SaveSpeakerUseCase saveSpeakerUseCase;
    private final GetAllActiveSpeakersUseCase getAllActiveSpeakersUseCase;
    private final UpdateSpeakerBadgesUseCase updateSpeakerBadgesUseCase;
    private final GetSpeakersByIdsUseCase getSpeakersByIdsUseCase;
    private final ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase;
    private final GetCompaniesForSpeakerUseCase getCompaniesForSpeakerUseCase;
    private final GetAllCompaniesUseCase getAllCompaniesUseCase;
    private final GetCompanyByIdUseCase getCompanyByIdUseCase;
    private final DisplaySpeakerBadgeListUseCase displaySpeakerBadgeListUseCase;
    private final GetBadgesForSpeakerUseCase getBadgesForSpeakerUseCase;
    private final ImageServicePort imageServicePort;
    
    public TalkDialogService(
            CheckSpeakerNameExistsUseCase checkSpeakerNameExistsUseCase,
            SaveSpeakerUseCase saveSpeakerUseCase,
            GetAllActiveSpeakersUseCase getAllActiveSpeakersUseCase,
            UpdateSpeakerBadgesUseCase updateSpeakerBadgesUseCase,
            GetSpeakersByIdsUseCase getSpeakersByIdsUseCase,
            ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase,
            GetCompaniesForSpeakerUseCase getCompaniesForSpeakerUseCase,
            GetAllCompaniesUseCase getAllCompaniesUseCase,
            GetCompanyByIdUseCase getCompanyByIdUseCase,
            DisplaySpeakerBadgeListUseCase displaySpeakerBadgeListUseCase,
            GetBadgesForSpeakerUseCase getBadgesForSpeakerUseCase,
            ImageServicePort imageServicePort) {
        
        this.checkSpeakerNameExistsUseCase = checkSpeakerNameExistsUseCase;
        this.saveSpeakerUseCase = saveSpeakerUseCase;
        this.getAllActiveSpeakersUseCase = getAllActiveSpeakersUseCase;
        this.updateSpeakerBadgesUseCase = updateSpeakerBadgesUseCase;
        this.getSpeakersByIdsUseCase = getSpeakersByIdsUseCase;
        this.manageSpeakerCompanyUseCase = manageSpeakerCompanyUseCase;
        this.getCompaniesForSpeakerUseCase = getCompaniesForSpeakerUseCase;
        this.getAllCompaniesUseCase = getAllCompaniesUseCase;
        this.getCompanyByIdUseCase = getCompanyByIdUseCase;
        this.displaySpeakerBadgeListUseCase = displaySpeakerBadgeListUseCase;
        this.getBadgesForSpeakerUseCase = getBadgesForSpeakerUseCase;
        this.imageServicePort = imageServicePort;
    }
    
    public TalkDialog createDialog(TalkRecord talk, String eventDescription, Consumer<TalkRecord> saveHandler) {
        // Direct instantiation - no reflection
        return new TalkDialog(
            talk,
            eventDescription,
            checkSpeakerNameExistsUseCase,
            saveSpeakerUseCase,
            getAllActiveSpeakersUseCase,
            updateSpeakerBadgesUseCase,
            getSpeakersByIdsUseCase,
            manageSpeakerCompanyUseCase,
            getCompaniesForSpeakerUseCase,
            getAllCompaniesUseCase,
            getCompanyByIdUseCase,
            displaySpeakerBadgeListUseCase,
            getBadgesForSpeakerUseCase,
            imageServicePort,
            saveHandler
        );
    }
}