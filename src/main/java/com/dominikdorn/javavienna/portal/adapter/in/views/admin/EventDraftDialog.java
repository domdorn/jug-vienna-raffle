package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.port.in.EventDraftApplicationService;
import com.dominikdorn.javavienna.portal.port.in.TalkApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.application.service.MeetupDescriptionGenerator;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Hr;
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

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EventDraftDialog extends Dialog {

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
    private TalkListComponent talkListComponent;
    private final Tabs tabs = new Tabs();
    private final VerticalLayout contentLayout = new VerticalLayout();
    private Tab basicTab;
    private Tab talksTab;
    private Tab settingsTab;
    private Tab previewTab;
    private Button saveButton;
    
    private final EventDraftApplicationService eventDraftApplicationService;
    private final TalkApplicationService talkApplicationService;
    private final SpeakerApplicationService speakerApplicationService;
    private final MeetupDescriptionGenerator descriptionGenerator;
    private final Runnable refreshCallback;
    
    private EventDraftRecord originalEvent;
    private List<TalkRecord> eventTalks;
    private TextArea descriptionPreview;

    public EventDraftDialog(EventDraftRecord event, EventDraftApplicationService eventDraftApplicationService, 
                           TalkApplicationService talkApplicationService,
                           SpeakerApplicationService speakerApplicationService,
                           MeetupDescriptionGenerator descriptionGenerator, Runnable refreshCallback) {
        this.originalEvent = event;
        this.eventDraftApplicationService = eventDraftApplicationService;
        this.talkApplicationService = talkApplicationService;
        this.speakerApplicationService = speakerApplicationService;
        this.descriptionGenerator = descriptionGenerator;
        this.refreshCallback = refreshCallback;
        
        if (event == null) {
            setHeaderTitle("Create Event - Step 1: Basic Information");
        } else {
            setHeaderTitle("Edit Event");
        }
        setModal(true);
        setDraggable(false);
        setResizable(true);
        setWidth("800px");
        setHeight("600px");
        
        // Initialize ComboBox items before binding
        initializeComboBoxes();
        
        configureBinder();
        createTabs();
        
        add(tabs, contentLayout);
        
        saveButton = new Button(
            originalEvent == null ? "Save & Continue" : "Save", 
            e -> save()
        );
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", e -> close());
        
        HorizontalLayout footer = new HorizontalLayout(cancelButton, saveButton);
        
        if (event != null && event.status() == EventDraftRecord.EventDraftStatus.DRAFT) {
            Button markReadyButton = new Button("Mark Ready to Publish", e -> markReadyToPublish());
            markReadyButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
            footer.add(markReadyButton);
        }
        
        // Add a finish button for new events
        if (event == null) {
            Button finishButton = new Button("Finish", e -> {
                refreshCallback.run();
                close();
            });
            finishButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            footer.add(finishButton);
        }
        
        getFooter().add(footer);
        
        if (event != null) {
            populateForm(event);
            loadTalks();
        }
        
        // Show first tab
        showTab(0);
    }
    
    private void initializeComboBoxes() {
        // Initialize venue type items
        venueTypeField.setItems("In-Person", "Online");
        
        // Initialize status field items
        statusField.setItems(EventDraftRecord.EventDraftStatus.values());
        statusField.setItemLabelGenerator(status -> {
            switch (status) {
                case DRAFT: return "Draft";
                case READY_TO_PUBLISH: return "Ready to Publish";
                case PUBLISHED: return "Published";
                case PUBLISH_FAILED: return "Publish Failed";
                default: return status.toString();
            }
        });
    }
    
    private void createTabs() {
        basicTab = new Tab("Basic Info");
        talksTab = new Tab("Talks & Speakers");
        settingsTab = new Tab("Settings");
        previewTab = new Tab("Preview");
        
        tabs.add(basicTab, talksTab, settingsTab, previewTab);
        
        // Disable tabs for new events until saved
        if (originalEvent == null || originalEvent.id() == null) {
            talksTab.setEnabled(false);
            settingsTab.setEnabled(false);
            previewTab.setEnabled(false);
            
            // Add tooltips to explain why tabs are disabled
            talksTab.setTooltipText("Save the event first to add talks");
            settingsTab.setTooltipText("Save the event first to configure settings");
            previewTab.setTooltipText("Save the event first to preview");
        }
        
        tabs.addSelectedChangeListener(event -> {
            int selectedIndex = tabs.getSelectedIndex();
            showTab(selectedIndex);
        });
        
        contentLayout.setPadding(true);
        contentLayout.setSpacing(true);
        contentLayout.setSizeFull();
    }
    
    private void showTab(int index) {
        contentLayout.removeAll();
        
        switch (index) {
            case 0:
                contentLayout.add(createBasicInfoForm());
                break;
            case 1:
                contentLayout.add(createTalksForm());
                break;
            case 2:
                contentLayout.add(createSettingsForm());
                break;
            case 3:
                contentLayout.add(createPreviewForm());
                break;
        }
    }
    
    private VerticalLayout createBasicInfoForm() {
        titleField.setRequired(true);
        titleField.setWidthFull();
        
        descriptionField.setRequired(true);
        descriptionField.setWidthFull();
        descriptionField.setHeight("200px");
        
        startDateTimeField.setRequiredIndicatorVisible(true);
        startDateTimeField.setWidthFull();
        
        durationField.setPlaceholder("e.g., PT2H30M (2 hours 30 minutes)");
        durationField.setWidthFull();
        durationField.setValue("PT2H");
        
        venueTypeField.setRequired(true);
        venueTypeField.setWidthFull();
        venueTypeField.addValueChangeListener(e -> {
            String value = e.getValue();
            if ("Online".equals(value)) {
                howToFindUsField.setLabel("Online Meeting Link");
                howToFindUsField.setPlaceholder("https://zoom.us/...");
            } else {
                howToFindUsField.setLabel("How to Find Us");
                howToFindUsField.setPlaceholder("Directions to the venue");
            }
        });
        
        howToFindUsField.setWidthFull();
        
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1)
        );
        
        form.add(titleField);
        form.add(descriptionField);
        form.add(startDateTimeField);
        form.add(durationField);
        form.add(venueTypeField);
        form.add(howToFindUsField);
        
        return new VerticalLayout(form);
    }
    
    private VerticalLayout createTalksForm() {
        VerticalLayout layout = new VerticalLayout();
        layout.setSizeFull();
        layout.setPadding(false);
        
        if (talkListComponent == null && originalEvent != null && originalEvent.id() != null) {
            talkListComponent = new TalkListComponent(
                originalEvent.id(),
                speakerApplicationService,
                talkApplicationService
            );
            
            if (eventTalks != null) {
                talkListComponent.setTalks(eventTalks);
            }
        }
        
        if (talkListComponent != null) {
            layout.add(talkListComponent);
        }
        
        return layout;
    }
    
    private VerticalLayout createSettingsForm() {
        selfRsvpField.setValue(true);
        
        questionField.setWidthFull();
        questionField.setPlaceholder("Optional question for attendees");
        
        guestLimitField.setMin(1);
        guestLimitField.setMax(1000);
        guestLimitField.setStepButtonsVisible(true);
        guestLimitField.setWidthFull();
        
        // Fee settings
        isPaidEventField.addValueChangeListener(e -> {
            boolean isPaid = e.getValue();
            feeAmountField.setEnabled(isPaid);
            feeCurrencyField.setEnabled(isPaid);
            feeDescriptionField.setEnabled(isPaid);
        });
        
        feeAmountField.setEnabled(false);
        feeAmountField.setWidthFull();
        
        feeCurrencyField.setValue("EUR");
        feeCurrencyField.setEnabled(false);
        feeCurrencyField.setWidthFull();
        
        feeDescriptionField.setEnabled(false);
        feeDescriptionField.setWidthFull();
        
        statusField.setValue(EventDraftRecord.EventDraftStatus.DRAFT);
        statusField.setWidthFull();
        
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("500px", 2)
        );
        
        form.add(new H3("RSVP Settings"), 2);
        form.add(selfRsvpField, 2);
        form.add(questionField, 2);
        form.add(guestLimitField);
        form.add(allowGuestsField);
        
        form.add(new Hr(), 2);
        form.add(new H3("Fee Settings"), 2);
        form.add(isPaidEventField, 2);
        form.add(feeAmountField);
        form.add(feeCurrencyField);
        form.add(feeDescriptionField, 2);
        
        form.add(new Hr(), 2);
        form.add(new H3("Status"), 2);
        form.add(statusField, 2);
        
        return new VerticalLayout(form);
    }
    
    private VerticalLayout createPreviewForm() {
        VerticalLayout layout = new VerticalLayout();
        layout.setSizeFull();
        layout.setPadding(false);
        
        H3 title = new H3("Meetup Description Preview");
        
        descriptionPreview = new TextArea();
        descriptionPreview.setWidthFull();
        descriptionPreview.setHeight("500px");
        descriptionPreview.setReadOnly(true);
        descriptionPreview.getStyle().set("font-family", "monospace");
        
        Button refreshButton = new Button("Refresh Preview", VaadinIcon.REFRESH.create());
        refreshButton.addClickListener(e -> updateDescriptionPreview());
        
        Button copyButton = new Button("Copy to Clipboard", VaadinIcon.COPY.create());
        copyButton.addClickListener(e -> {
            String description = descriptionPreview.getValue();
            if (description != null && !description.isEmpty()) {
                // Copy to clipboard using JavaScript
                getElement().executeJs(
                    "navigator.clipboard.writeText($0).then(" +
                    "() => $1.$server.showNotification('Copied to clipboard!')," +
                    "() => $1.$server.showNotification('Failed to copy to clipboard')" +
                    ")", description, getElement()
                );
            }
        });
        
        HorizontalLayout buttons = new HorizontalLayout(refreshButton, copyButton);
        layout.add(title, buttons, descriptionPreview);
        
        // Generate initial preview
        updateDescriptionPreview();
        
        return layout;
    }
    
    @ClientCallable
    public void showNotification(String message) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_CENTER);
    }
    
    private void updateDescriptionPreview() {
        try {
            // Get current form data
            EventFormBean bean = new EventFormBean();
            binder.writeBeanIfValid(bean);
            
            // Create temporary event record
            EventDraftRecord tempEvent = createEventRecord(bean);
            
            // Get current talks
            List<TalkRecord> talks = talkListComponent != null && talkListComponent.getTalks() != null 
                ? talkListComponent.getTalks() 
                : (eventTalks != null ? eventTalks : List.of());
            
            // Get all speakers for the talks
            Map<Long, SpeakerRecord> speakerMap = talks.stream()
                .flatMap(talk -> talk.speakerIds().stream())
                .distinct()
                .distinct()
                .collect(Collectors.toList());
            
            List<SpeakerRecord> speakerList = speakerApplicationService.getSpeakersByIds(
                talks.stream()
                    .flatMap(talk -> talk.speakerIds().stream())
                    .distinct()
                    .collect(Collectors.toList())
            );
            
            Map<Long, SpeakerRecord> speakerMap = speakerList.stream()
                .collect(Collectors.toMap(SpeakerRecord::id, speaker -> speaker, (s1, s2) -> s1))
                .collect(Collectors.toMap(SpeakerRecord::id, speaker -> speaker, (s1, s2) -> s1));
            
            // Generate description
            String description = descriptionGenerator.generateDescription(tempEvent, talks, speakerMap);
            descriptionPreview.setValue(description);
            
        } catch (Exception e) {
            descriptionPreview.setValue("Error generating preview: " + e.getMessage());
        }
    }
    
    private void configureBinder() {
        binder.forField(titleField)
            .asRequired("Title is required")
            .withValidator(title -> title.length() <= 80, "Title must be 80 characters or less")
            .bind(EventFormBean::getTitle, EventFormBean::setTitle);
            
        binder.forField(descriptionField)
            .asRequired("Description is required")
            .bind(EventFormBean::getDescription, EventFormBean::setDescription);
            
        binder.forField(startDateTimeField)
            .asRequired("Start date/time is required")
            .bind(EventFormBean::getStartDateTime, EventFormBean::setStartDateTime);
            
        binder.bind(durationField, EventFormBean::getDuration, EventFormBean::setDuration);
        binder.bind(venueTypeField, EventFormBean::getVenueType, EventFormBean::setVenueType);
        binder.bind(howToFindUsField, EventFormBean::getHowToFindUs, EventFormBean::setHowToFindUs);
        binder.bind(selfRsvpField, EventFormBean::isSelfRsvp, EventFormBean::setSelfRsvp);
        binder.bind(questionField, EventFormBean::getQuestion, EventFormBean::setQuestion);
        binder.bind(guestLimitField, EventFormBean::getGuestLimit, EventFormBean::setGuestLimit);
        binder.bind(allowGuestsField, EventFormBean::isAllowGuests, EventFormBean::setAllowGuests);
        binder.bind(isPaidEventField, EventFormBean::isPaidEvent, EventFormBean::setPaidEvent);
        binder.bind(feeAmountField, EventFormBean::getFeeAmount, EventFormBean::setFeeAmount);
        binder.bind(feeCurrencyField, EventFormBean::getFeeCurrency, EventFormBean::setFeeCurrency);
        binder.bind(feeDescriptionField, EventFormBean::getFeeDescription, EventFormBean::setFeeDescription);
        binder.bind(statusField, EventFormBean::getStatus, EventFormBean::setStatus);
    }
    
    private void populateForm(EventDraftRecord event) {
        EventFormBean bean = new EventFormBean();
        bean.setTitle(event.title());
        bean.setDescription(event.description());
        bean.setStartDateTime(event.startDateTime() != null ? event.startDateTime().toLocalDateTime() : null);
        bean.setDuration(event.duration());
        bean.setVenueType("online".equals(event.venueId()) ? "Online" : "In-Person");
        bean.setHowToFindUs(event.howToFindUs());
        bean.setSelfRsvp(event.selfRsvp() != null ? event.selfRsvp() : true);
        bean.setQuestion(event.question());
        bean.setGuestLimit(event.guestLimit());
        bean.setAllowGuests(event.allowGuests() != null ? event.allowGuests() : false);
        bean.setPaidEvent(event.isPaidEvent() != null ? event.isPaidEvent() : false);
        bean.setFeeAmount(event.feeAmount() != null ? event.feeAmount().toString() : null);
        bean.setFeeCurrency(event.feeCurrency());
        bean.setFeeDescription(event.feeDescription());
        bean.setStatus(event.status() != null ? event.status() : EventDraftRecord.EventDraftStatus.DRAFT);
        
        binder.setBean(bean);
    }
    
    private void loadTalks() {
        if (originalEvent != null && originalEvent.id() != null) {
            eventTalks = talkPort.findByEventId(originalEvent.id());
            if (talkListComponent != null) {
                talkListComponent.setTalks(eventTalks);
            }
        }
    }
    
    private void createTalkListComponent() {
        if (talkListComponent == null && originalEvent != null && originalEvent.id() != null) {
            talkListComponent = new TalkListComponent(
                originalEvent.id(),
                speakerApplicationService,
                talkApplicationService
            );
            
            if (eventTalks != null) {
                talkListComponent.setTalks(eventTalks);
            }
        }
    }
    
    private void save() {
        try {
            EventFormBean bean = new EventFormBean();
            binder.writeBean(bean);
            
            // Save the event first
            EventDraftRecord event = createEventRecord(bean);
            System.out.println("Saving event: " + event.title() + " (ID: " + event.id() + ")");
            EventDraftRecord savedEvent = eventDraftApplicationService.saveEventDraft(event);
            System.out.println("Event saved with ID: " + savedEvent.id());
            
            // Check if this was a new event
            boolean wasNewEvent = originalEvent == null;
            
            // Update originalEvent if this was a new event
            if (wasNewEvent && savedEvent != null) {
                originalEvent = savedEvent;
                
                // Enable other tabs now that the event is saved
                talksTab.setEnabled(true);
                settingsTab.setEnabled(true);
                previewTab.setEnabled(true);
                
                // Remove tooltips
                talksTab.setTooltipText(null);
                settingsTab.setTooltipText(null);
                previewTab.setTooltipText(null);
                
                // Update header to show next step
                setHeaderTitle("Edit Event - Complete Your Setup");
                
                // Update save button text
                saveButton.setText("Save");
                
                // Show success notification
                Notification.show("Event saved! You can now add talks and configure settings.", 
                    3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    
                // Automatically switch to talks tab
                tabs.setSelectedTab(talksTab);
                
                // Initialize the talk list component for the saved event
                createTalkListComponent();
                showTab(1); // Refresh the talks tab content
                
                // Don't close the dialog for new events - let the user continue
                return;
            }
            
            // Save talks if this is an existing event or new event with talks
            if (talkListComponent != null && savedEvent.id() != null) {
                System.out.println("TalkListComponent exists, saving talks...");
                talkListComponent.saveTalks(savedEvent.id());
            } else {
                System.out.println("TalkListComponent is " + (talkListComponent == null ? "null" : "not null") + 
                                   ", savedEvent.id() is " + savedEvent.id());
            }
            
            Notification.show("Event saved successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            
            refreshCallback.run();
            // Only close for existing events
            if (!wasNewEvent) {
                close();
            }
        } catch (ValidationException e) {
            Notification.show("Please fix the validation errors", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } catch (Exception e) {
            e.printStackTrace();
            Notification.show("Error saving event: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private void markReadyToPublish() {
        try {
            if (originalEvent != null && originalEvent.id() != null) {
                eventDraftApplicationService.markReadyToPublish(originalEvent.id());
                Notification.show("Event marked as ready to publish", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                refreshCallback.run();
                close();
            }
        } catch (Exception e) {
            Notification.show("Error updating event: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private EventDraftRecord createEventRecord(EventFormBean bean) {
        OffsetDateTime startDateTime = bean.getStartDateTime() != null 
            ? bean.getStartDateTime().atOffset(ZoneOffset.systemDefault().getRules().getOffset(bean.getStartDateTime()))
            : null;
            
        String venueId = "Online".equals(bean.getVenueType()) ? "online" : null;
        
        Double feeAmount = null;
        if (bean.getFeeAmount() != null && !bean.getFeeAmount().isEmpty()) {
            try {
                feeAmount = Double.parseDouble(bean.getFeeAmount());
            } catch (NumberFormatException e) {
                // Ignore
            }
        }
        
        if (originalEvent != null) {
            return new EventDraftRecord(
                originalEvent.id(),
                bean.getTitle(),
                bean.getDescription(),
                startDateTime,
                bean.getDuration(),
                venueId,
                bean.getHowToFindUs(),
                originalEvent.latitude(),
                originalEvent.longitude(),
                bean.getStatus() != null ? bean.getStatus() : EventDraftRecord.EventDraftStatus.DRAFT,
                originalEvent.publishStatus(),
                bean.getQuestion(),
                bean.isSelfRsvp(),
                originalEvent.featuredPhotoId(),
                originalEvent.eventHosts(),
                originalEvent.topics(),
                originalEvent.attributes(),
                originalEvent.speakerName(),
                originalEvent.speakerBio(),
                originalEvent.speakerCompany(),
                bean.isPaidEvent(),
                feeAmount,
                bean.getFeeCurrency(),
                bean.getFeeDescription(),
                originalEvent.rsvpOpenTime(),
                originalEvent.rsvpCloseTime(),
                bean.getGuestLimit(),
                bean.isAllowGuests(),
                originalEvent.createdAt(),
                originalEvent.updatedAt(),
                originalEvent.meetupEventId(),
                originalEvent.meetupEventUrl(),
                originalEvent.meetupId(),
                originalEvent.syncStatus(),
                originalEvent.lastSyncedAt(),
                originalEvent.token(),
                originalEvent.prizesEnabled(),
                originalEvent.raffleExecutedAt(),
                originalEvent.prizes(),
                originalEvent.talks(),
                originalEvent.participants()
            );
        } else {
            return new EventDraftRecord(
                null,
                bean.getTitle(),
                bean.getDescription(),
                startDateTime,
                bean.getDuration(),
                venueId,
                bean.getHowToFindUs(),
                null, null, // lat/lng
                EventDraftRecord.EventDraftStatus.DRAFT,
                "DRAFT",
                bean.getQuestion(),
                bean.isSelfRsvp(),
                null, // featuredPhotoId
                List.of(), // eventHosts
                List.of(), // topics
                List.of(), // attributes
                null, null, null, // speaker info
                bean.isPaidEvent(),
                feeAmount,
                bean.getFeeCurrency(),
                bean.getFeeDescription(),
                null, null, // RSVP times
                bean.getGuestLimit(),
                bean.isAllowGuests(),
                OffsetDateTime.now(),
                OffsetDateTime.now(),
                null, null, // Meetup info
                null, // meetupId
                EventDraftRecord.SyncStatus.NOT_SYNCED,
                null, // lastSyncedAt
                null, // token
                false, // prizesEnabled
                null, // raffleExecutedAt
                List.of(), // prizes
                List.of(), // talks
                List.of() // participants
            );
        }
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
        private Integer guestLimit;
        private boolean allowGuests;
        private boolean isPaidEvent;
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
        public void setPaidEvent(boolean paidEvent) { isPaidEvent = paidEvent; }
        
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