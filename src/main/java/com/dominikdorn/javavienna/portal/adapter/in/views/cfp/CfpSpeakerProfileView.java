package com.dominikdorn.javavienna.portal.adapter.in.views.cfp;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;
import com.dominikdorn.javavienna.portal.security.data.KeycloakUser;
import com.dominikdorn.javavienna.portal.usecase.cfp.ManageSpeakerProfileUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AccessAnnotationChecker;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.OffsetDateTime;

@Route(value = "cfp/speaker-profile", layout = MainLayout.class)
@PageTitle("Speaker Profile - Call for Papers")
@RolesAllowed({"USER", "SPEAKER", "ADMIN"})
public class CfpSpeakerProfileView extends VerticalLayout implements AfterNavigationObserver {
    
    private static final Logger logger = LoggerFactory.getLogger(CfpSpeakerProfileView.class);
    
    private final ManageSpeakerProfileUseCase manageSpeakerProfileUseCase;
    
    private final TextField nameField = new TextField("Full Name");
    private final TextField emailField = new TextField("Email Address");
    private final TextArea bioArea = new TextArea("Speaker Bio");
    private final TextField githubField = new TextField("GitHub Username");
    private final TextField linkedinField = new TextField("LinkedIn URL");
    private final TextField twitterField = new TextField("Twitter/X Username");
    private final TextField profilePicField = new TextField("Profile Picture URL");
    
    private final Binder<SpeakerProfileFormData> binder = new Binder<>(SpeakerProfileFormData.class);
    private CfpSpeakerProfileRecord currentProfile;
    
    public CfpSpeakerProfileView(ManageSpeakerProfileUseCase manageSpeakerProfileUseCase) {
        this.manageSpeakerProfileUseCase = manageSpeakerProfileUseCase;
        
        setSizeFull();
        setPadding(true);
        setMaxWidth("800px");
        getStyle().set("margin", "0 auto");
        
        setupForm();
        setupBinder();
    }
    
    private void setupForm() {
        // Header
        H1 title = new H1("Speaker Profile");
        title.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        
        Paragraph intro = new Paragraph(
            "Create or update your speaker profile. This information will be used for your talk proposals and public speaker pages."
        );
        intro.addClassNames(LumoUtility.Margin.Bottom.LARGE);
        
        // Form layout
        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("600px", 2)
        );
        
        // Configure fields
        nameField.setRequired(true);
        nameField.setPlaceholder("John Doe");
        
        emailField.setRequired(true);
        emailField.setPlaceholder("john.doe@example.com");
        
        bioArea.setRequired(true);
        bioArea.setPlaceholder("Tell us about yourself, your experience, and areas of expertise...");
        bioArea.setHeight("200px");
        bioArea.setMaxLength(2000);
        bioArea.setValueChangeMode(ValueChangeMode.EAGER);
        bioArea.addValueChangeListener(e -> {
            bioArea.setHelperText(e.getValue().length() + "/2000 characters");
        });
        
        githubField.setPlaceholder("johndoe (without @)");
        githubField.setPrefixComponent(new Span("@"));
        
        linkedinField.setPlaceholder("https://linkedin.com/in/johndoe");
        
        twitterField.setPlaceholder("johndoe (without @)");
        twitterField.setPrefixComponent(new Span("@"));
        
        profilePicField.setPlaceholder("https://example.com/profile.jpg");
        profilePicField.setHelperText("URL to your profile picture (JPEG, PNG)");
        
        formLayout.add(nameField, emailField);
        formLayout.add(bioArea, 2);
        formLayout.add(githubField, linkedinField);
        formLayout.add(twitterField, profilePicField);
        
        // Buttons
        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.addClassNames(LumoUtility.Margin.Top.LARGE);
        
        Button saveButton = new Button("Save Profile", e -> saveProfile());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", e -> {
            getUI().ifPresent(ui -> ui.navigate(CfpDashboardView.class));
        });
        
        buttonLayout.add(saveButton, cancelButton);
        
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
            "Your speaker profile is required before you can submit talk proposals. " +
            "You can update this information at any time."
        );
        infoText.addClassNames(LumoUtility.FontSize.SMALL);
        
        infoBox.add(infoIcon, new Span(" "), infoText);
        
        // Add all components
        add(title, intro, formLayout, buttonLayout, infoBox);
    }
    
    private void setupBinder() {
        binder.forField(nameField)
            .asRequired("Name is required")
            .bind(SpeakerProfileFormData::getName, SpeakerProfileFormData::setName);
        
        binder.forField(emailField)
            .asRequired("Email is required")
            .withValidator(new EmailValidator("Please enter a valid email address"))
            .bind(SpeakerProfileFormData::getEmail, SpeakerProfileFormData::setEmail);
        
        binder.forField(bioArea)
            .asRequired("Bio is required")
            .withValidator(value -> value.length() >= 50, "Bio must be at least 50 characters")
            .bind(SpeakerProfileFormData::getBio, SpeakerProfileFormData::setBio);
        
        binder.forField(githubField)
            .bind(SpeakerProfileFormData::getGithubHandle, SpeakerProfileFormData::setGithubHandle);
        
        binder.forField(linkedinField)
            .bind(SpeakerProfileFormData::getLinkedinUrl, SpeakerProfileFormData::setLinkedinUrl);
        
        binder.forField(twitterField)
            .bind(SpeakerProfileFormData::getTwitterHandle, SpeakerProfileFormData::setTwitterHandle);
        
        binder.forField(profilePicField)
            .bind(SpeakerProfileFormData::getProfilePicUrl, SpeakerProfileFormData::setProfilePicUrl);
    }
    
    private void saveProfile() {
        try {
            SpeakerProfileFormData formData = new SpeakerProfileFormData();
            binder.writeBean(formData);
            
            // Get current user
            KeycloakUser currentUser = (KeycloakUser) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
            
            CfpSpeakerProfileRecord profile = new CfpSpeakerProfileRecord(
                currentProfile != null ? currentProfile.id() : null,
                currentUser.getId(),
                formData.getName(),
                formData.getEmail(),
                formData.getBio(),
                formData.getGithubHandle(),
                formData.getLinkedinUrl(),
                formData.getTwitterHandle(),
                formData.getProfilePicUrl(),
                currentProfile != null ? currentProfile.speakerId() : null,
                currentProfile != null ? currentProfile.createdAt() : OffsetDateTime.now(),
                OffsetDateTime.now()
            );
            
            CfpSpeakerProfileRecord savedProfile = manageSpeakerProfileUseCase.saveProfile(profile);
            currentProfile = savedProfile;
            
            Notification notification = Notification.show(
                "Speaker profile saved successfully!",
                3000,
                Notification.Position.TOP_CENTER
            );
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            
            // Navigate to dashboard
            getUI().ifPresent(ui -> ui.navigate(CfpDashboardView.class));
            
        } catch (ValidationException e) {
            Notification.show("Please fix the validation errors", 3000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } catch (Exception e) {
            logger.error("Error saving speaker profile", e);
            Notification.show("Error saving profile: " + e.getMessage(), 3000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        // Load existing profile if it exists
        KeycloakUser currentUser = (KeycloakUser) SecurityContextHolder.getContext()
            .getAuthentication().getPrincipal();
        
        try {
            currentProfile = manageSpeakerProfileUseCase.getProfileByUserId(currentUser.getId())
                .orElse(null);
            
            if (currentProfile != null) {
                SpeakerProfileFormData formData = new SpeakerProfileFormData();
                formData.setName(currentProfile.name());
                formData.setEmail(currentProfile.email());
                formData.setBio(currentProfile.bio());
                formData.setGithubHandle(currentProfile.githubHandle());
                formData.setLinkedinUrl(currentProfile.linkedinUrl());
                formData.setTwitterHandle(currentProfile.twitterHandle());
                formData.setProfilePicUrl(currentProfile.profilePicUrl());
                
                binder.readBean(formData);
            } else {
                // Pre-fill with user's Keycloak data
                nameField.setValue(currentUser.getName());
                emailField.setValue(currentUser.getEmail());
            }
        } catch (Exception e) {
            logger.error("Error loading speaker profile", e);
        }
    }
    
    // Form data class
    public static class SpeakerProfileFormData {
        private String name;
        private String email;
        private String bio;
        private String githubHandle;
        private String linkedinUrl;
        private String twitterHandle;
        private String profilePicUrl;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
        
        public String getGithubHandle() { return githubHandle; }
        public void setGithubHandle(String githubHandle) { this.githubHandle = githubHandle; }
        
        public String getLinkedinUrl() { return linkedinUrl; }
        public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
        
        public String getTwitterHandle() { return twitterHandle; }
        public void setTwitterHandle(String twitterHandle) { this.twitterHandle = twitterHandle; }
        
        public String getProfilePicUrl() { return profilePicUrl; }
        public void setProfilePicUrl(String profilePicUrl) { this.profilePicUrl = profilePicUrl; }
    }
}