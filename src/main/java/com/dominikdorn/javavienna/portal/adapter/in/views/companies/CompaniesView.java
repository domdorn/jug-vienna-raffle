package com.dominikdorn.javavienna.portal.adapter.in.views.companies;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.usecase.company.DisplayCompanyCardsWithSpeakersUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyDetailsWithSpeakersUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData.CompanyCardData;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData.CurrentSpeakerData;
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

@Route(value = "companies", layout = MainLayout.class)
@PageTitle("Companies")
@Menu(order = 3, icon = LineAwesomeIconUrl.BUILDING_SOLID, title = "Companies")
@AnonymousAllowed
public class CompaniesView extends VerticalLayout {

    private final DisplayCompanyCardsWithSpeakersUseCase displayCompanyCardsUseCase;
    private final GetCompanyByIdUseCase getCompanyByIdUseCase;
    private final GetCompanyDetailsWithSpeakersUseCase getCompanyDetailsUseCase;
    
    private final Div companiesContainer;
    private final Tab allTab;
    private final Tab hallOfFameTab;

    public CompaniesView(DisplayCompanyCardsWithSpeakersUseCase displayCompanyCardsUseCase,
                        GetCompanyByIdUseCase getCompanyByIdUseCase,
                        GetCompanyDetailsWithSpeakersUseCase getCompanyDetailsUseCase) {
        this.displayCompanyCardsUseCase = displayCompanyCardsUseCase;
        this.getCompanyByIdUseCase = getCompanyByIdUseCase;
        this.getCompanyDetailsUseCase = getCompanyDetailsUseCase;
        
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
        
        // Initially show all companies
        updateCompanyList(allTab);
        
        add(companiesContainer);
    }
    
    private Div createCompanyCard(CompanyCardData company) {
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
        if (company.isCurrentSponsor() || company.wasSponsor()) {
            HorizontalLayout badgeLayout = new HorizontalLayout();
            badgeLayout.setWidthFull();
            badgeLayout.setJustifyContentMode(JustifyContentMode.END);
            
            Span badge = new Span();
            badge.getElement().getThemeList().add("badge");
            
            if (company.isCurrentSponsor()) {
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
        
        Image logo = null;
        
        // Prefer logoImageUuid over logoUrl
        if (company.logoImageUuid() != null) {
            logo = new Image("/api/images/" + company.logoImageUuid() + "?t=" + System.currentTimeMillis(), company.name());
        } else if (company.logoUrl() != null && !company.logoUrl().isEmpty()) {
            logo = new Image(company.logoUrl(), company.name());
        }
        
        if (logo != null) {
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
        if (!company.currentSpeakers().isEmpty()) {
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
            
            for (CurrentSpeakerData speaker : company.currentSpeakers()) {
                HorizontalLayout speakerInfo = new HorizontalLayout();
                speakerInfo.setAlignItems(Alignment.CENTER);
                speakerInfo.addClassName(LumoUtility.Margin.Top.XSMALL);
                
                Icon userIcon = VaadinIcon.USER.create();
                userIcon.setSize("16px");
                speakerInfo.add(userIcon);
                
                String speakerText = speaker.speakerName();
                if (speaker.jobTitle() != null) {
                    speakerText += " - " + speaker.jobTitle();
                }
                
                Span speakerName = new Span(speakerText);
                speakerName.addClassName(LumoUtility.FontSize.SMALL);
                speakerInfo.add(speakerName);
                
                // Add talk count
                if (speaker.talkCount() > 0) {
                    Span talksCount = new Span(" (" + speaker.talkCount() + " talks)");
                    talksCount.addClassNames(
                        LumoUtility.TextColor.SECONDARY,
                        LumoUtility.FontSize.XSMALL
                    );
                    speakerInfo.add(talksCount);
                }
                
                speakersList.add(speakerInfo);
            }
            
            card.add(speakersList);
        }
        
        // Total talks count at bottom of card
        if (company.totalTalkCount() > 0) {
            Hr totalSeparator = new Hr();
            totalSeparator.addClassName(LumoUtility.Margin.Vertical.MEDIUM);
            card.add(totalSeparator);
            
            HorizontalLayout statsLayout = new HorizontalLayout();
            statsLayout.setAlignItems(Alignment.CENTER);
            statsLayout.setJustifyContentMode(JustifyContentMode.CENTER);
            
            Icon talkIcon = VaadinIcon.PRESENTATION.create();
            talkIcon.setSize("20px");
            talkIcon.setColor("var(--lumo-primary-color)");
            
            Span talkCount = new Span(company.totalTalkCount() + " Total Talks");
            talkCount.addClassNames(
                LumoUtility.FontWeight.MEDIUM,
                LumoUtility.TextColor.PRIMARY
            );
            
            statsLayout.add(talkIcon, talkCount);
            card.add(statsLayout);
        }
        
        // Click handler to show company details
        card.addClickListener(e -> showCompanyDetails(company.id()));
        
        return card;
    }
    
    private void updateCompanyList(Tab selectedTab) {
        boolean filterSponsorsOnly = selectedTab == hallOfFameTab;
        
        // Use the use case to get all data in one call
        CompanyCardsWithSpeakersViewData viewData = displayCompanyCardsUseCase.execute(
            new DisplayCompanyCardsWithSpeakersUseCase.Input(filterSponsorsOnly)
        );
        
        displayCompanies(viewData.companies());
    }
    
    private void displayCompanies(java.util.List<CompanyCardData> companies) {
        // Clear existing content
        companiesContainer.removeAll();
        
        // Create cards for each company (already sorted by the use case)
        for (CompanyCardData company : companies) {
            Div card = createCompanyCard(company);
            companiesContainer.add(card);
        }
    }
    
    private void showCompanyDetails(Long companyId) {
        // Load company and show detail dialog
        CompanyRecord company = getCompanyByIdUseCase.execute(new GetCompanyByIdUseCase.Input(companyId));
        CompanyDetailDialog dialog = new CompanyDetailDialog(company, getCompanyDetailsUseCase);
        dialog.open();
    }
}