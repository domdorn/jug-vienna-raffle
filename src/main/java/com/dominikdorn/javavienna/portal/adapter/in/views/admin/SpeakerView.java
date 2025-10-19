package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.*;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.dto.SpeakerListAdminViewData;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.dto.SpeakerListAdminViewData.SpeakerAdminItem;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompaniesForSpeakerUseCase;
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
import com.dominikdorn.javavienna.portal.usecase.admin.company.ManageSpeakerCompanyUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.speaker.CheckSpeakerNameExistsUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.DisplaySpeakerBadgeListUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.GetBadgesForSpeakerUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.SpeakerDialog.SpeakerWithCompanies;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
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
import com.vaadin.flow.component.dialog.Dialog;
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
import com.vaadin.flow.component.html.Image;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.Span;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.icon.Icon;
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

import java.util.List;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;

@Route(value = "admin/speakers", layout = MainLayout.class)
@PageTitle("Speakers")
@Menu(order = 2, icon = LineAwesomeIconUrl.USER_TIE_SOLID, title = "Speakers")
@RolesAllowed(Roles.ADMIN)
public class SpeakerView extends VerticalLayout {

    private final Grid<SpeakerAdminItem> speakerGrid = new Grid<>(SpeakerAdminItem.class);
    private final TextField searchField = new TextField();
    private final DisplaySpeakerListAdminUseCase displaySpeakerListAdminUseCase;
    private final CreateSpeakerUseCase createSpeakerUseCase;
    private final UpdateSpeakerUseCase updateSpeakerUseCase;
    private final DeleteSpeakerUseCase deleteSpeakerUseCase;
    private final ManageSpeakerBadgesUseCase manageSpeakerBadgesUseCase;
    private final GetCompaniesForSpeakerUseCase getCompaniesForSpeakerUseCase;
    private final GetAllCompaniesUseCase getAllCompaniesUseCase;
    private final GetCompanyByIdUseCase getCompanyByIdUseCase;
    private final ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase;
    private final CheckSpeakerNameExistsUseCase checkSpeakerNameExistsUseCase;
    private final DisplaySpeakerBadgeListUseCase displaySpeakerBadgeListUseCase;
    private final GetBadgesForSpeakerUseCase getBadgesForSpeakerUseCase;
    private final ImageServicePort imageService;
    private SpeakerListAdminViewData currentViewData;

    public SpeakerView(DisplaySpeakerListAdminUseCase displaySpeakerListAdminUseCase,
                       CreateSpeakerUseCase createSpeakerUseCase,
                       UpdateSpeakerUseCase updateSpeakerUseCase,
                       DeleteSpeakerUseCase deleteSpeakerUseCase,
                       ManageSpeakerBadgesUseCase manageSpeakerBadgesUseCase,
                       GetCompaniesForSpeakerUseCase getCompaniesForSpeakerUseCase,
                       GetAllCompaniesUseCase getAllCompaniesUseCase,
                       GetCompanyByIdUseCase getCompanyByIdUseCase,
                       ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase,
                       CheckSpeakerNameExistsUseCase checkSpeakerNameExistsUseCase,
                       DisplaySpeakerBadgeListUseCase displaySpeakerBadgeListUseCase,
                       GetBadgesForSpeakerUseCase getBadgesForSpeakerUseCase,
                       ImageServicePort imageService) {
        this.displaySpeakerListAdminUseCase = displaySpeakerListAdminUseCase;
        this.createSpeakerUseCase = createSpeakerUseCase;
        this.updateSpeakerUseCase = updateSpeakerUseCase;
        this.deleteSpeakerUseCase = deleteSpeakerUseCase;
        this.manageSpeakerBadgesUseCase = manageSpeakerBadgesUseCase;
        this.getCompaniesForSpeakerUseCase = getCompaniesForSpeakerUseCase;
        this.getAllCompaniesUseCase = getAllCompaniesUseCase;
        this.getCompanyByIdUseCase = getCompanyByIdUseCase;
        this.manageSpeakerCompanyUseCase = manageSpeakerCompanyUseCase;
        this.checkSpeakerNameExistsUseCase = checkSpeakerNameExistsUseCase;
        this.displaySpeakerBadgeListUseCase = displaySpeakerBadgeListUseCase;
        this.getBadgesForSpeakerUseCase = getBadgesForSpeakerUseCase;
        this.imageService = imageService;

        // Breadcrumb navigation
        HorizontalLayout breadcrumb = new HorizontalLayout();
        breadcrumb.addClassName("breadcrumb");
        breadcrumb.getStyle().set("padding", "var(--lumo-space-s) var(--lumo-space-m)");
        breadcrumb.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        
        Span adminText = new Span("Admin");
        adminText.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        Span separator = new Span("/");
        separator.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        Span currentPage = new Span("Speakers");
        currentPage.getStyle().set("color", "var(--lumo-secondary-text-color)");
        
        breadcrumb.add(adminText, separator, currentPage);

        H2 header = new H2("Speakers");
        header.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.MEDIUM);

        configureGrid();
        configureSearch();

        Button addButton = new Button("Add Speaker", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openSpeakerDialog(null));

        HorizontalLayout toolbar = new HorizontalLayout(searchField, addButton);
        toolbar.setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        toolbar.expand(searchField);

        add(breadcrumb, header, toolbar, speakerGrid);
        setSizeFull();

        refreshSpeakers();
    }

    private void configureGrid() {
        speakerGrid.removeAllColumns();
        
        // Profile picture column
        speakerGrid.addColumn(new ComponentRenderer<>(speaker -> {
            Image img = null;
            
            // Prefer profileImageUuid over profilePicUrl
            if (speaker.profileImageUuid() != null) {
                // Add timestamp to prevent caching issues
                img = new Image("/api/images/" + speaker.profileImageUuid() + "?t=" + System.currentTimeMillis(), speaker.name());
            } else if (speaker.profilePicUrl() != null && !speaker.profilePicUrl().isEmpty()) {
                img = new Image(speaker.profilePicUrl(), speaker.name());
            }
            
            if (img != null) {
                img.setHeight("40px");
                img.setWidth("40px");
                img.getStyle().set("border-radius", "50%");
                img.getStyle().set("object-fit", "cover");
                return img;
            } else {
                Icon icon = VaadinIcon.USER.create();
                icon.setSize("40px");
                return icon;
            }
        })).setHeader("Photo").setAutoWidth(true).setFlexGrow(0);

        speakerGrid.addColumn(SpeakerAdminItem::name)
            .setHeader("Name")
            .setAutoWidth(true)
            .setSortable(true);
            
        // Social links column
        speakerGrid.addColumn(new ComponentRenderer<>(speaker -> {
            HorizontalLayout links = new HorizontalLayout();
            links.setSpacing(false);
            links.setPadding(false);
            
            if (speaker.linkedinUrl() != null && !speaker.linkedinUrl().isEmpty()) {
                Button linkedin = new Button(VaadinIcon.LINK.create());
                linkedin.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                linkedin.setTooltipText("LinkedIn");
                links.add(linkedin);
            }
            
            if (speaker.twitterHandle() != null && !speaker.twitterHandle().isEmpty()) {
                Button twitter = new Button(VaadinIcon.TWITTER.create());
                twitter.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                twitter.setTooltipText("Twitter");
                links.add(twitter);
            }
            
            if (speaker.githubHandle() != null && !speaker.githubHandle().isEmpty()) {
                Button github = new Button(VaadinIcon.CODE.create());
                github.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                github.setTooltipText("GitHub");
                links.add(github);
            }
            
            return links;
        })).setHeader("Social").setAutoWidth(true);

        // Status column
        speakerGrid.addColumn(new ComponentRenderer<>(speaker -> {
            Span badge = new Span(speaker.active() ? "Active" : "Inactive");
            badge.getElement().getThemeList().add("badge");
            if (!speaker.active()) {
                badge.getElement().getThemeList().add("error");
            }
            return badge;
        })).setHeader("Status").setAutoWidth(true);

        // Actions column
        speakerGrid.addComponentColumn(speaker -> {
            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            editButton.addClickListener(e -> openSpeakerDialog(speaker));
            
            Button deactivateButton = new Button(speaker.active() ? 
                VaadinIcon.BAN.create() : VaadinIcon.CHECK.create());
            deactivateButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            deactivateButton.setTooltipText(speaker.active() ? "Deactivate" : "Activate");
            deactivateButton.addClickListener(e -> toggleSpeakerStatus(speaker));
            
            return new HorizontalLayout(editButton, deactivateButton);
        }).setHeader("Actions").setAutoWidth(true);

        speakerGrid.setWidthFull();
        speakerGrid.getStyle().set("flex-grow", "1");
    }

    private void configureSearch() {
        searchField.setPlaceholder("Search speakers...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterSpeakers(e.getValue()));
        searchField.setWidthFull();
    }

    private void filterSpeakers(String searchTerm) {
        DisplaySpeakerListAdminUseCase.Input input = new DisplaySpeakerListAdminUseCase.Input(searchTerm, false);
        currentViewData = displaySpeakerListAdminUseCase.execute(input);
        speakerGrid.setItems(currentViewData.speakers());
    }

    private void openSpeakerDialog(SpeakerAdminItem speaker) {
        // Convert SpeakerAdminItem to SpeakerRecord if editing
        SpeakerRecord speakerRecord = null;
        if (speaker != null) {
            speakerRecord = new SpeakerRecord(
                speaker.id(),
                speaker.name(),
                speaker.bio(),
                speaker.profilePicUrl(),
                speaker.profileImageUuid(),
                speaker.linkedinUrl(),
                speaker.twitterHandle(),
                speaker.githubHandle(),
                speaker.websiteUrl(),
                speaker.active(),
                speaker.createdAt(),
                speaker.updatedAt()
            );
        }
        
        SpeakerDialog dialog = new SpeakerDialog(
            speakerRecord,
            this::saveSpeaker,
            checkSpeakerNameExistsUseCase,
            getCompaniesForSpeakerUseCase,
            getAllCompaniesUseCase,
            getCompanyByIdUseCase,
            displaySpeakerBadgeListUseCase,
            getBadgesForSpeakerUseCase,
            imageService
        );
        dialog.open();
    }

    private void saveSpeaker(SpeakerWithCompanies speakerWithCompanies) {
        try {
            // Determine if creating or updating
            SpeakerRecord savedSpeaker;
            if (speakerWithCompanies.speaker().id() == null) {
                // Create new speaker
                CreateSpeakerUseCase.Input input = new CreateSpeakerUseCase.Input(
                    speakerWithCompanies.speaker().name(),
                    speakerWithCompanies.speaker().bio(),
                    speakerWithCompanies.speaker().profilePicUrl(),
                    speakerWithCompanies.speaker().profileImageUuid(),
                    speakerWithCompanies.speaker().linkedinUrl(),
                    speakerWithCompanies.speaker().twitterHandle(),
                    speakerWithCompanies.speaker().githubHandle(),
                    speakerWithCompanies.speaker().websiteUrl(),
                    speakerWithCompanies.speaker().active()
                );
                CreateSpeakerUseCase.Result result = createSpeakerUseCase.execute(input);
                if (!result.success()) {
                    throw new Exception(result.errorMessage());
                }
                savedSpeaker = result.speaker();
            } else {
                // Update existing speaker
                UpdateSpeakerUseCase.Input input = new UpdateSpeakerUseCase.Input(
                    speakerWithCompanies.speaker().id(),
                    speakerWithCompanies.speaker().name(),
                    speakerWithCompanies.speaker().bio(),
                    speakerWithCompanies.speaker().profilePicUrl(),
                    speakerWithCompanies.speaker().profileImageUuid(),
                    speakerWithCompanies.speaker().linkedinUrl(),
                    speakerWithCompanies.speaker().twitterHandle(),
                    speakerWithCompanies.speaker().githubHandle(),
                    speakerWithCompanies.speaker().websiteUrl(),
                    speakerWithCompanies.speaker().active()
                );
                UpdateSpeakerUseCase.Result result = updateSpeakerUseCase.execute(input);
                if (!result.success()) {
                    throw new Exception(result.errorMessage());
                }
                savedSpeaker = result.speaker();
            }
            
            // Handle company relationships
            if (savedSpeaker.id() != null) {
                // Get existing relationships for updating speakers
                List<SpeakerCompanyRecord> existingRelations = getCompaniesForSpeakerUseCase.execute(savedSpeaker.id());
                
                // Delete removed relationships
                for (SpeakerCompanyRecord existing : existingRelations) {
                    boolean stillExists = speakerWithCompanies.companyRelationships().stream()
                        .anyMatch(cr -> cr.speakerCompany.id() != null && 
                                       cr.speakerCompany.id().equals(existing.id()));
                    if (!stillExists) {
                        ManageSpeakerCompanyUseCase.Input removeInput = ManageSpeakerCompanyUseCase.Input.remove(existing.id());
                        ManageSpeakerCompanyUseCase.Result removeResult = manageSpeakerCompanyUseCase.execute(removeInput);
                        if (!removeResult.success()) {
                            throw new Exception(removeResult.errorMessage());
                        }
                    }
                }
                
                // Save new relationships
                for (var companyRel : speakerWithCompanies.companyRelationships()) {
                    if (companyRel.speakerCompany.id() == null) {
                        // Only add new relationships (existing ones are already in DB)
                        ManageSpeakerCompanyUseCase.Input addInput = ManageSpeakerCompanyUseCase.Input.add(
                            savedSpeaker.id(),
                            companyRel.company.id(),
                            companyRel.speakerCompany.jobTitle(),
                            companyRel.speakerCompany.startDate(),
                            companyRel.speakerCompany.endDate()
                        );
                        ManageSpeakerCompanyUseCase.Result addResult = manageSpeakerCompanyUseCase.execute(addInput);
                        if (!addResult.success()) {
                            throw new Exception(addResult.errorMessage());
                        }
                    }
                }
                
                // Handle badges
                if (speakerWithCompanies.badges() != null) {
                    List<Long> badgeIds = speakerWithCompanies.badges().stream()
                        .map(badge -> badge.id())
                        .toList();
                    ManageSpeakerBadgesUseCase.Input badgeInput = new ManageSpeakerBadgesUseCase.Input(
                        savedSpeaker.id(),
                        badgeIds
                    );
                    ManageSpeakerBadgesUseCase.Result badgeResult = manageSpeakerBadgesUseCase.execute(badgeInput);
                    if (!badgeResult.success()) {
                        throw new Exception(badgeResult.errorMessage());
                    }
                }
            }
            
            Notification.show("Speaker saved successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshSpeakers();
        } catch (Exception e) {
            Notification.show("Error saving speaker: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void toggleSpeakerStatus(SpeakerAdminItem speaker) {
        try {
            if (speaker.active()) {
                // Deactivate speaker
                DeleteSpeakerUseCase.Result result = deleteSpeakerUseCase.execute(speaker.id());
                if (!result.success()) {
                    throw new Exception(result.errorMessage());
                }
                Notification.show("Speaker deactivated", 3000, Notification.Position.BOTTOM_CENTER);
            } else {
                // Reactivate by updating with active = true
                UpdateSpeakerUseCase.Input input = new UpdateSpeakerUseCase.Input(
                    speaker.id(),
                    speaker.name(),
                    speaker.bio(),
                    speaker.profilePicUrl(),
                    speaker.profileImageUuid(),
                    speaker.linkedinUrl(),
                    speaker.twitterHandle(),
                    speaker.githubHandle(),
                    speaker.websiteUrl(),
                    true // activate
                );
                UpdateSpeakerUseCase.Result result = updateSpeakerUseCase.execute(input);
                if (!result.success()) {
                    throw new Exception(result.errorMessage());
                }
                Notification.show("Speaker activated", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            }
            refreshSpeakers();
        } catch (Exception e) {
            Notification.show("Error updating speaker status: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void refreshSpeakers() {
        DisplaySpeakerListAdminUseCase.Input input = new DisplaySpeakerListAdminUseCase.Input(null, false);
        currentViewData = displaySpeakerListAdminUseCase.execute(input);
        speakerGrid.setItems(currentViewData.speakers());
    }
}