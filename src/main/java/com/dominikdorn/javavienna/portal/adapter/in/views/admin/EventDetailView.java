package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.in.*;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Route(value = "admin/events/:eventId", layout = MainLayout.class)
@PageTitle("Event Details")
@AnonymousAllowed
public class EventDetailView extends VerticalLayout implements HasUrlParameter<Long>, BeforeEnterObserver {

    private static final String TAB_BASIC = "basic";
    private static final String TAB_TALKS = "talks";
    private static final String TAB_SETTINGS = "settings";
    private static final String TAB_PRIZES = "prizes";
    private static final String TAB_PARTICIPANTS = "participants";

    private final EventDraftApplicationService eventDraftApplicationService;
    private final TalkApplicationService talkApplicationService;
    private final SpeakerApplicationService speakerApplicationService;
    private final DescriptionGeneratorService descriptionGenerator;

    private Long eventId;
    private EventDraftRecord currentEvent;
    
    // Form components
    private final Binder<EventFormBean> binder = new Binder<>(EventFormBean.class);
    
    // Basic info fields
    private final TextField titleField = new TextField("Event Title");
    private final TextArea descriptionField = new TextArea("Description");
    private final DateTimePicker startDateTimeField = new DateTimePicker("Start Date & Time");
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
    private TalkListComponent talkListComponent;
    
    // Tabs
    private Tab basicTab;
    private Tab talksTab;
    private Tab settingsTab;
    private Tab prizesTab;
    private Tab participantsTab;

    public EventDetailView(
            EventDraftApplicationService eventDraftApplicationService,
            TalkApplicationService talkApplicationService,
            SpeakerApplicationService speakerApplicationService,
            DescriptionGeneratorService descriptionGenerator) {
        
        this.eventDraftApplicationService = eventDraftApplicationService;
        this.talkApplicationService = talkApplicationService;
        this.speakerApplicationService = speakerApplicationService;
        this.descriptionGenerator = descriptionGenerator;

        setSizeFull();
        setSpacing(false);
        setPadding(false);
        
        setupHeader();
        setupTabs();
        add(tabs, contentLayout);
        
        contentLayout.setSizeFull();
        contentLayout.setPadding(true);
        
        setupFormFields();
        bindFormFields();
    }

    @Override
    public void setParameter(BeforeEvent event, @WildcardParameter Long parameter) {
        this.eventId = parameter;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (eventId != null && eventId > 0) {
            loadEvent();
        } else {
            // New event
            currentEvent = null;
            tabs.setSelectedTab(basicTab);
            showBasicInfo();
        }
    }

    private void setupHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.addClassName("event-detail-header");
        header.getStyle().set("padding", "var(--lumo-space-m)");
        header.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        
        H2 title = new H2(eventId == null ? "Create New Event" : "Edit Event");
        
        HorizontalLayout buttons = new HorizontalLayout();
        buttons.setSpacing(true);
        
        Button saveButton = new Button("Save", new Icon(VaadinIcon.CHECK));
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> saveEvent());
        
        Button cancelButton = new Button("Cancel");
        cancelButton.addClickListener(e -> navigateBack());
        
        buttons.add(saveButton, cancelButton);
        header.add(title, buttons);
        
        add(header);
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
        });
        
        // Disable raffle-related tabs for new events
        if (eventId == null) {
            prizesTab.setEnabled(false);
            participantsTab.setEnabled(false);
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
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("500px", 2)
        );
        
        titleField.setRequired(true);
        form.add(titleField, 2);
        
        descriptionField.setHeight("200px");
        form.add(descriptionField, 2);
        
        startDateTimeField.setRequiredIndicatorVisible(true);
        durationField.setPlaceholder("e.g., PT2H for 2 hours");
        form.add(startDateTimeField, durationField);
        
        venueTypeField.setItems("online", "physical");
        venueTypeField.setRequired(true);
        form.add(venueTypeField, howToFindUsField);
        
        statusField.setItems(EventDraftRecord.EventDraftStatus.values());
        statusField.setItemLabelGenerator(this::getStatusLabel);
        form.add(statusField, 2);
        
        contentLayout.add(form);
        
        if (currentEvent != null && currentEvent.status() == EventDraftRecord.EventDraftStatus.DRAFT) {
            Button generateDescButton = new Button("Generate Description from Talks", 
                new Icon(VaadinIcon.MAGIC));
            generateDescButton.addClickListener(e -> generateDescription());
            contentLayout.add(generateDescButton);
        }
    }

    private void showTalks() {
        if (talkListComponent == null) {
            talkListComponent = new TalkListComponent(
                eventId != null ? eventId : 0L,
                speakerApplicationService,
                talkApplicationService
            );
        }
        contentLayout.add(talkListComponent);
    }

    private void showSettings() {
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
        
        contentLayout.add(form);
    }

    private void showPrizes() {
        if (eventId != null && currentEvent != null) {
            VerticalLayout prizesLayout = new VerticalLayout();
            prizesLayout.setSizeFull();
            
            // Add a simple message for now - this would be replaced with actual prize management UI
            H3 title = new H3("Prize Management");
            prizesLayout.add(title);
            
            if (currentEvent.prizes() != null && !currentEvent.prizes().isEmpty()) {
                prizesLayout.add(new Span("This event has " + currentEvent.prizes().size() + " prizes configured."));
            } else {
                prizesLayout.add(new Span("No prizes configured for this event yet."));
            }
            
            Button addPrizeButton = new Button("Add Prize", new Icon(VaadinIcon.PLUS));
            addPrizeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            prizesLayout.add(addPrizeButton);
            
            contentLayout.add(prizesLayout);
        }
    }

    private void showParticipants() {
        if (eventId != null && currentEvent != null) {
            VerticalLayout participantsLayout = new VerticalLayout();
            participantsLayout.setSizeFull();
            
            // Add a simple message for now - this would be replaced with actual participant management UI
            H3 title = new H3("Participant Management");
            participantsLayout.add(title);
            
            if (currentEvent.participants() != null && !currentEvent.participants().isEmpty()) {
                participantsLayout.add(new Span("This event has " + currentEvent.participants().size() + " participants."));
            } else {
                participantsLayout.add(new Span("No participants synchronized yet."));
            }
            
            Button syncButton = new Button("Sync Participants", new Icon(VaadinIcon.REFRESH));
            syncButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            participantsLayout.add(syncButton);
            
            contentLayout.add(participantsLayout);
        }
    }

    private void setupFormFields() {
        // Configure field properties
        titleField.setMaxLength(80);
        descriptionField.setMaxLength(50000);
        
        guestLimitField.setMin(0);
        guestLimitField.setMax(10000);
        guestLimitField.setValue(100);
        
        // Set default values
        selfRsvpField.setValue(true);
        allowGuestsField.setValue(true);
        durationField.setValue("PT2H");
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
        Optional<EventDraftRecord> eventOpt = eventDraftApplicationService.getEventDraftById(eventId);
        if (eventOpt.isPresent()) {
            currentEvent = eventOpt.get();
            
            // Update header
            Component header = getComponentAt(0);
            if (header instanceof HorizontalLayout) {
                Component title = ((HorizontalLayout) header).getComponentAt(0);
                if (title instanceof H2) {
                    ((H2) title).setText("Edit Event: " + currentEvent.title());
                }
            }
            
            // Enable raffle tabs
            prizesTab.setEnabled(true);
            participantsTab.setEnabled(true);
            
            // Populate form
            EventFormBean formBean = new EventFormBean();
            formBean.setTitle(currentEvent.title());
            formBean.setDescription(currentEvent.description());
            formBean.setStartDateTime(currentEvent.startDateTime() != null ? 
                currentEvent.startDateTime().toLocalDateTime() : null);
            formBean.setDuration(currentEvent.duration());
            formBean.setVenueType(currentEvent.venueId());
            formBean.setHowToFindUs(currentEvent.howToFindUs());
            formBean.setSelfRsvp(currentEvent.selfRsvp() != null ? currentEvent.selfRsvp() : true);
            formBean.setQuestion(currentEvent.question());
            formBean.setGuestLimit(currentEvent.guestLimit() != null ? currentEvent.guestLimit() : 100);
            formBean.setAllowGuests(currentEvent.allowGuests() != null ? currentEvent.allowGuests() : true);
            formBean.setPaidEvent(currentEvent.isPaidEvent() != null ? currentEvent.isPaidEvent() : false);
            formBean.setFeeAmount(currentEvent.feeAmount() != null ? currentEvent.feeAmount().toString() : null);
            formBean.setFeeCurrency(currentEvent.feeCurrency());
            formBean.setFeeDescription(currentEvent.feeDescription());
            formBean.setStatus(currentEvent.status());
            
            binder.setBean(formBean);
            
            // Show basic info by default
            showBasicInfo();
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
            
            // Convert LocalDateTime to OffsetDateTime
            OffsetDateTime startDateTime = formBean.getStartDateTime() != null ?
                formBean.getStartDateTime().atOffset(ZoneOffset.systemDefault().getRules()
                    .getOffset(formBean.getStartDateTime())) : null;
            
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
            
            EventDraftRecord savedEvent = eventDraftApplicationService.saveEventDraft(eventToSave);
            
            Notification.show("Event saved successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            
            // If it was a new event, navigate to the saved event
            if (currentEvent == null && savedEvent.id() != null) {
                getUI().ifPresent(ui -> ui.navigate(EventDetailView.class, savedEvent.id()));
            } else {
                currentEvent = savedEvent;
                loadEvent(); // Reload to get updated data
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
        
        List<TalkRecord> talks = talkApplicationService.getTalksByEventId(currentEvent.id());
        if (talks.isEmpty()) {
            Notification.show("No talks found. Add talks first to generate description.", 
                3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return;
        }
        
        // Get speakers for talks
        Map<Long, SpeakerRecord> speakerMap = new HashMap<>();
        for (TalkRecord talk : talks) {
            for (Long speakerId : talk.speakerIds()) {
                if (!speakerMap.containsKey(speakerId)) {
                    speakerApplicationService.getSpeakerById(speakerId)
                        .ifPresent(speaker -> speakerMap.put(speakerId, speaker));
                }
            }
        }
        
        String generatedDesc = descriptionGenerator.generateDescription(currentEvent, talks, speakerMap);
        descriptionField.setValue(generatedDesc);
        
        Notification.show("Description generated from talks", 3000, Notification.Position.BOTTOM_CENTER)
            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void navigateBack() {
        getUI().ifPresent(ui -> ui.navigate("admin/events"));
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