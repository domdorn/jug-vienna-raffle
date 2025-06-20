package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SpeakerBadgeApplicationService;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class SpeakerDialog extends Dialog {

    private final TextField nameField = new TextField("Name");
    private final TextField companyField = new TextField("Company (legacy text)");
    private final TextField titleField = new TextField("Title");
    
    // New company management fields
    private final Grid<CompanyRelationship> companyGrid = new Grid<>(CompanyRelationship.class);
    private final ComboBox<CompanyRecord> companyComboBox = new ComboBox<>("Add Company");
    private final TextField jobTitleField = new TextField("Job Title");
    private final DatePicker startDatePicker = new DatePicker("Start Date");
    private final DatePicker endDatePicker = new DatePicker("End Date");
    private final List<CompanyRelationship> companyRelationships = new ArrayList<>();
    private final TextField profilePicUrlField = new TextField("Profile Picture URL");
    private final TextArea bioField = new TextArea("Bio");
    private final TextField linkedinUrlField = new TextField("LinkedIn URL");
    private final TextField twitterHandleField = new TextField("Twitter Handle");
    private final TextField githubHandleField = new TextField("GitHub Handle");
    private final TextField websiteUrlField = new TextField("Website URL");
    private final MultiSelectComboBox<SpeakerBadgeRecord> badgesField = new MultiSelectComboBox<>("Badges");
    
    private final Binder<SpeakerFormBean> binder = new Binder<>(SpeakerFormBean.class);
    private final Consumer<SpeakerWithCompanies> saveHandler;
    private final SpeakerApplicationService speakerApplicationService;
    private final CompanyApplicationService companyApplicationService;
    private final SpeakerBadgeApplicationService badgeApplicationService;
    private SpeakerRecord originalSpeaker;

    public SpeakerDialog(SpeakerRecord speaker, Consumer<SpeakerWithCompanies> saveHandler, 
                        SpeakerApplicationService speakerApplicationService,
                        CompanyApplicationService companyApplicationService,
                        SpeakerBadgeApplicationService badgeApplicationService) {
        this.saveHandler = saveHandler;
        this.speakerApplicationService = speakerApplicationService;
        this.companyApplicationService = companyApplicationService;
        this.badgeApplicationService = badgeApplicationService;
        this.originalSpeaker = speaker;
        
        setHeaderTitle(speaker == null ? "Add Speaker" : "Edit Speaker");
        setModal(true);
        setDraggable(false);
        setResizable(false);
        setWidth("800px");
        setMaxHeight("90vh");
        
        add(createFormLayout());
        
        Button saveButton = new Button("Save", e -> save());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", e -> close());
        
        getFooter().add(cancelButton, saveButton);
        
        configureBinder();
        
        if (speaker != null) {
            populateForm(speaker);
            loadCompanyRelationships(speaker.id());
            loadSpeakerBadges(speaker.id());
        }
        
        loadAvailableBadges();
    }
    
    private void loadCompanyRelationships(Long speakerId) {
        if (speakerId != null) {
            List<SpeakerCompanyRecord> speakerCompanies = companyApplicationService.getCompaniesForSpeaker(speakerId);
            companyRelationships.clear();
            for (SpeakerCompanyRecord sc : speakerCompanies) {
                Optional<CompanyRecord> company = companyApplicationService.getCompanyById(sc.companyId());
                company.ifPresent(c -> companyRelationships.add(new CompanyRelationship(sc, c)));
            }
            companyGrid.setItems(companyRelationships);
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
        
        badgesField.setWidthFull();
        badgesField.setItemLabelGenerator(SpeakerBadgeRecord::name);
        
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
        formLayout.add(badgesField, 2);
        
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
        
        // Company management section
        H3 companyHeader = new H3("Company Affiliations");
        companyHeader.getStyle().set("margin-top", "var(--lumo-space-m)");
        companyHeader.getStyle().set("margin-bottom", "0");
        
        configureCompanyGrid();
        configureCompanyForm();
        
        HorizontalLayout companyFormLayout = new HorizontalLayout();
        companyFormLayout.setWidthFull();
        companyFormLayout.setAlignItems(FlexComponent.Alignment.END);
        companyFormLayout.add(companyComboBox, jobTitleField, startDatePicker, endDatePicker);
        
        Button addCompanyButton = new Button("Add", VaadinIcon.PLUS.create());
        addCompanyButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addCompanyButton.addClickListener(e -> addCompanyRelationship());
        companyFormLayout.add(addCompanyButton);
        
        VerticalLayout layout = new VerticalLayout(
            formLayout, 
            socialHeader, 
            socialLayout,
            companyHeader,
            companyFormLayout,
            companyGrid
        );
        layout.setPadding(false);
        layout.setSpacing(true);
        
        return layout;
    }
    
    private void configureCompanyGrid() {
        companyGrid.removeAllColumns();
        companyGrid.setHeight("200px");
        
        companyGrid.addColumn(cr -> cr.company.name())
            .setHeader("Company")
            .setFlexGrow(1);
            
        companyGrid.addColumn(cr -> cr.speakerCompany.jobTitle())
            .setHeader("Job Title")
            .setFlexGrow(1);
            
        companyGrid.addColumn(cr -> {
            String dateRange = "";
            if (cr.speakerCompany.startDate() != null) {
                dateRange = cr.speakerCompany.startDate().toString();
            }
            if (cr.speakerCompany.endDate() != null) {
                dateRange += " - " + cr.speakerCompany.endDate().toString();
            } else if (Boolean.TRUE.equals(cr.speakerCompany.current())) {
                dateRange += " - Present";
            }
            return dateRange;
        }).setHeader("Period").setAutoWidth(true);
        
        companyGrid.addComponentColumn(cr -> {
            Button removeButton = new Button(VaadinIcon.TRASH.create());
            removeButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            removeButton.addClickListener(e -> {
                companyRelationships.remove(cr);
                companyGrid.setItems(companyRelationships);
            });
            return removeButton;
        }).setHeader("Actions").setAutoWidth(true);
    }
    
    private void configureCompanyForm() {
        // Load all companies for the combo box
        List<CompanyRecord> allCompanies = companyApplicationService.getAllCompanies();
        companyComboBox.setItems(allCompanies);
        companyComboBox.setItemLabelGenerator(CompanyRecord::name);
        companyComboBox.setWidthFull();
        
        jobTitleField.setWidthFull();
        startDatePicker.setWidthFull();
        endDatePicker.setWidthFull();
        
        // Set end date to null when marking as current
        endDatePicker.addValueChangeListener(e -> {
            if (e.getValue() == null) {
                startDatePicker.setMax(LocalDate.now());
            } else {
                startDatePicker.setMax(e.getValue());
            }
        });
        
        startDatePicker.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                endDatePicker.setMin(e.getValue());
            }
        });
    }
    
    private void addCompanyRelationship() {
        CompanyRecord selectedCompany = companyComboBox.getValue();
        if (selectedCompany == null) {
            Notification.show("Please select a company", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        
        // Check if already exists
        boolean alreadyExists = companyRelationships.stream()
            .anyMatch(cr -> cr.company.id().equals(selectedCompany.id()) && 
                           cr.speakerCompany.startDate() != null &&
                           cr.speakerCompany.startDate().equals(startDatePicker.getValue()));
                           
        if (alreadyExists) {
            Notification.show("This company affiliation already exists", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        
        // Create new relationship
        SpeakerCompanyRecord newRelation = new SpeakerCompanyRecord(
            null, // ID will be set when saved
            originalSpeaker != null ? originalSpeaker.id() : null,
            selectedCompany.id(),
            startDatePicker.getValue(),
            endDatePicker.getValue(),
            jobTitleField.getValue(),
            endDatePicker.getValue() == null, // is current if no end date
            null, // createdAt
            null  // updatedAt
        );
        
        companyRelationships.add(new CompanyRelationship(newRelation, selectedCompany));
        companyGrid.setItems(companyRelationships);
        
        // Clear form
        companyComboBox.clear();
        jobTitleField.clear();
        startDatePicker.clear();
        endDatePicker.clear();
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
            
            // Pass speaker, company relationships, and badges to the save handler
            Set<SpeakerBadgeRecord> selectedBadges = badgesField.getValue();
            saveHandler.accept(new SpeakerWithCompanies(speaker, companyRelationships, selectedBadges));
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
    
    private void loadAvailableBadges() {
        List<SpeakerBadgeRecord> allBadges = badgeApplicationService.getAllBadges();
        badgesField.setItems(allBadges);
    }
    
    private void loadSpeakerBadges(Long speakerId) {
        if (speakerId != null) {
            List<SpeakerBadgeRecord> speakerBadges = badgeApplicationService.getBadgesForSpeaker(speakerId);
            badgesField.setValue(new HashSet<>(speakerBadges));
        }
    }
    
    // Inner class to hold company relationship data
    public static class CompanyRelationship {
        public final SpeakerCompanyRecord speakerCompany;
        public final CompanyRecord company;
        
        public CompanyRelationship(SpeakerCompanyRecord speakerCompany, CompanyRecord company) {
            this.speakerCompany = speakerCompany;
            this.company = company;
        }
    }
    
    // Record to hold speaker and company relationships together
    public record SpeakerWithCompanies(SpeakerRecord speaker, List<CompanyRelationship> companyRelationships, Set<SpeakerBadgeRecord> badges) {}
}