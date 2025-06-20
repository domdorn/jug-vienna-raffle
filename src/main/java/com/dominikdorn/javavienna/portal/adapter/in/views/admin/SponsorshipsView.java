package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SponsorshipApplicationService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Route(value = "admin/sponsorships", layout = MainLayout.class)
@PageTitle("Sponsorships")
@Menu(order = 6, icon = LineAwesomeIconUrl.HAND_HOLDING_USD_SOLID, title = "Sponsorships")
@AnonymousAllowed
public class SponsorshipsView extends VerticalLayout {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    
    private final Grid<SponsorshipRecord> sponsorshipGrid = new Grid<>(SponsorshipRecord.class);
    private final TextField searchField = new TextField();
    private final SponsorshipApplicationService sponsorshipService;
    private final CompanyApplicationService companyService;
    private final Map<Long, CompanyRecord> companyCache = new HashMap<>();
    private List<SponsorshipRecord> allSponsorships;

    public SponsorshipsView(SponsorshipApplicationService sponsorshipService,
                           CompanyApplicationService companyService) {
        this.sponsorshipService = sponsorshipService;
        this.companyService = companyService;
        
        // Breadcrumb navigation
        HorizontalLayout breadcrumb = new HorizontalLayout();
        breadcrumb.addClassName("breadcrumb");
        breadcrumb.getStyle().set("padding", "var(--lumo-space-s) var(--lumo-space-m)");
        breadcrumb.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        
        Span adminText = new Span("Admin");
        adminText.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        Span separator = new Span("/");
        separator.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        Span currentPage = new Span("Sponsorships");
        currentPage.getStyle().set("color", "var(--lumo-secondary-text-color)");
        
        breadcrumb.add(adminText, separator, currentPage);

        H2 header = new H2("Sponsorships");
        header.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.MEDIUM);

        configureGrid();
        configureSearch();

        Button addButton = new Button("Add Sponsorship", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openSponsorshipDialog(null));

        HorizontalLayout toolbar = new HorizontalLayout(searchField, addButton);
        toolbar.setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        toolbar.expand(searchField);

        add(breadcrumb, header, toolbar, sponsorshipGrid);
        setSizeFull();

        refreshSponsorships();
    }

    private void configureGrid() {
        sponsorshipGrid.removeAllColumns();
        
        // Company column
        sponsorshipGrid.addColumn(new ComponentRenderer<>(sponsorship -> {
            CompanyRecord company = getCompany(sponsorship.companyId());
            return new Span(company != null ? company.name() : "Unknown");
        })).setHeader("Company").setSortable(true).setAutoWidth(true);
        
        // From Date
        sponsorshipGrid.addColumn(sponsorship -> 
            sponsorship.fromDate() != null ? sponsorship.fromDate().format(DATE_FORMATTER) : "")
            .setHeader("From Date")
            .setSortable(true)
            .setAutoWidth(true);
            
        // To Date  
        sponsorshipGrid.addColumn(sponsorship -> 
            sponsorship.toDate() != null ? sponsorship.toDate().format(DATE_FORMATTER) : "Ongoing")
            .setHeader("To Date")
            .setSortable(true)
            .setAutoWidth(true);
            
        // Level
        sponsorshipGrid.addColumn(sponsorship ->
            sponsorship.sponsorshipLevel() != null ? sponsorship.sponsorshipLevel() : "")
            .setHeader("Level")
            .setAutoWidth(true);
            
        // Status
        sponsorshipGrid.addColumn(new ComponentRenderer<>(sponsorship -> {
            Span badge = new Span();
            badge.getElement().getThemeList().add("badge");
            
            if (sponsorship.isActive()) {
                badge.setText("Active");
                badge.getElement().getThemeList().add("success");
            } else if (sponsorship.isPast()) {
                badge.setText("Past");
                badge.getElement().getThemeList().add("contrast");
            } else {
                badge.setText("Future");
                badge.getElement().getThemeList().add("primary");
            }
            
            return badge;
        })).setHeader("Status").setAutoWidth(true);

        // Notes
        sponsorshipGrid.addColumn(sponsorship -> 
            sponsorship.notes() != null ? sponsorship.notes() : "")
            .setHeader("Notes")
            .setAutoWidth(true);

        // Actions column
        sponsorshipGrid.addComponentColumn(sponsorship -> {
            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            editButton.addClickListener(e -> openSponsorshipDialog(sponsorship));
            
            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteButton.addClickListener(e -> confirmDelete(sponsorship));
            
            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Actions").setAutoWidth(true);

        sponsorshipGrid.setWidthFull();
        sponsorshipGrid.getStyle().set("flex-grow", "1");
    }

    private void configureSearch() {
        searchField.setPlaceholder("Search companies...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterSponsorships(e.getValue()));
        searchField.setWidthFull();
    }

    private void filterSponsorships(String searchTerm) {
        if (searchTerm == null || searchTerm.isEmpty()) {
            sponsorshipGrid.setItems(allSponsorships);
        } else {
            String lowerSearch = searchTerm.toLowerCase();
            List<SponsorshipRecord> filtered = allSponsorships.stream()
                .filter(sponsorship -> {
                    CompanyRecord company = getCompany(sponsorship.companyId());
                    return company != null && company.name().toLowerCase().contains(lowerSearch);
                })
                .toList();
            sponsorshipGrid.setItems(filtered);
        }
    }

    private void openSponsorshipDialog(SponsorshipRecord sponsorship) {
        SponsorshipDialog dialog = new SponsorshipDialog(
            sponsorship,
            this::saveSponsorship,
            companyService
        );
        dialog.open();
    }

    private void saveSponsorship(SponsorshipRecord sponsorship) {
        try {
            sponsorshipService.saveSponsorship(sponsorship);
            Notification.show("Sponsorship saved successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshSponsorships();
        } catch (Exception e) {
            Notification.show("Error saving sponsorship: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void confirmDelete(SponsorshipRecord sponsorship) {
        CompanyRecord company = getCompany(sponsorship.companyId());
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete Sponsorship");
        dialog.setText("Are you sure you want to delete the sponsorship for " + 
                      (company != null ? company.name() : "this company") + "?");
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(event -> deleteSponsorship(sponsorship));
        dialog.open();
    }

    private void deleteSponsorship(SponsorshipRecord sponsorship) {
        try {
            sponsorshipService.deleteSponsorship(sponsorship.id());
            Notification.show("Sponsorship deleted successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshSponsorships();
        } catch (Exception e) {
            Notification.show("Error deleting sponsorship: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void refreshSponsorships() {
        allSponsorships = sponsorshipService.getAllSponsorships();
        sponsorshipGrid.setItems(allSponsorships);
        
        // Refresh company cache
        companyCache.clear();
        for (SponsorshipRecord sponsorship : allSponsorships) {
            if (!companyCache.containsKey(sponsorship.companyId())) {
                companyService.getCompanyById(sponsorship.companyId())
                    .ifPresent(company -> companyCache.put(company.id(), company));
            }
        }
    }
    
    private CompanyRecord getCompany(Long companyId) {
        if (!companyCache.containsKey(companyId)) {
            companyService.getCompanyById(companyId)
                .ifPresent(company -> companyCache.put(companyId, company));
        }
        return companyCache.get(companyId);
    }
}