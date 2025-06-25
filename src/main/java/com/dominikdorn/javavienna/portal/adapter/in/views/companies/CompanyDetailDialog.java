package com.dominikdorn.javavienna.portal.adapter.in.views.companies;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyDetailsWithSpeakersUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyDetailsWithSpeakersViewData;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyDetailsWithSpeakersViewData.SpeakerWithEmployment;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyDetailsWithSpeakersViewData.TalkSummary;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.format.DateTimeFormatter;

public class CompanyDetailDialog extends Dialog {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM yyyy");

    public CompanyDetailDialog(CompanyRecord company,
                             GetCompanyDetailsWithSpeakersUseCase getCompanyDetailsUseCase) {

        // Load all company details in one call
        CompanyDetailsWithSpeakersViewData viewData = getCompanyDetailsUseCase.execute(
            new GetCompanyDetailsWithSpeakersUseCase.Input(company.id())
        );

        setHeaderTitle(viewData.company().name());
        setModal(true);
        setDraggable(true);
        setResizable(true);
        setWidth("800px");
        setMaxHeight("90vh");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);
        content.getStyle()
            .set("overflow-y", "auto")
            .set("max-height", "calc(90vh - 150px)"); // Account for header and footer

        // Company logo and website
        if (viewData.company().logoImageUuid() != null || viewData.company().logoUrl() != null || viewData.company().websiteUrl() != null) {
            HorizontalLayout header = new HorizontalLayout();
            header.setAlignItems(VerticalLayout.Alignment.CENTER);
            header.setWidthFull();

            // Prefer logoImageUuid over logoUrl
            if (viewData.company().logoImageUuid() != null) {
                Image logo = new Image("/api/images/" + viewData.company().logoImageUuid() + "?t=" + System.currentTimeMillis(), viewData.company().name());
                logo.setMaxHeight("80px");
                logo.setMaxWidth("240px");
                logo.getStyle().set("object-fit", "contain");
                header.add(logo);
            } else if (viewData.company().logoUrl() != null && !viewData.company().logoUrl().isEmpty()) {
                Image logo = new Image(viewData.company().logoUrl(), viewData.company().name());
                logo.setMaxHeight("80px");
                logo.setMaxWidth("240px");
                logo.getStyle().set("object-fit", "contain");
                header.add(logo);
            }

            if (viewData.company().websiteUrl() != null && !viewData.company().websiteUrl().isEmpty()) {
                Button websiteButton = new Button("Visit Website", VaadinIcon.EXTERNAL_LINK.create());
                websiteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                websiteButton.addClickListener(e ->
                    getUI().ifPresent(ui -> ui.getPage().open(viewData.company().websiteUrl(), "_blank"))
                );
                header.add(websiteButton);
            }

            content.add(header);
        }

        // Description
        if (viewData.company().description() != null && !viewData.company().description().isEmpty()) {
            Div descriptionDiv = new Div();
            String htmlDescription = convertMarkdownToHtml(viewData.company().description());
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
        if (!viewData.currentSpeakers().isEmpty()) {
            H3 currentTitle = new H3("Current Speakers");
            currentTitle.addClassName(LumoUtility.Margin.Top.LARGE);
            content.add(currentTitle);

            VerticalLayout currentSpeakersList = new VerticalLayout();
            currentSpeakersList.setPadding(false);

            for (SpeakerWithEmployment speaker : viewData.currentSpeakers()) {
                currentSpeakersList.add(createSpeakerCard(speaker));
            }

            content.add(currentSpeakersList);
        }

        // Past speakers section - already filtered by use case
        if (!viewData.pastSpeakersWithTalks().isEmpty()) {
            H3 pastTitle = new H3("Past Speakers");
            pastTitle.addClassName(LumoUtility.Margin.Top.LARGE);
            content.add(pastTitle);

            VerticalLayout pastSpeakersList = new VerticalLayout();
            pastSpeakersList.setPadding(false);

            for (SpeakerWithEmployment speaker : viewData.pastSpeakersWithTalks()) {
                pastSpeakersList.add(createSpeakerCard(speaker));
            }

            content.add(pastSpeakersList);
        }

        add(content);

        Button closeButton = new Button("Close", e -> close());
        getFooter().add(closeButton);
    }

    private Div createSpeakerCard(SpeakerWithEmployment speaker) {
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
            getUI().ifPresent(ui -> ui.navigate("speaker/" + speaker.speakerId()));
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

        H4 speakerName = new H4(speaker.speakerName());
        speakerName.addClassName(LumoUtility.Margin.NONE);
        speakerInfo.add(speakerName);

        if (speaker.jobTitle() != null) {
            Span jobTitle = new Span(speaker.jobTitle());
            jobTitle.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
            speakerInfo.add(jobTitle);
        }

        // Date range
        if (speaker.startDate() != null || speaker.endDate() != null) {
            String dateRange = "";
            if (speaker.startDate() != null) {
                dateRange = speaker.startDate().format(DATE_FORMATTER);
            }
            if (speaker.endDate() != null) {
                dateRange += " - " + speaker.endDate().format(DATE_FORMATTER);
            } else if (speaker.current()) {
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
        if (speaker.speakerBio() != null && !speaker.speakerBio().isEmpty()) {
            Paragraph bio = new Paragraph(speaker.speakerBio());
            bio.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
            bio.getStyle().set("display", "-webkit-box");
            bio.getStyle().set("-webkit-line-clamp", "2");
            bio.getStyle().set("-webkit-box-orient", "vertical");
            bio.getStyle().set("overflow", "hidden");
            card.add(bio);
        }

        // Talks
        if (speaker.talkCount() > 0) {
            // Count talks during employment
            long talksDuringEmployment = speaker.talks().stream()
                .filter(TalkSummary::duringEmployment)
                .count();
            
            String talksText = "Talks at our events: " + speaker.talkCount();
            if (!speaker.current() && talksDuringEmployment > 0) {
                talksText += " (" + talksDuringEmployment + " during employment)";
            }
            
            Span talksLabel = new Span(talksText);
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
     * Simple markdown to HTML converter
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