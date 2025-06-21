package com.dominikdorn.javavienna.portal.adapter.in.views.events;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.in.EventApplicationService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class EventTileComponent extends VerticalLayout {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    private final EventApplicationService eventApplicationService;
    
    public EventTileComponent(EventDraftRecord event, List<TalkRecord> talks, EventApplicationService eventApplicationService) {
        this.eventApplicationService = eventApplicationService;
        addClassName("event-tile");
        addClassNames(
            LumoUtility.Background.CONTRAST_5,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Padding.MEDIUM,
            LumoUtility.BoxShadow.SMALL
        );
        
        // Make the whole tile clickable
        getElement().getStyle()
            .set("cursor", "pointer")
            .set("transition", "transform 0.2s, box-shadow 0.2s")
            .set("min-height", "350px");
        
        // Add hover effect with JavaScript
        getElement().addEventListener("mouseover", e -> {
            getElement().getStyle()
                .set("transform", "translateY(-2px)")
                .set("box-shadow", "var(--lumo-box-shadow-m)");
        });
        
        getElement().addEventListener("mouseout", e -> {
            getElement().getStyle()
                .set("transform", "translateY(0)")
                .set("box-shadow", "var(--lumo-box-shadow-s)");
        });
        
        // Navigate to detail view on click
        addClickListener(e -> {
            UI.getCurrent().navigate("event/" + event.id());
        });
        
        setSpacing(true);
        setPadding(true);
        setWidth("100%");
        setMaxWidth("400px");
        
        // Event image placeholder (for now, we'll use a colored rectangle)
        Div imagePlaceholder = new Div();
        imagePlaceholder.addClassNames(
            LumoUtility.Background.PRIMARY_10,
            LumoUtility.BorderRadius.SMALL,
            LumoUtility.Height.MEDIUM
        );
        imagePlaceholder.setWidth("100%");
        imagePlaceholder.getStyle().set("min-height", "150px");
        
        // If we have a featured photo ID, we could load it here
        if (event.featuredPhotoId() != null) {
            // TODO: Load actual image
            imagePlaceholder.add(new Span("Event Image"));
            imagePlaceholder.addClassNames(
                LumoUtility.Display.FLEX,
                LumoUtility.AlignItems.CENTER,
                LumoUtility.JustifyContent.CENTER,
                LumoUtility.TextColor.SECONDARY
            );
        } else {
            // Default placeholder with JUG text
            Span jugText = new Span("JUG Vienna");
            jugText.addClassNames(
                LumoUtility.FontSize.XXLARGE,
                LumoUtility.FontWeight.BOLD,
                LumoUtility.TextColor.PRIMARY
            );
            imagePlaceholder.add(jugText);
            imagePlaceholder.addClassNames(
                LumoUtility.Display.FLEX,
                LumoUtility.AlignItems.CENTER,
                LumoUtility.JustifyContent.CENTER,
                LumoUtility.Background.PRIMARY_10
            );
        }
        
        // Event title
        H4 eventTitle = new H4(event.title());
        eventTitle.addClassNames(
            LumoUtility.Margin.Top.SMALL,
            LumoUtility.Margin.Bottom.XSMALL,
            LumoUtility.FontWeight.SEMIBOLD
        );
        eventTitle.getStyle().set("line-height", "1.2");
        
        // Event date and time
        Div dateTime = new Div();
        dateTime.addClassNames(
            LumoUtility.TextColor.SECONDARY,
            LumoUtility.FontSize.SMALL,
            LumoUtility.Margin.Bottom.SMALL
        );
        
        if (event.startDateTime() != null) {
            String date = event.startDateTime().format(DATE_FORMATTER);
            String time = event.startDateTime().format(TIME_FORMATTER);
            dateTime.setText(date + " at " + time);
        }
        
        // Get all speaker IDs from talks
        List<Long> speakerIds = talks.stream()
            .flatMap(talk -> talk.speakerIds().stream())
            .distinct()
            .collect(Collectors.toList());
        
        // Get speaker information
        List<SpeakerRecord> speakers = eventApplicationService.getSpeakersByIds(speakerIds);
        
        // Talks section
        VerticalLayout talksSection = new VerticalLayout();
        talksSection.setPadding(false);
        talksSection.setSpacing(true);
        talksSection.addClassNames(LumoUtility.Margin.Top.SMALL);
        
        if (!talks.isEmpty()) {
            // Show up to 2 talks
            int talksToShow = Math.min(talks.size(), 2);
            for (int i = 0; i < talksToShow; i++) {
                TalkRecord talk = talks.get(i);
                
                // Create talk item with speaker info
                VerticalLayout talkItem = new VerticalLayout();
                talkItem.setPadding(false);
                talkItem.setSpacing(false);
                talkItem.addClassName(LumoUtility.Margin.Bottom.SMALL);
                
                // Talk title (truncated)
                String fullTitle = talk.title();
                String displayTitle = fullTitle;
                boolean isTruncated = false;
                
                if (displayTitle.length() > 50) {
                    displayTitle = displayTitle.substring(0, 47) + "...";
                    isTruncated = true;
                }
                
                Div talkTitle = new Div("• " + displayTitle);
                talkTitle.addClassNames(
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.TextColor.BODY,
                    LumoUtility.LineHeight.MEDIUM,
                    LumoUtility.FontWeight.MEDIUM
                );
                talkTitle.getStyle()
                    .set("text-overflow", "ellipsis")
                    .set("overflow", "hidden")
                    .set("white-space", "nowrap");
                
                // Add tooltip with full title if truncated
                if (isTruncated) {
                    talkTitle.setTitle(fullTitle);
                    talkTitle.getElement().setAttribute("aria-label", fullTitle);
                }
                
                talkItem.add(talkTitle);
                
                // Speaker avatars and names
                if (!talk.speakerIds().isEmpty()) {
                    HorizontalLayout speakerLayout = new HorizontalLayout();
                    speakerLayout.setSpacing(true);
                    speakerLayout.setAlignItems(HorizontalLayout.Alignment.CENTER);
                    speakerLayout.addClassNames(
                        LumoUtility.Margin.Left.MEDIUM,
                        LumoUtility.Margin.Top.XSMALL
                    );
                    
                    // Get speakers for this talk
                    List<SpeakerRecord> talkSpeakers = speakers.stream()
                        .filter(speaker -> talk.speakerIds().contains(speaker.id()))
                        .limit(3) // Show max 3 speakers
                        .collect(Collectors.toList());
                    
                    for (SpeakerRecord speaker : talkSpeakers) {
                        // Speaker avatar
                        Avatar avatar = new Avatar(speaker.name());
                        avatar.setThemeName("xsmall");
                        if (speaker.profilePicUrl() != null && !speaker.profilePicUrl().isEmpty()) {
                            avatar.setImage(speaker.profilePicUrl());
                        }
                        
                        // Speaker name
                        Span speakerName = new Span(speaker.name());
                        speakerName.addClassNames(
                            LumoUtility.FontSize.XSMALL,
                            LumoUtility.TextColor.SECONDARY
                        );
                        
                        speakerLayout.add(avatar, speakerName);
                    }
                    
                    // If there are more speakers, show indicator
                    if (talk.speakerIds().size() > 3) {
                        Span moreSpeakers = new Span("+ " + (talk.speakerIds().size() - 3) + " more");
                        moreSpeakers.addClassNames(
                            LumoUtility.FontSize.XSMALL,
                            LumoUtility.TextColor.TERTIARY
                        );
                        speakerLayout.add(moreSpeakers);
                    }
                    
                    talkItem.add(speakerLayout);
                }
                
                talksSection.add(talkItem);
            }
            
            // If there are more talks, show indicator
            if (talks.size() > 2) {
                Div moreTalks = new Div("... and " + (talks.size() - 2) + " more talk" + (talks.size() > 3 ? "s" : ""));
                moreTalks.addClassNames(
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.TextColor.TERTIARY
                );
                moreTalks.getStyle().set("font-style", "italic");
                talksSection.add(moreTalks);
            }
        } else {
            Div noTalks = new Div("No talks scheduled yet");
            noTalks.addClassNames(
                LumoUtility.FontSize.SMALL,
                LumoUtility.TextColor.TERTIARY
            );
            noTalks.getStyle().set("font-style", "italic");
            talksSection.add(noTalks);
        }
        
        add(imagePlaceholder, eventTitle, dateTime, talksSection);
    }
}