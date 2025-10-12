package com.dominikdorn.javavienna.portal.adapter.in.views.welcome;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.usecase.event.DisplayEventListUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventListViewData;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventListViewData.EventListItem;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.DisplaySponsorshipListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.dto.SponsorshipListAdminViewData;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Welcome | Java Vienna")
@AnonymousAllowed
public class WelcomeView extends HorizontalLayout {

    private final DisplayEventListUseCase displayEventListUseCase;
    private final DisplaySponsorshipListUseCase displaySponsorshipListUseCase;

    public WelcomeView(DisplayEventListUseCase displayEventListUseCase,
                       DisplaySponsorshipListUseCase displaySponsorshipListUseCase) {
        this.displayEventListUseCase = displayEventListUseCase;
        this.displaySponsorshipListUseCase = displaySponsorshipListUseCase;

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        // Main content area
        VerticalLayout mainContent = createMainContent();
        mainContent.addClassName(LumoUtility.Padding.LARGE);

        // Sponsor sidebar
        VerticalLayout sponsorSidebar = createSponsorSidebar();

        add(mainContent, sponsorSidebar);
        setFlexGrow(1, mainContent);
        sponsorSidebar.setWidth("300px");
    }

    private VerticalLayout createMainContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setSizeFull();

        // Logo
        Image logo = new Image("images/java-vienna-logo.png", "Java Vienna Logo");
        logo.setMaxWidth("600px");
        logo.addClassNames(LumoUtility.Margin.Bottom.LARGE);
        content.add(logo);

        // Description
        H2 title = new H2("Welcome to Java Vienna");
        title.addClassNames(LumoUtility.Margin.Bottom.SMALL);

        Paragraph description = new Paragraph(
            "Java Vienna is Austria's premier Java User Group, bringing together Java enthusiasts, " +
            "developers, and experts for regular meetups, talks, and networking. " +
            "Join us to learn about the latest Java technologies, share experiences, and connect with the community."
        );
        description.addClassNames(LumoUtility.Margin.Bottom.LARGE, LumoUtility.TextColor.SECONDARY);

        content.add(title, description);

        // Upcoming Event Section
        content.add(createUpcomingEventSection());

        // Past Events Section
        content.add(createPastEventsSection());

        return content;
    }

    private VerticalLayout createUpcomingEventSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);
        section.addClassNames(LumoUtility.Margin.Bottom.LARGE);

        H3 sectionTitle = new H3("Next Upcoming Event");
        sectionTitle.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        section.add(sectionTitle);

        EventListViewData viewData = displayEventListUseCase.execute(DisplayEventListUseCase.Input.all());

        List<EventListItem> upcomingEvents = viewData.events().stream()
            .filter(event -> event.startDateTime() != null && event.startDateTime().isAfter(OffsetDateTime.now()))
            .sorted(Comparator.comparing(EventListItem::startDateTime))
            .limit(1)
            .collect(Collectors.toList());

        if (upcomingEvents.isEmpty()) {
            Paragraph noEvents = new Paragraph("No upcoming events scheduled at the moment. Check back soon!");
            noEvents.addClassNames(LumoUtility.TextColor.SECONDARY);
            section.add(noEvents);
        } else {
            EventListItem nextEvent = upcomingEvents.get(0);
            section.add(createEventCard(nextEvent));
        }

        return section;
    }

    private VerticalLayout createPastEventsSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);

        H3 sectionTitle = new H3("Recent Past Events");
        sectionTitle.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        section.add(sectionTitle);

        EventListViewData viewData = displayEventListUseCase.execute(DisplayEventListUseCase.Input.all());

        List<EventListItem> pastEvents = viewData.events().stream()
            .filter(event -> event.startDateTime() != null && event.startDateTime().isBefore(OffsetDateTime.now()))
            .sorted(Comparator.comparing(EventListItem::startDateTime).reversed())
            .limit(3)
            .collect(Collectors.toList());

        if (pastEvents.isEmpty()) {
            Paragraph noEvents = new Paragraph("No past events to display.");
            noEvents.addClassNames(LumoUtility.TextColor.SECONDARY);
            section.add(noEvents);
        } else {
            pastEvents.forEach(event -> section.add(createEventCard(event)));
        }

        return section;
    }

    private Div createEventCard(EventListItem event) {
        Div card = new Div();
        card.addClassNames(
            LumoUtility.Padding.MEDIUM,
            LumoUtility.Border.ALL,
            LumoUtility.BorderColor.CONTRAST_10,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Margin.Bottom.SMALL
        );

        H4 eventTitle = new H4(event.title());
        eventTitle.addClassNames(LumoUtility.Margin.NONE, LumoUtility.Margin.Bottom.XSMALL);

        Paragraph eventDate = new Paragraph(
            event.startDateTime() != null
                ? event.startDateTime().format(java.time.format.DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm"))
                : "Date TBD"
        );
        eventDate.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL, LumoUtility.Margin.NONE);

        if (event.description() != null && !event.description().isEmpty()) {
            String shortDesc = event.description().length() > 200
                ? event.description().substring(0, 200) + "..."
                : event.description();
            Paragraph description = new Paragraph(shortDesc);
            description.addClassNames(LumoUtility.Margin.Top.SMALL);
            card.add(eventTitle, eventDate, description);
        } else {
            card.add(eventTitle, eventDate);
        }

        return card;
    }

    private VerticalLayout createSponsorSidebar() {
        VerticalLayout sidebar = new VerticalLayout();
        sidebar.addClassNames(
            LumoUtility.Padding.LARGE,
            LumoUtility.Background.CONTRAST_5
        );
        sidebar.setHeight("100%");
        sidebar.getStyle().set("position", "sticky");
        sidebar.getStyle().set("top", "0");

        H3 sponsorTitle = new H3("Our Sponsors");
        sponsorTitle.addClassNames(LumoUtility.Margin.Top.NONE, LumoUtility.Margin.Bottom.MEDIUM);
        sidebar.add(sponsorTitle);

        try {
            SponsorshipListAdminViewData sponsorships = displaySponsorshipListUseCase.execute();

            // Filter active sponsorships
            List<SponsorshipListAdminViewData.SponsorshipAdminItem> activeSponsors = sponsorships.sponsorships().stream()
                .filter(s -> {
                    LocalDateTime now = LocalDateTime.now();
                    return (s.fromDate() == null || !s.fromDate().isAfter(now.toLocalDate())) &&
                           (s.toDate() == null || !s.toDate().isBefore(now.toLocalDate()));
                })
                .collect(Collectors.toList());

            if (activeSponsors.isEmpty()) {
                Paragraph noSponsors = new Paragraph("We're looking for sponsors! Contact us if you're interested in supporting the Java Vienna community.");
                noSponsors.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
                sidebar.add(noSponsors);
            } else {
                activeSponsors.forEach(sponsor -> {
                    Div sponsorCard = new Div();
                    sponsorCard.addClassNames(
                        LumoUtility.Padding.SMALL,
                        LumoUtility.Margin.Bottom.MEDIUM,
                        LumoUtility.Border.ALL,
                        LumoUtility.BorderColor.CONTRAST_20,
                        LumoUtility.BorderRadius.SMALL,
                        LumoUtility.Background.BASE
                    );

                    // Add logo if available - prefer UUID-based image over URL
                    String logoSrc = null;
                    if (sponsor.companyLogoImageUuid() != null) {
                        // Use locally stored image
                        logoSrc = "/api/images/" + sponsor.companyLogoImageUuid();
                    } else if (sponsor.companyLogoUrl() != null && !sponsor.companyLogoUrl().isEmpty()) {
                        // Fallback to external URL (for backward compatibility)
                        logoSrc = sponsor.companyLogoUrl();
                    }

                    if (logoSrc != null) {
                        Image logo = new Image(logoSrc, sponsor.companyName() != null ? sponsor.companyName() : "Sponsor Logo");
                        logo.setWidth("100%");
                        logo.setHeight("auto");
                        logo.addClassNames(LumoUtility.Margin.Bottom.SMALL);
                        logo.getStyle().set("object-fit", "contain");
                        logo.getStyle().set("max-height", "80px");
                        sponsorCard.add(logo);
                    }

                    H4 companyName = new H4(sponsor.companyName() != null ? sponsor.companyName() : "Sponsor");
                    companyName.addClassNames(LumoUtility.Margin.NONE, LumoUtility.FontSize.MEDIUM);

                    Paragraph level = new Paragraph(sponsor.sponsorshipLevel() != null ? sponsor.sponsorshipLevel() : "");
                    level.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL, LumoUtility.Margin.Top.XSMALL, LumoUtility.Margin.Bottom.NONE);

                    sponsorCard.add(companyName, level);
                    sidebar.add(sponsorCard);
                });
            }
        } catch (Exception e) {
            Paragraph error = new Paragraph("Unable to load sponsors at this time.");
            error.addClassNames(LumoUtility.TextColor.ERROR, LumoUtility.FontSize.SMALL);
            sidebar.add(error);
        }

        return sidebar;
    }
}
