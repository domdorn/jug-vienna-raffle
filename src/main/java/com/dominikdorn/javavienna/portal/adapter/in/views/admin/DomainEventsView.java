package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;
import com.dominikdorn.javavienna.portal.port.in.admin.DisplayDomainEventsUseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@PageTitle("Domain Events")
@Route(value = "admin/events/audit", layout = MainLayout.class)
@RolesAllowed("ADMIN")
public class DomainEventsView extends VerticalLayout {
    
    private final DisplayDomainEventsUseCase displayDomainEventsUseCase;
    private final Grid<DomainEventRecord> grid = new Grid<>(DomainEventRecord.class);
    private final ComboBox<String> eventTypeFilter = new ComboBox<>("Event Type");
    private final ComboBox<String> aggregateTypeFilter = new ComboBox<>("Aggregate Type");
    private final TextField aggregateIdFilter = new TextField("Aggregate ID");
    private final TextField userIdFilter = new TextField("User ID");
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public DomainEventsView(DisplayDomainEventsUseCase displayDomainEventsUseCase) {
        this.displayDomainEventsUseCase = displayDomainEventsUseCase;
        
        addClassName("domain-events-view");
        setSizeFull();
        
        add(createHeader());
        add(createFilters());
        add(createGrid());
        
        loadRecentEvents();
    }
    
    private Component createHeader() {
        H2 header = new H2("Domain Events / Audit Log");
        header.addClassName("mt-0");
        
        Span description = new Span("View all actions that have occurred in the system");
        description.addClassName("text-secondary");
        
        VerticalLayout headerLayout = new VerticalLayout(header, description);
        headerLayout.setSpacing(false);
        headerLayout.setPadding(false);
        
        return headerLayout;
    }
    
    private Component createFilters() {
        // Setup event type filter
        eventTypeFilter.setItems(Arrays.asList(
            DomainEventRecord.EventTypes.SPEAKER_CREATED,
            DomainEventRecord.EventTypes.SPEAKER_UPDATED,
            DomainEventRecord.EventTypes.SPEAKER_DELETED,
            DomainEventRecord.EventTypes.COMPANY_CREATED,
            DomainEventRecord.EventTypes.COMPANY_UPDATED,
            DomainEventRecord.EventTypes.TALK_CREATED,
            DomainEventRecord.EventTypes.TALK_UPDATED,
            DomainEventRecord.EventTypes.EVENT_PUBLISHED,
            DomainEventRecord.EventTypes.SPONSORSHIP_CREATED
        ));
        eventTypeFilter.setClearButtonVisible(true);
        eventTypeFilter.addValueChangeListener(e -> filterEvents());
        
        // Setup aggregate type filter
        aggregateTypeFilter.setItems(Arrays.asList(
            DomainEventRecord.AggregateTypes.SPEAKER,
            DomainEventRecord.AggregateTypes.COMPANY,
            DomainEventRecord.AggregateTypes.TALK,
            DomainEventRecord.AggregateTypes.EVENT,
            DomainEventRecord.AggregateTypes.SPONSORSHIP
        ));
        aggregateTypeFilter.setClearButtonVisible(true);
        aggregateTypeFilter.addValueChangeListener(e -> filterEvents());
        
        // Setup text filters
        aggregateIdFilter.setClearButtonVisible(true);
        aggregateIdFilter.addValueChangeListener(e -> filterEvents());
        
        userIdFilter.setClearButtonVisible(true);
        userIdFilter.addValueChangeListener(e -> filterEvents());
        
        // Refresh button
        Button refreshButton = new Button("Refresh", new Icon(VaadinIcon.REFRESH));
        refreshButton.addClickListener(e -> loadRecentEvents());
        
        HorizontalLayout filters = new HorizontalLayout(
            eventTypeFilter,
            aggregateTypeFilter,
            aggregateIdFilter,
            userIdFilter,
            refreshButton
        );
        filters.setDefaultVerticalComponentAlignment(Alignment.END);
        filters.setWidthFull();
        
        return filters;
    }
    
    private Component createGrid() {
        grid.setSizeFull();
        grid.removeAllColumns();
        
        grid.addColumn(event -> event.occurredAt().format(DATE_FORMATTER))
            .setHeader("Occurred At")
            .setSortable(true)
            .setWidth("180px");
        
        grid.addColumn(DomainEventRecord::eventType)
            .setHeader("Event Type")
            .setSortable(true)
            .setWidth("200px");
        
        grid.addColumn(DomainEventRecord::aggregateType)
            .setHeader("Aggregate Type")
            .setSortable(true)
            .setWidth("150px");
        
        grid.addColumn(DomainEventRecord::aggregateId)
            .setHeader("Aggregate ID")
            .setWidth("120px");
        
        grid.addColumn(DomainEventRecord::userId)
            .setHeader("User")
            .setSortable(true)
            .setWidth("150px");
        
        grid.addComponentColumn(event -> {
            Button viewButton = new Button("View Details");
            viewButton.addClickListener(e -> showEventDetails(event));
            return viewButton;
        }).setHeader("Actions");
        
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        
        return grid;
    }
    
    private void loadRecentEvents() {
        List<DomainEventRecord> events = displayDomainEventsUseCase.findRecent(100);
        grid.setItems(events);
    }
    
    private void filterEvents() {
        // For simplicity, just reload recent events
        // In a real implementation, you would apply filters
        loadRecentEvents();
    }
    
    private void showEventDetails(DomainEventRecord event) {
        // Create a dialog to show event details
        com.vaadin.flow.component.dialog.Dialog dialog = new com.vaadin.flow.component.dialog.Dialog();
        dialog.setHeaderTitle("Event Details");
        
        VerticalLayout content = new VerticalLayout();
        content.add(new Span("Event Type: " + event.eventType()));
        content.add(new Span("Aggregate: " + event.aggregateType() + " #" + event.aggregateId()));
        content.add(new Span("User: " + (event.userId() != null ? event.userId() : "System")));
        content.add(new Span("Occurred: " + event.occurredAt().format(DATE_FORMATTER)));
        
        // Show event data as formatted JSON
        if (event.eventData() != null && !event.eventData().isEmpty()) {
            content.add(new H2("Event Data:"));
            event.eventData().forEach((key, value) -> 
                content.add(new Span(key + ": " + (value != null ? value.toString() : "null")))
            );
        }
        
        // Show metadata if present
        if (event.metadata() != null && !event.metadata().isEmpty()) {
            content.add(new H2("Metadata:"));
            event.metadata().forEach((key, value) -> 
                content.add(new Span(key + ": " + (value != null ? value.toString() : "null")))
            );
        }
        
        dialog.add(content);
        
        Button closeButton = new Button("Close", e -> dialog.close());
        dialog.getFooter().add(closeButton);
        
        dialog.open();
    }
}