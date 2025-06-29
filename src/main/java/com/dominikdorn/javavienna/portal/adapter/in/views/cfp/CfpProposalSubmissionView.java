package com.dominikdorn.javavienna.portal.adapter.in.views.cfp;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalRecord;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.data.KeycloakUser;
import com.dominikdorn.javavienna.portal.usecase.cfp.SubmitCfpProposalUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.*;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.OffsetDateTime;
import java.util.Arrays;

@Route(value = "cfp/submit", layout = MainLayout.class)
@PageTitle("Submit Talk Proposal - Call for Papers")
@RolesAllowed({"USER", "SPEAKER", "ADMIN"})
public class CfpProposalSubmissionView extends VerticalLayout implements HasUrlParameter<Long> {
    
    private static final Logger logger = LoggerFactory.getLogger(CfpProposalSubmissionView.class);
    
    private final SubmitCfpProposalUseCase submitCfpProposalUseCase;
    
    private final TextField titleField = new TextField("Talk Title");
    private final TextArea abstractArea = new TextArea("Abstract");
    private final TextArea descriptionArea = new TextArea("Full Description");
    private final IntegerField durationField = new IntegerField("Duration (minutes)");
    private final ComboBox<CfpProposalRecord.TalkType> talkTypeField = new ComboBox<>("Talk Type");
    private final ComboBox<CfpProposalRecord.DifficultyLevel> difficultyField = new ComboBox<>("Difficulty Level");
    private final TextField tagsField = new TextField("Tags");
    private final TextArea targetAudienceArea = new TextArea("Target Audience");
    private final TextArea prerequisitesArea = new TextArea("Prerequisites");
    private final TextArea speakerNotesArea = new TextArea("Speaker Notes");
    private final TextField slidesUrlField = new TextField("Slides URL");
    private final TextField repoUrlField = new TextField("Repository URL");
    private final IntegerField notificationDaysField = new IntegerField("Notification Days Before Event");
    
    private final Binder<ProposalFormData> binder = new Binder<>(ProposalFormData.class);
    private Long proposalId; // For editing existing proposals
    
    public CfpProposalSubmissionView(SubmitCfpProposalUseCase submitCfpProposalUseCase) {
        this.submitCfpProposalUseCase = submitCfpProposalUseCase;
        
        setSizeFull();
        setPadding(true);
        setMaxWidth("1200px");
        getStyle().set("margin", "0 auto");
        
        setupForm();
        setupBinder();
    }
    
    private void setupForm() {
        // Header
        H1 title = new H1("Submit Talk Proposal");
        title.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        
        Paragraph intro = new Paragraph(
            "Please provide detailed information about your talk proposal. " +
            "The more information you provide, the better we can evaluate your submission."
        );
        intro.addClassNames(LumoUtility.Margin.Bottom.LARGE);
        
        // Form layout
        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("600px", 2)
        );
        
        // Basic Information Section
        H3 basicInfoTitle = new H3("Basic Information");
        basicInfoTitle.addClassNames(LumoUtility.Margin.Top.LARGE, LumoUtility.Margin.Bottom.MEDIUM);
        
        titleField.setRequired(true);
        titleField.setPlaceholder("Enter your talk title");
        
        abstractArea.setRequired(true);
        abstractArea.setPlaceholder("A brief summary of your talk (150-300 words)");
        abstractArea.setHeight("150px");
        abstractArea.setMaxLength(1000);
        abstractArea.setValueChangeMode(ValueChangeMode.EAGER);
        abstractArea.addValueChangeListener(e -> {
            abstractArea.setHelperText(e.getValue().length() + "/1000 characters");
        });
        
        descriptionArea.setRequired(true);
        descriptionArea.setPlaceholder("Full description of your talk, including key points and takeaways");
        descriptionArea.setHeight("200px");
        
        durationField.setRequired(true);
        durationField.setValue(45);
        durationField.setMin(15);
        durationField.setMax(120);
        durationField.setStep(15);
        durationField.setHelperText("Typical talks are 45-60 minutes");
        
        talkTypeField.setRequired(true);
        talkTypeField.setItems(CfpProposalRecord.TalkType.values());
        talkTypeField.setItemLabelGenerator(this::formatTalkType);
        
        difficultyField.setRequired(true);
        difficultyField.setItems(CfpProposalRecord.DifficultyLevel.values());
        difficultyField.setItemLabelGenerator(this::formatDifficultyLevel);
        
        formLayout.add(titleField, 2);
        formLayout.add(abstractArea, 2);
        formLayout.add(descriptionArea, 2);
        formLayout.add(durationField, talkTypeField);
        formLayout.add(difficultyField);
        
        // Audience Information Section
        H3 audienceInfoTitle = new H3("Audience Information");
        audienceInfoTitle.addClassNames(LumoUtility.Margin.Top.LARGE, LumoUtility.Margin.Bottom.MEDIUM);
        
        tagsField.setPlaceholder("java, spring, microservices (comma-separated)");
        tagsField.setHelperText("Add relevant tags to help categorize your talk");
        
        targetAudienceArea.setPlaceholder("Who is this talk for? What will they learn?");
        targetAudienceArea.setHeight("100px");
        
        prerequisitesArea.setPlaceholder("What should attendees know before attending?");
        prerequisitesArea.setHeight("100px");
        
        formLayout.add(tagsField, 2);
        formLayout.add(targetAudienceArea, 2);
        formLayout.add(prerequisitesArea, 2);
        
        // Additional Information Section
        H3 additionalInfoTitle = new H3("Additional Information");
        additionalInfoTitle.addClassNames(LumoUtility.Margin.Top.LARGE, LumoUtility.Margin.Bottom.MEDIUM);
        
        speakerNotesArea.setPlaceholder("Any notes for the organizers (not visible to attendees)");
        speakerNotesArea.setHeight("100px");
        
        slidesUrlField.setPlaceholder("https://example.com/slides");
        repoUrlField.setPlaceholder("https://github.com/username/repo");
        
        notificationDaysField.setValue(30);
        notificationDaysField.setMin(7);
        notificationDaysField.setMax(90);
        notificationDaysField.setHelperText("How many days before the event should we notify you?");
        
        formLayout.add(speakerNotesArea, 2);
        formLayout.add(slidesUrlField, repoUrlField);
        formLayout.add(notificationDaysField);
        
        // Buttons
        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.addClassNames(LumoUtility.Margin.Top.LARGE);
        
        Button submitButton = new Button("Submit Proposal", e -> submitProposal());
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", e -> {
            getUI().ifPresent(ui -> ui.navigate(CfpDashboardView.class));
        });
        
        buttonLayout.add(submitButton, cancelButton);
        
        // Info box
        Div infoBox = new Div();
        infoBox.addClassNames(
            LumoUtility.Padding.MEDIUM,
            LumoUtility.Background.CONTRAST_5,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Margin.Top.LARGE
        );
        
        Icon infoIcon = VaadinIcon.INFO_CIRCLE.create();
        infoIcon.setSize("20px");
        
        Span infoText = new Span(
            "Your proposal will be reviewed by our team. You'll receive a notification " +
            "once a decision has been made. You can track the status of your proposals " +
            "in your dashboard."
        );
        infoText.addClassNames(LumoUtility.FontSize.SMALL);
        
        infoBox.add(infoIcon, new Span(" "), infoText);
        
        // Add all sections to the view
        add(
            title,
            intro,
            basicInfoTitle,
            formLayout,
            audienceInfoTitle,
            additionalInfoTitle,
            buttonLayout,
            infoBox
        );
    }
    
    private void setupBinder() {
        binder.forField(titleField)
            .asRequired("Title is required")
            .bind(ProposalFormData::getTitle, ProposalFormData::setTitle);
        
        binder.forField(abstractArea)
            .asRequired("Abstract is required")
            .withValidator(value -> value.length() >= 100, "Abstract must be at least 100 characters")
            .bind(ProposalFormData::getAbstractText, ProposalFormData::setAbstractText);
        
        binder.forField(descriptionArea)
            .asRequired("Description is required")
            .bind(ProposalFormData::getDescription, ProposalFormData::setDescription);
        
        binder.forField(durationField)
            .asRequired("Duration is required")
            .withValidator(new IntegerRangeValidator("Duration must be between 15 and 120 minutes", 15, 120))
            .bind(ProposalFormData::getDurationMinutes, ProposalFormData::setDurationMinutes);
        
        binder.forField(talkTypeField)
            .asRequired("Talk type is required")
            .bind(ProposalFormData::getTalkType, ProposalFormData::setTalkType);
        
        binder.forField(difficultyField)
            .asRequired("Difficulty level is required")
            .bind(ProposalFormData::getDifficultyLevel, ProposalFormData::setDifficultyLevel);
        
        binder.forField(tagsField)
            .bind(ProposalFormData::getTags, ProposalFormData::setTags);
        
        binder.forField(targetAudienceArea)
            .bind(ProposalFormData::getTargetAudience, ProposalFormData::setTargetAudience);
        
        binder.forField(prerequisitesArea)
            .bind(ProposalFormData::getPrerequisites, ProposalFormData::setPrerequisites);
        
        binder.forField(speakerNotesArea)
            .bind(ProposalFormData::getSpeakerNotes, ProposalFormData::setSpeakerNotes);
        
        binder.forField(slidesUrlField)
            .bind(ProposalFormData::getSlidesUrl, ProposalFormData::setSlidesUrl);
        
        binder.forField(repoUrlField)
            .bind(ProposalFormData::getRepoUrl, ProposalFormData::setRepoUrl);
        
        binder.forField(notificationDaysField)
            .asRequired("Notification days is required")
            .withValidator(new IntegerRangeValidator("Must be between 7 and 90 days", 7, 90))
            .bind(ProposalFormData::getNotificationDaysBefore, ProposalFormData::setNotificationDaysBefore);
    }
    
    private void submitProposal() {
        try {
            ProposalFormData formData = new ProposalFormData();
            binder.writeBean(formData);
            
            // Get current user's email from Keycloak
            KeycloakUser currentUser = (KeycloakUser) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
            String userId = currentUser.getId();
            
            CfpProposalRecord proposal = new CfpProposalRecord(
                proposalId, // null for new proposals
                null, // Will be set by the use case
                formData.getTitle(),
                formData.getAbstractText(),
                formData.getDescription(),
                formData.getDurationMinutes(),
                formData.getTalkType(),
                formData.getDifficultyLevel(),
                formData.getTags(),
                formData.getTargetAudience(),
                formData.getPrerequisites(),
                formData.getSpeakerNotes(),
                formData.getSlidesUrl(),
                formData.getRepoUrl(),
                CfpProposalRecord.ProposalStatus.SUBMITTED,
                null, // reviewNotes
                null, // reviewedBy
                null, // reviewedAt
                formData.getNotificationDaysBefore(),
                OffsetDateTime.now(),
                OffsetDateTime.now()
            );
            
            CfpProposalRecord savedProposal = submitCfpProposalUseCase.submitProposal(userId, proposal);
            
            Notification notification = Notification.show(
                "Proposal submitted successfully!",
                3000,
                Notification.Position.TOP_CENTER
            );
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            
            getUI().ifPresent(ui -> ui.navigate(CfpDashboardView.class));
            
        } catch (ValidationException e) {
            Notification.show("Please fix the validation errors", 3000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } catch (Exception e) {
            logger.error("Error submitting proposal", e);
            Notification.show("Error submitting proposal: " + e.getMessage(), 3000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private String formatTalkType(CfpProposalRecord.TalkType type) {
        return switch (type) {
            case PRESENTATION -> "Presentation";
            case WORKSHOP -> "Workshop";
            case LIGHTNING_TALK -> "Lightning Talk";
            case PANEL -> "Panel Discussion";
            case KEYNOTE -> "Keynote";
        };
    }
    
    private String formatDifficultyLevel(CfpProposalRecord.DifficultyLevel level) {
        return switch (level) {
            case BEGINNER -> "Beginner";
            case INTERMEDIATE -> "Intermediate";
            case ADVANCED -> "Advanced";
            case EXPERT -> "Expert";
        };
    }
    
    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Long proposalId) {
        // This will be used for editing existing proposals
        this.proposalId = proposalId;
        if (proposalId != null) {
            // Load existing proposal data
            // TODO: Implement loading existing proposal
        }
    }
    
    // Form data class
    public static class ProposalFormData {
        private String title;
        private String abstractText;
        private String description;
        private Integer durationMinutes;
        private CfpProposalRecord.TalkType talkType;
        private CfpProposalRecord.DifficultyLevel difficultyLevel;
        private String tags;
        private String targetAudience;
        private String prerequisites;
        private String speakerNotes;
        private String slidesUrl;
        private String repoUrl;
        private Integer notificationDaysBefore;
        
        // Getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getAbstractText() { return abstractText; }
        public void setAbstractText(String abstractText) { this.abstractText = abstractText; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
        
        public CfpProposalRecord.TalkType getTalkType() { return talkType; }
        public void setTalkType(CfpProposalRecord.TalkType talkType) { this.talkType = talkType; }
        
        public CfpProposalRecord.DifficultyLevel getDifficultyLevel() { return difficultyLevel; }
        public void setDifficultyLevel(CfpProposalRecord.DifficultyLevel difficultyLevel) { this.difficultyLevel = difficultyLevel; }
        
        public String getTags() { return tags; }
        public void setTags(String tags) { this.tags = tags; }
        
        public String getTargetAudience() { return targetAudience; }
        public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }
        
        public String getPrerequisites() { return prerequisites; }
        public void setPrerequisites(String prerequisites) { this.prerequisites = prerequisites; }
        
        public String getSpeakerNotes() { return speakerNotes; }
        public void setSpeakerNotes(String speakerNotes) { this.speakerNotes = speakerNotes; }
        
        public String getSlidesUrl() { return slidesUrl; }
        public void setSlidesUrl(String slidesUrl) { this.slidesUrl = slidesUrl; }
        
        public String getRepoUrl() { return repoUrl; }
        public void setRepoUrl(String repoUrl) { this.repoUrl = repoUrl; }
        
        public Integer getNotificationDaysBefore() { return notificationDaysBefore; }
        public void setNotificationDaysBefore(Integer notificationDaysBefore) { this.notificationDaysBefore = notificationDaysBefore; }
    }
}