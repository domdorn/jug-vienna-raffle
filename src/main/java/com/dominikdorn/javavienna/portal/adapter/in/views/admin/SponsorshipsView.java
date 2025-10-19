package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.company.GetAllCompaniesUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyByIdUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.DisplaySponsorshipListUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.CreateSponsorshipUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.UpdateSponsorshipUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.DeleteSponsorshipUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.GetSponsorshipLevelsUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.dto.SponsorshipListAdminViewData;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.button.Button;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.button.ButtonVariant;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.grid.Grid;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.H2;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.Span;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.notification.Notification;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.textfield.TextField;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.Menu;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.PageTitle;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.Route;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import org.vaadin.lineawesome.LineAwesomeIconUrl;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;

import java.time.format.DateTimeFormatter;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.HashMap;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.List;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.Map;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;

@Route(value = "admin/sponsorships", layout = MainLayout.class)
@PageTitle("Sponsorships")
@Menu(order = 6, icon = LineAwesomeIconUrl.HAND_HOLDING_USD_SOLID, title = "Sponsorships")
@RolesAllowed(Roles.ADMIN)
public class SponsorshipsView extends VerticalLayout {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    
    private final Grid<SponsorshipListAdminViewData.SponsorshipAdminItem> sponsorshipGrid = new Grid<>(SponsorshipListAdminViewData.SponsorshipAdminItem.class);
    private final TextField searchField = new TextField();
    private final GetAllCompaniesUseCase getAllCompaniesUseCase;
    private final GetCompanyByIdUseCase getCompanyByIdUseCase;
    private final DisplaySponsorshipListUseCase displaySponsorshipListUseCase;
    private final CreateSponsorshipUseCase createSponsorshipUseCase;
    private final UpdateSponsorshipUseCase updateSponsorshipUseCase;
    private final DeleteSponsorshipUseCase deleteSponsorshipUseCase;
    private final GetSponsorshipLevelsUseCase getSponsorshipLevelsUseCase;
    private List<SponsorshipListAdminViewData.SponsorshipAdminItem> allSponsorships;

    public SponsorshipsView(GetAllCompaniesUseCase getAllCompaniesUseCase,
                           GetCompanyByIdUseCase getCompanyByIdUseCase,
                           DisplaySponsorshipListUseCase displaySponsorshipListUseCase,
                           CreateSponsorshipUseCase createSponsorshipUseCase,
                           UpdateSponsorshipUseCase updateSponsorshipUseCase,
                           DeleteSponsorshipUseCase deleteSponsorshipUseCase,
                           GetSponsorshipLevelsUseCase getSponsorshipLevelsUseCase) {
        this.getAllCompaniesUseCase = getAllCompaniesUseCase;
        this.getCompanyByIdUseCase = getCompanyByIdUseCase;
        this.displaySponsorshipListUseCase = displaySponsorshipListUseCase;
        this.createSponsorshipUseCase = createSponsorshipUseCase;
        this.updateSponsorshipUseCase = updateSponsorshipUseCase;
        this.deleteSponsorshipUseCase = deleteSponsorshipUseCase;
        this.getSponsorshipLevelsUseCase = getSponsorshipLevelsUseCase;
        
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
        sponsorshipGrid.addColumn(sponsorship -> sponsorship.companyName())
            .setHeader("Company")
            .setSortable(true)
            .setAutoWidth(true);
        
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
            
            badge.setText(sponsorship.getStatus());
            if (sponsorship.isActive()) {
                badge.getElement().getThemeList().add("success");
            } else if (sponsorship.isPast()) {
                badge.getElement().getThemeList().add("contrast");
            } else {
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
            List<SponsorshipListAdminViewData.SponsorshipAdminItem> filtered = allSponsorships.stream()
                .filter(sponsorship -> 
                    sponsorship.companyName().toLowerCase().contains(lowerSearch)
                )
                .toList();
            sponsorshipGrid.setItems(filtered);
        }
    }

    private void openSponsorshipDialog(SponsorshipListAdminViewData.SponsorshipAdminItem sponsorship) {
        // Convert SponsorshipAdminItem to SponsorshipRecord for the dialog
        SponsorshipRecord sponsorshipRecord = null;
        if (sponsorship != null) {
            sponsorshipRecord = new SponsorshipRecord(
                sponsorship.id(),
                sponsorship.companyId(),
                sponsorship.fromDate(),
                sponsorship.toDate(),
                sponsorship.sponsorshipLevel(),
                sponsorship.notes(),
                sponsorship.createdAt(),
                sponsorship.updatedAt()
            );
        }
        
        final SponsorshipDialog[] dialogHolder = new SponsorshipDialog[1];
        dialogHolder[0] = new SponsorshipDialog(
            sponsorshipRecord,
            (sponsorshipToSave) -> {
                boolean success = saveSponsorship(sponsorshipToSave);
                if (success) {
                    dialogHolder[0].close();
                }
                // If not successful, dialog remains open with data intact
            },
            getAllCompaniesUseCase,
            getCompanyByIdUseCase,
            getSponsorshipLevelsUseCase
        );
        dialogHolder[0].open();
    }

    private boolean saveSponsorship(SponsorshipRecord sponsorship) {
        try {
            if (sponsorship.id() == null) {
                // Create new sponsorship
                CreateSponsorshipUseCase.Input input = new CreateSponsorshipUseCase.Input(
                    sponsorship.companyId(),
                    sponsorship.fromDate(),
                    sponsorship.toDate(),
                    sponsorship.sponsorshipLevel(),
                    sponsorship.notes()
                );
                CreateSponsorshipUseCase.Result result = createSponsorshipUseCase.execute(input);
                if (!result.success()) {
                    Notification.show("Error: " + result.errorMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    return false;
                }
            } else {
                // Update existing sponsorship
                UpdateSponsorshipUseCase.Input input = new UpdateSponsorshipUseCase.Input(
                    sponsorship.id(),
                    sponsorship.companyId(),
                    sponsorship.fromDate(),
                    sponsorship.toDate(),
                    sponsorship.sponsorshipLevel(),
                    sponsorship.notes()
                );
                UpdateSponsorshipUseCase.Result result = updateSponsorshipUseCase.execute(input);
                if (!result.success()) {
                    Notification.show("Error: " + result.errorMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    return false;
                }
            }
            Notification.show("Sponsorship saved successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshSponsorships();
            return true;
        } catch (Exception e) {
            Notification.show("Error saving sponsorship: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return false;
        }
    }

    private void confirmDelete(SponsorshipListAdminViewData.SponsorshipAdminItem sponsorship) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete Sponsorship");
        dialog.setText("Are you sure you want to delete the sponsorship for " + 
                      sponsorship.companyName() + "?");
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(event -> deleteSponsorship(sponsorship));
        dialog.open();
    }

    private void deleteSponsorship(SponsorshipListAdminViewData.SponsorshipAdminItem sponsorship) {
        try {
            DeleteSponsorshipUseCase.Input input = new DeleteSponsorshipUseCase.Input(sponsorship.id());
            DeleteSponsorshipUseCase.Result result = deleteSponsorshipUseCase.execute(input);
            if (!result.success()) {
                throw new RuntimeException(result.errorMessage());
            }
            Notification.show("Sponsorship deleted successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshSponsorships();
        } catch (Exception e) {
            Notification.show("Error deleting sponsorship: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void refreshSponsorships() {
        SponsorshipListAdminViewData data = displaySponsorshipListUseCase.execute();
        allSponsorships = data.sponsorships();
        sponsorshipGrid.setItems(allSponsorships);
    }
}