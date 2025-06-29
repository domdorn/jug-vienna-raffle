package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.usecase.cfp.DisplayCfpProposalGridUseCase;
import com.dominikdorn.javavienna.portal.usecase.cfp.DisplayCfpProposalGridUseCase.ProposalGridData;
import com.dominikdorn.javavienna.portal.usecase.cfp.DisplayCfpProposalGridUseCase.EventDateColumn;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.renderer.LitRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.dominikdorn.javavienna.portal.security.annotations.RequiresAdmin;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Route(value = "admin/cfp-proposals", layout = MainLayout.class)
@PageTitle("CFP Proposals Grid")
@Menu(order = 8, icon = LineAwesomeIconUrl.MICROPHONE_SOLID, title = "CFP Proposals")
@RequiresAdmin
public class CfpProposalGridView extends VerticalLayout {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd");
    
    private final DisplayCfpProposalGridUseCase displayCfpProposalGridUseCase;
    private final Grid<ProposalGridData> grid = new Grid<>(ProposalGridData.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>("Status");
    
    public CfpProposalGridView(DisplayCfpProposalGridUseCase displayCfpProposalGridUseCase) {
        this.displayCfpProposalGridUseCase = displayCfpProposalGridUseCase;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        
        // Header
        H2 header = new H2("Call for Papers - Proposal Grid");
        header.addClassNames(LumoUtility.Margin.Top.NONE, LumoUtility.Margin.Bottom.MEDIUM);
        
        // Toolbar
        HorizontalLayout toolbar = createToolbar();
        
        // Configure grid
        configureGrid();
        
        // Legend
        HorizontalLayout legend = createLegend();
        
        add(header, toolbar, grid, legend);
        
        // Load data
        refreshGrid();
    }
    
    private HorizontalLayout createToolbar() {
        searchField.setPlaceholder("Search talks, speakers, companies...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> refreshGrid());
        searchField.setWidthFull();
        
        statusFilter.setItems("All", "Submitted", "Under Review", "Accepted", "Rejected");
        statusFilter.setValue("All");
        statusFilter.addValueChangeListener(e -> refreshGrid());
        
        Button refreshButton = new Button("Refresh", VaadinIcon.REFRESH.create());
        refreshButton.addClickListener(e -> refreshGrid());
        
        Button exportButton = new Button("Export", VaadinIcon.DOWNLOAD.create());
        exportButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        HorizontalLayout toolbar = new HorizontalLayout(searchField, statusFilter, refreshButton, exportButton);
        toolbar.setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        toolbar.setWidthFull();
        toolbar.expand(searchField);
        
        return toolbar;
    }
    
    private void configureGrid() {
        grid.setSelectionMode(Grid.SelectionMode.MULTI);
        grid.addThemeVariants(GridVariant.LUMO_COMPACT, GridVariant.LUMO_ROW_STRIPES);
        grid.setHeightFull();
        
        // Fixed columns
        grid.addColumn(ProposalGridData::talkTitle)
            .setHeader("Talk Title")
            .setResizable(true)
            .setFrozen(true)
            .setAutoWidth(true)
            .setFlexGrow(2);
            
        grid.addColumn(ProposalGridData::speakerName)
            .setHeader("Speaker")
            .setResizable(true)
            .setAutoWidth(true);
            
        grid.addColumn(ProposalGridData::companyName)
            .setHeader("Company")
            .setResizable(true)
            .setAutoWidth(true);
            
        grid.addColumn(new ComponentRenderer<>(proposal -> {
                Span badge = new Span(proposal.status());
                badge.getElement().getThemeList().add("badge");
                
                switch (proposal.status()) {
                    case "Accepted" -> badge.getElement().getThemeList().add("success");
                    case "Rejected" -> badge.getElement().getThemeList().add("error");
                    case "Under Review" -> badge.getElement().getThemeList().add("contrast");
                    default -> badge.getElement().getThemeList().add("primary");
                }
                
                return badge;
            }))
            .setHeader("Status")
            .setAutoWidth(true);
            
        grid.addColumn(proposal -> proposal.durationMinutes() + " min")
            .setHeader("Duration")
            .setAutoWidth(true)
            .setTextAlign(ColumnTextAlign.CENTER);
            
        grid.addColumn(proposal -> proposal.notificationDays() + " days")
            .setHeader("Notice")
            .setTooltipGenerator(p -> "Speaker needs " + p.notificationDays() + " days notice")
            .setAutoWidth(true)
            .setTextAlign(ColumnTextAlign.CENTER);
        
        // Dynamic date columns will be added by refreshGrid()
    }
    
    private void addDateColumns(DisplayCfpProposalGridUseCase.Result result) {
        // Remove existing date columns
        grid.getColumns().stream()
            .filter(col -> col.getKey() != null && col.getKey().startsWith("date-"))
            .forEach(grid::removeColumn);
        
        // Add new date columns
        for (EventDateColumn dateCol : result.eventDates()) {
            Grid.Column<ProposalGridData> column = grid.addColumn(
                new ComponentRenderer<>(proposal -> createAvailabilityCell(proposal, dateCol))
            );
            
            // Create header with date info
            VerticalLayout headerLayout = new VerticalLayout();
            headerLayout.setPadding(false);
            headerLayout.setSpacing(false);
            headerLayout.setAlignItems(Alignment.CENTER);
            
            Span dateSpan = new Span(dateCol.date().format(DATE_FORMATTER));
            dateSpan.addClassNames(LumoUtility.FontWeight.BOLD);
            
            if (dateCol.isConfirmed()) {
                Icon confirmedIcon = VaadinIcon.CHECK_CIRCLE.create();
                confirmedIcon.setSize("16px");
                confirmedIcon.setColor("var(--lumo-success-color)");
                headerLayout.add(confirmedIcon);
            }
            
            headerLayout.add(dateSpan);
            
            if (dateCol.venueName() != null) {
                Span venueSpan = new Span(dateCol.venueName());
                venueSpan.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);
                headerLayout.add(venueSpan);
            }
            
            column.setHeader(headerLayout);
            column.setKey("date-" + dateCol.id());
            column.setAutoWidth(true);
            column.setTextAlign(ColumnTextAlign.CENTER);
        }
    }
    
    private Div createAvailabilityCell(ProposalGridData proposal, EventDateColumn dateCol) {
        Div cell = new Div();
        
        Boolean available = proposal.availability().get(dateCol.id());
        
        if (available == null) {
            // Not specified
            cell.add(new Span("?"));
            cell.addClassNames(LumoUtility.TextColor.TERTIARY);
        } else if (available) {
            // Available
            Icon icon = VaadinIcon.CHECK.create();
            icon.setColor("var(--lumo-success-color)");
            cell.add(icon);
            
            // Check if scheduled
            if (proposal.scheduledDateIds().contains(dateCol.id())) {
                cell.getStyle().set("background-color", "var(--lumo-success-10pct)");
                cell.setTitle("Scheduled for this date");
            }
        } else {
            // Not available
            Icon icon = VaadinIcon.CLOSE_SMALL.create();
            icon.setColor("var(--lumo-error-color)");
            cell.add(icon);
        }
        
        cell.getStyle()
            .set("cursor", "pointer")
            .set("padding", "var(--lumo-space-xs)")
            .set("border-radius", "var(--lumo-border-radius-s)");
            
        // Add click handler to toggle availability
        cell.addClickListener(e -> {
            // In real implementation, this would update the availability
            refreshGrid();
        });
        
        return cell;
    }
    
    private HorizontalLayout createLegend() {
        HorizontalLayout legend = new HorizontalLayout();
        legend.setSpacing(true);
        legend.addClassNames(LumoUtility.Margin.Top.MEDIUM);
        
        legend.add(new Span("Legend:"));
        
        // Available
        Icon availableIcon = VaadinIcon.CHECK.create();
        availableIcon.setColor("var(--lumo-success-color)");
        legend.add(availableIcon, new Span("Available"));
        
        // Not available
        Icon notAvailableIcon = VaadinIcon.CLOSE_SMALL.create();
        notAvailableIcon.setColor("var(--lumo-error-color)");
        legend.add(notAvailableIcon, new Span("Not Available"));
        
        // Unknown
        legend.add(new Span("?"), new Span("Not Specified"));
        
        // Scheduled
        Div scheduledBox = new Div();
        scheduledBox.getStyle()
            .set("width", "20px")
            .set("height", "20px")
            .set("background-color", "var(--lumo-success-10pct)")
            .set("border", "1px solid var(--lumo-success-color)")
            .set("display", "inline-block");
        legend.add(scheduledBox, new Span("Scheduled"));
        
        return legend;
    }
    
    private void refreshGrid() {
        String searchTerm = searchField.getValue();
        String status = statusFilter.getValue();
        
        DisplayCfpProposalGridUseCase.Input input = new DisplayCfpProposalGridUseCase.Input(
            searchTerm,
            "All".equals(status) ? null : status
        );
        
        DisplayCfpProposalGridUseCase.Result result = displayCfpProposalGridUseCase.execute(input);
        
        // Update grid columns with event dates
        addDateColumns(result);
        
        // Set items
        grid.setItems(result.proposals());
    }
}