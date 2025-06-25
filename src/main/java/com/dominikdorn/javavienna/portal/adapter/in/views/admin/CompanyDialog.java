package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.dominikdorn.javavienna.portal.adapter.in.views.components.ImageUploadField;
import java.time.LocalDateTime;
import java.util.function.Consumer;
import java.util.UUID;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

public class CompanyDialog extends Dialog {
    
    private final Binder<CompanyFormBean> binder = new Binder<>(CompanyFormBean.class);
    private final CompanyRecord originalCompany;
    private final Consumer<CompanyRecord> saveHandler;
    private final ImageUploadField logoImageField;
    
    public CompanyDialog(CompanyRecord company, Consumer<CompanyRecord> saveHandler, ImageServicePort imageService) {
        this.originalCompany = company;
        this.saveHandler = saveHandler;
        this.logoImageField = new ImageUploadField(imageService, ImageUploadField.CropConfig.FREE, false);
        this.logoImageField.setOnImageChange(image -> {
            if (binder.getBean() != null) {
                binder.getBean().setLogoImageUuid(image != null ? image.uuid() : null);
            }
        });
        
        setHeaderTitle(company == null ? "Add Company" : "Edit Company");
        setModal(true);
        setDraggable(true);
        setResizable(true);
        setWidth("600px");
        
        add(createForm());
        
        Button saveButton = new Button("Save", e -> save());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", e -> close());
        
        getFooter().add(cancelButton, saveButton);
        
        if (company != null) {
            populateForm();
        }
    }
    
    private FormLayout createForm() {
        FormLayout form = new FormLayout();
        
        TextField nameField = new TextField("Company Name");
        nameField.setRequiredIndicatorVisible(true);
        nameField.setWidthFull();
        binder.forField(nameField)
            .asRequired("Company name is required")
            .withValidator(name -> name.length() <= 255, "Name must be less than 255 characters")
            .bind(CompanyFormBean::getName, CompanyFormBean::setName);
        
        TextField logoUrlField = new TextField("Logo URL");
        logoUrlField.setWidthFull();
        logoUrlField.setPlaceholder("https://example.com/logo.png");
        logoUrlField.setVisible(false); // Hide the URL field, keep for backward compatibility
        binder.forField(logoUrlField)
            .withValidator(url -> url == null || url.isEmpty() || url.length() <= 500, 
                "URL must be less than 500 characters")
            .bind(CompanyFormBean::getLogoUrl, CompanyFormBean::setLogoUrl);
        
        TextField websiteUrlField = new TextField("Website URL");
        websiteUrlField.setWidthFull();
        websiteUrlField.setPlaceholder("https://example.com");
        binder.forField(websiteUrlField)
            .withValidator(url -> url == null || url.isEmpty() || url.length() <= 500, 
                "URL must be less than 500 characters")
            .bind(CompanyFormBean::getWebsiteUrl, CompanyFormBean::setWebsiteUrl);
        
        TextArea descriptionArea = new TextArea("Description");
        descriptionArea.setWidthFull();
        descriptionArea.setHeight("150px");
        descriptionArea.setMaxLength(5000);
        binder.bind(descriptionArea, CompanyFormBean::getDescription, CompanyFormBean::setDescription);
        
        form.add(nameField, 2);
        form.add(logoImageField, 2);
        form.add(websiteUrlField, 2);
        form.add(descriptionArea, 2);
        
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("500px", 2)
        );
        
        return form;
    }
    
    private void populateForm() {
        CompanyFormBean bean = new CompanyFormBean();
        bean.setName(originalCompany.name());
        bean.setLogoUrl(originalCompany.logoUrl());
        bean.setLogoImageUuid(originalCompany.logoImageUuid());
        bean.setWebsiteUrl(originalCompany.websiteUrl());
        bean.setDescription(originalCompany.description());
        binder.setBean(bean);
        
        // Set the image in the upload field if available
        if (originalCompany.logoImageUuid() != null) {
            logoImageField.setImage(originalCompany.logoImageUuid());
        }
    }
    
    private void save() {
        try {
            CompanyFormBean bean = new CompanyFormBean();
            binder.writeBean(bean);
            
            CompanyRecord company;
            if (originalCompany == null) {
                company = new CompanyRecord(
                    null,
                    bean.getName(),
                    bean.getLogoUrl(),
                    logoImageField.getCurrentImageUuid(),
                    bean.getWebsiteUrl(),
                    bean.getDescription(),
                    LocalDateTime.now(),
                    LocalDateTime.now()
                );
            } else {
                company = new CompanyRecord(
                    originalCompany.id(),
                    bean.getName(),
                    bean.getLogoUrl(),
                    logoImageField.getCurrentImageUuid(),
                    bean.getWebsiteUrl(),
                    bean.getDescription(),
                    originalCompany.createdAt(),
                    LocalDateTime.now()
                );
            }
            
            saveHandler.accept(company);
            fireEvent(new SaveEvent(this));
            close();
        } catch (ValidationException e) {
            Notification.show("Please check the form for errors", 3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } catch (Exception e) {
            Notification.show("Error saving company: " + e.getMessage(), 5000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    public void addSaveListener(ComponentEventListener<SaveEvent> listener) {
        addListener(SaveEvent.class, listener);
    }
    
    public static class SaveEvent extends ComponentEvent<CompanyDialog> {
        public SaveEvent(CompanyDialog source) {
            super(source, false);
        }
    }
    
    // Form bean for data binding
    private static class CompanyFormBean {
        private String name;
        private String logoUrl;
        private UUID logoImageUuid;
        private String websiteUrl;
        private String description;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getLogoUrl() { return logoUrl; }
        public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
        
        public String getWebsiteUrl() { return websiteUrl; }
        public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public UUID getLogoImageUuid() { return logoImageUuid; }
        public void setLogoImageUuid(UUID logoImageUuid) { this.logoImageUuid = logoImageUuid; }
    }
}