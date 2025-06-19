package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.MeetupImportDialog;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.SyncMembersButton;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.RaffleRecord;
import com.dominikdorn.javavienna.portal.port.in.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Route(value = "admin/events", layout = MainLayout.class)
@PageTitle("Events Administration")
@Menu(order = 1, icon = LineAwesomeIconUrl.CALENDAR_ALT_SOLID, title = "Events")
@AnonymousAllowed
public class EventsConsolidatedView extends VerticalLayout implements BeforeEnterObserver {

    private final Grid<EventDraftRecord> eventGrid = new Grid<>(EventDraftRecord.class);
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    
    private final EventDraftApplicationService eventDraftApplicationService;
    private final TalkApplicationService talkApplicationService;
    private final SpeakerApplicationService speakerApplicationService;
    private final DescriptionGeneratorService descriptionGenerator;
    private final MeetupApplicationService meetupService;
    private final MeetupAPIService meetupAPIService;
    private final ParticipantApplicationService participantApplicationService;
    private final RaffleApplicationService raffleService;
    
    private List<EventDraftRecord> allEvents;

    public EventsConsolidatedView(
            EventDraftApplicationService eventDraftApplicationService, 
            TalkApplicationService talkApplicationService,
            SpeakerApplicationService speakerApplicationService,
            DescriptionGeneratorService descriptionGenerator, 
            MeetupApplicationService meetupService,
            MeetupAPIService meetupAPIService,
            ParticipantApplicationService participantApplicationService,
            RaffleApplicationService raffleService) {
        this.eventDraftApplicationService = eventDraftApplicationService;
        this.talkApplicationService = talkApplicationService;
        this.speakerApplicationService = speakerApplicationService;
        this.descriptionGenerator = descriptionGenerator;
        this.meetupService = meetupService;
        this.meetupAPIService = meetupAPIService;
        this.participantApplicationService = participantApplicationService;
        this.raffleService = raffleService;

        H2 header = new H2("Events Administration");
        header.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.MEDIUM);

        configureGrid();
        configureFilters();

        // Create toolbar with all buttons
        HorizontalLayout toolbar = createToolbar();

        add(header, toolbar, eventGrid);
        setSizeFull();

        refreshEvents();
    }
    
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Check if we're coming from the EventListView with a meetupId parameter
        event.getLocation().getQueryParameters().getParameters().forEach((key, values) -> {
            if ("meetupId".equals(key) && !values.isEmpty()) {
                String meetupId = values.get(0);
                // Check if we already have an EventDraft for this meetupId
                eventDraftApplicationService.getEventDraftByMeetupEventId(meetupId).ifPresentOrElse(
                    eventDraft -> {
                        // Open the existing event draft for editing
                        openEventDialog(eventDraft);
                    },
                    () -> {
                        // Create a new event draft from the imported event
                        createEventDraftFromMeetupId(meetupId);
                    }
                );
            }
        });
    }
    
    private HorizontalLayout createToolbar() {
        Button addButton = new Button("Create Event", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openEventDialog(null));

        Button importMeetupButton = new Button("Import from Meetup", VaadinIcon.DOWNLOAD.create());
        importMeetupButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        importMeetupButton.addClickListener(e -> openImportDialog());

        Button refreshButton = new Button("Refresh", VaadinIcon.REFRESH.create());
        refreshButton.addClickListener(e -> refreshEvents());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, statusFilter, addButton, importMeetupButton, refreshButton);
        toolbar.setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        toolbar.expand(searchField);
        toolbar.setWidthFull();

        return toolbar;
    }
    
    private void createEventDraftFromMeetupId(String meetupId) {
        // Find the event entity by meetupId and convert it to EventDraftRecord
        eventDraftApplicationService.getEventDraftByMeetupEventId(meetupId).ifPresent(this::openEventDialog);
    }

    private void configureGrid() {
        eventGrid.removeAllColumns();
        
        // Status column
        eventGrid.addColumn(new ComponentRenderer<>(event -> {
            Span badge = new Span(getStatusLabel(event.status()));
            badge.getElement().getThemeList().add("badge");
            
            switch (event.status()) {
                case DRAFT:
                    badge.getElement().getThemeList().add("contrast");
                    break;
                case READY_TO_PUBLISH:
                    badge.getElement().getThemeList().add("primary");
                    break;
                case PUBLISHED:
                    badge.getElement().getThemeList().add("success");
                    break;
                case PUBLISH_FAILED:
                    badge.getElement().getThemeList().add("error");
                    break;
            }
            return badge;
        })).setHeader("Status").setAutoWidth(true).setFlexGrow(0);

        eventGrid.addColumn(EventDraftRecord::title)
            .setHeader("Title")
            .setAutoWidth(true)
            .setSortable(true);
            
        Grid.Column<EventDraftRecord> dateColumn = eventGrid.addColumn(event -> 
            event.startDateTime() != null 
                ? event.startDateTime()
                    .format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"))
                : "")
            .setHeader("Date & Time")
            .setAutoWidth(true)
            .setSortable(true)
            .setComparator((a, b) -> {
                if (a.startDateTime() == null && b.startDateTime() == null) return 0;
                if (a.startDateTime() == null) return 1;
                if (b.startDateTime() == null) return -1;
                return b.startDateTime().compareTo(a.startDateTime());
            });
            
        eventGrid.addColumn(event -> {
            if (event.venueId() != null) {
                return "online".equals(event.venueId()) ? "Online" : "In-Person";
            }
            return "";
        }).setHeader("Type").setAutoWidth(true);
        
        // Talks count column
        eventGrid.addColumn(event -> {
            List<com.dominikdorn.javavienna.portal.domain.model.TalkRecord> talks = 
                talkApplicationService.getTalksByEventId(event.id());
            return talks.size();
        }).setHeader("Talks").setAutoWidth(true);

        // Meetup status column
        eventGrid.addColumn(new ComponentRenderer<>(event -> {
            if (event.meetupEventId() != null) {
                Button viewButton = new Button("View", VaadinIcon.EXTERNAL_LINK.create());
                viewButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                viewButton.addClickListener(e -> {
                    getUI().ifPresent(ui -> ui.getPage().open(event.meetupEventUrl(), "_blank"));
                });
                return viewButton;
            } else {
                return new Span("-");
            }
        })).setHeader("Meetup").setAutoWidth(true);

        // Raffle status column
        eventGrid.addColumn(new ComponentRenderer<>(event -> {
            if (event.meetupEventId() != null) {
                Optional<RaffleRecord> raffle = raffleService.getRaffleByMeetupEventId(event.meetupEventId());
                if (raffle.isPresent()) {
                    Span badge = new Span("Has Raffle");
                    badge.getElement().getThemeList().add("badge");
                    badge.getElement().getThemeList().add("success");
                    return badge;
                } else {
                    return new Span("-");
                }
            }
            return new Span("-");
        })).setHeader("Raffle").setAutoWidth(true);

        // Actions column
        eventGrid.addComponentColumn(event -> createActionButtons(event))
            .setHeader("Actions")
            .setAutoWidth(true);

        eventGrid.setWidthFull();
        eventGrid.getStyle().set("flex-grow", "1");
        
        // Set default sort by date descending
        eventGrid.sort(java.util.List.of(
            new com.vaadin.flow.component.grid.GridSortOrder<>(dateColumn, com.vaadin.flow.data.provider.SortDirection.DESCENDING)
        ));
    }

    private HorizontalLayout createActionButtons(EventDraftRecord event) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        
        // Edit button
        Button editButton = new Button(VaadinIcon.EDIT.create());
        editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        editButton.setTooltipText("Edit");
        editButton.addClickListener(e -> openEventDialog(event));
        actions.add(editButton);
        
        // Duplicate button
        Button duplicateButton = new Button(VaadinIcon.COPY.create());
        duplicateButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        duplicateButton.setTooltipText("Duplicate");
        duplicateButton.addClickListener(e -> duplicateEvent(event));
        actions.add(duplicateButton);
        
        // Sync Members button (if has meetupId)
        if (event.meetupEventId() != null) {
            SyncMembersButton syncButton = new SyncMembersButton(participantApplicationService, event.meetupEventId());
            actions.add(syncButton);
        }
        
        // Publish/Sync button based on status
        if (event.status() == EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH ||
            event.status() == EventDraftRecord.EventDraftStatus.PUBLISH_FAILED) {
            Button publishButton = new Button(VaadinIcon.UPLOAD.create());
            publishButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            publishButton.setTooltipText("Publish to Meetup");
            publishButton.addClickListener(e -> publishToMeetup(event));
            actions.add(publishButton);
        }
        
        if (event.status() == EventDraftRecord.EventDraftStatus.PUBLISHED && 
            event.meetupEventId() != null) {
            Button syncButton = new Button(VaadinIcon.REFRESH.create());
            syncButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            syncButton.setTooltipText("Sync with Meetup");
            syncButton.addClickListener(e -> syncWithMeetup(event));
            actions.add(syncButton);
        }
        
        // Raffle button
        if (event.meetupEventId() != null) {
            Optional<RaffleRecord> raffle = raffleService.getRaffleByMeetupEventId(event.meetupEventId());
            if (raffle.isPresent()) {
                Button viewButton = new Button("View Raffle");
                viewButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                viewButton.addClickListener(e -> {
                    getUI().ifPresent(ui -> ui.navigate("admin/raffle-admin/" + raffle.get().id() + "/details"));
                });
                actions.add(viewButton);
            } else {
                Button createButton = new Button("Create Raffle");
                createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
                createButton.addClickListener(e -> createRaffle(event));
                actions.add(createButton);
            }
        }
        
        return actions;
    }

    private void configureFilters() {
        searchField.setPlaceholder("Search events...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterEvents());
        searchField.setWidthFull();
        
        statusFilter.setPlaceholder("All statuses");
        statusFilter.setItems("All", "Draft", "Ready to Publish", "Published", "Failed");
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> filterEvents());
    }

    private void filterEvents() {
        String searchTerm = searchField.getValue();
        String statusValue = statusFilter.getValue();
        
        List<EventDraftRecord> filtered = allEvents;
        
        // Filter by status
        if (statusValue != null && !"All".equals(statusValue)) {
            EventDraftRecord.EventDraftStatus status = getStatusFromLabel(statusValue);
            if (status != null) {
                filtered = filtered.stream()
                    .filter(e -> e.status() == status)
                    .toList();
            }
        }
        
        // Filter by search term
        if (searchTerm != null && !searchTerm.isEmpty()) {
            final String lowerSearch = searchTerm.toLowerCase();
            filtered = filtered.stream()
                .filter(e -> e.title().toLowerCase().contains(lowerSearch) ||
                            (e.description() != null && e.description().toLowerCase().contains(lowerSearch)))
                .toList();
        }
        
        eventGrid.setItems(filtered);
    }

    private String getStatusLabel(EventDraftRecord.EventDraftStatus status) {
        return switch (status) {
            case DRAFT -> "Draft";
            case READY_TO_PUBLISH -> "Ready to Publish";
            case PUBLISHED -> "Published";
            case PUBLISH_FAILED -> "Failed";
        };
    }

    private EventDraftRecord.EventDraftStatus getStatusFromLabel(String label) {
        return switch (label) {
            case "Draft" -> EventDraftRecord.EventDraftStatus.DRAFT;
            case "Ready to Publish" -> EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH;
            case "Published" -> EventDraftRecord.EventDraftStatus.PUBLISHED;
            case "Failed" -> EventDraftRecord.EventDraftStatus.PUBLISH_FAILED;
            default -> null;
        };
    }

    private void openEventDialog(EventDraftRecord event) {
        EventDraftDialog dialog = new EventDraftDialog(
            event,
            eventDraftApplicationService,
            talkApplicationService,
            speakerApplicationService,
            descriptionGenerator,
            this::refreshEvents
        );
        dialog.open();
    }

    private void openImportDialog() {
        MeetupImportDialog importDialog = new MeetupImportDialog(
            meetupAPIService,
            participantApplicationService,
            this::refreshEvents
        );
        importDialog.open();
    }

    private void duplicateEvent(EventDraftRecord event) {
        try {
            // Create a copy with new title and reset status
            EventDraftRecord duplicate = new EventDraftRecord(
                null, // New ID
                event.title() + " (Copy)",
                event.description(),
                event.startDateTime(),
                event.duration(),
                event.venueId(),
                event.howToFindUs(),
                event.latitude(),
                event.longitude(),
                EventDraftRecord.EventDraftStatus.DRAFT,
                "DRAFT",
                event.question(),
                event.selfRsvp(),
                event.featuredPhotoId(),
                event.eventHosts(),
                event.topics(),
                event.attributes(),
                event.speakerName(),
                event.speakerBio(),
                event.speakerCompany(),
                event.isPaidEvent(),
                event.feeAmount(),
                event.feeCurrency(),
                event.feeDescription(),
                event.rsvpOpenTime(),
                event.rsvpCloseTime(),
                event.guestLimit(),
                event.allowGuests(),
                null, // Reset timestamps
                null,
                null, // No Meetup ID
                null,
                null, // No meetupId
                EventDraftRecord.SyncStatus.NOT_SYNCED,
                null, // No lastSyncedAt
                null, // No token
                false, // prizesEnabled
                null, // No raffleExecutedAt
                List.of(), // No prizes
                List.of(), // No talks 
                List.of() // No participants
            );
            
            EventDraftRecord saved = eventDraftApplicationService.saveEventDraft(duplicate);
            
            // Copy talks if any
            List<com.dominikdorn.javavienna.portal.domain.model.TalkRecord> talks = 
                talkApplicationService.getTalksByEventId(event.id());
            for (var talk : talks) {
                var newTalk = com.dominikdorn.javavienna.portal.domain.model.TalkRecord.createNew(
                    talk.title(),
                    talk.description(),
                    talk.durationMinutes(),
                    talk.orderIndex(),
                    talk.speakerIds()
                );
                talkApplicationService.saveTalk(newTalk, saved.id());
            }
            
            Notification.show("Event duplicated successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshEvents();
        } catch (Exception e) {
            Notification.show("Error duplicating event: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void publishToMeetup(EventDraftRecord event) {
        try {
            meetupService.publishToMeetup(event.id());
            Notification.show("Event published to Meetup successfully!", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshEvents();
        } catch (Exception e) {
            Notification.show("Failed to publish to Meetup: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void syncWithMeetup(EventDraftRecord event) {
        try {
            meetupService.syncWithMeetup(event.id());
            Notification.show("Event synced with Meetup successfully!", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshEvents();
        } catch (Exception e) {
            Notification.show("Failed to sync with Meetup: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void createRaffle(EventDraftRecord eventDraft) {
        try {
            // Convert EventDraftRecord to EventRecord for raffle creation
            EventRecord eventRecord = new EventRecord(
                eventDraft.id(),
                eventDraft.meetupEventId(),
                eventDraft.title(),
                eventDraft.description(),
                eventDraft.startDateTime(),
                eventDraft.venueId(),
                eventDraft.meetupEventUrl()
            );
            
            // Check if raffle already exists
            if (raffleService.getRaffleByMeetupEventId(eventDraft.meetupEventId()).isPresent()) {
                Notification.show("Raffle already exists for this event",
                        3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
                return;
            }

            // Create new raffle using the service
            RaffleRecord raffle = raffleService.createRaffle(eventRecord);

            // Show success notification
            Notification.show("Raffle created for " + eventDraft.title(),
                    3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            // Refresh grid to update status
            refreshEvents();

            // Navigate to raffle details
            getUI().ifPresent(ui -> ui.navigate("admin/raffle-admin/" + raffle.id() + "/details"));

        } catch (Exception e) {
            Notification.show("Error creating raffle: " + e.getMessage(),
                    5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void refreshEvents() {
        List<EventDraftRecord> events = eventDraftApplicationService.getAllEventDrafts();
        // Sort by start date descending (newest/future events first)
        allEvents = new ArrayList<>(events);
        allEvents.sort((a, b) -> {
            if (a.startDateTime() == null && b.startDateTime() == null) return 0;
            if (a.startDateTime() == null) return 1;
            if (b.startDateTime() == null) return -1;
            return b.startDateTime().compareTo(a.startDateTime());
        });
        filterEvents();
    }
}