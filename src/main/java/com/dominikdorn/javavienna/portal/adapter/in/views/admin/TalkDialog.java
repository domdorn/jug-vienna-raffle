package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.usecase.admin.company.ManageSpeakerCompanyUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompaniesForSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetAllCompaniesUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.CheckSpeakerNameExistsUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.SaveSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetAllActiveSpeakersUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.UpdateSpeakerBadgesUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakersByIdsUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.DisplaySpeakerBadgeListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.GetBadgesForSpeakerUseCase;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.SpeakerDialog.SpeakerWithCompanies;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.details.DetailsVariant;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class TalkDialog extends Dialog {
    
    private static final Logger log = LoggerFactory.getLogger(TalkDialog.class);

    private final TextField titleField = new TextField("Talk Title");
    private final TextArea descriptionField = new TextArea("Description");
    private final IntegerField durationField = new IntegerField("Duration (minutes)");
    private final MultiSelectComboBox<SpeakerRecord> speakersField = new MultiSelectComboBox<>("Speakers");
    private final TalkResourceEditor resourceEditor = new TalkResourceEditor();
    private final Select<String> talkLanguageField = new Select<>();
    private final Select<String> slidesLanguageField = new Select<>();
    
    private final Binder<TalkFormBean> binder = new Binder<>(TalkFormBean.class);
    private final Consumer<TalkRecord> saveHandler;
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
    private final TalkRecord originalTalk;
    private final String eventDescription;

    public TalkDialog(TalkRecord talk, String eventDescription, 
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
                     ImageServicePort imageServicePort,
                     Consumer<TalkRecord> saveHandler) {
        this.originalTalk = talk;
        this.eventDescription = eventDescription;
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
        this.saveHandler = saveHandler;
        
        setHeaderTitle(talk == null ? "Add Talk" : "Edit Talk");
        setModal(true);
        setDraggable(false);
        setResizable(false);
        setWidth("600px");
        
        add(createFormLayout());
        
        Button saveButton = new Button("Save", e -> save());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", e -> close());
        
        getFooter().add(cancelButton, saveButton);
        
        configureBinder();
        configureSpeakersField();
        
        if (talk != null) {
            populateForm(talk);
        }
    }
    
    private FormLayout createFormLayout() {
        titleField.setRequired(true);
        titleField.setWidthFull();
        
        descriptionField.setWidthFull();
        descriptionField.setHeight("150px");
        
        durationField.setMin(5);
        durationField.setMax(480);
        durationField.setStepButtonsVisible(true);
        durationField.setValue(60);
        durationField.setWidthFull();
        
        speakersField.setWidthFull();
        speakersField.setPlaceholder("Select speakers...");
        
        // Configure language fields
        talkLanguageField.setLabel("Talk Language");
        talkLanguageField.setItems("en", "de");
        talkLanguageField.setItemLabelGenerator(lang -> switch(lang) {
            case "en" -> "English";
            case "de" -> "German";
            default -> lang;
        });
        talkLanguageField.setValue("en");
        talkLanguageField.setWidthFull();
        
        slidesLanguageField.setLabel("Slides Language");
        slidesLanguageField.setItems("en", "de");
        slidesLanguageField.setItemLabelGenerator(lang -> switch(lang) {
            case "en" -> "English";
            case "de" -> "German";
            default -> lang;
        });
        slidesLanguageField.setValue("en");
        slidesLanguageField.setWidthFull();
        
        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1)
        );
        
        // Add event description details if creating new talk
        if (originalTalk == null && eventDescription != null && !eventDescription.trim().isEmpty()) {
            TextArea eventDescArea = new TextArea();
            eventDescArea.setValue(eventDescription);
            eventDescArea.setReadOnly(true);
            eventDescArea.setMaxHeight("200px");
            eventDescArea.setWidthFull();
            
            Details eventDescDetails = new Details("Event Description (for reference)", eventDescArea);
            eventDescDetails.addThemeVariants(DetailsVariant.SMALL);
            eventDescDetails.setOpened(false);
            formLayout.add(eventDescDetails);
        }
        
        formLayout.add(titleField);
        formLayout.add(descriptionField);
        formLayout.add(durationField);
        formLayout.add(speakersField);
        
        // Add language fields section
        formLayout.add(new Span("Language Settings"));
        formLayout.add(talkLanguageField);
        formLayout.add(slidesLanguageField);
        
        // Add resource links section
        formLayout.add(new Span("Resource Links"));
        formLayout.add(resourceEditor);
        
        // Add link to create new speaker
        Button addSpeakerButton = new Button("Add New Speaker", VaadinIcon.PLUS.create());
        addSpeakerButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        addSpeakerButton.addClickListener(e -> openNewSpeakerDialog());
        
        HorizontalLayout speakerActions = new HorizontalLayout(addSpeakerButton);
        speakerActions.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        formLayout.add(speakerActions);
        
        return formLayout;
    }
    
    private void configureSpeakersField() {
        List<SpeakerRecord> speakers = getAllActiveSpeakersUseCase.execute();
        speakersField.setItems(speakers);
        speakersField.setItemLabelGenerator(SpeakerRecord::getDisplayName);
        
        // Custom renderer to show speaker avatar and name
        speakersField.setRenderer(new ComponentRenderer<>(speaker -> {
            HorizontalLayout layout = new HorizontalLayout();
            layout.setAlignItems(FlexComponent.Alignment.CENTER);
            
            if (speaker.profilePicUrl() != null && !speaker.profilePicUrl().isEmpty()) {
                Avatar avatar = new Avatar();
                avatar.setImage(speaker.profilePicUrl());
                avatar.setName(speaker.name());
                avatar.setThemeName("small");
                layout.add(avatar);
            } else {
                Icon icon = VaadinIcon.USER.create();
                icon.setSize("32px");
                layout.add(icon);
            }
            
            Span name = new Span(speaker.getDisplayName());
            layout.add(name);
            
            return layout;
        }));
    }
    
    private void configureBinder() {
        binder.forField(titleField)
            .asRequired("Title is required")
            .withValidator(title -> title.length() <= 255, "Title must be less than 255 characters")
            .bind(TalkFormBean::getTitle, TalkFormBean::setTitle);
            
        binder.bind(descriptionField, TalkFormBean::getDescription, TalkFormBean::setDescription);
        
        binder.forField(durationField)
            .asRequired("Duration is required")
            .bind(TalkFormBean::getDurationMinutes, TalkFormBean::setDurationMinutes);
            
        binder.bind(speakersField, TalkFormBean::getSpeakers, TalkFormBean::setSpeakers);
        
        binder.bind(talkLanguageField, TalkFormBean::getTalkLanguage, TalkFormBean::setTalkLanguage);
        binder.bind(slidesLanguageField, TalkFormBean::getSlidesLanguage, TalkFormBean::setSlidesLanguage);
    }
    
    private void populateForm(TalkRecord talk) {
        TalkFormBean bean = new TalkFormBean();
        bean.setTitle(talk.title());
        bean.setDescription(talk.description());
        bean.setDurationMinutes(talk.durationMinutes());
        bean.setTalkLanguage(talk.talkLanguage() != null ? talk.talkLanguage() : "en");
        bean.setSlidesLanguage(talk.slidesLanguage() != null ? talk.slidesLanguage() : "en");
        
        // Load speakers
        if (talk.speakerIds() != null && !talk.speakerIds().isEmpty()) {
            List<SpeakerRecord> speakersList = getSpeakersByIdsUseCase.execute(
                new GetSpeakersByIdsUseCase.Input(new ArrayList<>(talk.speakerIds())));
            Set<SpeakerRecord> selectedSpeakers = new HashSet<>(speakersList);
            bean.setSpeakers(selectedSpeakers);
        }
        
        // Load resources
        if (talk.resources() != null) {
            resourceEditor.setResources(talk.resources());
        }
        
        binder.setBean(bean);
    }
    
    private void save() {
        try {
            TalkFormBean bean = new TalkFormBean();
            binder.writeBean(bean);
            
            List<Long> speakerIds = bean.getSpeakers() != null 
                ? bean.getSpeakers().stream().map(SpeakerRecord::id).collect(Collectors.toList())
                : new ArrayList<>();
            
            List<TalkResourceRecord> resources = resourceEditor.getResources();
            
            TalkRecord talk;
            if (originalTalk == null) {
                // Creating new talk
                talk = new TalkRecord(
                    null, // id
                    bean.getTitle(),
                    bean.getDescription(),
                    bean.getDurationMinutes(),
                    null, // Order index will be set by service
                    speakerIds,
                    bean.getTalkLanguage(),
                    bean.getSlidesLanguage(),
                    null, // createdAt
                    null, // updatedAt
                    resources
                );
            } else {
                // Updating existing talk
                talk = new TalkRecord(
                    originalTalk.id(),
                    bean.getTitle(),
                    bean.getDescription(),
                    bean.getDurationMinutes(),
                    originalTalk.orderIndex(),
                    speakerIds,
                    bean.getTalkLanguage(),
                    bean.getSlidesLanguage(),
                    originalTalk.createdAt(),
                    originalTalk.updatedAt(),
                    resources
                );
            }
            
            saveHandler.accept(talk);
            close();
        } catch (ValidationException e) {
            Notification.show("Please fix the validation errors", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private void openNewSpeakerDialog() {
        SpeakerDialog dialog = new SpeakerDialog(
            null,
            speakerWithCompanies -> {
                try {
                    // First save the speaker
                    SaveSpeakerUseCase.Result saveResult = saveSpeakerUseCase.execute(
                        new SaveSpeakerUseCase.Input(speakerWithCompanies.speaker()));
                    if (!saveResult.success()) {
                        throw new Exception(saveResult.errorMessage());
                    }
                    SpeakerRecord saved = saveResult.savedSpeaker();
                    
                    // Then save the company relationships using the saved speaker's ID
                    if (saved.id() != null && !speakerWithCompanies.companyRelationships().isEmpty()) {
                        for (var companyRel : speakerWithCompanies.companyRelationships()) {
                            ManageSpeakerCompanyUseCase.Input addInput = ManageSpeakerCompanyUseCase.Input.add(
                                saved.id(),
                                companyRel.company.id(),
                                companyRel.speakerCompany.jobTitle(),
                                companyRel.speakerCompany.startDate(),
                                companyRel.speakerCompany.endDate()
                            );
                            ManageSpeakerCompanyUseCase.Result addResult = manageSpeakerCompanyUseCase.execute(addInput);
                            if (!addResult.success()) {
                                throw new Exception(addResult.errorMessage());
                            }
                        }
                    }
                    
                    // Save the badges associated with the speaker
                    if (saved.id() != null && !speakerWithCompanies.badges().isEmpty()) {
                        List<Long> badgeIds = speakerWithCompanies.badges().stream()
                            .map(SpeakerBadgeRecord::id)
                            .collect(Collectors.toList());
                        updateSpeakerBadgesUseCase.execute(
                            new UpdateSpeakerBadgesUseCase.Input(saved.id(), badgeIds));
                    }
                    
                    Notification.show("Speaker created successfully", 3000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    
                    // Refresh speakers list and select the new speaker
                    List<SpeakerRecord> speakers = getAllActiveSpeakersUseCase.execute();
                    speakersField.setItems(speakers);
                    
                    // Create a new set with the current selection plus the new speaker
                    Set<SpeakerRecord> currentSelection = new java.util.HashSet<>(speakersField.getValue());
                    currentSelection.add(saved);
                    speakersField.setValue(currentSelection);
                } catch (Exception e) {
                    String errorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                    log.error("Error creating speaker", e);
                    Notification.show("Error creating speaker: " + errorMessage, 5000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            },
            checkSpeakerNameExistsUseCase,
            getCompaniesForSpeakerUseCase,
            getAllCompaniesUseCase,
            getCompanyByIdUseCase,
            displaySpeakerBadgeListUseCase,
            getBadgesForSpeakerUseCase,
            imageServicePort
        );
        dialog.open();
    }
    
    // Form bean for data binding
    public static class TalkFormBean {
        private String title;
        private String description;
        private Integer durationMinutes = 45;
        private Set<SpeakerRecord> speakers;
        private String talkLanguage = "en";
        private String slidesLanguage = "en";
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
        
        public Set<SpeakerRecord> getSpeakers() { return speakers; }
        public void setSpeakers(Set<SpeakerRecord> speakers) { this.speakers = speakers; }
        
        public String getTalkLanguage() { return talkLanguage; }
        public void setTalkLanguage(String talkLanguage) { this.talkLanguage = talkLanguage; }
        
        public String getSlidesLanguage() { return slidesLanguage; }
        public void setSlidesLanguage(String slidesLanguage) { this.slidesLanguage = slidesLanguage; }
    }
}