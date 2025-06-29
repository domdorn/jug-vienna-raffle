package com.dominikdorn.javavienna.portal.adapter.in.views.cfp;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalRecord;
import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.data.KeycloakUser;
import com.dominikdorn.javavienna.portal.usecase.cfp.ViewCfpDashboardUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "cfp/dashboard", layout = MainLayout.class)
@PageTitle("Speaker Dashboard - Call for Papers")
@RolesAllowed({"USER", "SPEAKER", "ADMIN"})
public class CfpDashboardView extends VerticalLayout implements AfterNavigationObserver {
    
    private final ViewCfpDashboardUseCase viewCfpDashboardUseCase;
    private final Grid<CfpProposalRecord> proposalGrid = new Grid<>(CfpProposalRecord.class, false);
    
    public CfpDashboardView(ViewCfpDashboardUseCase viewCfpDashboardUseCase) {
        this.viewCfpDashboardUseCase = viewCfpDashboardUseCase;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
    }
    
    private void setupHeader(CfpSpeakerProfileRecord speakerProfile) {
        // Header setup handled by createHeader method
    }
    
    private void setupStats(List<CfpProposalRecord> proposals) {
        // Stats setup handled by createStatsSection method
    }
    
    private void setupProposalGrid(List<CfpProposalRecord> proposals) {
        proposalGrid.addColumn(CfpProposalRecord::title)
            .setHeader("Title")
            .setAutoWidth(true)
            .setFlexGrow(2);
        
        proposalGrid.addColumn(proposal -> formatTalkType(proposal.talkType()))
            .setHeader("Type")
            .setAutoWidth(true);
        
        proposalGrid.addColumn(proposal -> proposal.durationMinutes() + " min")
            .setHeader("Duration")
            .setAutoWidth(true);
        
        proposalGrid.addColumn(proposal -> formatStatus(proposal.status()))
            .setHeader("Status")
            .setAutoWidth(true);
        
        proposalGrid.addColumn(proposal -> 
            proposal.createdAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
            .setHeader("Submitted")
            .setAutoWidth(true);
        
        proposalGrid.addComponentColumn(proposal -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.setSpacing(true);
            
            Button editButton = new Button(new Icon(VaadinIcon.EDIT));
            editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            editButton.setTooltipText("Edit Proposal");
            editButton.addClickListener(e -> {
                getUI().ifPresent(ui -> 
                    ui.navigate(CfpProposalSubmissionView.class, proposal.id())
                );
            });
            
            Button viewButton = new Button(new Icon(VaadinIcon.EYE));
            viewButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            viewButton.setTooltipText("View Proposal");
            // TODO: Implement view functionality
            
            actions.add(editButton, viewButton);
            
            // Only allow editing for submitted proposals
            editButton.setEnabled(proposal.status() == CfpProposalRecord.ProposalStatus.SUBMITTED);
            
            return actions;
        }).setHeader("Actions").setAutoWidth(true);
        
        proposalGrid.setItems(proposals);
        proposalGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
    }
    
    private VerticalLayout createHeader(CfpSpeakerProfileRecord speakerProfile) {
        VerticalLayout header = new VerticalLayout();
        header.setPadding(false);
        header.setSpacing(false);
        
        H1 title = new H1("Speaker Dashboard");
        title.addClassNames(LumoUtility.Margin.Bottom.NONE);
        
        Paragraph welcome = new Paragraph("Welcome back, " + speakerProfile.name() + "!");
        welcome.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.Margin.Top.NONE);
        
        header.add(title, welcome);
        return header;
    }
    
    private HorizontalLayout createStatsSection(List<CfpProposalRecord> proposals) {
        HorizontalLayout statsLayout = new HorizontalLayout();
        statsLayout.setWidthFull();
        statsLayout.setSpacing(true);
        statsLayout.addClassNames(LumoUtility.Margin.Bottom.LARGE);
        
        // Calculate stats
        long totalProposals = proposals.size();
        long submittedProposals = proposals.stream()
            .filter(p -> p.status() == CfpProposalRecord.ProposalStatus.SUBMITTED)
            .count();
        long acceptedProposals = proposals.stream()
            .filter(p -> p.status() == CfpProposalRecord.ProposalStatus.ACCEPTED)
            .count();
        long rejectedProposals = proposals.stream()
            .filter(p -> p.status() == CfpProposalRecord.ProposalStatus.REJECTED)
            .count();
        
        statsLayout.add(
            createStatCard("Total Proposals", String.valueOf(totalProposals), VaadinIcon.PRESENTATION, "primary"),
            createStatCard("Submitted", String.valueOf(submittedProposals), VaadinIcon.CLOCK, "contrast"),
            createStatCard("Accepted", String.valueOf(acceptedProposals), VaadinIcon.CHECK_CIRCLE, "success"),
            createStatCard("Rejected", String.valueOf(rejectedProposals), VaadinIcon.CLOSE_CIRCLE, "error")
        );
        
        return statsLayout;
    }
    
    private Div createStatCard(String label, String value, VaadinIcon icon, String color) {
        Div card = new Div();
        card.addClassNames(
            LumoUtility.Padding.MEDIUM,
            LumoUtility.Background.CONTRAST_5,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Flex.GROW
        );
        
        Icon cardIcon = icon.create();
        cardIcon.setSize("24px");
        cardIcon.setColor("var(--lumo-" + color + "-color)");
        
        H3 valueText = new H3(value);
        valueText.addClassNames(LumoUtility.Margin.NONE);
        
        Span labelText = new Span(label);
        labelText.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
        
        VerticalLayout content = new VerticalLayout(cardIcon, valueText, labelText);
        content.setPadding(false);
        content.setSpacing(false);
        content.setAlignItems(Alignment.CENTER);
        
        card.add(content);
        return card;
    }
    
    private VerticalLayout createProposalsSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSizeFull();
        section.setPadding(false);
        
        // Section header
        HorizontalLayout sectionHeader = new HorizontalLayout();
        sectionHeader.setWidthFull();
        sectionHeader.setAlignItems(Alignment.CENTER);
        sectionHeader.setJustifyContentMode(JustifyContentMode.BETWEEN);
        
        H2 sectionTitle = new H2("Your Proposals");
        sectionTitle.addClassNames(LumoUtility.Margin.NONE);
        
        Button newProposalButton = new Button("Submit New Proposal", new Icon(VaadinIcon.PLUS));
        newProposalButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newProposalButton.addClickListener(e -> {
            getUI().ifPresent(ui -> ui.navigate(CfpProposalSubmissionView.class));
        });
        
        sectionHeader.add(sectionTitle, newProposalButton);
        
        section.add(sectionHeader, proposalGrid);
        return section;
    }
    
    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        // Get current user
        KeycloakUser currentUser = (KeycloakUser) SecurityContextHolder.getContext()
            .getAuthentication().getPrincipal();
        
        try {
            // Load speaker data
            ViewCfpDashboardUseCase.DashboardData dashboardData = 
                viewCfpDashboardUseCase.getDashboardData(currentUser.getId());
            
            setupHeader(dashboardData.speakerProfile());
            setupStats(dashboardData.proposals());
            setupProposalGrid(dashboardData.proposals());
            
            removeAll();
            add(
                createHeader(dashboardData.speakerProfile()),
                createStatsSection(dashboardData.proposals()),
                createProposalsSection()
            );
        } catch (IllegalArgumentException e) {
            // No speaker profile exists
            removeAll();
            showNoProfileMessage();
        }
    }
    
    private void showNoProfileMessage() {
        H1 title = new H1("Speaker Dashboard");
        title.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        
        Div messageBox = new Div();
        messageBox.addClassNames(
            LumoUtility.Padding.LARGE,
            LumoUtility.Background.CONTRAST_5,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.TextAlignment.CENTER,
            LumoUtility.Margin.Top.XLARGE
        );
        
        Icon icon = VaadinIcon.USER_CARD.create();
        icon.setSize("48px");
        icon.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        
        H3 messageTitle = new H3("No Speaker Profile Found");
        messageTitle.addClassNames(LumoUtility.Margin.Bottom.SMALL);
        
        Paragraph message = new Paragraph(
            "Before you can submit talk proposals, you need to create a speaker profile."
        );
        message.addClassNames(LumoUtility.Margin.Bottom.LARGE);
        
        Button createProfileButton = new Button("Create Speaker Profile", e -> {
            getUI().ifPresent(ui -> ui.navigate(CfpSpeakerProfileView.class));
        });
        createProfileButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        
        messageBox.add(icon, messageTitle, message, createProfileButton);
        
        add(title, messageBox);
    }
    
    private String formatTalkType(CfpProposalRecord.TalkType type) {
        if (type == null) return "";
        return switch (type) {
            case PRESENTATION -> "Presentation";
            case WORKSHOP -> "Workshop";
            case LIGHTNING_TALK -> "Lightning Talk";
            case PANEL -> "Panel";
            case KEYNOTE -> "Keynote";
        };
    }
    
    private String formatStatus(CfpProposalRecord.ProposalStatus status) {
        return switch (status) {
            case SUBMITTED -> "Submitted";
            case UNDER_REVIEW -> "Under Review";
            case ACCEPTED -> "Accepted";
            case REJECTED -> "Rejected";
            case WITHDRAWN -> "Withdrawn";
        };
    }
}