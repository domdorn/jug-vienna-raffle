package com.dominikdorn.javavienna.portal.adapter.in.views.games;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.usecase.games.GetLeaderboardUseCase;
import com.dominikdorn.javavienna.portal.usecase.games.GetLeaderboardUseCase.LeaderboardEntry;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.format.DateTimeFormatter;

@Route(value = "games/leaderboard", layout = MainLayout.class)
@PageTitle("Name Game Leaderboard")
@AnonymousAllowed
public class LeaderboardView extends VerticalLayout implements HasUrlParameter<Long> {

    private final GetLeaderboardUseCase getLeaderboardUseCase;
    private Long eventId;
    private final Grid<LeaderboardEntry> leaderboardGrid = new Grid<>(LeaderboardEntry.class, false);
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM d, HH:mm");
    
    public LeaderboardView(GetLeaderboardUseCase getLeaderboardUseCase) {
        this.getLeaderboardUseCase = getLeaderboardUseCase;
        
        setSpacing(true);
        setPadding(true);
        setSizeFull();
    }
    
    @Override
    public void setParameter(BeforeEvent event, Long eventId) {
        this.eventId = eventId;
        initializeView();
    }
    
    private void initializeView() {
        removeAll();
        
        // Header with back button
        HorizontalLayout header = createHeader();
        add(header);
        
        // Title
        H1 title = new H1("Name Game Leaderboard");
        title.addClassName(LumoUtility.Margin.Top.NONE);
        add(title);
        
        // Tabs for different views
        Tabs tabs = new Tabs();
        Tab allTimeTab = new Tab("All Time");
        Tab weeklyTab = new Tab("This Week");
        Tab dailyTab = new Tab("Today");
        tabs.add(allTimeTab, weeklyTab, dailyTab);
        
        tabs.addSelectedChangeListener(event -> {
            if (event.getSelectedTab() == allTimeTab) {
                loadLeaderboard(GetLeaderboardUseCase.TimeFrame.ALL_TIME);
            } else if (event.getSelectedTab() == weeklyTab) {
                loadLeaderboard(GetLeaderboardUseCase.TimeFrame.WEEKLY);
            } else {
                loadLeaderboard(GetLeaderboardUseCase.TimeFrame.DAILY);
            }
        });
        
        add(tabs);
        
        // Leaderboard grid
        setupLeaderboardGrid();
        add(leaderboardGrid);
        
        // Load initial data
        loadLeaderboard(GetLeaderboardUseCase.TimeFrame.ALL_TIME);
    }
    
    private HorizontalLayout createHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setAlignItems(Alignment.CENTER);
        
        Button backButton = new Button("Back to Event", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        backButton.addClickListener(e -> UI.getCurrent().navigate("event/" + eventId));
        
        Button playButton = new Button("Play Game", new Icon(VaadinIcon.PLAY));
        playButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        playButton.addClickListener(e -> UI.getCurrent().navigate(NameLearningGameView.class, eventId));
        
        header.add(backButton, playButton);
        return header;
    }
    
    private void setupLeaderboardGrid() {
        leaderboardGrid.setHeight("500px");
        leaderboardGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        
        // Rank column with special styling for top 3
        leaderboardGrid.addColumn(new ComponentRenderer<>(entry -> {
            Div rankDiv = new Div();
            rankDiv.setText(String.valueOf(entry.rank()));
            
            if (entry.rank() == 1) {
                rankDiv.add(new Span(" 🥇"));
                rankDiv.addClassName(LumoUtility.TextColor.WARNING);
                rankDiv.addClassName(LumoUtility.FontWeight.BOLD);
                rankDiv.addClassName(LumoUtility.FontSize.LARGE);
            } else if (entry.rank() == 2) {
                rankDiv.add(new Span(" 🥈"));
                rankDiv.addClassName(LumoUtility.TextColor.SECONDARY);
                rankDiv.addClassName(LumoUtility.FontWeight.BOLD);
            } else if (entry.rank() == 3) {
                rankDiv.add(new Span(" 🥉"));
                rankDiv.addClassName(LumoUtility.TextColor.TERTIARY);
                rankDiv.addClassName(LumoUtility.FontWeight.BOLD);
            }
            
            return rankDiv;
        })).setHeader("Rank").setWidth("100px").setFlexGrow(0);
        
        // Player column with avatar
        leaderboardGrid.addColumn(new ComponentRenderer<>(entry -> {
            HorizontalLayout playerLayout = new HorizontalLayout();
            playerLayout.setAlignItems(Alignment.CENTER);
            
            Avatar avatar = new Avatar(entry.userName());
            avatar.setColorIndex((entry.userId().hashCode() % 7) + 1);
            
            Span name = new Span(entry.userName());
            if (entry.isCurrentUser()) {
                name.addClassName(LumoUtility.FontWeight.BOLD);
                name.addClassName(LumoUtility.TextColor.PRIMARY);
            }
            
            playerLayout.add(avatar, name);
            return playerLayout;
        })).setHeader("Player").setFlexGrow(2);
        
        // Score column
        leaderboardGrid.addColumn(entry -> entry.totalPoints() + " pts")
            .setHeader("Total Points")
            .setTextAlign(ColumnTextAlign.END)
            .setWidth("120px")
            .setFlexGrow(0);
        
        // Games played
        leaderboardGrid.addColumn(LeaderboardEntry::gamesPlayed)
            .setHeader("Games")
            .setTextAlign(ColumnTextAlign.CENTER)
            .setWidth("80px")
            .setFlexGrow(0);
        
        // Perfect games with trophy icon
        leaderboardGrid.addColumn(new ComponentRenderer<>(entry -> {
            if (entry.perfectGames() > 0) {
                HorizontalLayout layout = new HorizontalLayout();
                layout.setJustifyContentMode(JustifyContentMode.CENTER);
                layout.add(new Icon(VaadinIcon.TROPHY), new Span(String.valueOf(entry.perfectGames())));
                return layout;
            }
            return new Span("0");
        })).setHeader("Perfect")
            .setTextAlign(ColumnTextAlign.CENTER)
            .setWidth("100px")
            .setFlexGrow(0);
        
        // Highest streak
        leaderboardGrid.addColumn(entry -> "🔥 " + entry.highestStreak())
            .setHeader("Best Streak")
            .setTextAlign(ColumnTextAlign.CENTER)
            .setWidth("120px")
            .setFlexGrow(0);
        
        // Last played
        leaderboardGrid.addColumn(entry -> dateFormatter.format(entry.lastPlayed()))
            .setHeader("Last Played")
            .setTextAlign(ColumnTextAlign.END)
            .setWidth("150px")
            .setFlexGrow(0);
    }
    
    private void loadLeaderboard(GetLeaderboardUseCase.TimeFrame timeFrame) {
        var result = getLeaderboardUseCase.execute(
            new GetLeaderboardUseCase.Input(eventId, timeFrame, 50)
        );
        
        if (result.success()) {
            leaderboardGrid.setItems(result.entries());
            
            // Show message if no entries
            if (result.entries().isEmpty()) {
                Notification.show("No players yet. Be the first to play!", 
                    3000, Notification.Position.MIDDLE);
            }
        } else {
            Notification.show("Failed to load leaderboard: " + result.errorMessage(), 
                5000, Notification.Position.MIDDLE);
        }
    }
}