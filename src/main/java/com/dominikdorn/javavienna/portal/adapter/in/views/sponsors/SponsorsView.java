package com.dominikdorn.javavienna.portal.adapter.in.views.sponsors;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.DisplaySponsorshipListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.dto.SponsorshipListAdminViewData;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "sponsors", layout = MainLayout.class)
@PageTitle("Sponsors | Java Vienna")
@AnonymousAllowed
public class SponsorsView extends VerticalLayout {

    private final DisplaySponsorshipListUseCase displaySponsorshipListUseCase;

    public SponsorsView(DisplaySponsorshipListUseCase displaySponsorshipListUseCase) {
        this.displaySponsorshipListUseCase = displaySponsorshipListUseCase;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 title = new H1("Our Sponsors");
        title.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.MEDIUM);

        Paragraph description = new Paragraph(
            "We are grateful for the support of our sponsors who help make Java Vienna possible. " +
            "Their contributions enable us to provide quality events, venues, and resources for our community."
        );
        description.addClassNames(LumoUtility.Margin.Bottom.LARGE, LumoUtility.TextColor.SECONDARY);

        add(title, description);

        // Load and display sponsors
        loadSponsors();
    }

    private void loadSponsors() {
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
                Div emptyState = new Div();
                emptyState.addClassNames(
                    LumoUtility.Padding.LARGE,
                    LumoUtility.Border.ALL,
                    LumoUtility.BorderColor.CONTRAST_10,
                    LumoUtility.BorderRadius.MEDIUM,
                    LumoUtility.Background.CONTRAST_5
                );

                H3 emptyTitle = new H3("Looking for Sponsors");
                emptyTitle.addClassNames(LumoUtility.Margin.Top.NONE);

                Paragraph emptyText = new Paragraph(
                    "We're looking for sponsors! If you're interested in supporting the Java Vienna community, " +
                    "please get in touch with us."
                );
                emptyText.addClassNames(LumoUtility.TextColor.SECONDARY);

                emptyState.add(emptyTitle, emptyText);
                add(emptyState);
            } else {
                // Create a responsive grid of sponsor cards
                FlexLayout sponsorGrid = new FlexLayout();
                sponsorGrid.setWidthFull();
                sponsorGrid.setFlexWrap(FlexLayout.FlexWrap.WRAP);
                sponsorGrid.getStyle().set("gap", "var(--lumo-space-l)");

                activeSponsors.forEach(sponsor -> {
                    Div sponsorCard = createSponsorCard(sponsor);
                    sponsorGrid.add(sponsorCard);
                });

                add(sponsorGrid);
            }
        } catch (Exception e) {
            Paragraph error = new Paragraph("Unable to load sponsors at this time.");
            error.addClassNames(LumoUtility.TextColor.ERROR);
            add(error);
        }
    }

    private Div createSponsorCard(SponsorshipListAdminViewData.SponsorshipAdminItem sponsor) {
        Div card = new Div();
        card.addClassNames(
            LumoUtility.Padding.LARGE,
            LumoUtility.Border.ALL,
            LumoUtility.BorderColor.CONTRAST_20,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Background.BASE
        );
        card.setWidth("300px");
        card.getStyle().set("display", "flex");
        card.getStyle().set("flex-direction", "column");
        card.getStyle().set("align-items", "center");

        // Add logo if available - prefer UUID-based image over URL
        String logoSrc = null;
        if (sponsor.companyLogoImageUuid() != null) {
            logoSrc = "/api/images/" + sponsor.companyLogoImageUuid();
        } else if (sponsor.companyLogoUrl() != null && !sponsor.companyLogoUrl().isEmpty()) {
            logoSrc = sponsor.companyLogoUrl();
        }

        if (logoSrc != null) {
            Image logo = new Image(logoSrc, sponsor.companyName() != null ? sponsor.companyName() : "Sponsor Logo");
            logo.setWidth("100%");
            logo.setHeight("auto");
            logo.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
            logo.getStyle().set("object-fit", "contain");
            logo.getStyle().set("max-height", "150px");
            card.add(logo);
        }

        // Add company name
        if (sponsor.companyName() != null && !sponsor.companyName().isEmpty()) {
            H3 companyName = new H3(sponsor.companyName());
            companyName.addClassNames(LumoUtility.Margin.NONE, LumoUtility.TextAlignment.CENTER);
            card.add(companyName);
        }

        // Add sponsorship level if available
        if (sponsor.sponsorshipLevel() != null && !sponsor.sponsorshipLevel().isEmpty()) {
            Span level = new Span(sponsor.sponsorshipLevel() + " Sponsor");
            level.addClassNames(
                LumoUtility.TextColor.SECONDARY,
                LumoUtility.FontSize.SMALL,
                LumoUtility.Margin.Top.XSMALL
            );
            card.add(level);
        }

        return card;
    }
}
