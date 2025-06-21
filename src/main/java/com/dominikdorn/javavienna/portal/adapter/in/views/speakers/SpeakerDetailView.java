package com.dominikdorn.javavienna.portal.adapter.in.views.speakers;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.port.in.TalkApplicationService;
import com.dominikdorn.javavienna.portal.port.in.EventApplicationService;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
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

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Route(value = "speaker", layout = MainLayout.class)
@PageTitle("Speaker Details")
@AnonymousAllowed
public class SpeakerDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final SpeakerApplicationService speakerApplicationService;
    private final TalkApplicationService talkApplicationService;
    private final EventApplicationService eventApplicationService;
    private final CompanyApplicationService companyApplicationService;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d, yyyy");
    private static final ZoneId VIENNA_ZONE = ZoneId.of("Europe/Vienna");

    public SpeakerDetailView(SpeakerApplicationService speakerApplicationService,
                           TalkApplicationService talkApplicationService,
                           EventApplicationService eventApplicationService,
                           CompanyApplicationService companyApplicationService) {
        this.speakerApplicationService = speakerApplicationService;
        this.talkApplicationService = talkApplicationService;
        this.eventApplicationService = eventApplicationService;
        this.companyApplicationService = companyApplicationService;
        
        addClassName(LumoUtility.Padding.LARGE);
        setSpacing(true);
        setSizeFull();
    }

    @Override
    public void setParameter(BeforeEvent event, Long speakerId) {
        speakerApplicationService.getSpeakerById(speakerId).ifPresentOrElse(
            this::displaySpeakerDetails,
            () -> {
                add(new H1("Speaker not found"));
                add(new Paragraph("The requested speaker could not be found."));
                add(new Button("Back to Speakers", e -> UI.getCurrent().navigate(SpeakersView.class)));
            }
        );
    }

    private void displaySpeakerDetails(SpeakerRecord speaker) {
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
        Avatar avatar = new Avatar(speaker.name());
        avatar.setThemeName("xlarge");
        avatar.getStyle().set("width", "200px").set("height", "200px");
        if (speaker.profilePicUrl() != null && !speaker.profilePicUrl().isEmpty()) {
            avatar.setImage(speaker.profilePicUrl());
        }

        // Name
        H1 name = new H1(speaker.name());
        name.addClassNames(
            LumoUtility.Margin.Top.MEDIUM,
            LumoUtility.Margin.Bottom.SMALL,
            LumoUtility.TextAlignment.CENTER
        );

        profileColumn.add(avatar, name);

        // Current company
        var currentCompany = companyApplicationService.getCurrentCompanyForSpeaker(speaker.id());
        if (currentCompany.isPresent()) {
            var companyRecord = companyApplicationService.getCompanyById(currentCompany.get().companyId());
            if (companyRecord.isPresent()) {
                String companyText = currentCompany.get().jobTitle() != null 
                    ? currentCompany.get().jobTitle() + " at " + companyRecord.get().name()
                    : companyRecord.get().name();
                
                Span company = new Span(companyText);
                company.addClassNames(
                    LumoUtility.TextColor.PRIMARY,
                    LumoUtility.FontSize.MEDIUM,
                    LumoUtility.TextAlignment.CENTER,
                    LumoUtility.FontWeight.MEDIUM
                );
                profileColumn.add(company);
            }
        }

        // Social links
        HorizontalLayout socialLinks = new HorizontalLayout();
        socialLinks.setSpacing(true);
        socialLinks.setJustifyContentMode(JustifyContentMode.CENTER);
        socialLinks.addClassName(LumoUtility.Margin.Top.MEDIUM);

        if (speaker.linkedinUrl() != null && !speaker.linkedinUrl().isEmpty()) {
            Button linkedinButton = new Button("LinkedIn", new Icon(VaadinIcon.LINK));
            linkedinButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            linkedinButton.addClickListener(e -> {
                UI.getCurrent().getPage().open(speaker.linkedinUrl(), "_blank");
            });
            socialLinks.add(linkedinButton);
        }

        if (speaker.twitterHandle() != null && !speaker.twitterHandle().isEmpty()) {
            Button twitterButton = new Button("Twitter", new Icon(VaadinIcon.TWITTER));
            twitterButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            String twitterUrl = speaker.twitterHandle().startsWith("@") ? 
                "https://twitter.com/" + speaker.twitterHandle().substring(1) :
                "https://twitter.com/" + speaker.twitterHandle();
            twitterButton.addClickListener(e -> {
                UI.getCurrent().getPage().open(twitterUrl, "_blank");
            });
            socialLinks.add(twitterButton);
        }

        if (speaker.githubHandle() != null && !speaker.githubHandle().isEmpty()) {
            Button githubButton = new Button("GitHub", new Icon(VaadinIcon.CODE));
            githubButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            githubButton.addClickListener(e -> {
                UI.getCurrent().getPage().open("https://github.com/" + speaker.githubHandle(), "_blank");
            });
            socialLinks.add(githubButton);
        }

        if (speaker.websiteUrl() != null && !speaker.websiteUrl().isEmpty()) {
            Button websiteButton = new Button("Website", new Icon(VaadinIcon.GLOBE));
            websiteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            websiteButton.addClickListener(e -> {
                UI.getCurrent().getPage().open(speaker.websiteUrl(), "_blank");
            });
            socialLinks.add(websiteButton);
        }

        if (socialLinks.getComponentCount() > 0) {
            profileColumn.add(socialLinks);
        }

        // Right column - Bio and content
        VerticalLayout contentColumn = new VerticalLayout();
        contentColumn.setSpacing(true);
        contentColumn.setSizeFull();

        // Bio
        if (speaker.bio() != null && !speaker.bio().isEmpty()) {
            H2 bioHeader = new H2("About");
            bioHeader.addClassName(LumoUtility.Margin.Bottom.SMALL);
            
            Div bioDiv = new Div();
            String htmlBio = convertMarkdownToHtml(speaker.bio());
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
        List<TalkRecord> talks = talkApplicationService.getTalksBySpeakerId(speaker.id());
        if (!talks.isEmpty()) {
            H2 talksHeader = new H2("Talks at Java Vienna");
            talksHeader.addClassNames(
                LumoUtility.Margin.Top.XLARGE,
                LumoUtility.Margin.Bottom.MEDIUM
            );
            add(talksHeader);

            // Get all events for these talks
            Map<Long, Long> talkToEventMap = new java.util.HashMap<>();
            for (TalkRecord talk : talks) {
                if (talk.id() != null) {
                    Long eventId = talkApplicationService.getEventIdForTalk(talk.id());
                    if (eventId != null) {
                        talkToEventMap.put(talk.id(), eventId);
                    }
                }
            }
            
            List<Long> eventIds = new java.util.ArrayList<>(new java.util.HashSet<>(talkToEventMap.values()));
            List<EventDraftRecord> events = eventApplicationService.getAllEventsSortedByDate();
            
            // Create a map of event ID to event
            Map<Long, EventDraftRecord> eventsById = events.stream()
                .filter(event -> eventIds.contains(event.id()))
                .collect(Collectors.toMap(EventDraftRecord::id, event -> event));

            // Sort talks by event date (newest first)
            List<TalkRecord> sortedTalks = talks.stream()
                .filter(talk -> talk.id() != null && talkToEventMap.containsKey(talk.id()))
                .sorted((t1, t2) -> {
                    Long eventId1 = talkToEventMap.get(t1.id());
                    Long eventId2 = talkToEventMap.get(t2.id());
                    EventDraftRecord e1 = eventsById.get(eventId1);
                    EventDraftRecord e2 = eventsById.get(eventId2);
                    if (e1 != null && e2 != null && e1.startDateTime() != null && e2.startDateTime() != null) {
                        return e2.startDateTime().compareTo(e1.startDateTime());
                    }
                    return 0;
                })
                .collect(Collectors.toList());

            // Display talks
            VerticalLayout talksContainer = new VerticalLayout();
            talksContainer.setPadding(false);
            talksContainer.setSpacing(true);

            for (TalkRecord talk : sortedTalks) {
                Long eventId = talkToEventMap.get(talk.id());
                EventDraftRecord event = eventsById.get(eventId);
                if (event != null) {
                    Div talkCard = new Div();
                    talkCard.addClassNames(
                        LumoUtility.Padding.MEDIUM,
                        LumoUtility.Border.ALL,
                        LumoUtility.BorderRadius.MEDIUM,
                        LumoUtility.Background.CONTRAST_5
                    );
                    talkCard.getStyle().set("cursor", "pointer");
                    talkCard.addClickListener(e -> {
                        UI.getCurrent().navigate("event/" + event.id());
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
                    Span eventName = new Span(event.title());
                    eventName.addClassNames(
                        LumoUtility.FontWeight.MEDIUM,
                        LumoUtility.TextColor.PRIMARY
                    );

                    // Event date
                    if (event.startDateTime() != null) {
                        ZonedDateTime viennaTime = event.startDateTime().atZoneSameInstant(VIENNA_ZONE);
                        Span eventDate = new Span(" • " + viennaTime.format(DATE_FORMATTER));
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
                    if (event.startDateTime() != null) {
                        var companyAtDate = companyApplicationService.getCompanyForSpeakerAtDate(
                            speaker.id(), 
                            event.startDateTime().toLocalDate()
                        );
                        if (companyAtDate.isPresent()) {
                            var company = companyApplicationService.getCompanyById(companyAtDate.get().companyId());
                            if (company.isPresent()) {
                                String companyText = companyAtDate.get().jobTitle() != null 
                                    ? companyAtDate.get().jobTitle() + " at " + company.get().name()
                                    : company.get().name();
                                
                                Span companySpan = new Span(companyText);
                                companySpan.addClassNames(
                                    LumoUtility.TextColor.SECONDARY,
                                    LumoUtility.FontSize.SMALL,
                                    LumoUtility.Margin.Top.SMALL
                                );
                                talkCard.add(companySpan);
                            }
                        }
                    }

                    talksContainer.add(talkCard);
                }
            }

            add(talksContainer);
        }

        // Company history
        List<SpeakerCompanyRecord> companyHistory = companyApplicationService.getSpeakerCompanyHistory(speaker.id());
        if (!companyHistory.isEmpty()) {
            H2 historyHeader = new H2("Career History");
            historyHeader.addClassNames(
                LumoUtility.Margin.Top.XLARGE,
                LumoUtility.Margin.Bottom.MEDIUM
            );
            add(historyHeader);

            VerticalLayout historyContainer = new VerticalLayout();
            historyContainer.setPadding(false);
            historyContainer.setSpacing(true);

            // Sort by start date (newest first)
            List<SpeakerCompanyRecord> sortedHistory = companyHistory.stream()
                .sorted((c1, c2) -> {
                    if (c1.startDate() != null && c2.startDate() != null) {
                        return c2.startDate().compareTo(c1.startDate());
                    }
                    return 0;
                })
                .collect(Collectors.toList());

            for (SpeakerCompanyRecord companyRelation : sortedHistory) {
                var company = companyApplicationService.getCompanyById(companyRelation.companyId());
                if (company.isPresent()) {
                    Div companyCard = new Div();
                    companyCard.addClassNames(
                        LumoUtility.Padding.MEDIUM,
                        LumoUtility.Border.ALL,
                        LumoUtility.BorderRadius.MEDIUM,
                        LumoUtility.Background.CONTRAST_5
                    );

                    // Company name and job title
                    H3 companyName = new H3(company.get().name());
                    companyName.addClassName(LumoUtility.Margin.NONE);
                    companyCard.add(companyName);

                    if (companyRelation.jobTitle() != null) {
                        Span jobTitle = new Span(companyRelation.jobTitle());
                        jobTitle.addClassNames(
                            LumoUtility.TextColor.PRIMARY,
                            LumoUtility.FontWeight.MEDIUM
                        );
                        companyCard.add(jobTitle);
                    }

                    // Period
                    if (companyRelation.startDate() != null) {
                        String period = companyRelation.startDate().format(DateTimeFormatter.ofPattern("MMM yyyy"));
                        if (companyRelation.endDate() != null) {
                            period += " - " + companyRelation.endDate().format(DateTimeFormatter.ofPattern("MMM yyyy"));
                        } else if (Boolean.TRUE.equals(companyRelation.current())) {
                            period += " - Present";
                        }
                        
                        Span periodSpan = new Span(period);
                        periodSpan.addClassNames(
                            LumoUtility.TextColor.SECONDARY,
                            LumoUtility.FontSize.SMALL,
                            LumoUtility.Margin.Top.SMALL
                        );
                        companyCard.add(periodSpan);
                    }

                    historyContainer.add(companyCard);
                }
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