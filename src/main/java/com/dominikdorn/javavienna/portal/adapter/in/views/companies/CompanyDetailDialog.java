package com.dominikdorn.javavienna.portal.adapter.in.views.companies;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.port.in.TalkApplicationService;
import com.dominikdorn.javavienna.portal.usecase.event.GetAllEventsSortedUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CompanyDetailDialog extends Dialog {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM yyyy");

    private final GetAllEventsSortedUseCase getAllEventsSortedUseCase;

    public CompanyDetailDialog(CompanyRecord company,
                             CompanyApplicationService companyService,
                             SpeakerApplicationService speakerService,
                             TalkApplicationService talkService,
                             GetAllEventsSortedUseCase getAllEventsSortedUseCase) {
        this.getAllEventsSortedUseCase = getAllEventsSortedUseCase;

        setHeaderTitle(company.name());
        setModal(true);
        setDraggable(true);
        setResizable(true);
        setWidth("800px");
        setMaxHeight("90vh");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);

        // Company logo and website
        if (company.logoUrl() != null || company.websiteUrl() != null) {
            HorizontalLayout header = new HorizontalLayout();
            header.setAlignItems(VerticalLayout.Alignment.CENTER);
            header.setWidthFull();

            if (company.logoUrl() != null && !company.logoUrl().isEmpty()) {
                Image logo = new Image(company.logoUrl(), company.name());
                logo.setMaxHeight("80px");
                logo.setMaxWidth("240px");
                logo.getStyle().set("object-fit", "contain");
                header.add(logo);
            }

            if (company.websiteUrl() != null && !company.websiteUrl().isEmpty()) {
                Button websiteButton = new Button("Visit Website", VaadinIcon.EXTERNAL_LINK.create());
                websiteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                websiteButton.addClickListener(e ->
                    getUI().ifPresent(ui -> ui.getPage().open(company.websiteUrl(), "_blank"))
                );
                header.add(websiteButton);
            }

            content.add(header);
        }

        // Description
        if (company.description() != null && !company.description().isEmpty()) {
            Div descriptionDiv = new Div();
            String htmlDescription = convertMarkdownToHtml(company.description());
            descriptionDiv.getElement().setProperty("innerHTML", htmlDescription);
            descriptionDiv.addClassNames(
                LumoUtility.Padding.MEDIUM,
                LumoUtility.Background.CONTRAST_5,
                LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.Margin.Top.MEDIUM
            );
            content.add(descriptionDiv);
        }

        // Current speakers section
        List<SpeakerCompanyRecord> currentSpeakers = companyService.getCurrentSpeakersForCompany(company.id());
        if (!currentSpeakers.isEmpty()) {
            H3 currentTitle = new H3("Current Speakers");
            currentTitle.addClassName(LumoUtility.Margin.Top.LARGE);
            content.add(currentTitle);

            VerticalLayout currentSpeakersList = new VerticalLayout();
            currentSpeakersList.setPadding(false);

            for (SpeakerCompanyRecord speakerCompany : currentSpeakers) {
                Optional<SpeakerRecord> speaker = speakerService.getSpeakerById(speakerCompany.speakerId());
                if (speaker.isPresent()) {
                    currentSpeakersList.add(createSpeakerCard(speaker.get(), speakerCompany, talkService));
                }
            }

            content.add(currentSpeakersList);
        }

        // Past speakers section - only show speakers who gave talks during their employment
        List<SpeakerCompanyRecord> allSpeakerCompanies = companyService.getAllSpeakersForCompany(company.id());
        List<SpeakerCompanyRecord> pastSpeakers = allSpeakerCompanies.stream()
            .filter(sc -> !Boolean.TRUE.equals(sc.current()))
            .toList();

        // Filter past speakers to only include those who gave talks during their employment
        List<SpeakerCompanyRecord> pastSpeakersWithTalks = new ArrayList<>();
        for (SpeakerCompanyRecord speakerCompany : pastSpeakers) {
            if (hasTalksDuringEmployment(speakerCompany, talkService)) {
                pastSpeakersWithTalks.add(speakerCompany);
            }
        }

        if (!pastSpeakersWithTalks.isEmpty()) {
            H3 pastTitle = new H3("Past Speakers");
            pastTitle.addClassName(LumoUtility.Margin.Top.LARGE);
            content.add(pastTitle);

            VerticalLayout pastSpeakersList = new VerticalLayout();
            pastSpeakersList.setPadding(false);

            for (SpeakerCompanyRecord speakerCompany : pastSpeakersWithTalks) {
                Optional<SpeakerRecord> speaker = speakerService.getSpeakerById(speakerCompany.speakerId());
                if (speaker.isPresent()) {
                    pastSpeakersList.add(createSpeakerCard(speaker.get(), speakerCompany, talkService));
                }
            }

            content.add(pastSpeakersList);
        }

        add(content);

        Button closeButton = new Button("Close", e -> close());
        getFooter().add(closeButton);
    }

    private Div createSpeakerCard(SpeakerRecord speaker, SpeakerCompanyRecord speakerCompany, TalkApplicationService talkService) {
        Div card = new Div();
        card.addClassNames(
            LumoUtility.Padding.MEDIUM,
            LumoUtility.Border.ALL,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Background.CONTRAST_5,
            LumoUtility.Margin.Bottom.SMALL
        );

        // Make the card clickable
        card.getStyle().set("cursor", "pointer");
        card.getStyle().set("transition", "all 0.2s");

        // Add hover effect
        card.getElement().addEventListener("mouseenter", e ->
            card.getStyle().set("transform", "translateY(-2px)")
                .set("box-shadow", "0 4px 12px rgba(0,0,0,0.1)"));
        card.getElement().addEventListener("mouseleave", e ->
            card.getStyle().remove("transform").remove("box-shadow"));

        // Navigate to speaker detail on click
        card.getElement().executeJs(
            "this.addEventListener('click', function(e) {" +
            "    e.stopPropagation();" +
            "    e.preventDefault();" +
            "});"
        );

        card.addClickListener(e -> {
            getUI().ifPresent(ui -> ui.navigate("speaker/" + speaker.id()));
            this.close(); // Close the dialog first
        });

        // Speaker info
        HorizontalLayout speakerHeader = new HorizontalLayout();
        speakerHeader.setAlignItems(VerticalLayout.Alignment.CENTER);
        speakerHeader.setWidthFull();

        Icon userIcon = VaadinIcon.USER.create();
        userIcon.setSize("24px");
        speakerHeader.add(userIcon);

        VerticalLayout speakerInfo = new VerticalLayout();
        speakerInfo.setPadding(false);
        speakerInfo.setSpacing(false);

        H4 speakerName = new H4(speaker.name());
        speakerName.addClassName(LumoUtility.Margin.NONE);
        speakerInfo.add(speakerName);

        if (speakerCompany.jobTitle() != null) {
            Span jobTitle = new Span(speakerCompany.jobTitle());
            jobTitle.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
            speakerInfo.add(jobTitle);
        }

        // Date range
        if (speakerCompany.startDate() != null || speakerCompany.endDate() != null) {
            String dateRange = "";
            if (speakerCompany.startDate() != null) {
                dateRange = speakerCompany.startDate().format(DATE_FORMATTER);
            }
            if (speakerCompany.endDate() != null) {
                dateRange += " - " + speakerCompany.endDate().format(DATE_FORMATTER);
            } else if (Boolean.TRUE.equals(speakerCompany.current())) {
                dateRange += " - Present";
            }

            Span dates = new Span(dateRange);
            dates.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.XSMALL);
            speakerInfo.add(dates);
        }

        speakerHeader.add(speakerInfo);
        speakerHeader.expand(speakerInfo);

        // Social links
        HorizontalLayout socialLinks = new HorizontalLayout();
        socialLinks.setSpacing(false);

        if (speaker.linkedinUrl() != null && !speaker.linkedinUrl().isEmpty()) {
            Button linkedinButton = new Button(VaadinIcon.LINK.create());
            linkedinButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            linkedinButton.setTooltipText("LinkedIn");
            linkedinButton.addClickListener(e ->
                getUI().ifPresent(ui -> ui.getPage().open(speaker.linkedinUrl(), "_blank"))
            );
            socialLinks.add(linkedinButton);
        }

        if (speaker.githubHandle() != null && !speaker.githubHandle().isEmpty()) {
            Button githubButton = new Button(VaadinIcon.CODE.create());
            githubButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            githubButton.setTooltipText("GitHub");
            githubButton.addClickListener(e ->
                getUI().ifPresent(ui -> ui.getPage().open("https://github.com/" + speaker.githubHandle(), "_blank"))
            );
            socialLinks.add(githubButton);
        }

        speakerHeader.add(socialLinks);
        card.add(speakerHeader);

        // Speaker bio
        if (speaker.bio() != null && !speaker.bio().isEmpty()) {
            Paragraph bio = new Paragraph(speaker.bio());
            bio.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
            bio.getStyle().set("display", "-webkit-box");
            bio.getStyle().set("-webkit-line-clamp", "2");
            bio.getStyle().set("-webkit-box-orient", "vertical");
            bio.getStyle().set("overflow", "hidden");
            card.add(bio);
        }

        // Talks
        List<TalkRecord> talks = talkService.getTalksBySpeakerId(speaker.id());
        if (!talks.isEmpty()) {
            Span talksLabel = new Span("Talks at our events: " + talks.size());
            talksLabel.addClassNames(
                LumoUtility.TextColor.PRIMARY,
                LumoUtility.FontSize.SMALL,
                LumoUtility.FontWeight.MEDIUM
            );
            card.add(talksLabel);
        }

        return card;
    }

    /**
     * Check if a speaker gave any talks during their employment period at the company
     */
    private boolean hasTalksDuringEmployment(SpeakerCompanyRecord speakerCompany, TalkApplicationService talkService) {
        // Get all talks by this speaker
        List<TalkRecord> talks = talkService.getTalksBySpeakerId(speakerCompany.speakerId());

        if (talks.isEmpty()) {
            return false;
        }

        // Get all events to check talk dates
        List<EventDraftRecord> allEvents = getAllEventsSortedUseCase.execute(null);

        // For each talk, check if it happened during the employment period
        for (TalkRecord talk : talks) {
            // Find the event for this talk
            Long eventId = talkService.getEventIdForTalk(talk.id());
            if (eventId != null) {
                // Find the event
                Optional<EventDraftRecord> event = allEvents.stream()
                    .filter(e -> e.id().equals(eventId))
                    .findFirst();

                if (event.isPresent() && event.get().startDateTime() != null) {
                    LocalDate eventDate = event.get().startDateTime().toLocalDate();

                    // Check if event date is within employment period
                    boolean afterStart = speakerCompany.startDate() == null ||
                        !eventDate.isBefore(speakerCompany.startDate());
                    boolean beforeEnd = speakerCompany.endDate() == null ||
                        !eventDate.isAfter(speakerCompany.endDate());

                    if (afterStart && beforeEnd) {
                        return true; // Found at least one talk during employment
                    }
                }
            }
        }

        return false; // No talks found during employment period
    }

    /**
     * Simple markdown to HTML converter (copied from EventDetailView)
     */
    private String convertMarkdownToHtml(String markdown) {
        if (markdown == null || markdown.isEmpty()) {
            return "<p style='color: var(--lumo-secondary-text-color);'>No content</p>";
        }

        // Escape HTML
        String html = markdown
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;");

        // Convert line breaks
        html = html.replace("\n\n", "</p><p>");
        html = "<p>" + html + "</p>";

        // Headers
        html = html.replaceAll("(?m)^### (.+)$", "<h3>$1</h3>");
        html = html.replaceAll("(?m)^## (.+)$", "<h2>$1</h2>");
        html = html.replaceAll("(?m)^# (.+)$", "<h1>$1</h1>");

        // Bold and italic
        html = html.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
        html = html.replaceAll("\\*(.+?)\\*", "<em>$1</em>");
        html = html.replaceAll("__(.+?)__", "<strong>$1</strong>");
        html = html.replaceAll("_(.+?)_", "<em>$1</em>");

        // Links
        html = html.replaceAll("\\[([^\\]]+)\\]\\(([^\\)]+)\\)", "<a href=\"$2\" target=\"_blank\">$1</a>");

        // Lists
        html = html.replaceAll("(?m)^\\* (.+)$", "<li>$1</li>");
        html = html.replaceAll("(?m)^- (.+)$", "<li>$1</li>");
        html = html.replaceAll("(?m)^\\d+\\. (.+)$", "<li>$1</li>");
        html = html.replaceAll("(<li>.*</li>\\s*)+", "<ul>$0</ul>");

        // Code blocks
        html = html.replaceAll("`([^`]+)`", "<code>$1</code>");

        // Line breaks
        html = html.replace("\n", "<br>");

        // Clean up empty paragraphs
        html = html.replaceAll("<p>\\s*</p>", "");
        html = html.replaceAll("<p><br>", "<p>");
        html = html.replaceAll("<br></p>", "</p>");

        return html;
    }
}