package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

import java.util.function.Consumer;

public class SpeakerDialog extends Dialog {

    private final TextField nameField = new TextField("Name");
    private final TextField companyField = new TextField("Company");
    private final TextField titleField = new TextField("Title");
    private final TextField profilePicUrlField = new TextField("Profile Picture URL");
    private final TextArea bioField = new TextArea("Bio");
    private final TextField linkedinUrlField = new TextField("LinkedIn URL");
    private final TextField twitterHandleField = new TextField("Twitter Handle");
    private final TextField githubHandleField = new TextField("GitHub Handle");
    private final TextField websiteUrlField = new TextField("Website URL");
    
    private final Binder<SpeakerFormBean> binder = new Binder<>(SpeakerFormBean.class);
    private final Consumer<SpeakerRecord> saveHandler;
    private final SpeakerApplicationService speakerApplicationService;
    private SpeakerRecord originalSpeaker;

    public SpeakerDialog(SpeakerRecord speaker, Consumer<SpeakerRecord> saveHandler, SpeakerApplicationService speakerApplicationService) {
        this.saveHandler = saveHandler;
        this.speakerApplicationService = speakerApplicationService;
        this.originalSpeaker = speaker;
        
        setHeaderTitle(speaker == null ? "Add Speaker" : "Edit Speaker");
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
        
        if (speaker != null) {
            populateForm(speaker);
        }
    }
    
    private VerticalLayout createFormLayout() {
        nameField.setRequired(true);
        nameField.setWidthFull();
        
        companyField.setWidthFull();
        titleField.setWidthFull();
        profilePicUrlField.setWidthFull();
        profilePicUrlField.setPlaceholder("https://example.com/profile.jpg");
        
        bioField.setWidthFull();
        bioField.setHeight("100px");
        
        linkedinUrlField.setWidthFull();
        linkedinUrlField.setPlaceholder("https://linkedin.com/in/username");
        
        twitterHandleField.setWidthFull();
        twitterHandleField.setPlaceholder("@username");
        
        githubHandleField.setWidthFull();
        githubHandleField.setPlaceholder("username");
        
        websiteUrlField.setWidthFull();
        websiteUrlField.setPlaceholder("https://example.com");
        
        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("500px", 2)
        );
        
        formLayout.add(nameField, 2);
        formLayout.add(companyField);
        formLayout.add(titleField);
        formLayout.add(profilePicUrlField, 2);
        formLayout.add(bioField, 2);
        
        H3 socialHeader = new H3("Social Media");
        socialHeader.getStyle().set("margin-top", "var(--lumo-space-m)");
        socialHeader.getStyle().set("margin-bottom", "0");
        
        FormLayout socialLayout = new FormLayout();
        socialLayout.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("500px", 2)
        );
        socialLayout.add(linkedinUrlField);
        socialLayout.add(twitterHandleField);
        socialLayout.add(githubHandleField);
        socialLayout.add(websiteUrlField);
        
        VerticalLayout layout = new VerticalLayout(formLayout, socialHeader, socialLayout);
        layout.setPadding(false);
        layout.setSpacing(true);
        
        return layout;
    }
    
    private void configureBinder() {
        binder.forField(nameField)
            .asRequired("Name is required")
            .withValidator(name -> name.length() <= 255, "Name must be less than 255 characters")
            .withValidator(name -> {
                // Check uniqueness
                if (originalSpeaker != null && originalSpeaker.name().equals(name)) {
                    return true; // Same name as original is OK
                }
                return !speakerApplicationService.existsByNameAndNotId(name, 
                    originalSpeaker != null ? originalSpeaker.id() : null);
            }, "A speaker with this name already exists")
            .bind(SpeakerFormBean::getName, SpeakerFormBean::setName);
            
        binder.forField(companyField)
            .withValidator(company -> company == null || company.length() <= 255, 
                "Company must be less than 255 characters")
            .bind(SpeakerFormBean::getCompany, SpeakerFormBean::setCompany);
            
        binder.forField(titleField)
            .withValidator(title -> title == null || title.length() <= 255, 
                "Title must be less than 255 characters")
            .bind(SpeakerFormBean::getTitle, SpeakerFormBean::setTitle);
            
        binder.forField(profilePicUrlField)
            .withValidator(url -> url == null || url.isEmpty() || isValidUrl(url), 
                "Please enter a valid URL")
            .bind(SpeakerFormBean::getProfilePicUrl, SpeakerFormBean::setProfilePicUrl);
            
        binder.bind(bioField, SpeakerFormBean::getBio, SpeakerFormBean::setBio);
        
        binder.forField(linkedinUrlField)
            .withValidator(url -> url == null || url.isEmpty() || isValidUrl(url), 
                "Please enter a valid URL")
            .bind(SpeakerFormBean::getLinkedinUrl, SpeakerFormBean::setLinkedinUrl);
            
        binder.bind(twitterHandleField, SpeakerFormBean::getTwitterHandle, SpeakerFormBean::setTwitterHandle);
        binder.bind(githubHandleField, SpeakerFormBean::getGithubHandle, SpeakerFormBean::setGithubHandle);
        
        binder.forField(websiteUrlField)
            .withValidator(url -> url == null || url.isEmpty() || isValidUrl(url), 
                "Please enter a valid URL")
            .bind(SpeakerFormBean::getWebsiteUrl, SpeakerFormBean::setWebsiteUrl);
    }
    
    private boolean isValidUrl(String url) {
        try {
            new java.net.URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void populateForm(SpeakerRecord speaker) {
        SpeakerFormBean bean = new SpeakerFormBean();
        bean.setName(speaker.name());
        bean.setCompany(speaker.company());
        bean.setTitle(speaker.title());
        bean.setProfilePicUrl(speaker.profilePicUrl());
        bean.setBio(speaker.bio());
        bean.setLinkedinUrl(speaker.linkedinUrl());
        bean.setTwitterHandle(speaker.twitterHandle());
        bean.setGithubHandle(speaker.githubHandle());
        bean.setWebsiteUrl(speaker.websiteUrl());
        
        binder.setBean(bean);
    }
    
    private void save() {
        try {
            SpeakerFormBean bean = new SpeakerFormBean();
            binder.writeBean(bean);
            
            SpeakerRecord speaker;
            if (originalSpeaker == null) {
                // Creating new speaker
                speaker = SpeakerRecord.createNew(
                    bean.getName(),
                    bean.getBio(),
                    bean.getProfilePicUrl(),
                    bean.getCompany(),
                    bean.getTitle()
                );
                // Add social media info
                speaker = new SpeakerRecord(
                    null,
                    bean.getName(),
                    bean.getBio(),
                    bean.getProfilePicUrl(),
                    bean.getCompany(),
                    bean.getTitle(),
                    bean.getLinkedinUrl(),
                    bean.getTwitterHandle(),
                    bean.getGithubHandle(),
                    bean.getWebsiteUrl(),
                    true,
                    speaker.createdAt(),
                    speaker.updatedAt()
                );
            } else {
                // Updating existing speaker
                speaker = new SpeakerRecord(
                    originalSpeaker.id(),
                    bean.getName(),
                    bean.getBio(),
                    bean.getProfilePicUrl(),
                    bean.getCompany(),
                    bean.getTitle(),
                    bean.getLinkedinUrl(),
                    bean.getTwitterHandle(),
                    bean.getGithubHandle(),
                    bean.getWebsiteUrl(),
                    originalSpeaker.active(),
                    originalSpeaker.createdAt(),
                    originalSpeaker.updatedAt()
                );
            }
            
            saveHandler.accept(speaker);
            close();
        } catch (ValidationException e) {
            Notification.show("Please fix the validation errors", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    // Form bean for data binding
    public static class SpeakerFormBean {
        private String name;
        private String company;
        private String title;
        private String profilePicUrl;
        private String bio;
        private String linkedinUrl;
        private String twitterHandle;
        private String githubHandle;
        private String websiteUrl;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getProfilePicUrl() { return profilePicUrl; }
        public void setProfilePicUrl(String profilePicUrl) { this.profilePicUrl = profilePicUrl; }
        
        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
        
        public String getLinkedinUrl() { return linkedinUrl; }
        public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
        
        public String getTwitterHandle() { return twitterHandle; }
        public void setTwitterHandle(String twitterHandle) { this.twitterHandle = twitterHandle; }
        
        public String getGithubHandle() { return githubHandle; }
        public void setGithubHandle(String githubHandle) { this.githubHandle = githubHandle; }
        
        public String getWebsiteUrl() { return websiteUrl; }
        public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }
    }
}