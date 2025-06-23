package com.dominikdorn.javavienna.portal.adapter.in.views.speakers;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.usecase.speaker.DisplaySpeakerDetailUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerDetailViewData;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerDetailViewData.*;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.format.DateTimeFormatter;

@Route(value = "speaker", layout = MainLayout.class)
@PageTitle("Speaker Details")
@AnonymousAllowed
public class SpeakerDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final DisplaySpeakerDetailUseCase displaySpeakerDetailUseCase;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d, yyyy");

    public SpeakerDetailView(DisplaySpeakerDetailUseCase displaySpeakerDetailUseCase) {
        this.displaySpeakerDetailUseCase = displaySpeakerDetailUseCase;
        
        addClassName(LumoUtility.Padding.LARGE);
        setSpacing(true);
        setSizeFull();
    }

    @Override
    public void setParameter(BeforeEvent event, Long speakerId) {
        try {
            SpeakerDetailViewData viewData = displaySpeakerDetailUseCase.execute(speakerId);
            displaySpeakerDetails(viewData);
        } catch (IllegalArgumentException e) {
            add(new H1("Speaker not found"));
            add(new Paragraph("The requested speaker could not be found."));
            add(new Button("Back to Speakers", e2 -> UI.getCurrent().navigate(SpeakersView.class)));
        }
    }

    private void displaySpeakerDetails(SpeakerDetailViewData viewData) {
        // Header with back button
        HorizontalLayout header = new HorizontalLayout();
        Button backButton = new Button("Back to Speakers", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        backButton.addClickListener(e -> UI.getCurrent().navigate(SpeakersView.class));
        header.add(backButton);
        add(header);

        // Main content layout
        HorizontalLayout mainContent = new HorizontalLayout();
        mainContent.setWidthFull();
        mainContent.setSpacing(true);
        mainContent.addClassName(LumoUtility.Gap.XLARGE);

        // Left column - Profile
        VerticalLayout profileColumn = new VerticalLayout();
        profileColumn.setSpacing(true);
        profileColumn.setAlignItems(Alignment.CENTER);
        profileColumn.setMaxWidth("400px");

        // Avatar
        Avatar avatar = new Avatar(viewData.name());
        avatar.setThemeName("xlarge");
        avatar.getStyle().set("width", "200px").set("height", "200px");
        if (viewData.profileImageUuid() != null) {
            avatar.setImage("/api/images/" + viewData.profileImageUuid() + "?t=" + System.currentTimeMillis());
        } else if (viewData.hasProfilePic()) {
            avatar.setImage(viewData.profilePicUrl());
        }

        // Name
        H1 name = new H1(viewData.name());
        name.addClassNames(
            LumoUtility.Margin.Top.MEDIUM,
            LumoUtility.Margin.Bottom.SMALL,
            LumoUtility.TextAlignment.CENTER
        );

        profileColumn.add(avatar, name);

        // Current company
        String companyDisplay = viewData.getCurrentCompanyDisplay();
        if (companyDisplay != null) {
            Span company = new Span(companyDisplay);
            company.addClassNames(
                LumoUtility.TextColor.PRIMARY,
                LumoUtility.FontSize.MEDIUM,
                LumoUtility.TextAlignment.CENTER,
                LumoUtility.FontWeight.MEDIUM
            );
            profileColumn.add(company);
        }

        // Social links
        HorizontalLayout socialLinks = new HorizontalLayout();
        socialLinks.setSpacing(true);
        socialLinks.setJustifyContentMode(JustifyContentMode.CENTER);
        socialLinks.addClassName(LumoUtility.Margin.Top.MEDIUM);

        if (viewData.linkedinUrl() != null && !viewData.linkedinUrl().isEmpty()) {
            Button linkedinButton = new Button("LinkedIn", new Icon(VaadinIcon.LINK));
            linkedinButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            linkedinButton.addClickListener(e -> {
                UI.getCurrent().getPage().open(viewData.linkedinUrl(), "_blank");
            });
            socialLinks.add(linkedinButton);
        }

        if (viewData.twitterHandle() != null && !viewData.twitterHandle().isEmpty()) {
            Button twitterButton = new Button("Twitter", new Icon(VaadinIcon.TWITTER));
            twitterButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            String twitterUrl = viewData.getTwitterUrl();
            twitterButton.addClickListener(e -> {
                UI.getCurrent().getPage().open(twitterUrl, "_blank");
            });
            socialLinks.add(twitterButton);
        }

        if (viewData.githubHandle() != null && !viewData.githubHandle().isEmpty()) {
            Button githubButton = new Button("GitHub", new Icon(VaadinIcon.CODE));
            githubButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            githubButton.addClickListener(e -> {
                UI.getCurrent().getPage().open(viewData.getGithubUrl(), "_blank");
            });
            socialLinks.add(githubButton);
        }

        if (viewData.websiteUrl() != null && !viewData.websiteUrl().isEmpty()) {
            Button websiteButton = new Button("Website", new Icon(VaadinIcon.GLOBE));
            websiteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            websiteButton.addClickListener(e -> {
                UI.getCurrent().getPage().open(viewData.websiteUrl(), "_blank");
            });
            socialLinks.add(websiteButton);
        }

        if (viewData.hasSocialLinks()) {
            profileColumn.add(socialLinks);
        }

        // Right column - Bio and content
        VerticalLayout contentColumn = new VerticalLayout();
        contentColumn.setSpacing(true);
        contentColumn.setSizeFull();

        // Bio
        if (viewData.bio() != null && !viewData.bio().isEmpty()) {
            H2 bioHeader = new H2("About");
            bioHeader.addClassName(LumoUtility.Margin.Bottom.SMALL);
            
            Div bioDiv = new Div();
            String htmlBio = convertMarkdownToHtml(viewData.bio());
            bioDiv.getElement().setProperty("innerHTML", htmlBio);
            bioDiv.addClassNames(
                LumoUtility.Padding.MEDIUM,
                LumoUtility.Background.CONTRAST_5,
                LumoUtility.BorderRadius.MEDIUM
            );
            
            contentColumn.add(bioHeader, bioDiv);
        }

        mainContent.add(profileColumn, contentColumn);
        add(mainContent);

        // Talks section
        if (!viewData.talks().isEmpty()) {
            H2 talksHeader = new H2("Talks at Java Vienna");
            talksHeader.addClassNames(
                LumoUtility.Margin.Top.XLARGE,
                LumoUtility.Margin.Bottom.MEDIUM
            );
            add(talksHeader);

            // Display talks
            VerticalLayout talksContainer = new VerticalLayout();
            talksContainer.setPadding(false);
            talksContainer.setSpacing(true);

            for (TalkHistory talk : viewData.talks()) {
                    Div talkCard = new Div();
                    talkCard.addClassNames(
                        LumoUtility.Padding.MEDIUM,
                        LumoUtility.Border.ALL,
                        LumoUtility.BorderRadius.MEDIUM,
                        LumoUtility.Background.CONTRAST_5
                    );
                    talkCard.getStyle().set("cursor", "pointer");
                    talkCard.addClickListener(e -> {
                        UI.getCurrent().navigate("event/" + talk.eventId());
                    });

                    // Talk title
                    H3 talkTitle = new H3(talk.title());
                    talkTitle.addClassName(LumoUtility.Margin.NONE);
                    talkCard.add(talkTitle);

                    // Event info
                    HorizontalLayout eventInfo = new HorizontalLayout();
                    eventInfo.setAlignItems(Alignment.CENTER);
                    eventInfo.addClassName(LumoUtility.Margin.Top.SMALL);

                    // Event name
                    Span eventName = new Span(talk.eventTitle());
                    eventName.addClassNames(
                        LumoUtility.FontWeight.MEDIUM,
                        LumoUtility.TextColor.PRIMARY
                    );

                    // Event date
                    if (talk.eventViennaTime() != null) {
                        Span eventDate = new Span(" • " + talk.eventViennaTime().format(DATE_FORMATTER));
                        eventDate.addClassName(LumoUtility.TextColor.SECONDARY);
                        eventInfo.add(eventName, eventDate);
                    } else {
                        eventInfo.add(eventName);
                    }

                    talkCard.add(eventInfo);

                    // Talk duration
                    if (talk.durationMinutes() != null && talk.durationMinutes() > 0) {
                        HorizontalLayout duration = new HorizontalLayout();
                        duration.setAlignItems(Alignment.CENTER);
                        duration.addClassName(LumoUtility.Margin.Top.SMALL);
                        
                        Icon durationIcon = new Icon(VaadinIcon.TIME_FORWARD);
                        durationIcon.addClassNames(
                            LumoUtility.Margin.Right.SMALL,
                            LumoUtility.TextColor.SECONDARY
                        );
                        
                        Span durationText = new Span(talk.durationMinutes() + " minutes");
                        durationText.addClassName(LumoUtility.TextColor.SECONDARY);
                        duration.add(durationIcon, durationText);
                        
                        talkCard.add(duration);
                    }

                    // Company at the time of event
                    if (talk.companyNameAtEvent() != null || talk.jobTitleAtEvent() != null) {
                        String companyText;
                        if (talk.jobTitleAtEvent() != null && talk.companyNameAtEvent() != null) {
                            companyText = talk.jobTitleAtEvent() + " at " + talk.companyNameAtEvent();
                        } else if (talk.companyNameAtEvent() != null) {
                            companyText = talk.companyNameAtEvent();
                        } else {
                            companyText = talk.jobTitleAtEvent();
                        }
                        
                        Span companySpan = new Span(companyText);
                        companySpan.addClassNames(
                            LumoUtility.TextColor.SECONDARY,
                            LumoUtility.FontSize.SMALL,
                            LumoUtility.Margin.Top.SMALL
                        );
                        talkCard.add(companySpan);
                    }

                    talksContainer.add(talkCard);
            }

            add(talksContainer);
        }

        // Company history
        if (!viewData.careerHistory().isEmpty()) {
            H2 historyHeader = new H2("Career History");
            historyHeader.addClassNames(
                LumoUtility.Margin.Top.XLARGE,
                LumoUtility.Margin.Bottom.MEDIUM
            );
            add(historyHeader);

            VerticalLayout historyContainer = new VerticalLayout();
            historyContainer.setPadding(false);
            historyContainer.setSpacing(true);

            for (CareerHistory career : viewData.careerHistory()) {
                    Div companyCard = new Div();
                    companyCard.addClassNames(
                        LumoUtility.Padding.MEDIUM,
                        LumoUtility.Border.ALL,
                        LumoUtility.BorderRadius.MEDIUM,
                        LumoUtility.Background.CONTRAST_5
                    );

                    // Company name and job title
                    H3 companyName = new H3(career.companyName());
                    companyName.addClassName(LumoUtility.Margin.NONE);
                    companyCard.add(companyName);

                    if (career.jobTitle() != null) {
                        Span jobTitle = new Span(career.jobTitle());
                        jobTitle.addClassNames(
                            LumoUtility.TextColor.PRIMARY,
                            LumoUtility.FontWeight.MEDIUM
                        );
                        companyCard.add(jobTitle);
                    }

                    // Period
                    String periodDisplay = career.getPeriodDisplay();
                    if (!periodDisplay.isEmpty()) {
                        Span periodSpan = new Span(periodDisplay);
                        periodSpan.addClassNames(
                            LumoUtility.TextColor.SECONDARY,
                            LumoUtility.FontSize.SMALL,
                            LumoUtility.Margin.Top.SMALL
                        );
                        companyCard.add(periodSpan);
                    }

                    historyContainer.add(companyCard);
            }

            add(historyContainer);
        }
    }
    
    /**
     * Simple markdown to HTML converter.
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