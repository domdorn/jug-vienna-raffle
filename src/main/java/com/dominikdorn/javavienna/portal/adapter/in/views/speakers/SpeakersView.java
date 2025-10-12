package com.dominikdorn.javavienna.portal.adapter.in.views.speakers;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.usecase.speaker.DisplaySpeakerListUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerListViewData;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerListViewData.SpeakerCard;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.vaadin.lineawesome.LineAwesomeIconUrl;


@Route(value = "speakers", layout = MainLayout.class)
@PageTitle("Speakers")
@Menu(order = 2, icon = LineAwesomeIconUrl.USER_TIE_SOLID, title = "Speakers")
@AnonymousAllowed
public class SpeakersView extends VerticalLayout {

    private final DisplaySpeakerListUseCase displaySpeakerListUseCase;

    public SpeakersView(DisplaySpeakerListUseCase displaySpeakerListUseCase) {
        this.displaySpeakerListUseCase = displaySpeakerListUseCase;
        
        addClassName(LumoUtility.Padding.LARGE);
        setSpacing(true);
        setSizeFull();
        
        H2 title = new H2("Our Speakers");
        title.addClassNames(LumoUtility.Margin.Bottom.MEDIUM, LumoUtility.Margin.Top.NONE);
        add(title);
        
        loadAndDisplaySpeakers();
    }

    private void loadAndDisplaySpeakers() {
        // Get all speaker data from use case
        SpeakerListViewData viewData = displaySpeakerListUseCase.execute(DisplaySpeakerListUseCase.Input.all());
        
        // Create grid of speaker cards
        HorizontalLayout currentRow = null;
        int speakersInRow = 0;
        
        for (SpeakerCard speaker : viewData.speakers()) {
            if (currentRow == null || speakersInRow >= 3) {
                currentRow = new HorizontalLayout();
                currentRow.setWidthFull();
                currentRow.setSpacing(true);
                currentRow.addClassNames(
                    LumoUtility.Margin.Bottom.LARGE,
                    LumoUtility.Gap.MEDIUM
                );
                add(currentRow);
                speakersInRow = 0;
            }
            
            SpeakerCardComponent card = new SpeakerCardComponent(speaker);
            currentRow.add(card);
            speakersInRow++;
        }
    }
    
    private static class SpeakerCardComponent extends VerticalLayout {
        
        public SpeakerCardComponent(SpeakerCard speaker) {
            addClassNames(
                LumoUtility.Background.CONTRAST_5,
                LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.Padding.LARGE,
                LumoUtility.BoxShadow.SMALL
            );
            
            setSpacing(true);
            setAlignItems(Alignment.CENTER);
            setWidth("100%");
            setMaxWidth("350px");
            
            // Make the card clickable
            getStyle().set("cursor", "pointer");
            getStyle().set("transition", "all 0.2s ease-in-out");
            addClickListener(e -> {
                getUI().ifPresent(ui -> ui.navigate("speaker/" + speaker.id()));
            });
            
            // Avatar
            Avatar avatar = new Avatar(speaker.name());
            avatar.setThemeName("xlarge");
            if (speaker.profileImageUuid() != null) {
                avatar.setImage("/api/images/" + speaker.profileImageUuid() + "?t=" + System.currentTimeMillis());
            } else if (speaker.hasProfilePic()) {
                avatar.setImage(speaker.profilePicUrl());
            }
            
            // Name
            H4 name = new H4(speaker.name());
            name.addClassNames(
                LumoUtility.Margin.Top.SMALL,
                LumoUtility.Margin.Bottom.XSMALL,
                LumoUtility.TextAlignment.CENTER
            );

            // Presentation count badge
            Span presentationBadge = new Span(speaker.talkCount() + " presentation" + (speaker.talkCount() != 1 ? "s" : ""));
            presentationBadge.getElement().getThemeList().add("badge");
            presentationBadge.getElement().getThemeList().add("primary");
            presentationBadge.addClassNames(
                LumoUtility.FontSize.XSMALL,
                LumoUtility.Margin.Top.XSMALL
            );

            // Add components
            add(avatar, name, presentationBadge);
            
            // Company and job title
            String companyDisplay = speaker.getCompanyDisplay();
            if (companyDisplay != null) {
                Span companySpan = new Span(companyDisplay);
                companySpan.addClassNames(
                    LumoUtility.TextColor.SECONDARY,
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.TextAlignment.CENTER
                );
                add(companySpan);
            }
            
            // Bio with markdown support
            if (speaker.bio() != null && !speaker.bio().isEmpty()) {
                Div bioDiv = new Div();
                String htmlBio = convertMarkdownToHtml(speaker.bio());
                bioDiv.getElement().setProperty("innerHTML", htmlBio);
                bioDiv.addClassNames(
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.TextColor.BODY,
                    LumoUtility.TextAlignment.CENTER,
                    LumoUtility.Margin.Top.SMALL
                );
                bioDiv.getStyle()
                    .set("display", "-webkit-box")
                    .set("-webkit-line-clamp", "4")
                    .set("-webkit-box-orient", "vertical")
                    .set("overflow", "hidden")
                    .set("text-overflow", "ellipsis");
                add(bioDiv);
            }
            
            // Social links
            HorizontalLayout socialLinks = new HorizontalLayout();
            socialLinks.setSpacing(true);
            socialLinks.setJustifyContentMode(JustifyContentMode.CENTER);
            socialLinks.addClassNames(LumoUtility.Margin.Top.SMALL);
            
            if (speaker.twitterHandle() != null && !speaker.twitterHandle().isEmpty()) {
                Span twitter = new Span("🐦 Twitter");
                twitter.addClassNames(
                    LumoUtility.FontSize.XSMALL,
                    LumoUtility.TextColor.PRIMARY
                );
                twitter.getStyle().set("cursor", "pointer");
                twitter.getElement().addEventListener("click", e -> {
                    String url = speaker.getTwitterUrl();
                    getUI().ifPresent(ui -> ui.getPage().open(url, "_blank"));
                });
                socialLinks.add(twitter);
            }
            
            if (speaker.githubHandle() != null && !speaker.githubHandle().isEmpty()) {
                Span github = new Span("💻 GitHub");
                github.addClassNames(
                    LumoUtility.FontSize.XSMALL,
                    LumoUtility.TextColor.PRIMARY
                );
                github.getStyle().set("cursor", "pointer");
                github.getElement().addEventListener("click", e -> {
                    String url = speaker.getGithubUrl();
                    getUI().ifPresent(ui -> ui.getPage().open(url, "_blank"));
                });
                socialLinks.add(github);
            }
            
            if (speaker.websiteUrl() != null && !speaker.websiteUrl().isEmpty()) {
                Span website = new Span("🌐 Website");
                website.addClassNames(
                    LumoUtility.FontSize.XSMALL,
                    LumoUtility.TextColor.PRIMARY
                );
                website.getStyle().set("cursor", "pointer");
                website.getElement().addEventListener("click", e -> {
                    getUI().ifPresent(ui -> ui.getPage().open(speaker.websiteUrl(), "_blank"));
                });
                socialLinks.add(website);
            }
            
            if (speaker.hasSocialLinks()) {
                add(socialLinks);
            }
        }
        
        /**
         * Simple markdown to HTML converter
         */
        private static String convertMarkdownToHtml(String markdown) {
            if (markdown == null || markdown.isEmpty()) {
                return "";
            }
            
            // Escape HTML
            String html = markdown
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
            
            // Convert line breaks to <br> for bio display
            html = html.replace("\n", "<br>");
            
            // Bold and italic
            html = html.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
            html = html.replaceAll("\\*(.+?)\\*", "<em>$1</em>");
            html = html.replaceAll("__(.+?)__", "<strong>$1</strong>");
            html = html.replaceAll("_(.+?)_", "<em>$1</em>");
            
            // Links
            html = html.replaceAll("\\[([^\\]]+)\\]\\(([^\\)]+)\\)", "<a href=\"$2\" target=\"_blank\">$1</a>");
            
            // Code
            html = html.replaceAll("`([^`]+)`", "<code>$1</code>");
            
            return html;
        }
    }
}