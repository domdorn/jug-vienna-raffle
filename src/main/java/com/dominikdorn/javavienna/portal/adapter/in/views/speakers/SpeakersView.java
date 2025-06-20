package com.dominikdorn.javavienna.portal.adapter.in.views.speakers;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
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

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "speakers", layout = MainLayout.class)
@PageTitle("Speakers")
@Menu(order = 2, icon = LineAwesomeIconUrl.USER_TIE_SOLID, title = "Speakers")
@AnonymousAllowed
public class SpeakersView extends VerticalLayout {

    private final SpeakerApplicationService speakerApplicationService;
    private final CompanyApplicationService companyApplicationService;

    public SpeakersView(SpeakerApplicationService speakerApplicationService,
                       CompanyApplicationService companyApplicationService) {
        this.speakerApplicationService = speakerApplicationService;
        this.companyApplicationService = companyApplicationService;
        
        addClassName(LumoUtility.Padding.LARGE);
        setSpacing(true);
        setSizeFull();
        
        H2 title = new H2("Our Speakers");
        title.addClassNames(LumoUtility.Margin.Bottom.MEDIUM, LumoUtility.Margin.Top.NONE);
        add(title);
        
        loadAndDisplaySpeakers();
    }

    private void loadAndDisplaySpeakers() {
        // Get all active speakers sorted by name
        List<SpeakerRecord> speakers = speakerApplicationService.getAllActiveSpeakers().stream()
            .sorted(Comparator.comparing(SpeakerRecord::name))
            .collect(Collectors.toList());
        
        // Create grid of speaker cards
        HorizontalLayout currentRow = null;
        int speakersInRow = 0;
        
        for (SpeakerRecord speaker : speakers) {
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
            
            SpeakerCardComponent card = new SpeakerCardComponent(speaker, companyApplicationService);
            currentRow.add(card);
            speakersInRow++;
        }
    }
    
    private static class SpeakerCardComponent extends VerticalLayout {
        
        public SpeakerCardComponent(SpeakerRecord speaker, CompanyApplicationService companyService) {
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
            
            // Avatar
            Avatar avatar = new Avatar(speaker.name());
            avatar.setThemeName("xlarge");
            if (speaker.profilePicUrl() != null && !speaker.profilePicUrl().isEmpty()) {
                avatar.setImage(speaker.profilePicUrl());
            }
            
            // Name
            H4 name = new H4(speaker.name());
            name.addClassNames(
                LumoUtility.Margin.Top.SMALL,
                LumoUtility.Margin.Bottom.XSMALL,
                LumoUtility.TextAlignment.CENTER
            );
            
            // Add components
            add(avatar, name);
            
            // Company - check linked companies first, then fall back to text company
            var currentCompany = companyService.getCurrentCompanyForSpeaker(speaker.id());
            if (currentCompany.isPresent()) {
                // Show linked company
                var companyRecord = companyService.getCompanyById(currentCompany.get().companyId());
                if (companyRecord.isPresent()) {
                    Span company = new Span(companyRecord.get().name());
                    company.addClassNames(
                        LumoUtility.TextColor.PRIMARY,
                        LumoUtility.FontSize.SMALL,
                        LumoUtility.TextAlignment.CENTER,
                        LumoUtility.FontWeight.MEDIUM
                    );
                    if (currentCompany.get().jobTitle() != null) {
                        Span jobTitle = new Span(currentCompany.get().jobTitle() + " at " + companyRecord.get().name());
                        jobTitle.addClassNames(
                            LumoUtility.TextColor.SECONDARY,
                            LumoUtility.FontSize.SMALL,
                            LumoUtility.TextAlignment.CENTER
                        );
                        add(jobTitle);
                    } else {
                        add(company);
                    }
                }
            } else if (speaker.company() != null && !speaker.company().isEmpty()) {
                // Show text company
                Span company = new Span(speaker.company());
                company.addClassNames(
                    LumoUtility.TextColor.SECONDARY,
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.TextAlignment.CENTER
                );
                add(company);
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
                    String url = speaker.twitterHandle().startsWith("http") 
                        ? speaker.twitterHandle() 
                        : "https://twitter.com/" + speaker.twitterHandle().replace("@", "");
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
                    String url = speaker.githubHandle().startsWith("http") 
                        ? speaker.githubHandle() 
                        : "https://github.com/" + speaker.githubHandle();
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
            
            if (socialLinks.getComponentCount() > 0) {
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