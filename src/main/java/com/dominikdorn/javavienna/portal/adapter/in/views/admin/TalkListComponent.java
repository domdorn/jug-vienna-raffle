package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.port.in.TalkApplicationService;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SpeakerBadgeApplicationService;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.dnd.GridDropLocation;
import com.vaadin.flow.component.grid.dnd.GridDropMode;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TalkListComponent extends VerticalLayout {

    private final Grid<TalkRecord> talkGrid = new Grid<>(TalkRecord.class);
    private final List<TalkRecord> talks = new ArrayList<>();
    private final Map<Long, List<SpeakerRecord>> speakerCache = new HashMap<>();
    
    private final Long eventDraftId;
    private final SpeakerApplicationService speakerApplicationService;
    private final TalkApplicationService talkApplicationService;
    private final CompanyApplicationService companyApplicationService;
    private final SpeakerBadgeApplicationService speakerBadgeApplicationService;
    private final String eventDescription;
    
    private TalkRecord draggedItem;

    public TalkListComponent(Long eventDraftId, String eventDescription, 
                           SpeakerApplicationService speakerApplicationService, 
                           TalkApplicationService talkApplicationService,
                           CompanyApplicationService companyApplicationService,
                           SpeakerBadgeApplicationService speakerBadgeApplicationService) {
        this.eventDraftId = eventDraftId;
        this.eventDescription = eventDescription;
        this.speakerApplicationService = speakerApplicationService;
        this.talkApplicationService = talkApplicationService;
        this.companyApplicationService = companyApplicationService;
        this.speakerBadgeApplicationService = speakerBadgeApplicationService;
        
        setSizeFull();
        setPadding(false);
        
        configureGrid();
        
        Button addButton = new Button("Add Talk", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openTalkDialog(null));
        
        HorizontalLayout toolbar = new HorizontalLayout(addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.END);
        
        add(toolbar, talkGrid);
    }
    
    private void configureGrid() {
        talkGrid.removeAllColumns();
        talkGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        
        // Drag handle column
        talkGrid.addComponentColumn(talk -> {
            Icon dragHandle = VaadinIcon.MENU.create();
            dragHandle.getStyle().set("cursor", "move");
            return dragHandle;
        }).setWidth("50px").setFlexGrow(0);
        
        // Order column
        talkGrid.addColumn(talk -> talks.indexOf(talk) + 1)
            .setHeader("#")
            .setWidth("50px")
            .setFlexGrow(0);
        
        // Title column
        talkGrid.addColumn(TalkRecord::title)
            .setHeader("Title")
            .setAutoWidth(true);
        
        // Duration column
        talkGrid.addColumn(talk -> talk.durationMinutes() + " min")
            .setHeader("Duration")
            .setWidth("100px")
            .setFlexGrow(0);
        
        // Speakers column
        talkGrid.addColumn(new ComponentRenderer<>(talk -> {
            List<SpeakerRecord> speakers = getSpeakersForTalk(talk);
            if (speakers.isEmpty()) {
                Span noSpeakers = new Span("No speakers");
                noSpeakers.getStyle().set("color", "var(--lumo-secondary-text-color)");
                return noSpeakers;
            }
            
            HorizontalLayout speakerLayout = new HorizontalLayout();
            speakerLayout.setSpacing(false);
            speakers.forEach(speaker -> {
                Span badge = new Span(speaker.getDisplayName());
                badge.getElement().getThemeList().add("badge");
                badge.getElement().getThemeList().add("pill");
                speakerLayout.add(badge);
            });
            return speakerLayout;
        })).setHeader("Speakers").setAutoWidth(true);
        
        // Resources column
        talkGrid.addColumn(new ComponentRenderer<>(talk -> {
            HorizontalLayout resourceLayout = new HorizontalLayout();
            resourceLayout.setSpacing(false);
            
            if (talk.resources() != null && !talk.resources().isEmpty()) {
                // Count resources by type
                Map<TalkResourceRecord.ResourceType, Integer> resourceCounts = talk.resources().stream()
                    .collect(Collectors.groupingBy(
                        TalkResourceRecord::resourceType,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                    ));
                
                // Show slides icon if present
                if (resourceCounts.containsKey(TalkResourceRecord.ResourceType.SLIDES)) {
                    Icon slidesIcon = VaadinIcon.PRESENTATION.create();
                    slidesIcon.setSize("16px");
                    int count = resourceCounts.get(TalkResourceRecord.ResourceType.SLIDES);
                    slidesIcon.setTooltipText(count > 1 ? count + " slide decks" : "Has slides");
                    slidesIcon.getStyle().set("color", "var(--lumo-primary-color)");
                    resourceLayout.add(slidesIcon);
                }
                
                // Show code icon if present
                if (resourceCounts.containsKey(TalkResourceRecord.ResourceType.CODE)) {
                    Icon codeIcon = VaadinIcon.CODE.create();
                    codeIcon.setSize("16px");
                    int count = resourceCounts.get(TalkResourceRecord.ResourceType.CODE);
                    codeIcon.setTooltipText(count > 1 ? count + " code repositories" : "Has source code");
                    codeIcon.getStyle().set("color", "var(--lumo-primary-color)");
                    resourceLayout.add(codeIcon);
                }
                
                // Show video icon if present
                if (resourceCounts.containsKey(TalkResourceRecord.ResourceType.VIDEO)) {
                    Icon videoIcon = VaadinIcon.MOVIE.create();
                    videoIcon.setSize("16px");
                    int count = resourceCounts.get(TalkResourceRecord.ResourceType.VIDEO);
                    videoIcon.setTooltipText(count > 1 ? count + " videos" : "Has video");
                    videoIcon.getStyle().set("color", "var(--lumo-primary-color)");
                    resourceLayout.add(videoIcon);
                }
            }
            
            if (resourceLayout.getComponentCount() == 0) {
                Span noResources = new Span("-");
                noResources.getStyle().set("color", "var(--lumo-secondary-text-color)");
                return noResources;
            }
            
            return resourceLayout;
        })).setHeader("Resources").setWidth("120px").setFlexGrow(0);
        
        // Actions column
        talkGrid.addComponentColumn(talk -> {
            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            editButton.setTooltipText("Edit");
            editButton.addClickListener(e -> openTalkDialog(talk));
            
            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteButton.setTooltipText("Delete");
            deleteButton.addClickListener(e -> confirmDelete(talk));
            
            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Actions").setAutoWidth(true).setFlexGrow(0);
        
        // Configure drag and drop
        talkGrid.setDropMode(GridDropMode.BETWEEN);
        talkGrid.setRowsDraggable(true);
        
        talkGrid.addDragStartListener(e -> {
            draggedItem = e.getDraggedItems().get(0);
        });
        
        talkGrid.addDropListener(e -> {
            TalkRecord targetTalk = e.getDropTargetItem().orElse(null);
            GridDropLocation dropLocation = e.getDropLocation();
            
            if (targetTalk == null || draggedItem == null) {
                return;
            }
            
            int draggedIndex = talks.indexOf(draggedItem);
            int targetIndex = talks.indexOf(targetTalk);
            
            if (draggedIndex < 0 || targetIndex < 0) {
                return;
            }
            
            // Remove dragged item
            talks.remove(draggedIndex);
            
            // Calculate new position
            int newIndex = targetIndex;
            if (dropLocation == GridDropLocation.BELOW) {
                newIndex = draggedIndex < targetIndex ? targetIndex : targetIndex + 1;
            } else if (dropLocation == GridDropLocation.ABOVE) {
                newIndex = draggedIndex < targetIndex ? targetIndex - 1 : targetIndex;
            }
            
            // Insert at new position
            talks.add(newIndex, draggedItem);
            
            // Update order indices and save if we have an event ID
            if (eventDraftId != null && eventDraftId > 0) {
                updateTalkOrderIndices();
                saveTalkOrder();
            }
            
            // Update grid
            talkGrid.setItems(talks);
        });
        
        talkGrid.addDragEndListener(e -> {
            draggedItem = null;
        });
        
        talkGrid.setSizeFull();
        
        // Set initial items
        talkGrid.setItems(talks);
    }
    
    private List<SpeakerRecord> getSpeakersForTalk(TalkRecord talk) {
        if (talk.speakerIds() == null || talk.speakerIds().isEmpty()) {
            return List.of();
        }
        
        // Check cache first
        if (talk.id() != null && speakerCache.containsKey(talk.id())) {
            return speakerCache.get(talk.id());
        }
        
        // Load speakers
        List<SpeakerRecord> speakers = speakerApplicationService.getSpeakersByIds(talk.speakerIds());
        
        // Cache if talk has ID
        if (talk.id() != null) {
            speakerCache.put(talk.id(), speakers);
        }
        
        return speakers;
    }
    
    private void openTalkDialog(TalkRecord talk) {
        TalkDialog dialog = new TalkDialog(
            talk,
            eventDescription,
            speakerApplicationService,
            companyApplicationService,
            speakerBadgeApplicationService,
            updatedTalk -> {
                if (talk == null) {
                    // New talk - save it immediately if we have an event ID
                    if (eventDraftId != null && eventDraftId > 0) {
                        try {
                            TalkRecord savedTalk = talkApplicationService.saveTalk(updatedTalk, eventDraftId);
                            talks.add(savedTalk);
                            Notification.show("Talk created successfully", 3000, Notification.Position.BOTTOM_CENTER)
                                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                        } catch (Exception e) {
                            Notification.show("Error creating talk: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                            talks.add(updatedTalk); // Add to list anyway for now
                        }
                    } else {
                        talks.add(updatedTalk);
                    }
                } else {
                    // Update existing talk - save it immediately
                    if (updatedTalk.id() != null) {
                        try {
                            TalkRecord savedTalk = talkApplicationService.updateTalk(updatedTalk);
                            int index = talks.indexOf(talk);
                            if (index >= 0) {
                                talks.set(index, savedTalk);
                            }
                            Notification.show("Talk updated successfully", 3000, Notification.Position.BOTTOM_CENTER)
                                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                        } catch (Exception e) {
                            Notification.show("Error updating talk: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                            int index = talks.indexOf(talk);
                            if (index >= 0) {
                                talks.set(index, updatedTalk); // Update in list anyway
                            }
                        }
                    } else {
                        int index = talks.indexOf(talk);
                        if (index >= 0) {
                            talks.set(index, updatedTalk);
                        }
                    }
                }
                // Clear cache for this talk
                if (updatedTalk.id() != null) {
                    speakerCache.remove(updatedTalk.id());
                }
                // Refresh grid by setting items again
                talkGrid.setItems(talks);
            }
        );
        dialog.open();
    }
    
    private void confirmDelete(TalkRecord talk) {
        ConfirmDialog dialog = new ConfirmDialog(
            "Delete Talk",
            "Are you sure you want to delete \"" + talk.title() + "\"?",
            "Delete",
            e -> deleteTalk(talk),
            "Cancel",
            e -> {}
        );
        dialog.setConfirmButtonTheme("error primary");
        dialog.open();
    }
    
    private void deleteTalk(TalkRecord talk) {
        talks.remove(talk);
        talkGrid.setItems(talks);
        
        // If talk has ID, delete from database
        if (talk.id() != null && eventDraftId != null) {
            try {
                talkApplicationService.deleteTalk(talk.id());
                Notification.show("Talk deleted", 3000, Notification.Position.BOTTOM_CENTER);
            } catch (Exception e) {
                Notification.show("Error deleting talk: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        }
    }
    
    public void setTalks(List<TalkRecord> talks) {
        this.talks.clear();
        if (talks != null) {
            this.talks.addAll(talks);
            // Preload speakers for all talks
            talks.forEach(this::getSpeakersForTalk);
        }
        talkGrid.setItems(this.talks);
    }
    
    public List<TalkRecord> getTalks() {
        return new ArrayList<>(talks);
    }
    
    private void updateTalkOrderIndices() {
        for (int i = 0; i < talks.size(); i++) {
            TalkRecord talk = talks.get(i);
            if (talk.orderIndex() != i + 1) {
                // Create updated talk with new order index
                TalkRecord updatedTalk = talk.withOrderIndex(i + 1);
                talks.set(i, updatedTalk);
            }
        }
    }
    
    private void saveTalkOrder() {
        try {
            for (TalkRecord talk : talks) {
                if (talk.id() != null) {
                    talkApplicationService.updateTalk(talk);
                }
            }
            Notification.show("Talk order updated", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show("Error updating talk order: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    public void saveTalks(Long eventId) {
        if (eventId == null) {
            Notification.show("Cannot save talks: Event ID is null", 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        
        try {
            // Log for debugging
            System.out.println("Saving " + talks.size() + " talks for event ID: " + eventId);
            
            // Get current talk IDs from database
            List<Long> existingTalkIds = talkApplicationService.getTalksByEventId(eventId).stream()
                .map(TalkRecord::id)
                .collect(Collectors.toList());
            
            // Save or update talks
            for (int i = 0; i < talks.size(); i++) {
                TalkRecord talk = talks.get(i);
                System.out.println("Saving talk: " + talk.title() + " (ID: " + talk.id() + ")");
                
                TalkRecord updatedTalk = talk.withOrderIndex(i + 1);
                
                TalkRecord saved = talkApplicationService.saveTalk(updatedTalk, eventId);
                System.out.println("Saved talk with ID: " + saved.id());
                talks.set(i, saved);
                
                // Remove from existing list if present
                if (saved.id() != null) {
                    existingTalkIds.remove(saved.id());
                }
            }
            
            // Delete any talks that were removed
            for (Long talkId : existingTalkIds) {
                System.out.println("Deleting removed talk with ID: " + talkId);
                talkApplicationService.deleteTalk(talkId);
            }
            
            if (talks.isEmpty()) {
                System.out.println("No talks to save for event ID: " + eventId);
            } else {
                Notification.show("Successfully saved " + talks.size() + " talk(s)", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            Notification.show("Error saving talks: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}