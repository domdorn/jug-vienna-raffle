package com.dominikdorn.javavienna.portal.adapter.in.views.companies;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SponsorshipApplicationService;
import com.dominikdorn.javavienna.portal.port.in.TalkApplicationService;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.vaadin.lineawesome.LineAwesomeIconUrl;
import com.dominikdorn.javavienna.portal.usecase.event.GetAllEventsSortedUseCase;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Route(value = "companies", layout = MainLayout.class)
@PageTitle("Companies")
@Menu(order = 3, icon = LineAwesomeIconUrl.BUILDING_SOLID, title = "Companies")
@AnonymousAllowed
public class CompaniesView extends VerticalLayout {

    private final CompanyApplicationService companyService;
    private final SpeakerApplicationService speakerService;
    private final TalkApplicationService talkService;
    private final SponsorshipApplicationService sponsorshipService;
    private final GetAllEventsSortedUseCase getAllEventsSortedUseCase;
    
    private final Div companiesContainer;
    private final Tab allTab;
    private final Tab hallOfFameTab;

    public CompaniesView(CompanyApplicationService companyService, 
                        SpeakerApplicationService speakerService,
                        TalkApplicationService talkService,
                        SponsorshipApplicationService sponsorshipService,
                        GetAllEventsSortedUseCase getAllEventsSortedUseCase) {
        this.companyService = companyService;
        this.speakerService = speakerService;
        this.talkService = talkService;
        this.sponsorshipService = sponsorshipService;
        this.getAllEventsSortedUseCase = getAllEventsSortedUseCase;
        
        addClassName(LumoUtility.Padding.LARGE);
        setSpacing(true);
        setWidthFull();
        setPadding(true);
        
        // Header
        H1 title = new H1("Companies");
        title.addClassName(LumoUtility.Margin.Top.MEDIUM);
        add(title);
        
        // Description
        Paragraph description = new Paragraph(
            "Our speakers come from a variety of companies, from startups to established enterprises, " +
            "all contributing to the vibrant Java community in Vienna."
        );
        description.addClassName(LumoUtility.TextColor.SECONDARY);
        add(description);
        
        // Tabs
        allTab = new Tab("Alle");
        hallOfFameTab = new Tab("Hall of Fame");
        Tabs tabs = new Tabs(allTab, hallOfFameTab);
        tabs.addSelectedChangeListener(event -> updateCompanyList(event.getSelectedTab()));
        add(tabs);
        
        // Companies grid
        companiesContainer = new Div();
        companiesContainer.addClassName(LumoUtility.Margin.Top.LARGE);
        companiesContainer.setWidthFull();
        
        // Use flexbox as an alternative approach
        companiesContainer.getStyle()
            .set("display", "flex")
            .set("flex-wrap", "wrap")
            .set("gap", "1.5rem")
            .set("justify-content", "flex-start");
        
        List<CompanyRecord> companies = companyService.getAllCompanies();
        Map<Long, Integer> companyTalkCounts = calculateTalkCounts(companies);
        
        // Initially show all companies
        displayCompanies(companies, companyTalkCounts);
        
        add(companiesContainer);
    }
    
    private Div createCompanyCard(CompanyRecord company, Integer totalTalks, 
                                 boolean isCurrentSponsor, boolean wasSponsor) {
        Div card = new Div();
        card.addClassNames(
            LumoUtility.Padding.LARGE,
            LumoUtility.Border.ALL,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Background.CONTRAST_5
        );
        card.getStyle().set("cursor", "pointer");
        card.getStyle().set("transition", "all 0.2s");
        card.getStyle().set("min-width", "300px");
        card.getStyle().set("max-width", "400px");
        card.getStyle().set("flex", "1 1 350px");
        
        // Add hover effect
        card.getElement().addEventListener("mouseenter", e -> 
            card.getStyle().set("transform", "translateY(-2px)")
                .set("box-shadow", "0 4px 12px rgba(0,0,0,0.1)"));
        card.getElement().addEventListener("mouseleave", e -> 
            card.getStyle().remove("transform").remove("box-shadow"));
        
        // Add sponsor badges
        if (isCurrentSponsor || wasSponsor) {
            HorizontalLayout badgeLayout = new HorizontalLayout();
            badgeLayout.setWidthFull();
            badgeLayout.setJustifyContentMode(JustifyContentMode.END);
            
            Span badge = new Span();
            badge.getElement().getThemeList().add("badge");
            
            if (isCurrentSponsor) {
                badge.setText("Active Sponsor");
                badge.getElement().getThemeList().add("success");
                badge.addClassNames(LumoUtility.FontSize.XSMALL);
            } else {
                badge.setText("Past Sponsor");
                badge.getElement().getThemeList().add("contrast");
                badge.addClassNames(LumoUtility.FontSize.XSMALL);
            }
            
            badgeLayout.add(badge);
            card.add(badgeLayout);
        }
        
        // Company header with logo
        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(Alignment.CENTER);
        header.setWidthFull();
        
        if (company.logoUrl() != null && !company.logoUrl().isEmpty()) {
            Image logo = new Image(company.logoUrl(), company.name());
            logo.setHeight("60px");
            logo.setMaxWidth("180px");
            logo.getStyle().set("object-fit", "contain");
            header.add(logo);
        } else {
            Icon icon = VaadinIcon.BUILDING.create();
            icon.setSize("60px");
            icon.setColor("var(--lumo-primary-color)");
            header.add(icon);
        }
        
        card.add(header);
        
        // Company name
        H3 companyName = new H3(company.name());
        companyName.addClassName(LumoUtility.Margin.Top.MEDIUM);
        companyName.addClassName(LumoUtility.Margin.Bottom.SMALL);
        card.add(companyName);
        
        // Website link
        if (company.websiteUrl() != null && !company.websiteUrl().isEmpty()) {
            Anchor websiteLink = new Anchor(company.websiteUrl(), "Visit website");
            websiteLink.setTarget("_blank");
            websiteLink.addClassNames(
                LumoUtility.TextColor.PRIMARY,
                LumoUtility.FontSize.SMALL
            );
            card.add(websiteLink);
        }
        
        // Description
        if (company.description() != null && !company.description().isEmpty()) {
            Paragraph desc = new Paragraph(company.description());
            desc.addClassNames(
                LumoUtility.TextColor.SECONDARY,
                LumoUtility.Margin.Top.SMALL,
                LumoUtility.FontSize.SMALL
            );
            desc.getStyle().set("display", "-webkit-box");
            desc.getStyle().set("-webkit-line-clamp", "3");
            desc.getStyle().set("-webkit-box-orient", "vertical");
            desc.getStyle().set("overflow", "hidden");
            card.add(desc);
        }
        
        // Current speakers
        List<SpeakerCompanyRecord> currentSpeakers = companyService.getCurrentSpeakersForCompany(company.id());
        if (!currentSpeakers.isEmpty()) {
            Hr separator = new Hr();
            separator.addClassName(LumoUtility.Margin.Vertical.MEDIUM);
            card.add(separator);
            
            H4 speakersTitle = new H4("Current Speakers");
            speakersTitle.addClassNames(LumoUtility.Margin.NONE, LumoUtility.FontSize.SMALL);
            card.add(speakersTitle);
            
            VerticalLayout speakersList = new VerticalLayout();
            speakersList.setPadding(false);
            speakersList.setSpacing(false);
            speakersList.addClassName(LumoUtility.Margin.Top.SMALL);
            
            for (SpeakerCompanyRecord speakerCompany : currentSpeakers) {
                Optional<SpeakerRecord> speaker = speakerService.getSpeakerById(speakerCompany.speakerId());
                if (speaker.isPresent()) {
                    HorizontalLayout speakerInfo = new HorizontalLayout();
                    speakerInfo.setAlignItems(Alignment.CENTER);
                    speakerInfo.addClassName(LumoUtility.Margin.Top.XSMALL);
                    
                    Icon userIcon = VaadinIcon.USER.create();
                    userIcon.setSize("16px");
                    speakerInfo.add(userIcon);
                    
                    Span speakerName = new Span(speaker.get().name());
                    speakerName.addClassName(LumoUtility.FontSize.SMALL);
                    
                    if (speakerCompany.jobTitle() != null) {
                        speakerName.setText(speaker.get().name() + " - " + speakerCompany.jobTitle());
                    }
                    
                    speakerInfo.add(speakerName);
                    speakersList.add(speakerInfo);
                    
                    // Get talks by this speaker
                    List<TalkRecord> talks = talkService.getTalksBySpeakerId(speaker.get().id());
                    if (!talks.isEmpty()) {
                        Span talksCount = new Span(" (" + talks.size() + " talks)");
                        talksCount.addClassNames(
                            LumoUtility.TextColor.SECONDARY,
                            LumoUtility.FontSize.XSMALL
                        );
                        speakerInfo.add(talksCount);
                    }
                }
            }
            
            card.add(speakersList);
        }
        
        // Total talks count at bottom of card
        if (totalTalks != null && totalTalks > 0) {
            Hr totalSeparator = new Hr();
            totalSeparator.addClassName(LumoUtility.Margin.Vertical.MEDIUM);
            card.add(totalSeparator);
            
            HorizontalLayout statsLayout = new HorizontalLayout();
            statsLayout.setAlignItems(Alignment.CENTER);
            statsLayout.setJustifyContentMode(JustifyContentMode.CENTER);
            
            Icon talkIcon = VaadinIcon.PRESENTATION.create();
            talkIcon.setSize("20px");
            talkIcon.setColor("var(--lumo-primary-color)");
            
            Span talkCount = new Span(totalTalks + " Total Talks");
            talkCount.addClassNames(
                LumoUtility.FontWeight.MEDIUM,
                LumoUtility.TextColor.PRIMARY
            );
            
            statsLayout.add(talkIcon, talkCount);
            card.add(statsLayout);
        }
        
        // Click handler to show company details
        card.addClickListener(e -> showCompanyDetails(company));
        
        return card;
    }
    
    private void updateCompanyList(Tab selectedTab) {
        List<CompanyRecord> companies = companyService.getAllCompanies();
        
        if (selectedTab == hallOfFameTab) {
            // Filter to show only companies that were or are sponsors
            companies = companies.stream()
                .filter(company -> sponsorshipService.wasCompanyEverSponsor(company.id()))
                .toList();
        }
        
        Map<Long, Integer> companyTalkCounts = calculateTalkCounts(companies);
        displayCompanies(companies, companyTalkCounts);
    }
    
    private Map<Long, Integer> calculateTalkCounts(List<CompanyRecord> companies) {
        Map<Long, Integer> companyTalkCounts = new HashMap<>();
        
        for (CompanyRecord company : companies) {
            // Use a set to track unique talk IDs to avoid counting the same talk multiple times
            java.util.Set<Long> uniqueTalkIds = new java.util.HashSet<>();
            
            List<SpeakerCompanyRecord> speakerCompanies = companyService.getAllSpeakersForCompany(company.id());
            
            for (SpeakerCompanyRecord speakerCompany : speakerCompanies) {
                List<TalkRecord> talks = talkService.getTalksBySpeakerId(speakerCompany.speakerId());
                // Add all talk IDs to the set - duplicates will be automatically ignored
                for (TalkRecord talk : talks) {
                    if (talk.id() != null) {
                        uniqueTalkIds.add(talk.id());
                    }
                }
            }
            
            // The size of the set is the number of unique talks
            companyTalkCounts.put(company.id(), uniqueTalkIds.size());
        }
        
        return companyTalkCounts;
    }
    
    private void displayCompanies(List<CompanyRecord> companies, Map<Long, Integer> companyTalkCounts) {
        // Clear existing content
        companiesContainer.removeAll();
        
        // Create a mutable copy for sorting
        List<CompanyRecord> sortedCompanies = new ArrayList<>(companies);
        
        // Sort companies: sponsors first, then by number of talks (descending)
        sortedCompanies.sort((c1, c2) -> {
            boolean isSponsor1 = sponsorshipService.isCompanyCurrentSponsor(c1.id());
            boolean isSponsor2 = sponsorshipService.isCompanyCurrentSponsor(c2.id());
            
            if (isSponsor1 && !isSponsor2) return -1;
            if (!isSponsor1 && isSponsor2) return 1;
            
            int talks1 = companyTalkCounts.getOrDefault(c1.id(), 0);
            int talks2 = companyTalkCounts.getOrDefault(c2.id(), 0);
            return Integer.compare(talks2, talks1);
        });
        
        // Create cards for each company
        for (CompanyRecord company : sortedCompanies) {
            Integer talkCount = companyTalkCounts.get(company.id());
            boolean isCurrentSponsor = sponsorshipService.isCompanyCurrentSponsor(company.id());
            boolean wasSponsor = sponsorshipService.wasCompanyEverSponsor(company.id());
            
            Div card = createCompanyCard(company, talkCount, isCurrentSponsor, wasSponsor);
            companiesContainer.add(card);
        }
    }
    
    private void showCompanyDetails(CompanyRecord company) {
        // Navigate to company detail view or open a dialog
        // For now, we'll create a simple dialog
        CompanyDetailDialog dialog = new CompanyDetailDialog(company, companyService, speakerService, talkService, getAllEventsSortedUseCase);
        dialog.open();
    }
}