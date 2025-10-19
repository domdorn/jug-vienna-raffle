package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.ParticipantListComponent;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.PrizeListComponent;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.company.ManageSpeakerCompanyUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.speaker.CheckSpeakerNameExistsUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.speaker.SaveSpeakerUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetAllActiveSpeakersUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.speaker.UpdateSpeakerBadgesUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakersByIdsUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompaniesForSpeakerUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.company.GetAllCompaniesUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyByIdUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.participant.SyncEventMembersUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.participant.GetEventByMeetupIdUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.participant.GetParticipantsForEventUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.participant.ImportParticipantsFromCsvUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.DisplaySpeakerBadgeListUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.GetBadgesForSpeakerUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DisplayTalkListUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.CreateTalkUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.UpdateTalkUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DeleteTalkUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.ReorderTalksUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.DisplayPrizeListUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.CreatePrizeUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.UpdatePrizeUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.DeletePrizeUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.SavePrizeFormUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.CreatePrizeFromTemplateUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.GetAllPrizeTemplatesUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.event.GetEventDraftByIdUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.event.SaveEventDraftUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.event.GetEventParticipantsUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.event.GenerateEventDescriptionUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.Component;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.button.Button;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.button.ButtonVariant;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.RouterLink;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.combobox.ComboBox;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.H2;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.H3;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.Hr;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.Span;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.icon.Icon;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.notification.Notification;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.tabs.Tab;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.tabs.Tabs;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.textfield.IntegerField;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.textfield.TextArea;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.textfield.TextField;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.data.binder.Binder;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.data.binder.ValidationException;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.*;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;

import java.time.Duration;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.time.LocalDateTime;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.time.OffsetDateTime;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.time.ZoneId;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.time.ZoneOffset;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.time.ZonedDateTime;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.HashMap;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.List;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.Map;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.Optional;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.stream.Collectors;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;

@Route(value = "admin/events/detail", layout = MainLayout.class)
@PageTitle("Event Details")
@RolesAllowed(Roles.ADMIN)
public class EventDetailView extends VerticalLayout implements HasUrlParameter<String>, BeforeEnterObserver {

    private static final String TAB_BASIC = "basic";
    private static final String TAB_TALKS = "talks";
    private static final String TAB_SETTINGS = "settings";
    private static final String TAB_PRIZES = "prizes";
    private static final String TAB_PARTICIPANTS = "participants";

    private final GetEventDraftByIdUseCase getEventDraftByIdUseCase;
    private final SaveEventDraftUseCase saveEventDraftUseCase;
    private final GetEventParticipantsUseCase getEventParticipantsUseCase;
    private final GenerateEventDescriptionUseCase generateEventDescriptionUseCase;
    private final DisplaySpeakerBadgeListUseCase displaySpeakerBadgeListUseCase;
    private final GetBadgesForSpeakerUseCase getBadgesForSpeakerUseCase;
    private final CheckSpeakerNameExistsUseCase checkSpeakerNameExistsUseCase;
    private final SaveSpeakerUseCase saveSpeakerUseCase;
    private final GetAllActiveSpeakersUseCase getAllActiveSpeakersUseCase;
    private final UpdateSpeakerBadgesUseCase updateSpeakerBadgesUseCase;
    private final GetSpeakersByIdsUseCase getSpeakersByIdsUseCase;
    private final ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase;
    private final GetCompaniesForSpeakerUseCase getCompaniesForSpeakerUseCase;
    private final GetAllCompaniesUseCase getAllCompaniesUseCase;
    private final GetCompanyByIdUseCase getCompanyByIdUseCase;
    private final SyncEventMembersUseCase syncEventMembersUseCase;
    private final GetEventByMeetupIdUseCase getEventByMeetupIdUseCase;
    private final GetParticipantsForEventUseCase getParticipantsForEventUseCase;
    private final ImportParticipantsFromCsvUseCase importParticipantsFromCsvUseCase;
    private final DisplayTalkListUseCase displayTalkListUseCase;
    private final CreateTalkUseCase createTalkUseCase;
    private final UpdateTalkUseCase updateTalkUseCase;
    private final DeleteTalkUseCase deleteTalkUseCase;
    private final ReorderTalksUseCase reorderTalksUseCase;
    private final DisplayPrizeListUseCase displayPrizeListUseCase;
    private final CreatePrizeUseCase createPrizeUseCase;
    private final UpdatePrizeUseCase updatePrizeUseCase;
    private final DeletePrizeUseCase deletePrizeUseCase;
    private final SavePrizeFormUseCase savePrizeFormUseCase;
    private final CreatePrizeFromTemplateUseCase createPrizeFromTemplateUseCase;
    private final GetAllPrizeTemplatesUseCase getAllPrizeTemplatesUseCase;
    private final ImageServicePort imageServicePort;

    private Long eventId;
    private EventDraftRecord currentEvent;
    
    // Form components
    private final Binder<EventFormBean> binder = new Binder<>(EventFormBean.class);
    
    // Basic info fields
    private final TextField titleField = new TextField("Event Title");
    private final com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.MarkdownEditor descriptionField = 
        new com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.MarkdownEditor("Description");
    private final DateTimePicker startDateTimeField = new DateTimePicker("Start Date & Time");
    private final DateTimePicker endDateTimeField = new DateTimePicker("End Date & Time");
    private final TextField durationField = new TextField("Duration");
    private final ComboBox<String> venueTypeField = new ComboBox<>("Venue Type");
    private final TextField howToFindUsField = new TextField("How to Find Us / Online Link");
    
    // Settings fields
    private final Checkbox selfRsvpField = new Checkbox("Auto-RSVP organizer");
    private final TextField questionField = new TextField("RSVP Question");
    private final IntegerField guestLimitField = new IntegerField("Guest Limit");
    private final Checkbox allowGuestsField = new Checkbox("Allow guests");
    
    // Fee fields
    private final Checkbox isPaidEventField = new Checkbox("This is a paid event");
    private final TextField feeAmountField = new TextField("Fee Amount");
    private final TextField feeCurrencyField = new TextField("Currency");
    private final TextField feeDescriptionField = new TextField("Fee Description");
    
    // Status
    private final ComboBox<EventDraftRecord.EventDraftStatus> statusField = new ComboBox<>("Status");
    
    // Components
    private final Tabs tabs = new Tabs();
    private final VerticalLayout contentLayout = new VerticalLayout();
    private VerticalLayout headerContainer;
    private TalkListComponent talkListComponent;
    
    // Tabs
    private Tab basicTab;
    private Tab talksTab;
    private Tab settingsTab;
    private Tab prizesTab;
    private Tab participantsTab;

    public EventDetailView(
            GetEventDraftByIdUseCase getEventDraftByIdUseCase,
            SaveEventDraftUseCase saveEventDraftUseCase,
            GetEventParticipantsUseCase getEventParticipantsUseCase,
            GenerateEventDescriptionUseCase generateEventDescriptionUseCase,
            DisplaySpeakerBadgeListUseCase displaySpeakerBadgeListUseCase,
            GetBadgesForSpeakerUseCase getBadgesForSpeakerUseCase,
            CheckSpeakerNameExistsUseCase checkSpeakerNameExistsUseCase,
            SaveSpeakerUseCase saveSpeakerUseCase,
            GetAllActiveSpeakersUseCase getAllActiveSpeakersUseCase,
            UpdateSpeakerBadgesUseCase updateSpeakerBadgesUseCase,
            GetSpeakersByIdsUseCase getSpeakersByIdsUseCase,
            ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase,
            GetCompaniesForSpeakerUseCase getCompaniesForSpeakerUseCase,
            GetAllCompaniesUseCase getAllCompaniesUseCase,
            GetCompanyByIdUseCase getCompanyByIdUseCase,
            SyncEventMembersUseCase syncEventMembersUseCase,
            GetEventByMeetupIdUseCase getEventByMeetupIdUseCase,
            GetParticipantsForEventUseCase getParticipantsForEventUseCase,
            ImportParticipantsFromCsvUseCase importParticipantsFromCsvUseCase,
            DisplayTalkListUseCase displayTalkListUseCase,
            CreateTalkUseCase createTalkUseCase,
            UpdateTalkUseCase updateTalkUseCase,
            DeleteTalkUseCase deleteTalkUseCase,
            ReorderTalksUseCase reorderTalksUseCase,
            DisplayPrizeListUseCase displayPrizeListUseCase,
            CreatePrizeUseCase createPrizeUseCase,
            UpdatePrizeUseCase updatePrizeUseCase,
            DeletePrizeUseCase deletePrizeUseCase,
            SavePrizeFormUseCase savePrizeFormUseCase,
            CreatePrizeFromTemplateUseCase createPrizeFromTemplateUseCase,
            GetAllPrizeTemplatesUseCase getAllPrizeTemplatesUseCase,
            ImageServicePort imageServicePort) {
        
        this.getEventDraftByIdUseCase = getEventDraftByIdUseCase;
        this.saveEventDraftUseCase = saveEventDraftUseCase;
        this.getEventParticipantsUseCase = getEventParticipantsUseCase;
        this.generateEventDescriptionUseCase = generateEventDescriptionUseCase;
        this.displaySpeakerBadgeListUseCase = displaySpeakerBadgeListUseCase;
        this.getBadgesForSpeakerUseCase = getBadgesForSpeakerUseCase;
        this.checkSpeakerNameExistsUseCase = checkSpeakerNameExistsUseCase;
        this.saveSpeakerUseCase = saveSpeakerUseCase;
        this.getAllActiveSpeakersUseCase = getAllActiveSpeakersUseCase;
        this.updateSpeakerBadgesUseCase = updateSpeakerBadgesUseCase;
        this.getSpeakersByIdsUseCase = getSpeakersByIdsUseCase;
        this.manageSpeakerCompanyUseCase = manageSpeakerCompanyUseCase;
        this.getCompaniesForSpeakerUseCase = getCompaniesForSpeakerUseCase;
        this.getAllCompaniesUseCase = getAllCompaniesUseCase;
        this.getCompanyByIdUseCase = getCompanyByIdUseCase;
        this.syncEventMembersUseCase = syncEventMembersUseCase;
        this.getEventByMeetupIdUseCase = getEventByMeetupIdUseCase;
        this.getParticipantsForEventUseCase = getParticipantsForEventUseCase;
        this.importParticipantsFromCsvUseCase = importParticipantsFromCsvUseCase;
        this.displayTalkListUseCase = displayTalkListUseCase;
        this.createTalkUseCase = createTalkUseCase;
        this.updateTalkUseCase = updateTalkUseCase;
        this.deleteTalkUseCase = deleteTalkUseCase;
        this.reorderTalksUseCase = reorderTalksUseCase;
        this.displayPrizeListUseCase = displayPrizeListUseCase;
        this.createPrizeUseCase = createPrizeUseCase;
        this.updatePrizeUseCase = updatePrizeUseCase;
        this.deletePrizeUseCase = deletePrizeUseCase;
        this.savePrizeFormUseCase = savePrizeFormUseCase;
        this.createPrizeFromTemplateUseCase = createPrizeFromTemplateUseCase;
        this.getAllPrizeTemplatesUseCase = getAllPrizeTemplatesUseCase;
        this.imageServicePort = imageServicePort;

        setSizeFull();
        setSpacing(false);
        setPadding(false);
        
        // Create a placeholder for the header that will be updated later
        headerContainer = new VerticalLayout();
        headerContainer.setPadding(false);
        headerContainer.setSpacing(false);
        headerContainer.setWidthFull();
        
        setupTabs();
        
        // Add components in the correct order: header first, then tabs and content
        add(headerContainer, tabs, contentLayout);
        
        contentLayout.setSizeFull();
        contentLayout.setPadding(true);
        
        setupFormFields();
        bindFormFields();
        setupDateTimeListeners();
    }
    
    private HorizontalLayout createBreadcrumb() {
        HorizontalLayout breadcrumb = new HorizontalLayout();
        breadcrumb.addClassName("breadcrumb");
        breadcrumb.getStyle().set("padding", "var(--lumo-space-s) var(--lumo-space-m)");
        breadcrumb.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        
        Span adminText = new Span("Admin");
        adminText.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        Span separator1 = new Span("/");
        separator1.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        RouterLink eventsLink = new RouterLink("Events", EventsConsolidatedView.class);
        eventsLink.getStyle().set("text-decoration", "none");
        eventsLink.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        breadcrumb.add(adminText, separator1, eventsLink);
        
        if (eventId != null && eventId > 0) {
            Span separator2 = new Span("/");
            separator2.getStyle().set("margin", "0 var(--lumo-space-s)");
            
            Span eventIdSpan = new Span(eventId.toString());
            eventIdSpan.getStyle().set("color", "var(--lumo-secondary-text-color)");
            
            breadcrumb.add(separator2, eventIdSpan);
            
            // Add current tab to breadcrumb if not on basic tab
            Tab selectedTab = tabs.getSelectedTab();
            if (selectedTab != null && selectedTab != basicTab) {
                Span separator3 = new Span("/");
                separator3.getStyle().set("margin", "0 var(--lumo-space-s)");
                
                String tabName = selectedTab.getLabel();
                Span tabSpan = new Span(tabName);
                tabSpan.getStyle().set("color", "var(--lumo-secondary-text-color)");
                
                breadcrumb.add(separator3, tabSpan);
            }
        } else {
            Span separator2 = new Span("/");
            separator2.getStyle().set("margin", "0 var(--lumo-space-s)");
            
            Span currentPage = new Span("Create New Event");
            currentPage.getStyle().set("color", "var(--lumo-secondary-text-color)");
            
            breadcrumb.add(separator2, currentPage);
        }
        
        return breadcrumb;
    }

    @Override
    public void setParameter(BeforeEvent event, @WildcardParameter String parameter) {
        if (parameter == null || parameter.isEmpty()) {
            this.eventId = null;
            return;
        }
        
        // Parse parameter as "eventId/tab" or just "eventId"
        String[] parts = parameter.split("/");
        try {
            this.eventId = Long.parseLong(parts[0]);
        } catch (NumberFormatException e) {
            this.eventId = null;
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String parameter = event.getLocation()
            .getSegments()
            .stream()
            .skip(3) // Skip "admin/events/detail"
            .collect(Collectors.joining("/"));
            
        String requestedTab = null;
        if (parameter.contains("/")) {
            String[] parts = parameter.split("/");
            if (parts.length > 1) {
                requestedTab = parts[1];
            }
        }
        
        if (eventId != null && eventId > 0) {
            loadEvent();
            // Set the requested tab if provided
            if (requestedTab != null) {
                selectTabByName(requestedTab);
            }
        } else {
            // New event
            currentEvent = null;
            eventId = null; // Ensure eventId is null for new events
            setupHeader(); // Setup header for new event
            tabs.setSelectedTab(basicTab);
            showBasicInfo();
        }
    }

    private void setupHeader() {
        // Clear existing content
        headerContainer.removeAll();
        
        // Breadcrumb navigation
        HorizontalLayout breadcrumb = createBreadcrumb();
        
        // Header with title and back button
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.addClassName("event-detail-header");
        header.getStyle().set("padding", "var(--lumo-space-m)");
        
        H2 title = new H2(eventId == null ? "Create New Event" : currentEvent != null ? "Edit Event: " + currentEvent.title() : "Edit Event");
        
        Button backButton = new Button("Back to Events", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addClickListener(e -> navigateBack());
        
        header.add(title, backButton);
        
        headerContainer.add(breadcrumb, header);
    }

    private void setupTabs() {
        basicTab = new Tab("Basic Info");
        talksTab = new Tab("Talks & Speakers");
        settingsTab = new Tab("Settings");
        prizesTab = new Tab("Prizes");
        participantsTab = new Tab("Participants");
        
        tabs.add(basicTab, talksTab, settingsTab, prizesTab, participantsTab);
        
        Map<Tab, String> tabToName = new HashMap<>();
        tabToName.put(basicTab, TAB_BASIC);
        tabToName.put(talksTab, TAB_TALKS);
        tabToName.put(settingsTab, TAB_SETTINGS);
        tabToName.put(prizesTab, TAB_PRIZES);
        tabToName.put(participantsTab, TAB_PARTICIPANTS);
        
        tabs.addSelectedChangeListener(event -> {
            String selectedTab = tabToName.get(event.getSelectedTab());
            showContent(selectedTab);
            // Update URL when tab changes (only for user interactions)
            if (eventId != null && selectedTab != null && event.isFromClient()) {
                getUI().ifPresent(ui -> {
                    String newUrl = "admin/events/detail/" + eventId + "/" + selectedTab;
                    ui.getPage().getHistory().replaceState(null, newUrl);
                });
            }
            // Update breadcrumb when tab changes
            if (getComponentCount() > 0) {
                Component firstComponent = getComponentAt(0);
                if (firstComponent instanceof VerticalLayout) {
                    VerticalLayout headerContainer = (VerticalLayout) firstComponent;
                    if (headerContainer.getComponentCount() > 0) {
                        headerContainer.remove(headerContainer.getComponentAt(0));
                        headerContainer.addComponentAsFirst(createBreadcrumb());
                    }
                }
            }
        });
        
        // Disable raffle-related tabs for new events
        if (eventId == null) {
            prizesTab.setEnabled(false);
            participantsTab.setEnabled(false);
        }
    }
    
    private void selectTabByName(String tabName) {
        switch (tabName) {
            case TAB_BASIC:
                tabs.setSelectedTab(basicTab);
                break;
            case TAB_TALKS:
                tabs.setSelectedTab(talksTab);
                break;
            case TAB_SETTINGS:
                tabs.setSelectedTab(settingsTab);
                break;
            case TAB_PRIZES:
                tabs.setSelectedTab(prizesTab);
                break;
            case TAB_PARTICIPANTS:
                tabs.setSelectedTab(participantsTab);
                break;
            default:
                tabs.setSelectedTab(basicTab);
        }
    }

    private void showContent(String tabName) {
        contentLayout.removeAll();
        
        switch (tabName) {
            case TAB_BASIC:
                showBasicInfo();
                break;
            case TAB_TALKS:
                showTalks();
                break;
            case TAB_SETTINGS:
                showSettings();
                break;
            case TAB_PRIZES:
                showPrizes();
                break;
            case TAB_PARTICIPANTS:
                showParticipants();
                break;
        }
    }

    private void showBasicInfo() {
        VerticalLayout wrapper = new VerticalLayout();
        wrapper.setPadding(true);
        wrapper.setSpacing(true);
        wrapper.getStyle().set("padding-left", "var(--lumo-space-l)");
        wrapper.getStyle().set("padding-right", "var(--lumo-space-l)");
        
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("500px", 2)
        );
        
        titleField.setRequired(true);
        form.add(titleField, 2);
        
        descriptionField.setHeight("400px");
        form.add(descriptionField, 2);
        
        startDateTimeField.setRequiredIndicatorVisible(true);
        startDateTimeField.setHelperText("Time zone: Europe/Vienna");
        endDateTimeField.setRequiredIndicatorVisible(true);
        endDateTimeField.setHelperText("Time zone: Europe/Vienna");
        durationField.setPlaceholder("e.g., PT2H for 2 hours");
        durationField.setReadOnly(true);
        durationField.setHelperText("Calculated from start and end times");
        form.add(startDateTimeField, endDateTimeField);
        form.add(durationField, 2);
        
        venueTypeField.setRequired(true);
        form.add(venueTypeField, howToFindUsField);
        
        form.add(statusField, 2);
        
        wrapper.add(form);
        
        // Action buttons
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        
        Button saveButton = new Button("Save", new Icon(VaadinIcon.CHECK));
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> saveEvent());
        
        if (currentEvent != null && currentEvent.status() == EventDraftRecord.EventDraftStatus.DRAFT) {
            Button generateDescButton = new Button("Generate Description from Talks", 
                new Icon(VaadinIcon.MAGIC));
            generateDescButton.addClickListener(e -> generateDescription());
            actions.add(saveButton, generateDescButton);
        } else {
            actions.add(saveButton);
        }
        
        wrapper.add(actions);
        contentLayout.add(wrapper);
    }

    private void showTalks() {
        if (talkListComponent == null) {
            talkListComponent = new TalkListComponent(
                eventId != null ? eventId : 0L,
                currentEvent != null ? currentEvent.description() : null,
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
                displayTalkListUseCase,
                createTalkUseCase,
                updateTalkUseCase,
                deleteTalkUseCase,
                reorderTalksUseCase,
                imageServicePort
            );
        }
        
        // Load existing talks if we have an event ID
        if (eventId != null && eventId > 0) {
            DisplayTalkListUseCase.Input input = new DisplayTalkListUseCase.Input(eventId);
            var result = displayTalkListUseCase.execute(input);
            List<TalkRecord> talks = result.talks().stream()
                .map(talkItem -> new TalkRecord(
                    talkItem.id(),
                    talkItem.title(),
                    talkItem.description(),
                    60, // Default duration
                    talkItem.orderPosition(),
                    talkItem.speakers().stream().map(SpeakerRecord::id).collect(Collectors.toList()),
                    "en", // Default language
                    "en", // Default language
                    talkItem.createdAt(),
                    talkItem.updatedAt(),
                    List.of() // Empty resources
                ))
                .collect(Collectors.toList());
            talkListComponent.loadTalks(talks);
        }
        
        contentLayout.add(talkListComponent);
    }

    private void showSettings() {
        // Create wrapper with padding
        VerticalLayout wrapper = new VerticalLayout();
        wrapper.setPadding(true);
        wrapper.setSpacing(true);
        wrapper.setSizeFull();
        
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("500px", 2)
        );
        
        H3 rsvpSection = new H3("RSVP Settings");
        form.add(rsvpSection, 2);
        
        form.add(selfRsvpField, allowGuestsField);
        form.add(questionField, guestLimitField);
        
        form.add(new Hr(), 2);
        
        H3 feeSection = new H3("Event Fees");
        form.add(feeSection, 2);
        
        form.add(isPaidEventField, 2);
        
        feeCurrencyField.setValue("EUR");
        form.add(feeAmountField, feeCurrencyField);
        form.add(feeDescriptionField, 2);
        
        // Show/hide fee fields based on checkbox
        isPaidEventField.addValueChangeListener(e -> {
            boolean visible = e.getValue();
            feeAmountField.setVisible(visible);
            feeCurrencyField.setVisible(visible);
            feeDescriptionField.setVisible(visible);
        });
        
        // Initialize visibility
        boolean isPaid = currentEvent != null && currentEvent.isPaidEvent();
        feeAmountField.setVisible(isPaid);
        feeCurrencyField.setVisible(isPaid);
        feeDescriptionField.setVisible(isPaid);
        
        wrapper.add(form);
        
        // Add save button
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        
        Button saveButton = new Button("Save Settings", new Icon(VaadinIcon.CHECK));
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> saveEvent());
        
        actions.add(saveButton);
        wrapper.add(actions);
        
        contentLayout.add(wrapper);
    }

    private void showPrizes() {
        if (eventId != null && currentEvent != null) {
            contentLayout.removeAll();
            contentLayout.setSizeFull();
            contentLayout.setPadding(false);
            
            // Create wrapper with padding
            VerticalLayout wrapper = new VerticalLayout();
            wrapper.setPadding(true);
            wrapper.setSpacing(true);
            wrapper.setSizeFull();
            
            // Use the comprehensive PrizeListComponent with Event ID directly
            PrizeListComponent prizeListComponent = new PrizeListComponent(
                displayPrizeListUseCase,
                createPrizeUseCase,
                updatePrizeUseCase,
                deletePrizeUseCase,
                savePrizeFormUseCase,
                createPrizeFromTemplateUseCase,
                getAllPrizeTemplatesUseCase,
                eventId,
                () -> {
                    // Only reload the event data, don't refresh the UI content
                    Optional<EventDraftRecord> eventOpt = getEventDraftByIdUseCase.execute(eventId);
                    if (eventOpt.isPresent()) {
                        currentEvent = eventOpt.get();
                    }
                }
            );
            wrapper.add(prizeListComponent);
            contentLayout.add(wrapper);
        }
    }

    private void showParticipants() {
        if (eventId != null && currentEvent != null) {
            contentLayout.removeAll();
            contentLayout.setSizeFull();
            contentLayout.setPadding(false);
            
            // Create wrapper with padding
            VerticalLayout wrapper = new VerticalLayout();
            wrapper.setPadding(true);
            wrapper.setSpacing(true);
            wrapper.setSizeFull();
            
            // Get participants for this event
            List<ParticipantRecord> participants = List.of();
            EventRecord eventRecord = null;
            if (currentEvent.meetupEventId() != null) {
                GetEventParticipantsUseCase.Input input = new GetEventParticipantsUseCase.Input(currentEvent.meetupEventId());
                GetEventParticipantsUseCase.Result result = getEventParticipantsUseCase.execute(input);
                
                if (result.success()) {
                    eventRecord = result.event();
                    participants = result.participants();
                }
                
                // Use the comprehensive ParticipantListComponent
                ParticipantListComponent participantListComponent = new ParticipantListComponent(
                    syncEventMembersUseCase,
                    getEventByMeetupIdUseCase,
                    getParticipantsForEventUseCase,
                    importParticipantsFromCsvUseCase,
                    currentEvent.meetupEventId(),
                    participants,
                    () -> {
                        // Only reload the event data, don't refresh the UI content
                        Optional<EventDraftRecord> refreshedEventOpt = getEventDraftByIdUseCase.execute(eventId);
                        if (refreshedEventOpt.isPresent()) {
                            currentEvent = refreshedEventOpt.get();
                        }
                    }
                );
                wrapper.add(participantListComponent);
            } else {
                // No meetup event ID yet
                VerticalLayout emptyState = new VerticalLayout();
                emptyState.setAlignItems(Alignment.CENTER);
                emptyState.add(
                    new H3("No Participants Yet"),
                    new Span("Please publish the event to Meetup first to manage participants.")
                );
                
                Button publishButton = new Button("Go to Event Details", e -> tabs.setSelectedTab(basicTab));
                publishButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                emptyState.add(publishButton);
                
                wrapper.add(emptyState);
            }
            contentLayout.add(wrapper);
        }
    }

    private void setupFormFields() {
        // Configure field properties
        titleField.setMaxLength(80);
        // descriptionField.setMaxLength(50000); // MarkdownEditor doesn't have setMaxLength
        
        guestLimitField.setMin(0);
        guestLimitField.setMax(10000);
        guestLimitField.setValue(100);
        
        // Set default values
        selfRsvpField.setValue(true);
        allowGuestsField.setValue(true);
        
        // Set default start time to next hour and end time 2 hours later
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime defaultStart = now.plusHours(1).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime defaultEnd = defaultStart.plusHours(2);
        startDateTimeField.setValue(defaultStart);
        endDateTimeField.setValue(defaultEnd);
        durationField.setValue("PT2H");
        
        // Set up combo box items
        venueTypeField.setItems("online", "physical");
        statusField.setItems(EventDraftRecord.EventDraftStatus.values());
        statusField.setItemLabelGenerator(this::getStatusLabel);
    }

    private void setupDateTimeListeners() {
        // Calculate duration when start or end time changes
        startDateTimeField.addValueChangeListener(e -> calculateDuration());
        endDateTimeField.addValueChangeListener(e -> calculateDuration());
    }
    
    private void calculateDuration() {
        LocalDateTime start = startDateTimeField.getValue();
        LocalDateTime end = endDateTimeField.getValue();
        
        if (start != null && end != null && end.isAfter(start)) {
            Duration duration = Duration.between(start, end);
            durationField.setValue(duration.toString());
        } else {
            durationField.setValue("");
        }
    }
    
    private void bindFormFields() {
        binder.forField(titleField)
            .asRequired("Title is required")
            .bind(EventFormBean::getTitle, EventFormBean::setTitle);
            
        binder.forField(descriptionField)
            .bind(EventFormBean::getDescription, EventFormBean::setDescription);
            
        binder.forField(startDateTimeField)
            .asRequired("Start date/time is required")
            .bind(EventFormBean::getStartDateTime, EventFormBean::setStartDateTime);
            
        binder.forField(endDateTimeField)
            .asRequired("End date/time is required")
            .bind(EventFormBean::getEndDateTime, EventFormBean::setEndDateTime);
            
        binder.forField(durationField)
            .bind(EventFormBean::getDuration, EventFormBean::setDuration);
            
        binder.forField(venueTypeField)
            .asRequired("Venue type is required")
            .bind(EventFormBean::getVenueType, EventFormBean::setVenueType);
            
        binder.forField(howToFindUsField)
            .bind(EventFormBean::getHowToFindUs, EventFormBean::setHowToFindUs);
            
        binder.forField(selfRsvpField)
            .bind(EventFormBean::isSelfRsvp, EventFormBean::setSelfRsvp);
            
        binder.forField(questionField)
            .bind(EventFormBean::getQuestion, EventFormBean::setQuestion);
            
        binder.forField(guestLimitField)
            .bind(EventFormBean::getGuestLimit, EventFormBean::setGuestLimit);
            
        binder.forField(allowGuestsField)
            .bind(EventFormBean::isAllowGuests, EventFormBean::setAllowGuests);
            
        binder.forField(isPaidEventField)
            .bind(EventFormBean::isPaidEvent, EventFormBean::setPaidEvent);
            
        binder.forField(feeAmountField)
            .bind(EventFormBean::getFeeAmount, EventFormBean::setFeeAmount);
            
        binder.forField(feeCurrencyField)
            .bind(EventFormBean::getFeeCurrency, EventFormBean::setFeeCurrency);
            
        binder.forField(feeDescriptionField)
            .bind(EventFormBean::getFeeDescription, EventFormBean::setFeeDescription);
            
        binder.forField(statusField)
            .bind(EventFormBean::getStatus, EventFormBean::setStatus);
    }

    private void loadEvent() {
        Optional<EventDraftRecord> eventOpt = getEventDraftByIdUseCase.execute(eventId);
        if (eventOpt.isPresent()) {
            currentEvent = eventOpt.get();
            
            // Update header
            setupHeader();
            
            // Enable raffle tabs
            prizesTab.setEnabled(true);
            participantsTab.setEnabled(true);
            
            // Populate form
            EventFormBean formBean = new EventFormBean();
            formBean.setTitle(currentEvent.title());
            formBean.setDescription(currentEvent.description());
            LocalDateTime startDT = currentEvent.startDateTime() != null ? 
                currentEvent.startDateTime().atZoneSameInstant(ZoneId.of("Europe/Vienna")).toLocalDateTime() : null;
            formBean.setStartDateTime(startDT);
            
            // Calculate end time from start time + duration
            if (startDT != null && currentEvent.duration() != null && !currentEvent.duration().isEmpty()) {
                try {
                    Duration duration = Duration.parse(currentEvent.duration());
                    LocalDateTime endDT = startDT.plus(duration);
                    formBean.setEndDateTime(endDT);
                } catch (Exception e) {
                    // If duration parsing fails, leave end time empty
                }
            }
            
            formBean.setDuration(currentEvent.duration());
            
            // Handle venue type - check if venueId is "online" or "physical", otherwise default to "physical"
            String venueType = currentEvent.venueId();
            if (venueType != null && (venueType.equals("online") || venueType.equals("physical"))) {
                formBean.setVenueType(venueType);
            } else {
                // If venueId contains a location ID or is null, default to "physical"
                formBean.setVenueType("physical");
            }
            
            formBean.setHowToFindUs(currentEvent.howToFindUs());
            formBean.setSelfRsvp(currentEvent.selfRsvp() != null ? currentEvent.selfRsvp() : true);
            formBean.setQuestion(currentEvent.question());
            formBean.setGuestLimit(currentEvent.guestLimit() != null ? currentEvent.guestLimit() : 100);
            formBean.setAllowGuests(currentEvent.allowGuests() != null ? currentEvent.allowGuests() : true);
            formBean.setPaidEvent(currentEvent.isPaidEvent() != null ? currentEvent.isPaidEvent() : false);
            formBean.setFeeAmount(currentEvent.feeAmount() != null ? currentEvent.feeAmount().toString() : null);
            formBean.setFeeCurrency(currentEvent.feeCurrency());
            formBean.setFeeDescription(currentEvent.feeDescription());
            formBean.setStatus(currentEvent.status() != null ? currentEvent.status() : EventDraftRecord.EventDraftStatus.DRAFT);
            
            binder.setBean(formBean);
            
            // Show content for the currently selected tab
            Tab selectedTab = tabs.getSelectedTab();
            if (selectedTab == basicTab) {
                showBasicInfo();
            } else if (selectedTab == talksTab) {
                showTalks();
            } else if (selectedTab == settingsTab) {
                showSettings();
            } else if (selectedTab == prizesTab) {
                showPrizes();
            } else if (selectedTab == participantsTab) {
                showParticipants();
            }
        } else {
            Notification.show("Event not found", 3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
            navigateBack();
        }
    }

    
    private void saveEvent() {
        try {
            EventFormBean formBean = new EventFormBean();
            binder.writeBean(formBean);
            
            // Convert LocalDateTime to OffsetDateTime using Europe/Vienna timezone
            ZoneId viennaZone = ZoneId.of("Europe/Vienna");
            OffsetDateTime startDateTime = formBean.getStartDateTime() != null ?
                formBean.getStartDateTime().atZone(viennaZone).toOffsetDateTime() : null;
            
            EventDraftRecord eventToSave;
            if (currentEvent != null) {
                // Update existing event
                eventToSave = new EventDraftRecord(
                    currentEvent.id(),
                    formBean.getTitle(),
                    formBean.getDescription(),
                    startDateTime,
                    formBean.getDuration(),
                    formBean.getVenueType(),
                    formBean.getHowToFindUs(),
                    currentEvent.latitude(),
                    currentEvent.longitude(),
                    formBean.getStatus(),
                    formBean.getStatus().name(),
                    formBean.getQuestion(),
                    formBean.isSelfRsvp(),
                    currentEvent.featuredPhotoId(),
                    currentEvent.eventHosts(),
                    currentEvent.topics(),
                    currentEvent.attributes(),
                    currentEvent.speakerName(),
                    currentEvent.speakerBio(),
                    currentEvent.speakerCompany(),
                    formBean.isPaidEvent(),
                    formBean.getFeeAmount() != null && !formBean.getFeeAmount().isEmpty() ? 
                        Double.parseDouble(formBean.getFeeAmount()) : null,
                    formBean.getFeeCurrency(),
                    formBean.getFeeDescription(),
                    currentEvent.rsvpOpenTime(),
                    currentEvent.rsvpCloseTime(),
                    formBean.getGuestLimit(),
                    formBean.isAllowGuests(),
                    currentEvent.createdAt(),
                    OffsetDateTime.now(),
                    currentEvent.meetupEventId(),
                    currentEvent.meetupEventUrl(),
                    currentEvent.meetupId(),
                    currentEvent.syncStatus(),
                    currentEvent.lastSyncedAt(),
                    currentEvent.token(),
                    currentEvent.prizesEnabled(),
                    currentEvent.raffleExecutedAt(),
                    currentEvent.prizes(),
                    currentEvent.talks(),
                    currentEvent.participants()
                );
            } else {
                // Create new event
                eventToSave = new EventDraftRecord(
                    null,
                    formBean.getTitle(),
                    formBean.getDescription(),
                    startDateTime,
                    formBean.getDuration(),
                    formBean.getVenueType(),
                    formBean.getHowToFindUs(),
                    null, // latitude
                    null, // longitude
                    EventDraftRecord.EventDraftStatus.DRAFT,
                    "DRAFT",
                    formBean.getQuestion(),
                    formBean.isSelfRsvp(),
                    null, // featuredPhotoId
                    List.of(), // eventHosts
                    List.of(), // topics
                    List.of(), // attributes
                    null, // speakerName
                    null, // speakerBio
                    null, // speakerCompany
                    formBean.isPaidEvent(),
                    formBean.getFeeAmount() != null && !formBean.getFeeAmount().isEmpty() ? 
                        Double.parseDouble(formBean.getFeeAmount()) : null,
                    formBean.getFeeCurrency(),
                    formBean.getFeeDescription(),
                    null, // rsvpOpenTime
                    null, // rsvpCloseTime
                    formBean.getGuestLimit(),
                    formBean.isAllowGuests(),
                    OffsetDateTime.now(), // createdAt
                    OffsetDateTime.now(), // updatedAt
                    null, // meetupEventId
                    null, // meetupEventUrl
                    null, // meetupId
                    EventDraftRecord.SyncStatus.NOT_SYNCED,
                    null, // lastSyncedAt
                    null, // syncToken
                    false, // prizesEnabled
                    null, // raffleExecutedAt
                    List.of(), // prizes
                    List.of(), // talks
                    List.of() // participants
                );
            }
            
            EventDraftRecord savedEvent = saveEventDraftUseCase.execute(eventToSave);
            
            Notification.show("Event saved successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            
            // Update the current event and eventId
            if (currentEvent == null && savedEvent.id() != null) {
                // New event was saved, update our eventId
                eventId = savedEvent.id();
                currentEvent = savedEvent;
                // Enable tabs that were disabled for new events
                prizesTab.setEnabled(true);
                participantsTab.setEnabled(true);
            } else {
                currentEvent = savedEvent;
            }
            
        } catch (ValidationException e) {
            Notification.show("Please check the form for errors", 3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void generateDescription() {
        if (currentEvent == null || currentEvent.id() == null) {
            Notification.show("Please save the event first", 3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return;
        }
        
        // Use the new use case to generate description
        GenerateEventDescriptionUseCase.Input input = new GenerateEventDescriptionUseCase.Input(currentEvent.id());
        GenerateEventDescriptionUseCase.Result result = generateEventDescriptionUseCase.execute(input);
        
        if (result.success()) {
            descriptionField.setValue(result.generatedDescription());
            Notification.show("Description generated from talks", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } else {
            Notification.show(result.errorMessage(), 3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_WARNING);
        }
    }

    private void navigateBack() {
        getUI().ifPresent(ui -> ui.navigate(EventsConsolidatedView.class));
    }

    private String getStatusLabel(EventDraftRecord.EventDraftStatus status) {
        return switch (status) {
            case DRAFT -> "Draft";
            case READY_TO_PUBLISH -> "Ready to Publish";
            case PUBLISHED -> "Published";
            case PUBLISH_FAILED -> "Failed";
        };
    }

    // Form bean for data binding
    public static class EventFormBean {
        private String title;
        private String description;
        private LocalDateTime startDateTime;
        private LocalDateTime endDateTime;
        private String duration;
        private String venueType;
        private String howToFindUs;
        private boolean selfRsvp = true;
        private String question;
        private Integer guestLimit = 100;
        private boolean allowGuests = true;
        private boolean isPaidEvent = false;
        private String feeAmount;
        private String feeCurrency = "EUR";
        private String feeDescription;
        private EventDraftRecord.EventDraftStatus status = EventDraftRecord.EventDraftStatus.DRAFT;

        // Getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public LocalDateTime getStartDateTime() { return startDateTime; }
        public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }
        
        public LocalDateTime getEndDateTime() { return endDateTime; }
        public void setEndDateTime(LocalDateTime endDateTime) { this.endDateTime = endDateTime; }
        
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
        
        public String getVenueType() { return venueType; }
        public void setVenueType(String venueType) { this.venueType = venueType; }
        
        public String getHowToFindUs() { return howToFindUs; }
        public void setHowToFindUs(String howToFindUs) { this.howToFindUs = howToFindUs; }
        
        public boolean isSelfRsvp() { return selfRsvp; }
        public void setSelfRsvp(boolean selfRsvp) { this.selfRsvp = selfRsvp; }
        
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        
        public Integer getGuestLimit() { return guestLimit; }
        public void setGuestLimit(Integer guestLimit) { this.guestLimit = guestLimit; }
        
        public boolean isAllowGuests() { return allowGuests; }
        public void setAllowGuests(boolean allowGuests) { this.allowGuests = allowGuests; }
        
        public boolean isPaidEvent() { return isPaidEvent; }
        public void setPaidEvent(boolean isPaidEvent) { this.isPaidEvent = isPaidEvent; }
        
        public String getFeeAmount() { return feeAmount; }
        public void setFeeAmount(String feeAmount) { this.feeAmount = feeAmount; }
        
        public String getFeeCurrency() { return feeCurrency; }
        public void setFeeCurrency(String feeCurrency) { this.feeCurrency = feeCurrency; }
        
        public String getFeeDescription() { return feeDescription; }
        public void setFeeDescription(String feeDescription) { this.feeDescription = feeDescription; }
        
        public EventDraftRecord.EventDraftStatus getStatus() { return status; }
        public void setStatus(EventDraftRecord.EventDraftStatus status) { this.status = status; }
    }
}