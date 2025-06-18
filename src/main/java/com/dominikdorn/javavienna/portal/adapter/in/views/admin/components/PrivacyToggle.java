package com.dominikdorn.javavienna.portal.adapter.in.views.admin.components;

import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.shared.Registration;

import java.util.function.Consumer;

/**
 * A toggle component for enabling/disabling privacy mode to hide sensitive data during screen sharing
 */
public class PrivacyToggle extends HorizontalLayout {
    
    public static class PrivacyModeChangedEvent extends ComponentEvent<PrivacyToggle> {
        private final boolean privacyMode;
        
        public PrivacyModeChangedEvent(PrivacyToggle source, boolean fromClient, boolean privacyMode) {
            super(source, fromClient);
            this.privacyMode = privacyMode;
        }
        
        public boolean isPrivacyMode() {
            return privacyMode;
        }
    }
    
    private final Checkbox privacyCheckbox;
    private final Icon privacyIcon;
    private final Span privacyLabel;
    
    public PrivacyToggle() {
        this("Privacy Mode", true);
    }
    
    public PrivacyToggle(String label, boolean defaultPrivacyMode) {
        privacyIcon = new Icon(VaadinIcon.EYE_SLASH);
        privacyIcon.setSize("16px");
        
        privacyLabel = new Span(label);
        
        privacyCheckbox = new Checkbox();
        privacyCheckbox.setValue(defaultPrivacyMode);
        privacyCheckbox.addValueChangeListener(event -> {
            updateIcon(event.getValue());
            fireEvent(new PrivacyModeChangedEvent(this, event.isFromClient(), event.getValue()));
        });
        
        // Set initial icon
        updateIcon(defaultPrivacyMode);
        
        // Style the component
        setAlignItems(Alignment.CENTER);
        setSpacing(false);
        getStyle()
            .set("padding", "8px 12px")
            .set("border", "1px solid var(--lumo-contrast-20pct)")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("background", "var(--lumo-contrast-5pct)");
        
        add(privacyIcon, privacyLabel, privacyCheckbox);
    }
    
    private void updateIcon(boolean privacyMode) {
        if (privacyMode) {
            privacyIcon.setIcon(VaadinIcon.EYE_SLASH);
            privacyIcon.setColor("var(--lumo-success-color)");
            privacyCheckbox.getElement().setAttribute("title", "Privacy mode enabled - sensitive data is hidden");
        } else {
            privacyIcon.setIcon(VaadinIcon.EYE);
            privacyIcon.setColor("var(--lumo-error-color)");
            privacyCheckbox.getElement().setAttribute("title", "Privacy mode disabled - all data is visible");
        }
    }
    
    /**
     * Get the current privacy mode state
     * 
     * @return true if privacy mode is enabled
     */
    public boolean isPrivacyMode() {
        return privacyCheckbox.getValue();
    }
    
    /**
     * Set the privacy mode state
     * 
     * @param privacyMode true to enable privacy mode
     */
    public void setPrivacyMode(boolean privacyMode) {
        privacyCheckbox.setValue(privacyMode);
    }
    
    /**
     * Add a simple consumer for privacy mode changes
     * 
     * @param consumer the consumer to call when privacy mode changes
     * @return registration for removing the listener
     */
    public Registration addPrivacyModeChangedListener(Consumer<Boolean> consumer) {
        return addListener(PrivacyModeChangedEvent.class, event -> consumer.accept(event.isPrivacyMode()));
    }
}