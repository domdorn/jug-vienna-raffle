package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.MeetupImportDialog;
import com.dominikdorn.javavienna.portal.usecase.admin.event.DisplayEventListAdminUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.event.DuplicateEventUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.event.PublishEventToMeetupUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.event.SyncEventWithMeetupUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.event.dto.EventListAdminViewData;
import com.dominikdorn.javavienna.portal.port.in.MeetupAPIService;
import com.dominikdorn.javavienna.portal.usecase.participant.GetEventByMeetupIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.participant.ImportEventUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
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

@Route(value = "admin/events", layout = MainLayout.class)
@PageTitle("Events Administration")
@Menu(order = 1, icon = LineAwesomeIconUrl.CALENDAR_ALT_SOLID, title = "Events")
@AnonymousAllowed
public class EventsConsolidatedView extends VerticalLayout implements BeforeEnterObserver {

    private final Grid<EventListAdminViewData.EventAdminItem> eventGrid = new Grid<>(EventListAdminViewData.EventAdminItem.class);
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    
    private final DisplayEventListAdminUseCase displayEventListAdminUseCase;
    private final DuplicateEventUseCase duplicateEventUseCase;
    private final PublishEventToMeetupUseCase publishEventToMeetupUseCase;
    private final SyncEventWithMeetupUseCase syncEventWithMeetupUseCase;
    private final MeetupAPIService meetupAPIService;
    private final GetEventByMeetupIdUseCase getEventByMeetupIdUseCase;
    private final ImportEventUseCase importEventUseCase;
    
    private EventListAdminViewData currentViewData;

    public EventsConsolidatedView(
            DisplayEventListAdminUseCase displayEventListAdminUseCase,
            DuplicateEventUseCase duplicateEventUseCase,
            PublishEventToMeetupUseCase publishEventToMeetupUseCase,
            SyncEventWithMeetupUseCase syncEventWithMeetupUseCase,
            MeetupAPIService meetupAPIService,
            GetEventByMeetupIdUseCase getEventByMeetupIdUseCase,
            ImportEventUseCase importEventUseCase) {
        this.displayEventListAdminUseCase = displayEventListAdminUseCase;
        this.duplicateEventUseCase = duplicateEventUseCase;
        this.publishEventToMeetupUseCase = publishEventToMeetupUseCase;
        this.syncEventWithMeetupUseCase = syncEventWithMeetupUseCase;
        this.meetupAPIService = meetupAPIService;
        this.getEventByMeetupIdUseCase = getEventByMeetupIdUseCase;
        this.importEventUseCase = importEventUseCase;

        // Header with breadcrumb
        VerticalLayout headerContainer = new VerticalLayout();
        headerContainer.setPadding(false);
        headerContainer.setSpacing(false);
        headerContainer.setWidthFull();
        
        // Breadcrumb navigation
        HorizontalLayout breadcrumb = new HorizontalLayout();
        breadcrumb.addClassName("breadcrumb");
        breadcrumb.getStyle().set("padding", "var(--lumo-space-s) var(--lumo-space-m)");
        breadcrumb.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        
        Span adminText = new Span("Admin");
        adminText.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        Span separator = new Span("/");
        separator.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        Span currentPage = new Span("Events");
        currentPage.getStyle().set("color", "var(--lumo-secondary-text-color)");
        
        breadcrumb.add(adminText, separator, currentPage);
        
        H2 header = new H2("Events Administration");
        header.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.MEDIUM);
        
        headerContainer.add(breadcrumb, header);

        configureGrid();
        configureFilters();

        // Create toolbar with all buttons
        HorizontalLayout toolbar = createToolbar();

        // Add components to layout
        add(headerContainer, toolbar, eventGrid);
        
        setPadding(false);
        setSpacing(false);
        setSizeFull();
        
        // Initialize data
        refreshEvents();
    }
    
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Check if we need to refresh from the detail view
        boolean refresh = event.getLocation()
            .getQueryParameters()
            .getParameters()
            .containsKey("refresh");
        
        if (refresh) {
            refreshEvents();
        }
    }
    
    private HorizontalLayout createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.addClassName(LumoUtility.Padding.MEDIUM);
        
        // Left side: Search and Filter
        HorizontalLayout filters = new HorizontalLayout(searchField, statusFilter);
        filters.setAlignItems(Alignment.BASELINE);
        
        // Right side: Action buttons
        HorizontalLayout actions = new HorizontalLayout();
        actions.setAlignItems(Alignment.BASELINE);
        
        Button createButton = new Button("Create Event", new Icon(VaadinIcon.PLUS));
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createButton.addClickListener(e -> 
            getUI().ifPresent(ui -> ui.navigate(EventDetailView.class, "new"))
        );
        
        Button importButton = new Button("Import from Meetup", new Icon(VaadinIcon.DOWNLOAD));
        importButton.addClickListener(e -> openImportDialog());
        
        actions.add(importButton, createButton);
        
        toolbar.add(filters, actions);
        return toolbar;
    }

    private void configureGrid() {
        eventGrid.setSelectionMode(Grid.SelectionMode.NONE);
        eventGrid.removeAllColumns();
        
        // Title column
        eventGrid.addColumn(EventListAdminViewData.EventAdminItem::title)
            .setHeader("Title")
            .setAutoWidth(true)
            .setFlexGrow(1);
        
        // Date column
        eventGrid.addColumn(event -> event.getFormattedDate())
            .setHeader("Date")
            .setWidth("200px");
        
        // Status column with custom renderer
        eventGrid.addColumn(new ComponentRenderer<>(event -> {
            Span statusBadge = new Span(event.displayStatus());
            String theme = switch (event.status()) {
                case "DRAFT" -> "badge";
                case "READY_TO_PUBLISH" -> "badge success";
                case "PUBLISHED" -> "badge contrast";
                case "PUBLISH_FAILED" -> "badge error";
                default -> "badge";
            };
            statusBadge.getElement().setAttribute("theme", theme);
            return statusBadge;
        }))
            .setHeader("Status")
            .setWidth("150px");
        
        // Talks column
        eventGrid.addColumn(EventListAdminViewData.EventAdminItem::talkCount)
            .setHeader("Talks")
            .setWidth("80px")
            .setTextAlign(ColumnTextAlign.CENTER);
        
        // Participants column  
        eventGrid.addColumn(EventListAdminViewData.EventAdminItem::participantCount)
            .setHeader("Participants")
            .setWidth("120px")
            .setTextAlign(ColumnTextAlign.CENTER);
        
        // Actions column
        eventGrid.addColumn(new ComponentRenderer<>(event -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.setSpacing(false);
            
            // Edit button
            Button editBtn = new Button(new Icon(VaadinIcon.EDIT));
            editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            editBtn.setTooltipText("Edit");
            editBtn.addClickListener(e -> 
                getUI().ifPresent(ui -> ui.navigate(EventDetailView.class, event.id().toString()))
            );
            
            // Duplicate button
            Button duplicateBtn = new Button(new Icon(VaadinIcon.COPY));
            duplicateBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            duplicateBtn.setTooltipText("Duplicate");
            duplicateBtn.addClickListener(e -> duplicateEvent(event));
            
            actions.add(editBtn, duplicateBtn);
            
            // Meetup-specific actions
            if (event.canPublishToMeetup()) {
                Button publishBtn = new Button(new Icon(VaadinIcon.CLOUD_UPLOAD));
                publishBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SUCCESS);
                publishBtn.setTooltipText("Publish to Meetup");
                publishBtn.addClickListener(e -> publishToMeetup(event));
                actions.add(publishBtn);
            }
            
            if (event.canSyncWithMeetup()) {
                Button syncBtn = new Button(new Icon(VaadinIcon.REFRESH));
                syncBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                syncBtn.setTooltipText("Sync with Meetup");
                syncBtn.addClickListener(e -> syncWithMeetup(event));
                actions.add(syncBtn);
            }
            
            // Prize management
            if (Boolean.TRUE.equals(event.prizesEnabled()) && !event.isPastEvent()) {
                Button prizeBtn = new Button(new Icon(VaadinIcon.TROPHY));
                prizeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                prizeBtn.setTooltipText("Manage Prizes");
                prizeBtn.addClickListener(e -> 
                    getUI().ifPresent(ui -> ui.navigate("admin/events/" + event.id() + "/prizes"))
                );
                actions.add(prizeBtn);
            }
            
            return actions;
        }))
            .setHeader("Actions")
            .setWidth("250px")
            .setFlexGrow(0);
    }

    private void configureFilters() {
        searchField.setPlaceholder("Search events...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterEvents());
        
        statusFilter.setPlaceholder("Filter by status");
        statusFilter.setItems("All", "Draft", "Ready to Publish", "Published", "Failed");
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> filterEvents());
    }

    private void filterEvents() {
        String searchTerm = searchField.getValue();
        String statusValue = statusFilter.getValue();
        
        // Map UI status values to enum values
        String statusFilter = null;
        if (statusValue != null && !"All".equals(statusValue)) {
            statusFilter = switch (statusValue) {
                case "Draft" -> "DRAFT";
                case "Ready to Publish" -> "READY_TO_PUBLISH";
                case "Published" -> "PUBLISHED";
                case "Failed" -> "PUBLISH_FAILED";
                default -> null;
            };
        }
        
        // Execute use case with filters
        DisplayEventListAdminUseCase.Input input = new DisplayEventListAdminUseCase.Input(searchTerm, statusFilter);
        currentViewData = displayEventListAdminUseCase.execute(input);
        eventGrid.setItems(currentViewData.events());
    }


    private void openImportDialog() {
        MeetupImportDialog importDialog = new MeetupImportDialog(
            meetupAPIService,
            getEventByMeetupIdUseCase,
            importEventUseCase,
            this::refreshEvents
        );
        importDialog.open();
    }

    private void duplicateEvent(EventListAdminViewData.EventAdminItem event) {
        try {
            DuplicateEventUseCase.Result result = duplicateEventUseCase.execute(event.id());
            
            if (result.success()) {
                Notification.show("Event duplicated successfully", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                refreshEvents();
                
                // Navigate to the new duplicated event
                getUI().ifPresent(ui -> ui.navigate(EventDetailView.class, result.newEventId().toString()));
            } else {
                Notification.show(result.errorMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } catch (Exception e) {
            Notification.show("Error duplicating event: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void publishToMeetup(EventListAdminViewData.EventAdminItem event) {
        PublishEventToMeetupUseCase.Result result = publishEventToMeetupUseCase.execute(event.id());
        
        if (result.success()) {
            Notification.show("Event published to Meetup successfully!", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshEvents();
        } else {
            Notification.show("Failed to publish to Meetup: " + result.errorMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void syncWithMeetup(EventListAdminViewData.EventAdminItem event) {
        SyncEventWithMeetupUseCase.Result result = syncEventWithMeetupUseCase.execute(event.id());
        
        if (result.success()) {
            Notification.show("Event synced with Meetup successfully!", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshEvents();
        } else {
            Notification.show("Failed to sync with Meetup: " + result.errorMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void refreshEvents() {
        // Load all events
        currentViewData = displayEventListAdminUseCase.execute(DisplayEventListAdminUseCase.Input.all());
        eventGrid.setItems(currentViewData.events());
        
        // Reset filters
        searchField.clear();
        statusFilter.clear();
    }
}