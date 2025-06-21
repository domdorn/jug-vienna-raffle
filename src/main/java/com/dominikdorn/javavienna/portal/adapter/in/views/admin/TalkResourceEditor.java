package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;

import java.util.ArrayList;
import java.util.List;

public class TalkResourceEditor extends VerticalLayout {
    
    private final List<ResourceItem> resourceItems = new ArrayList<>();
    private final VerticalLayout resourceContainer = new VerticalLayout();
    
    public TalkResourceEditor() {
        setSpacing(false);
        setPadding(false);
        
        resourceContainer.setSpacing(false);
        resourceContainer.setPadding(false);
        resourceContainer.setWidthFull();
        
        Button addButton = new Button("Add Resource", new Icon(VaadinIcon.PLUS));
        addButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        addButton.addClickListener(e -> addResourceItem(null));
        
        add(resourceContainer, addButton);
    }
    
    public void setResources(List<TalkResourceRecord> resources) {
        resourceItems.clear();
        resourceContainer.removeAll();
        
        if (resources != null) {
            resources.forEach(this::addResourceItem);
        }
    }
    
    public List<TalkResourceRecord> getResources() {
        List<TalkResourceRecord> resources = new ArrayList<>();
        for (int i = 0; i < resourceItems.size(); i++) {
            ResourceItem item = resourceItems.get(i);
            if (!item.urlField.getValue().trim().isEmpty()) {
                resources.add(TalkResourceRecord.createNew(
                    null, // talkId will be set when saving
                    item.typeSelect.getValue(),
                    item.urlField.getValue().trim(),
                    item.titleField.getValue().trim(),
                    i // orderIndex
                ));
            }
        }
        return resources;
    }
    
    private void addResourceItem(TalkResourceRecord resource) {
        ResourceItem item = new ResourceItem();
        
        if (resource != null) {
            item.typeSelect.setValue(resource.resourceType());
            item.urlField.setValue(resource.url());
            item.titleField.setValue(resource.title() != null ? resource.title() : "");
        }
        
        resourceItems.add(item);
        resourceContainer.add(item.layout);
    }
    
    private class ResourceItem {
        final HorizontalLayout layout = new HorizontalLayout();
        final Select<TalkResourceRecord.ResourceType> typeSelect = new Select<>();
        final TextField urlField = new TextField();
        final TextField titleField = new TextField();
        final Button removeButton = new Button(new Icon(VaadinIcon.TRASH));
        
        ResourceItem() {
            typeSelect.setItems(TalkResourceRecord.ResourceType.values());
            typeSelect.setItemLabelGenerator(type -> switch(type) {
                case SLIDES -> "Slides";
                case CODE -> "Code";
                case VIDEO -> "Video";
            });
            typeSelect.setValue(TalkResourceRecord.ResourceType.SLIDES);
            typeSelect.setWidth("120px");
            
            urlField.setPlaceholder("URL");
            urlField.setPattern("https?://.+");
            urlField.setRequired(true);
            urlField.setWidth("300px");
            
            titleField.setPlaceholder("Title (optional)");
            titleField.setWidth("200px");
            
            removeButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY_INLINE);
            removeButton.addClickListener(e -> {
                resourceItems.remove(this);
                resourceContainer.remove(layout);
            });
            
            layout.setAlignItems(Alignment.BASELINE);
            layout.add(typeSelect, urlField, titleField, removeButton);
            layout.setWidthFull();
        }
    }
}