package com.dominikdorn.javavienna.portal.adapter.in.views.events;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.adapter.in.views.games.NameLearningGameView;
import com.dominikdorn.javavienna.portal.usecase.event.DisplayEventDetailUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.GetEventParticipantsWithAvatarsUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventDetailViewData;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventDetailViewData.*;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Route(value = "event", layout = MainLayout.class)
@PageTitle("Event Details")
@AnonymousAllowed
public class EventDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final DisplayEventDetailUseCase displayEventDetailUseCase;
    private final GetEventParticipantsWithAvatarsUseCase getParticipantsUseCase;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a");

    public EventDetailView(DisplayEventDetailUseCase displayEventDetailUseCase,
                          GetEventParticipantsWithAvatarsUseCase getParticipantsUseCase) {
        this.displayEventDetailUseCase = displayEventDetailUseCase;
        this.getParticipantsUseCase = getParticipantsUseCase;
        
        addClassName(LumoUtility.Padding.LARGE);
        setSpacing(true);
        setWidthFull();
        setPadding(true);
        setMargin(false);
    }

    @Override
    public void setParameter(BeforeEvent event, Long eventId) {
        try {
            EventDetailViewData viewData = displayEventDetailUseCase.execute(eventId);
            displayEventWithDetails(viewData);
        } catch (IllegalArgumentException e) {
            add(new H1("Event not found"));
            add(new Paragraph("The requested event could not be found."));
            add(new Button("Back to Events", e2 -> UI.getCurrent().navigate(EventsView.class)));
        }
    }

    private void displayEventWithDetails(EventDetailViewData viewData) {
        
        // Header with back button
        HorizontalLayout header = new HorizontalLayout();
        Button backButton = new Button("Back to Events", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        backButton.addClickListener(e -> UI.getCurrent().navigate(EventsView.class));
        header.add(backButton);
        add(header);

        // Event title
        H1 title = new H1(viewData.title());
        title.addClassName(LumoUtility.Margin.Top.MEDIUM);
        add(title);
        
        // Create main horizontal layout for content and sponsors
        HorizontalLayout mainLayout = new HorizontalLayout();
        mainLayout.setWidthFull();
        mainLayout.setSpacing(true);
        mainLayout.setPadding(false);
        mainLayout.setAlignItems(FlexComponent.Alignment.START);
        
        // Left side: Main content
        VerticalLayout mainContent = new VerticalLayout();
        mainContent.setPadding(false);
        mainContent.setSpacing(true);
        mainContent.getStyle().set("flex", "1");
        mainContent.setWidthFull();
        
        // Right side: Sponsors (if any)
        VerticalLayout sponsorsContent = null;
        if (!viewData.sponsors().isEmpty()) {
            sponsorsContent = new VerticalLayout();
            sponsorsContent.setPadding(false);
            sponsorsContent.setSpacing(true);
            sponsorsContent.setWidth("250px");
            sponsorsContent.getStyle().set("flex-shrink", "0");
        }

        // Date and time
        if (viewData.viennaStartTime() != null) {
            
            HorizontalLayout dateTime = new HorizontalLayout();
            dateTime.setAlignItems(Alignment.CENTER);
            
            Icon calendarIcon = new Icon(VaadinIcon.CALENDAR);
            calendarIcon.addClassName(LumoUtility.Margin.Right.SMALL);
            
            Span date = new Span(viewData.viennaStartTime().format(DATE_FORMATTER));
            date.addClassName(LumoUtility.FontWeight.MEDIUM);
            
            Icon clockIcon = new Icon(VaadinIcon.CLOCK);
            clockIcon.addClassNames(LumoUtility.Margin.Left.MEDIUM, LumoUtility.Margin.Right.SMALL);
            
            // Show start time - end time (or just start time if no end time)
            String timeText;
            if (viewData.viennaEndTime() != null) {
                timeText = viewData.viennaStartTime().format(TIME_FORMATTER) + " - " + viewData.viennaEndTime().format(TIME_FORMATTER);
            } else {
                timeText = viewData.viennaStartTime().format(TIME_FORMATTER);
            }
            
            Span time = new Span(timeText + " (Vienna time)");
            time.addClassName(LumoUtility.FontWeight.MEDIUM);
            
            dateTime.add(calendarIcon, date, clockIcon, time);
            mainContent.add(dateTime);
        }

        // Venue information
        if (viewData.venueType() != null) {
            HorizontalLayout venue = new HorizontalLayout();
            venue.setAlignItems(Alignment.CENTER);
            
            Icon locationIcon = new Icon(VaadinIcon.MAP_MARKER);
            locationIcon.addClassName(LumoUtility.Margin.Right.SMALL);
            
            Span venueText = new Span(viewData.venueType().equals("online") ? "Online Event" : "In-Person Event");
            venueText.addClassName(LumoUtility.FontWeight.MEDIUM);
            
            venue.add(locationIcon, venueText);
            mainContent.add(venue);
        }

        // Talks and Speakers section
        if (!viewData.talks().isEmpty()) {
            H2 talksHeader = new H2("Talks & Speakers");
            talksHeader.addClassName(LumoUtility.Margin.Top.LARGE);
            mainContent.add(talksHeader);

            // Display each talk
            VerticalLayout talksContainer = new VerticalLayout();
            talksContainer.setPadding(false);
            talksContainer.setSpacing(true);
            
            for (TalkDetail talk : viewData.talks()) {
                Div talkCard = new Div();
                talkCard.addClassNames(
                    LumoUtility.Padding.MEDIUM,
                    LumoUtility.Border.ALL,
                    LumoUtility.BorderRadius.MEDIUM,
                    LumoUtility.Background.CONTRAST_5
                );
                
                H3 talkTitle = new H3(talk.title());
                talkTitle.addClassName(LumoUtility.Margin.NONE);
                talkCard.add(talkTitle);
                
                if (talk.description() != null && !talk.description().isEmpty()) {
                    Div talkDescription = new Div();
                    // Use pre-wrap to preserve line breaks and whitespace
                    talkDescription.setText(talk.description());
                    talkDescription.addClassName(LumoUtility.TextColor.SECONDARY);
                    talkDescription.getStyle().set("white-space", "pre-wrap");
                    talkDescription.getStyle().set("word-wrap", "break-word");
                    talkCard.add(talkDescription);
                }
                
                // Display speakers for this talk
                if (!talk.speakers().isEmpty()) {
                    VerticalLayout speakersSection = new VerticalLayout();
                    speakersSection.setPadding(false);
                    speakersSection.setSpacing(true);
                    speakersSection.addClassName(LumoUtility.Margin.Top.MEDIUM);
                    
                    for (SpeakerInfo speaker : talk.speakers()) {
                            // Speaker card with profile picture
                            Div speakerCard = new Div();
                            speakerCard.addClassNames(
                                LumoUtility.Padding.MEDIUM,
                                LumoUtility.Background.CONTRAST_10,
                                LumoUtility.BorderRadius.MEDIUM,
                                LumoUtility.Margin.Top.SMALL
                            );
                            speakerCard.getStyle().set("cursor", "pointer");
                            speakerCard.addClickListener(e -> {
                                UI.getCurrent().navigate("speaker/" + speaker.id());
                            });
                            
                            HorizontalLayout speakerLayout = new HorizontalLayout();
                            speakerLayout.setAlignItems(Alignment.START);
                            speakerLayout.setSpacing(true);
                            speakerLayout.setWidthFull();
                            
                            // Avatar
                            Avatar avatar = new Avatar(speaker.name());
                            avatar.setThemeName("large");
                            if (speaker.profileImageUuid() != null) {
                                avatar.setImage("/api/images/" + speaker.profileImageUuid() + "?t=" + System.currentTimeMillis());
                            } else if (speaker.profilePicUrl() != null && !speaker.profilePicUrl().isEmpty()) {
                                avatar.setImage(speaker.profilePicUrl());
                            }
                            avatar.getStyle().set("flex-shrink", "0");
                            
                            // Speaker details
                            VerticalLayout speakerDetails = new VerticalLayout();
                            speakerDetails.setPadding(false);
                            speakerDetails.setSpacing(false);
                            speakerDetails.setSizeFull();
                            
                            // Name and company/title
                            HorizontalLayout nameAndCompany = new HorizontalLayout();
                            nameAndCompany.setAlignItems(Alignment.CENTER);
                            nameAndCompany.setSpacing(true);
                            
                            Span speakerName = new Span(speaker.name());
                            speakerName.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.LARGE);
                            nameAndCompany.add(speakerName);
                            
                            // Company and job title are already loaded
                            if (speaker.companyName() != null || speaker.jobTitle() != null) {
                                String companyText;
                                if (speaker.jobTitle() != null && speaker.companyName() != null) {
                                    companyText = speaker.jobTitle() + " at " + speaker.companyName();
                                } else if (speaker.companyName() != null) {
                                    companyText = speaker.companyName();
                                } else {
                                    companyText = speaker.jobTitle();
                                }
                                
                                Span companySpan = new Span(" • " + companyText);
                                companySpan.addClassNames(
                                    LumoUtility.TextColor.SECONDARY,
                                    LumoUtility.FontSize.MEDIUM
                                );
                                nameAndCompany.add(companySpan);
                            }
                            
                            speakerDetails.add(nameAndCompany);
                            
                            // Bio (truncated)
                            if (speaker.bio() != null && !speaker.bio().isEmpty()) {
                                Div bioDiv = new Div();
                                String htmlBio = convertMarkdownToHtml(speaker.bio());
                                bioDiv.getElement().setProperty("innerHTML", htmlBio);
                                bioDiv.addClassNames(
                                    LumoUtility.FontSize.SMALL,
                                    LumoUtility.TextColor.BODY,
                                    LumoUtility.Margin.Top.SMALL
                                );
                                bioDiv.getStyle()
                                    .set("display", "-webkit-box")
                                    .set("-webkit-line-clamp", "3")
                                    .set("-webkit-box-orient", "vertical")
                                    .set("overflow", "hidden")
                                    .set("text-overflow", "ellipsis");
                                speakerDetails.add(bioDiv);
                            }
                            
                            // Social links
                            HorizontalLayout socialLinks = new HorizontalLayout();
                            socialLinks.setSpacing(true);
                            socialLinks.addClassName(LumoUtility.Margin.Top.SMALL);
                            
                            if (speaker.linkedinUrl() != null && !speaker.linkedinUrl().isEmpty()) {
                                Button linkedinButton = new Button(new Icon(VaadinIcon.LINK));
                                linkedinButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
                                linkedinButton.setTooltipText("LinkedIn");
                                linkedinButton.addClickListener(e -> {
                                    UI.getCurrent().getPage().open(speaker.linkedinUrl(), "_blank");
                                });
                                linkedinButton.getElement().executeJs("this.addEventListener('click', function(e) { e.stopPropagation(); })");
                                socialLinks.add(linkedinButton);
                            }
                            
                            if (speaker.twitterHandle() != null && !speaker.twitterHandle().isEmpty()) {
                                Button twitterButton = new Button(new Icon(VaadinIcon.TWITTER));
                                twitterButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
                                twitterButton.setTooltipText("Twitter");
                                String twitterUrl = speaker.twitterHandle().startsWith("@") ? 
                                    "https://twitter.com/" + speaker.twitterHandle().substring(1) :
                                    "https://twitter.com/" + speaker.twitterHandle();
                                twitterButton.addClickListener(e -> {
                                    UI.getCurrent().getPage().open(twitterUrl, "_blank");
                                });
                                twitterButton.getElement().executeJs("this.addEventListener('click', function(e) { e.stopPropagation(); })");
                                socialLinks.add(twitterButton);
                            }
                            
                            if (speaker.githubHandle() != null && !speaker.githubHandle().isEmpty()) {
                                Button githubButton = new Button(new Icon(VaadinIcon.CODE));
                                githubButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
                                githubButton.setTooltipText("GitHub");
                                githubButton.addClickListener(e -> {
                                    UI.getCurrent().getPage().open("https://github.com/" + speaker.githubHandle(), "_blank");
                                });
                                githubButton.getElement().executeJs("this.addEventListener('click', function(e) { e.stopPropagation(); })");
                                socialLinks.add(githubButton);
                            }
                            
                            if (speaker.websiteUrl() != null && !speaker.websiteUrl().isEmpty()) {
                                Button websiteButton = new Button(new Icon(VaadinIcon.GLOBE));
                                websiteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
                                websiteButton.setTooltipText("Website");
                                websiteButton.addClickListener(e -> {
                                    UI.getCurrent().getPage().open(speaker.websiteUrl(), "_blank");
                                });
                                websiteButton.getElement().executeJs("this.addEventListener('click', function(e) { e.stopPropagation(); })");
                                socialLinks.add(websiteButton);
                            }
                            
                            if (socialLinks.getComponentCount() > 0) {
                                speakerDetails.add(socialLinks);
                            }
                            
                            speakerLayout.add(avatar, speakerDetails);
                            speakerCard.add(speakerLayout);
                            speakersSection.add(speakerCard);
                    }
                    
                    talkCard.add(speakersSection);
                }
                
                if (talk.durationMinutes() != null && talk.durationMinutes() > 0) {
                    HorizontalLayout duration = new HorizontalLayout();
                    duration.setAlignItems(Alignment.CENTER);
                    duration.addClassName(LumoUtility.Margin.Top.SMALL);
                    
                    Icon durationIcon = new Icon(VaadinIcon.TIME_FORWARD);
                    durationIcon.addClassName(LumoUtility.Margin.Right.SMALL);
                    
                    Span durationText = new Span(talk.durationMinutes() + " minutes");
                    duration.add(durationIcon, durationText);
                    
                    talkCard.add(duration);
                }
                
                // Add resource links
                if (talk.resources() != null && !talk.resources().isEmpty()) {
                    HorizontalLayout resourceLinks = new HorizontalLayout();
                    resourceLinks.setAlignItems(Alignment.CENTER);
                    resourceLinks.addClassName(LumoUtility.Margin.Top.SMALL);
                    
                    for (ResourceInfo resource : talk.resources()) {
                        Icon icon = switch (resource.type()) {
                            case "SLIDES" -> new Icon(VaadinIcon.PRESENTATION);
                            case "CODE" -> new Icon(VaadinIcon.CODE);
                            case "VIDEO" -> new Icon(VaadinIcon.MOVIE);
                            default -> new Icon(VaadinIcon.LINK);
                        };
                        
                        Button resourceButton = new Button(resource.displayTitle(), icon);
                        resourceButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                        resourceButton.addClickListener(e -> {
                            UI.getCurrent().getPage().open(resource.url(), "_blank");
                        });
                        resourceLinks.add(resourceButton);
                    }
                    
                    talkCard.add(resourceLinks);
                }
                
                talksContainer.add(talkCard);
            }
            
            mainContent.add(talksContainer);
        }

        // Sponsors section - moved to right side
        if (sponsorsContent != null) {
            H3 sponsorsHeader = new H3("Event Sponsors");
            sponsorsHeader.addClassName(LumoUtility.Margin.NONE);
            sponsorsContent.add(sponsorsHeader);
            
            for (SponsorInfo sponsor : viewData.sponsors()) {
                Div sponsorCard = new Div();
                sponsorCard.addClassNames(
                    LumoUtility.Padding.MEDIUM,
                    LumoUtility.Border.ALL,
                    LumoUtility.BorderRadius.MEDIUM,
                    LumoUtility.Background.CONTRAST_5,
                    LumoUtility.Margin.Bottom.MEDIUM
                );
                sponsorCard.getStyle()
                    .set("cursor", "pointer")
                    .set("transition", "all 0.2s ease")
                    .set("width", "100%")
                    .set("box-sizing", "border-box");
                    
                sponsorCard.addClickListener(e -> {
                    UI.getCurrent().navigate("company/" + sponsor.companyId());
                });
                
                // Add hover effect
                sponsorCard.getElement().addEventListener("mouseover", e -> {
                    sponsorCard.getStyle().set("transform", "translateY(-2px)");
                    sponsorCard.getStyle().set("box-shadow", "0 4px 8px rgba(0,0,0,0.1)");
                }).addEventData("event.stopPropagation()");
                
                sponsorCard.getElement().addEventListener("mouseout", e -> {
                    sponsorCard.getStyle().remove("transform");
                    sponsorCard.getStyle().remove("box-shadow");
                }).addEventData("event.stopPropagation()");
                
                VerticalLayout sponsorContent = new VerticalLayout();
                sponsorContent.setPadding(false);
                sponsorContent.setSpacing(false);
                sponsorContent.setAlignItems(FlexComponent.Alignment.CENTER);
                
                // Company logo
                if (sponsor.logoImageUuid() != null) {
                    Image logo = new Image("/api/images/" + sponsor.logoImageUuid() + "?t=" + System.currentTimeMillis(), sponsor.companyName());
                    logo.setWidth("100%");
                    logo.setMaxWidth("180px");
                    logo.setHeight("60px");
                    logo.getStyle().set("object-fit", "contain");
                    sponsorContent.add(logo);
                } else if (sponsor.logoUrl() != null && !sponsor.logoUrl().isEmpty()) {
                    Image logo = new Image(sponsor.logoUrl(), sponsor.companyName());
                    logo.setWidth("100%");
                    logo.setMaxWidth("180px");
                    logo.setHeight("60px");
                    logo.getStyle().set("object-fit", "contain");
                    sponsorContent.add(logo);
                } else {
                    // Use company name as text if no logo
                    Span logoText = new Span(sponsor.companyName());
                    logoText.addClassNames(
                        LumoUtility.FontWeight.BOLD,
                        LumoUtility.FontSize.MEDIUM,
                        LumoUtility.TextAlignment.CENTER
                    );
                    sponsorContent.add(logoText);
                }
                
                // Company name
                Span companyName = new Span(sponsor.companyName());
                companyName.addClassNames(
                    LumoUtility.FontWeight.BOLD,
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.Margin.Top.SMALL,
                    LumoUtility.TextAlignment.CENTER
                );
                companyName.getStyle().set("word-wrap", "break-word");
                sponsorContent.add(companyName);
                
                // Sponsorship level (if available)
                if (sponsor.sponsorshipLevel() != null && !sponsor.sponsorshipLevel().isEmpty()) {
                    Span level = new Span(sponsor.sponsorshipLevel());
                    level.addClassNames(
                        LumoUtility.FontSize.XSMALL,
                        LumoUtility.TextColor.SECONDARY,
                        LumoUtility.TextAlignment.CENTER
                    );
                    sponsorContent.add(level);
                }
                
                sponsorCard.add(sponsorContent);
                sponsorsContent.add(sponsorCard);
            }
        }

        // Event description
        if (viewData.description() != null && !viewData.description().isEmpty()) {
            H2 descriptionHeader = new H2("About this Event");
            descriptionHeader.addClassName(LumoUtility.Margin.Top.LARGE);
            mainContent.add(descriptionHeader);
            
            // Convert markdown to HTML for display
            Div descriptionDiv = new Div();
            String htmlDescription = convertMarkdownToHtml(viewData.description());
            descriptionDiv.getElement().setProperty("innerHTML", htmlDescription);
            descriptionDiv.addClassNames(
                LumoUtility.Padding.MEDIUM,
                LumoUtility.Background.CONTRAST_5,
                LumoUtility.BorderRadius.MEDIUM
            );
            mainContent.add(descriptionDiv);
        }

        // Meetup link if available
        if (viewData.meetupEventUrl() != null && !viewData.meetupEventUrl().isEmpty()) {
            HorizontalLayout meetupLink = new HorizontalLayout();
            meetupLink.addClassName(LumoUtility.Margin.Top.LARGE);
            
            Button viewOnMeetup = new Button("View on Meetup", new Icon(VaadinIcon.EXTERNAL_LINK));
            viewOnMeetup.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            viewOnMeetup.addClickListener(e -> {
                UI.getCurrent().getPage().open(viewData.meetupEventUrl(), "_blank");
            });
            
            meetupLink.add(viewOnMeetup);
            mainContent.add(meetupLink);
        }
        
        // Add main content to the left side
        mainLayout.add(mainContent);
        
        // Add sponsors to the right side if present
        if (sponsorsContent != null) {
            mainLayout.add(sponsorsContent);
        }
        
        // Add the main layout to the view
        add(mainLayout);
        
        // Create a container for participants section to prevent overlap
        VerticalLayout participantsContainer = new VerticalLayout();
        participantsContainer.setPadding(false);
        participantsContainer.setSpacing(true);
        participantsContainer.setWidthFull();
        participantsContainer.addClassName(LumoUtility.Margin.Top.XLARGE);
        participantsContainer.getStyle().set("min-height", "auto");
        
        // Add participants section to the container
        addParticipantsSection(viewData.id(), participantsContainer);
        add(participantsContainer);
    }
    
    private void addParticipantsSection(Long eventId, VerticalLayout container) {
        // Section title with game button
        HorizontalLayout participantsHeader = new HorizontalLayout();
        participantsHeader.setWidthFull();
        participantsHeader.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        participantsHeader.setAlignItems(Alignment.CENTER);
        participantsHeader.addClassName(LumoUtility.Margin.Top.XLARGE);
        
        H2 participantsTitle = new H2("Participants");
        participantsTitle.addClassName(LumoUtility.Margin.NONE);
        
        Button playGameButton = new Button("Learn Names Game", new Icon(VaadinIcon.GAMEPAD));
        playGameButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        playGameButton.addClickListener(e -> UI.getCurrent().navigate(NameLearningGameView.class, eventId));
        
        participantsHeader.add(participantsTitle, playGameButton);
        container.add(participantsHeader);
        
        // Load and display participants
        var result = getParticipantsUseCase.execute(
            new GetEventParticipantsWithAvatarsUseCase.Input(eventId, false)
        );
        
        if (result.success() && !result.participants().isEmpty()) {
            // Create avatar group
            Div avatarContainer = new Div();
            avatarContainer.addClassNames(LumoUtility.Display.FLEX, LumoUtility.FlexWrap.WRAP, 
                                         LumoUtility.Gap.SMALL, LumoUtility.Margin.Top.MEDIUM);
            
            // Show up to 50 avatars
            result.participants().stream()
                .limit(50)
                .forEach(participant -> {
                    Avatar avatar = new Avatar(participant.name());
                    
                    if (participant.photoUrl() != null && !participant.photoUrl().isEmpty()) {
                        avatar.setImage(participant.photoUrl());
                    } else {
                        // Use color index based on name for consistent colors
                        avatar.setColorIndex((participant.name().hashCode() % 7) + 1);
                    }
                    
                    // Special styling for organizers
                    if (participant.isOrganizer()) {
                        avatar.getStyle().set("border", "2px solid var(--lumo-primary-color)");
                    }
                    
                    avatarContainer.add(avatar);
                });
            
            container.add(avatarContainer);
            
            // Show count if there are more participants
            if (result.totalCount() > 50) {
                Span moreParticipants = new Span("+" + (result.totalCount() - 50) + " more participants");
                moreParticipants.addClassNames(LumoUtility.TextColor.SECONDARY, 
                                             LumoUtility.FontSize.SMALL, 
                                             LumoUtility.Margin.Top.SMALL);
                container.add(moreParticipants);
            }
            
            // Statistics
            HorizontalLayout stats = new HorizontalLayout();
            stats.addClassName(LumoUtility.Margin.Top.MEDIUM);
            
            Span totalSpan = new Span("Total: " + result.totalCount());
            totalSpan.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);
            
            Span withPhotosSpan = new Span("With photos: " + result.withPhotosCount());
            withPhotosSpan.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);
            
            stats.add(totalSpan, new Span(" • "), withPhotosSpan);
            container.add(stats);
        } else {
            Paragraph noParticipants = new Paragraph("No participants yet.");
            noParticipants.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.Margin.Top.MEDIUM);
            container.add(noParticipants);
        }
    }
    
    /**
     * Simple markdown to HTML converter.
     * Supports basic formatting that Meetup commonly uses.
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