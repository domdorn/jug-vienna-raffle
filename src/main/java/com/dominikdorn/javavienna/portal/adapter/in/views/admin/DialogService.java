package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.PrizeFormDialog;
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
import com.vaadin.flow.component.dialog.Dialog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

/**
 * Service for creating dialogs with Spring-managed dependencies.
 * This centralizes dialog creation and allows views to only inject this single service
 * instead of all the use cases needed by dialogs.
 * 
 * This implementation is optimized for GraalVM native image compilation by:
 * - Avoiding runtime reflection (no ApplicationContext.getBean)
 * - Using constructor injection for all dependencies
 * - Creating dialogs with direct constructor calls
 */
@Component
public class DialogService {
    
    // Dependencies for TalkDialog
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
    
    @Autowired
    public DialogService(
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
    
    /**
     * Creates a TalkDialog with all necessary dependencies injected.
     * GraalVM-friendly: Uses direct constructor call instead of reflection.
     */
    public TalkDialog createTalkDialog(TalkRecord talk, String eventDescription, Consumer<TalkRecord> saveHandler) {
        // Direct constructor call - no reflection needed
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
    
    /**
     * Creates a SpeakerDialog with all necessary dependencies injected.
     * GraalVM-friendly: Uses direct constructor call instead of reflection.
     */
    public SpeakerDialog createSpeakerDialog(SpeakerRecord speaker, Consumer<SpeakerDialog.SpeakerWithCompanies> saveHandler) {
        // Direct constructor call - no reflection needed
        return new SpeakerDialog(
            speaker,
            saveHandler,
            checkSpeakerNameExistsUseCase,
            getCompaniesForSpeakerUseCase,
            getAllCompaniesUseCase,
            getCompanyByIdUseCase,
            displaySpeakerBadgeListUseCase,
            getBadgesForSpeakerUseCase,
            imageServicePort
        );
    }
    
    // Add more dialog creation methods as needed
}