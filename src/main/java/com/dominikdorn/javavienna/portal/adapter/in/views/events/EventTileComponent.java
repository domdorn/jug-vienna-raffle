package com.dominikdorn.javavienna.portal.adapter.in.views.events;

import com.dominikdorn.javavienna.portal.usecase.event.dto.EventListViewData.EventListItem;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.format.DateTimeFormatter;

public class EventTileComponent extends VerticalLayout {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    public EventTileComponent(EventListItem event) {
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
        
        // Event image placeholder
        Div imagePlaceholder = new Div();
        imagePlaceholder.addClassNames(
            LumoUtility.Background.PRIMARY_10,
            LumoUtility.BorderRadius.SMALL,
            LumoUtility.Height.MEDIUM
        );
        imagePlaceholder.setWidth("100%");
        imagePlaceholder.getStyle().set("min-height", "150px");
        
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
        
        // Talks section - now using simplified data from EventListItem
        VerticalLayout talksSection = new VerticalLayout();
        talksSection.setPadding(false);
        talksSection.setSpacing(true);
        talksSection.addClassNames(LumoUtility.Margin.Top.SMALL);
        
        if (event.talkCount() > 0 && !event.talkTitles().isEmpty()) {
            // Show up to 2 talks
            int talksToShow = Math.min(event.talkTitles().size(), 2);
            for (int i = 0; i < talksToShow; i++) {
                String talkTitle = event.talkTitles().get(i);
                
                // Create talk item
                VerticalLayout talkItem = new VerticalLayout();
                talkItem.setPadding(false);
                talkItem.setSpacing(false);
                talkItem.addClassName(LumoUtility.Margin.Bottom.SMALL);
                
                // Talk title (truncated)
                String displayTitle = talkTitle;
                boolean isTruncated = false;
                
                if (displayTitle.length() > 50) {
                    displayTitle = displayTitle.substring(0, 47) + "...";
                    isTruncated = true;
                }
                
                Div talkTitleDiv = new Div("• " + displayTitle);
                talkTitleDiv.addClassNames(
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.TextColor.BODY,
                    LumoUtility.LineHeight.MEDIUM,
                    LumoUtility.FontWeight.MEDIUM
                );
                talkTitleDiv.getStyle()
                    .set("text-overflow", "ellipsis")
                    .set("overflow", "hidden")
                    .set("white-space", "nowrap");
                
                // Add tooltip with full title if truncated
                if (isTruncated) {
                    talkTitleDiv.setTitle(talkTitle);
                    talkTitleDiv.getElement().setAttribute("aria-label", talkTitle);
                }
                
                talkItem.add(talkTitleDiv);
                talksSection.add(talkItem);
            }
            
            // If there are more talks, show indicator
            if (event.talkCount() > 2) {
                Div moreTalks = new Div("... and " + (event.talkCount() - 2) + " more talk" + (event.talkCount() > 3 ? "s" : ""));
                moreTalks.addClassNames(
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.TextColor.TERTIARY
                );
                moreTalks.getStyle().set("font-style", "italic");
                talksSection.add(moreTalks);
            }
            
            // Show speaker names summary if available
            if (!event.speakerNames().isEmpty()) {
                Div speakersDiv = new Div();
                speakersDiv.addClassNames(
                    LumoUtility.FontSize.XSMALL,
                    LumoUtility.TextColor.SECONDARY,
                    LumoUtility.Margin.Top.SMALL
                );
                
                String speakerText = "Speakers: " + String.join(", ", 
                    event.speakerNames().size() > 3 
                        ? event.speakerNames().subList(0, 3) 
                        : event.speakerNames()
                );
                
                if (event.speakerNames().size() > 3) {
                    speakerText += " and " + (event.speakerNames().size() - 3) + " more";
                }
                
                speakersDiv.setText(speakerText);
                talksSection.add(speakersDiv);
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