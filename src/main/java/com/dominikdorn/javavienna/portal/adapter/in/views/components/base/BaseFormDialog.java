package com.dominikdorn.javavienna.portal.adapter.in.views.components.base;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base class for all form dialogs in the application.
 * Provides consistent layout, validation, and error handling.
 *
 * @param <T> The type of entity being edited in the form
 */
public abstract class BaseFormDialog<T> extends Dialog {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    protected final Binder<T> binder;
    protected final Button saveButton;
    protected final Button cancelButton;
    protected T currentEntity;
    
    /**
     * Creates a new form dialog with the specified title.
     *
     * @param title The dialog title
     */
    protected BaseFormDialog(String title) {
        setHeaderTitle(title);
        setModal(true);
        setCloseOnEsc(false);
        setCloseOnOutsideClick(false);
        setWidth("600px");
        
        // Initialize binder
        this.binder = new Binder<>(getEntityClass());
        
        // Create buttons
        this.saveButton = new Button("Save", e -> handleSave());
        this.saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        this.cancelButton = new Button("Cancel", e -> handleCancel());
        
        // Build dialog content
        add(createContent());
        getFooter().add(createFooter());
        
        // Setup validation
        setupValidation();
    }
    
    /**
     * Opens the dialog for creating a new entity.
     */
    public void openForNew() {
        currentEntity = createNewEntity();
        binder.setBean(currentEntity);
        open();
    }
    
    /**
     * Opens the dialog for editing an existing entity.
     *
     * @param entity The entity to edit
     */
    public void openForEdit(T entity) {
        currentEntity = entity;
        binder.setBean(entity);
        open();
    }
    
    /**
     * Creates the main content of the dialog.
     */
    private Component createContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);
        content.setSizeFull();
        
        Component formContent = createFormContent();
        content.add(formContent);
        
        return content;
    }
    
    /**
     * Creates the footer with action buttons.
     */
    private Component createFooter() {
        HorizontalLayout footer = new HorizontalLayout();
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        footer.setWidthFull();
        footer.add(cancelButton, saveButton);
        return footer;
    }
    
    /**
     * Handles the save action.
     */
    private void handleSave() {
        try {
            // Write changes to the entity
            binder.writeBean(currentEntity);
            
            // Perform the save operation
            onSave(currentEntity);
            
            // Show success notification
            showSuccessNotification("Saved successfully");
            
            // Close the dialog
            close();
            
        } catch (ValidationException e) {
            showErrorNotification("Please fix the validation errors");
        } catch (Exception e) {
            logger.error("Error saving entity", e);
            showErrorNotification("Error saving: " + e.getMessage());
        }
    }
    
    /**
     * Handles the cancel action.
     */
    private void handleCancel() {
        binder.readBean(null);
        close();
    }
    
    /**
     * Shows a success notification.
     */
    protected void showSuccessNotification(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }
    
    /**
     * Shows an error notification.
     */
    protected void showErrorNotification(String message) {
        Notification notification = Notification.show(message, 5000, Notification.Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
    
    /**
     * Gets the class of the entity being edited.
     *
     * @return The entity class
     */
    protected abstract Class<T> getEntityClass();
    
    /**
     * Creates a new instance of the entity.
     *
     * @return A new entity instance
     */
    protected abstract T createNewEntity();
    
    /**
     * Creates the form content.
     *
     * @return The form component
     */
    protected abstract Component createFormContent();
    
    /**
     * Sets up form validation.
     * Override this method to add custom validation.
     */
    protected void setupValidation() {
        // Enable save button only when form is valid
        binder.addStatusChangeListener(e -> 
            saveButton.setEnabled(binder.isValid())
        );
    }
    
    /**
     * Called when the entity should be saved.
     * Implement this method to perform the actual save operation.
     *
     * @param entity The entity to save
     * @throws Exception if the save operation fails
     */
    protected abstract void onSave(T entity) throws Exception;
}