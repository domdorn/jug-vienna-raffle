package com.dominikdorn.javavienna.portal.adapter.in.views.events;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class EventTileComponent extends VerticalLayout {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    public EventTileComponent(EventDraftRecord event, List<TalkRecord> talks) {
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
            .set("min-height", "300px");
        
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
            UI.getCurrent().navigate("events/" + event.id());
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
        
        // Talks section
        VerticalLayout talksSection = new VerticalLayout();
        talksSection.setPadding(false);
        talksSection.setSpacing(false);
        talksSection.addClassNames(LumoUtility.Margin.Top.SMALL);
        
        if (!talks.isEmpty()) {
            // Show up to 2 talks
            int talksToShow = Math.min(talks.size(), 2);
            for (int i = 0; i < talksToShow; i++) {
                TalkRecord talk = talks.get(i);
                Div talkTitle = new Div("• " + talk.title());
                talkTitle.addClassNames(
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.TextColor.BODY,
                    LumoUtility.LineHeight.MEDIUM
                );
                talkTitle.getStyle()
                    .set("text-overflow", "ellipsis")
                    .set("overflow", "hidden")
                    .set("white-space", "nowrap");
                talksSection.add(talkTitle);
            }
            
            // If there are more talks, show indicator
            if (talks.size() > 2) {
                Div moreTalks = new Div("... and " + (talks.size() - 2) + " more");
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