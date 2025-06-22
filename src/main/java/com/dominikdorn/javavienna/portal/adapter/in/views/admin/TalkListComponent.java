package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.usecase.admin.company.ManageSpeakerCompanyUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompaniesForSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetAllCompaniesUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.CheckSpeakerNameExistsUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.SaveSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetAllActiveSpeakersUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.UpdateSpeakerBadgesUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakersByIdsUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.DisplaySpeakerBadgeListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.GetBadgesForSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DisplayTalkListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.CreateTalkUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.UpdateTalkUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DeleteTalkUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.ReorderTalksUseCase;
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
    private final CheckSpeakerNameExistsUseCase checkSpeakerNameExistsUseCase;
    private final SaveSpeakerUseCase saveSpeakerUseCase;
    private final GetAllActiveSpeakersUseCase getAllActiveSpeakersUseCase;
    private final UpdateSpeakerBadgesUseCase updateSpeakerBadgesUseCase;
    private final GetSpeakersByIdsUseCase getSpeakersByIdsUseCase;
    private final ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase;
    private final GetCompaniesForSpeakerUseCase getCompaniesForSpeakerUseCase;
    private final GetAllCompaniesUseCase getAllCompaniesUseCase;
    private final GetCompanyByIdUseCase getCompanyByIdUseCase;
    private final DisplaySpeakerBadgeListUseCase displaySpeakerBadgeListUseCase;
    private final GetBadgesForSpeakerUseCase getBadgesForSpeakerUseCase;
    private final DisplayTalkListUseCase displayTalkListUseCase;
    private final CreateTalkUseCase createTalkUseCase;
    private final UpdateTalkUseCase updateTalkUseCase;
    private final DeleteTalkUseCase deleteTalkUseCase;
    private final ReorderTalksUseCase reorderTalksUseCase;
    private final String eventDescription;
    
    private TalkRecord draggedItem;

    public TalkListComponent(Long eventDraftId, String eventDescription, 
                           CheckSpeakerNameExistsUseCase checkSpeakerNameExistsUseCase,
                           SaveSpeakerUseCase saveSpeakerUseCase,
                           GetAllActiveSpeakersUseCase getAllActiveSpeakersUseCase,
                           UpdateSpeakerBadgesUseCase updateSpeakerBadgesUseCase,
                           GetSpeakersByIdsUseCase getSpeakersByIdsUseCase,
                           ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase,
                           GetCompaniesForSpeakerUseCase getCompaniesForSpeakerUseCase,
                           GetAllCompaniesUseCase getAllCompaniesUseCase,
                           GetCompanyByIdUseCase getCompanyByIdUseCase,
                           DisplaySpeakerBadgeListUseCase displaySpeakerBadgeListUseCase,
                           GetBadgesForSpeakerUseCase getBadgesForSpeakerUseCase,
                           DisplayTalkListUseCase displayTalkListUseCase,
                           CreateTalkUseCase createTalkUseCase,
                           UpdateTalkUseCase updateTalkUseCase,
                           DeleteTalkUseCase deleteTalkUseCase,
                           ReorderTalksUseCase reorderTalksUseCase) {
        this.eventDraftId = eventDraftId;
        this.eventDescription = eventDescription;
        this.checkSpeakerNameExistsUseCase = checkSpeakerNameExistsUseCase;
        this.saveSpeakerUseCase = saveSpeakerUseCase;
        this.getAllActiveSpeakersUseCase = getAllActiveSpeakersUseCase;
        this.updateSpeakerBadgesUseCase = updateSpeakerBadgesUseCase;
        this.getSpeakersByIdsUseCase = getSpeakersByIdsUseCase;
        this.manageSpeakerCompanyUseCase = manageSpeakerCompanyUseCase;
        this.getCompaniesForSpeakerUseCase = getCompaniesForSpeakerUseCase;
        this.getAllCompaniesUseCase = getAllCompaniesUseCase;
        this.getCompanyByIdUseCase = getCompanyByIdUseCase;
        this.displaySpeakerBadgeListUseCase = displaySpeakerBadgeListUseCase;
        this.getBadgesForSpeakerUseCase = getBadgesForSpeakerUseCase;
        this.displayTalkListUseCase = displayTalkListUseCase;
        this.createTalkUseCase = createTalkUseCase;
        this.updateTalkUseCase = updateTalkUseCase;
        this.deleteTalkUseCase = deleteTalkUseCase;
        this.reorderTalksUseCase = reorderTalksUseCase;
        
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
        List<SpeakerRecord> speakers = getSpeakersByIdsUseCase.execute(
            new GetSpeakersByIdsUseCase.Input(talk.speakerIds()));
        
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
            checkSpeakerNameExistsUseCase,
            saveSpeakerUseCase,
            getAllActiveSpeakersUseCase,
            updateSpeakerBadgesUseCase,
            getSpeakersByIdsUseCase,
            manageSpeakerCompanyUseCase,
            getCompaniesForSpeakerUseCase,
            getAllCompaniesUseCase,
            getCompanyByIdUseCase,
            displaySpeakerBadgeListUseCase,
            getBadgesForSpeakerUseCase,
            updatedTalk -> {
                if (talk == null) {
                    // New talk - save it immediately if we have an event ID
                    if (eventDraftId != null && eventDraftId > 0) {
                        CreateTalkUseCase.Input input = new CreateTalkUseCase.Input(
                            eventDraftId,
                            updatedTalk.title(),
                            updatedTalk.description(),
                            updatedTalk.speakerIds()
                        );
                        CreateTalkUseCase.Result result = createTalkUseCase.execute(input);
                        
                        if (result.success()) {
                            talks.add(result.talk());
                            Notification.show("Talk created successfully", 3000, Notification.Position.BOTTOM_CENTER)
                                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                        } else {
                            Notification.show("Error creating talk: " + result.errorMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                            talks.add(updatedTalk); // Add to list anyway for now
                        }
                    } else {
                        talks.add(updatedTalk);
                    }
                } else {
                    // Update existing talk - save it immediately
                    if (updatedTalk.id() != null) {
                        UpdateTalkUseCase.Input input = new UpdateTalkUseCase.Input(
                            updatedTalk.id(),
                            updatedTalk.title(),
                            updatedTalk.description(),
                            updatedTalk.speakerIds()
                        );
                        UpdateTalkUseCase.Result result = updateTalkUseCase.execute(input);
                        
                        if (result.success()) {
                            int index = talks.indexOf(talk);
                            if (index >= 0) {
                                talks.set(index, result.talk());
                            }
                            Notification.show("Talk updated successfully", 3000, Notification.Position.BOTTOM_CENTER)
                                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                        } else {
                            Notification.show("Error updating talk: " + result.errorMessage(), 5000, Notification.Position.BOTTOM_CENTER)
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
            DeleteTalkUseCase.Result result = deleteTalkUseCase.execute(talk.id());
            
            if (result.success()) {
                Notification.show("Talk deleted", 3000, Notification.Position.BOTTOM_CENTER);
            } else {
                Notification.show("Error deleting talk: " + result.errorMessage(), 5000, Notification.Position.BOTTOM_CENTER)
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
        if (eventDraftId == null || eventDraftId <= 0) {
            return;
        }
        
        // Get the IDs of talks in their current order
        List<Long> talkIds = talks.stream()
            .map(TalkRecord::id)
            .filter(id -> id != null)
            .collect(Collectors.toList());
            
        if (talkIds.isEmpty()) {
            return;
        }
        
        ReorderTalksUseCase.Input input = new ReorderTalksUseCase.Input(eventDraftId, talkIds);
        ReorderTalksUseCase.Result result = reorderTalksUseCase.execute(input);
        
        if (result.success()) {
            Notification.show("Talk order updated", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } else {
            Notification.show("Error updating talk order: " + result.errorMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}