package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SpeakerBadgeApplicationService;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.SpeakerDialog.SpeakerWithCompanies;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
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
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.List;

@Route(value = "admin/speakers", layout = MainLayout.class)
@PageTitle("Speakers")
@Menu(order = 2, icon = LineAwesomeIconUrl.USER_TIE_SOLID, title = "Speakers")
@AnonymousAllowed
public class SpeakerView extends VerticalLayout {

    private final Grid<SpeakerRecord> speakerGrid = new Grid<>(SpeakerRecord.class);
    private final TextField searchField = new TextField();
    private final SpeakerApplicationService speakerApplicationService;
    private final CompanyApplicationService companyApplicationService;
    private final SpeakerBadgeApplicationService badgeApplicationService;
    private List<SpeakerRecord> allSpeakers;

    public SpeakerView(SpeakerApplicationService speakerApplicationService,
                       CompanyApplicationService companyApplicationService,
                       SpeakerBadgeApplicationService badgeApplicationService) {
        this.speakerApplicationService = speakerApplicationService;
        this.companyApplicationService = companyApplicationService;
        this.badgeApplicationService = badgeApplicationService;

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
            if (speaker.profilePicUrl() != null && !speaker.profilePicUrl().isEmpty()) {
                Image img = new Image(speaker.profilePicUrl(), speaker.name());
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

        speakerGrid.addColumn(SpeakerRecord::name)
            .setHeader("Name")
            .setAutoWidth(true)
            .setSortable(true);
            
        speakerGrid.addColumn(speaker -> 
            speaker.company() != null ? speaker.company() : "")
            .setHeader("Company")
            .setAutoWidth(true)
            .setSortable(true);
            
        speakerGrid.addColumn(speaker -> 
            speaker.title() != null ? speaker.title() : "")
            .setHeader("Title")
            .setAutoWidth(true);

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
        if (searchTerm == null || searchTerm.isEmpty()) {
            speakerGrid.setItems(allSpeakers);
        } else {
            List<SpeakerRecord> filtered = speakerApplicationService.searchActiveSpeakers(searchTerm);
            speakerGrid.setItems(filtered);
        }
    }

    private void openSpeakerDialog(SpeakerRecord speaker) {
        SpeakerDialog dialog = new SpeakerDialog(
            speaker,
            this::saveSpeaker,
            speakerApplicationService,
            companyApplicationService,
            badgeApplicationService
        );
        dialog.open();
    }

    private void saveSpeaker(SpeakerWithCompanies speakerWithCompanies) {
        try {
            // First save the speaker
            SpeakerRecord savedSpeaker = speakerApplicationService.saveSpeaker(speakerWithCompanies.speaker());
            
            // Handle company relationships
            if (savedSpeaker.id() != null) {
                // Get existing relationships for updating speakers
                List<SpeakerCompanyRecord> existingRelations = companyApplicationService.getCompaniesForSpeaker(savedSpeaker.id());
                
                // Delete removed relationships
                for (SpeakerCompanyRecord existing : existingRelations) {
                    boolean stillExists = speakerWithCompanies.companyRelationships().stream()
                        .anyMatch(cr -> cr.speakerCompany.id() != null && 
                                       cr.speakerCompany.id().equals(existing.id()));
                    if (!stillExists) {
                        companyApplicationService.removeSpeakerFromCompany(existing.id());
                    }
                }
                
                // Save new relationships
                for (var companyRel : speakerWithCompanies.companyRelationships()) {
                    if (companyRel.speakerCompany.id() == null) {
                        // Only add new relationships (existing ones are already in DB)
                        companyApplicationService.addSpeakerToCompany(
                            savedSpeaker.id(),
                            companyRel.company.id(),
                            companyRel.speakerCompany.jobTitle(),
                            companyRel.speakerCompany.startDate(),
                            companyRel.speakerCompany.endDate()
                        );
                    }
                }
                
                // Handle badges
                if (speakerWithCompanies.badges() != null) {
                    List<Long> badgeIds = speakerWithCompanies.badges().stream()
                        .map(badge -> badge.id())
                        .toList();
                    speakerApplicationService.updateSpeakerBadges(savedSpeaker.id(), badgeIds);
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

    private void toggleSpeakerStatus(SpeakerRecord speaker) {
        try {
            if (speaker.active()) {
                speakerApplicationService.deactivateSpeaker(speaker.id());
                Notification.show("Speaker deactivated", 3000, Notification.Position.BOTTOM_CENTER);
            } else {
                // Reactivate by saving with active = true
                SpeakerRecord activated = new SpeakerRecord(
                    speaker.id(), speaker.name(), speaker.bio(), speaker.profilePicUrl(),
                    speaker.company(), speaker.title(), speaker.linkedinUrl(),
                    speaker.twitterHandle(), speaker.githubHandle(), speaker.websiteUrl(),
                    true, speaker.createdAt(), speaker.updatedAt()
                );
                speakerApplicationService.saveSpeaker(activated);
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
        allSpeakers = speakerApplicationService.getAllSpeakers();
        speakerGrid.setItems(allSpeakers);
    }
}