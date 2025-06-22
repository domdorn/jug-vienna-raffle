package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.CheckBadgeNameUniqueUseCase;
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

import java.util.function.Consumer;

public class SpeakerBadgeDialog extends Dialog {

    private final TextField nameField = new TextField("Name");
    private final TextArea descriptionField = new TextArea("Description");
    private final TextField iconUrlField = new TextField("Icon URL");
    
    private final Binder<SpeakerBadgeFormBean> binder = new Binder<>(SpeakerBadgeFormBean.class);
    private final Consumer<SpeakerBadgeRecord> saveHandler;
    private final CheckBadgeNameUniqueUseCase checkBadgeNameUniqueUseCase;
    private final SpeakerBadgeRecord originalBadge;

    public SpeakerBadgeDialog(SpeakerBadgeRecord badge, 
                            Consumer<SpeakerBadgeRecord> saveHandler,
                            CheckBadgeNameUniqueUseCase checkBadgeNameUniqueUseCase) {
        this.saveHandler = saveHandler;
        this.checkBadgeNameUniqueUseCase = checkBadgeNameUniqueUseCase;
        this.originalBadge = badge;
        
        setHeaderTitle(badge == null ? "Add Speaker Badge" : "Edit Speaker Badge");
        setModal(true);
        setDraggable(false);
        setResizable(false);
        setWidth("500px");
        
        add(createFormLayout());
        
        Button saveButton = new Button("Save", e -> save());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", e -> close());
        
        getFooter().add(cancelButton, saveButton);
        
        configureBinder();
        
        if (badge != null) {
            populateForm(badge);
        }
    }
    
    private FormLayout createFormLayout() {
        nameField.setRequired(true);
        nameField.setWidthFull();
        nameField.setMaxLength(100);
        
        descriptionField.setWidthFull();
        descriptionField.setHeight("100px");
        
        iconUrlField.setWidthFull();
        iconUrlField.setMaxLength(500);
        iconUrlField.setPlaceholder("https://example.com/icon.png");
        
        FormLayout formLayout = new FormLayout();
        formLayout.add(nameField, 2);
        formLayout.add(descriptionField, 2);
        formLayout.add(iconUrlField, 2);
        
        return formLayout;
    }
    
    private void configureBinder() {
        binder.forField(nameField)
            .asRequired("Name is required")
            .withValidator(name -> name != null && !name.trim().isEmpty(), "Name cannot be empty")
            .withValidator(name -> {
                Long excludeId = originalBadge != null ? originalBadge.id() : null;
                CheckBadgeNameUniqueUseCase.Input input = new CheckBadgeNameUniqueUseCase.Input(name, excludeId);
                return checkBadgeNameUniqueUseCase.execute(input);
            }, "A badge with this name already exists")
            .bind(SpeakerBadgeFormBean::getName, SpeakerBadgeFormBean::setName);
            
        binder.bind(descriptionField, SpeakerBadgeFormBean::getDescription, SpeakerBadgeFormBean::setDescription);
        
        binder.forField(iconUrlField)
            .withValidator(url -> url == null || url.isEmpty() || isValidUrl(url), "Invalid URL format")
            .bind(SpeakerBadgeFormBean::getIconUrl, SpeakerBadgeFormBean::setIconUrl);
    }
    
    private boolean isValidUrl(String url) {
        try {
            new java.net.URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void populateForm(SpeakerBadgeRecord badge) {
        SpeakerBadgeFormBean bean = new SpeakerBadgeFormBean();
        bean.setName(badge.name());
        bean.setDescription(badge.description());
        bean.setIconUrl(badge.iconUrl());
        
        binder.setBean(bean);
    }
    
    private void save() {
        try {
            SpeakerBadgeFormBean bean = new SpeakerBadgeFormBean();
            binder.writeBean(bean);
            
            SpeakerBadgeRecord badge;
            if (originalBadge == null) {
                // Creating new badge
                badge = SpeakerBadgeRecord.createNew(
                    bean.getName().trim(),
                    bean.getDescription(),
                    bean.getIconUrl()
                );
            } else {
                // Updating existing badge
                badge = new SpeakerBadgeRecord(
                    originalBadge.id(),
                    bean.getName().trim(),
                    bean.getDescription(),
                    bean.getIconUrl(),
                    originalBadge.createdAt(),
                    originalBadge.updatedAt()
                );
            }
            
            saveHandler.accept(badge);
            close();
        } catch (ValidationException e) {
            Notification.show("Please fix the validation errors", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    // Form bean for data binding
    public static class SpeakerBadgeFormBean {
        private String name;
        private String description;
        private String iconUrl;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getIconUrl() { return iconUrl; }
        public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }
    }
}