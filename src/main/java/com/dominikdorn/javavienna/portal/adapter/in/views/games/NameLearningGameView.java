package com.dominikdorn.javavienna.portal.adapter.in.views.games;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.security.util.UserUtil;
import com.dominikdorn.javavienna.portal.usecase.event.GetEventParticipantsWithAvatarsUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.GetEventParticipantsWithAvatarsUseCase.ParticipantAvatar;
import com.dominikdorn.javavienna.portal.usecase.games.SaveGameScoreUseCase;
import com.dominikdorn.javavienna.portal.usecase.games.GetLeaderboardUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.*;
import java.util.stream.Collectors;

@Route(value = "games/name-learning", layout = MainLayout.class)
@PageTitle("Learn Participant Names")
@AnonymousAllowed
public class NameLearningGameView extends VerticalLayout implements HasUrlParameter<Long> {

    private final GetEventParticipantsWithAvatarsUseCase getParticipantsUseCase;
    private final SaveGameScoreUseCase saveScoreUseCase;
    private final GetLeaderboardUseCase getLeaderboardUseCase;
    
    // Game state
    private Long eventId;
    private List<ParticipantAvatar> allParticipants;
    private List<ParticipantAvatar> participantsWithPhotos;
    private int currentStage = 0;
    private int currentQuestion = 0;
    private int correctAnswers = 0;
    private int currentStreak = 0;
    private int highestStreak = 0;
    private int totalPoints = 0;
    
    // Game configuration
    private static final int QUESTIONS_PER_STAGE = 5;
    private static final int POINTS_STAGE_1 = 10; // Learn stage
    private static final int POINTS_STAGE_2 = 20; // Match avatar to name
    private static final int POINTS_STAGE_3 = 30; // Match name to avatar
    private static final int STREAK_BONUS = 5; // Bonus points per correct answer in streak
    private static final int PERFECT_STAGE_BONUS = 50; // Bonus for perfect stage
    
    // UI Components
    private final VerticalLayout gameContainer = new VerticalLayout();
    private final HorizontalLayout statsBar = new HorizontalLayout();
    private final ProgressBar progressBar = new ProgressBar();
    private final Span pointsLabel = new Span("Points: 0");
    private final Span streakLabel = new Span("Streak: 0");
    
    public NameLearningGameView(GetEventParticipantsWithAvatarsUseCase getParticipantsUseCase,
                                SaveGameScoreUseCase saveScoreUseCase,
                                GetLeaderboardUseCase getLeaderboardUseCase) {
        this.getParticipantsUseCase = getParticipantsUseCase;
        this.saveScoreUseCase = saveScoreUseCase;
        this.getLeaderboardUseCase = getLeaderboardUseCase;
        
        setSpacing(true);
        setPadding(true);
        setSizeFull();
        setDefaultHorizontalComponentAlignment(FlexComponent.Alignment.CENTER);
    }
    
    @Override
    public void setParameter(BeforeEvent event, Long eventId) {
        this.eventId = eventId;
        loadParticipants();
    }
    
    private void loadParticipants() {
        var result = getParticipantsUseCase.execute(
            new GetEventParticipantsWithAvatarsUseCase.Input(eventId, false)
        );
        
        if (!result.success()) {
            showError("Failed to load participants: " + result.errorMessage());
            return;
        }
        
        this.allParticipants = result.participants();
        this.participantsWithPhotos = allParticipants.stream()
            .filter(p -> p.photoUrl() != null && !p.photoUrl().isEmpty())
            .collect(Collectors.toList());
        
        if (participantsWithPhotos.size() < 4) {
            showNotEnoughParticipants();
            return;
        }
        
        initializeGame();
    }
    
    private void initializeGame() {
        removeAll();
        
        // Title and description
        H1 title = new H1("Learn Participant Names");
        Paragraph description = new Paragraph(
            "Get to know other participants before the event! " +
            "Learn their names and faces so you can connect at the meetup."
        );
        
        // Game stats bar
        setupStatsBar();
        
        // Start game button
        Button startButton = new Button("Start Game", e -> startGame());
        startButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        
        // Instructions
        VerticalLayout instructions = createInstructions();
        
        // Leaderboard preview
        VerticalLayout leaderboard = createLeaderboardPreview();
        
        add(title, description, instructions, startButton, leaderboard);
    }
    
    private void setupStatsBar() {
        statsBar.setWidthFull();
        statsBar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        statsBar.setAlignItems(FlexComponent.Alignment.CENTER);
        statsBar.addClassName(LumoUtility.Padding.MEDIUM);
        statsBar.addClassName(LumoUtility.Background.CONTRAST_5);
        statsBar.addClassName(LumoUtility.BorderRadius.MEDIUM);
        
        progressBar.setMin(0);
        progressBar.setMax(QUESTIONS_PER_STAGE * 3); // 3 stages
        progressBar.setValue(0);
        progressBar.setWidth("200px");
        
        pointsLabel.addClassName(LumoUtility.FontWeight.BOLD);
        streakLabel.addClassName(LumoUtility.FontWeight.BOLD);
        
        HorizontalLayout leftStats = new HorizontalLayout(progressBar, pointsLabel, streakLabel);
        leftStats.setAlignItems(FlexComponent.Alignment.CENTER);
        leftStats.setSpacing(true);
        
        Button quitButton = new Button("Quit Game", e -> quitGame());
        quitButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        
        statsBar.add(leftStats, quitButton);
    }
    
    private VerticalLayout createInstructions() {
        VerticalLayout instructions = new VerticalLayout();
        instructions.addClassName(LumoUtility.Background.CONTRAST_5);
        instructions.addClassName(LumoUtility.Padding.LARGE);
        instructions.addClassName(LumoUtility.BorderRadius.MEDIUM);
        instructions.setMaxWidth("600px");
        
        H3 howToPlay = new H3("How to Play");
        
        Div stage1 = createStageDescription("Stage 1: Learn", 
            "You'll see participants' photos and names. Try to remember them!", 
            POINTS_STAGE_1 + " points each");
            
        Div stage2 = createStageDescription("Stage 2: Match Photo", 
            "Given a name, select the correct photo from 3 options", 
            POINTS_STAGE_2 + " points each");
            
        Div stage3 = createStageDescription("Stage 3: Match Name", 
            "Given a photo, select the correct name from 3 options", 
            POINTS_STAGE_3 + " points each");
        
        Div bonuses = new Div();
        bonuses.add(new Span("🔥 Streak Bonus: +" + STREAK_BONUS + " points per correct answer in a row"));
        bonuses.add(new Hr());
        bonuses.add(new Span("⭐ Perfect Stage: +" + PERFECT_STAGE_BONUS + " points for getting all questions right in a stage"));
        
        instructions.add(howToPlay, stage1, stage2, stage3, bonuses);
        return instructions;
    }
    
    private Div createStageDescription(String title, String description, String points) {
        Div container = new Div();
        container.addClassName(LumoUtility.Margin.Bottom.MEDIUM);
        
        Span titleSpan = new Span(title);
        titleSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        
        Span pointsSpan = new Span(" (" + points + ")");
        pointsSpan.addClassName(LumoUtility.TextColor.SUCCESS);
        
        Hr br = new Hr();
        br.getStyle().set("margin", "0.5rem 0");
        container.add(titleSpan, pointsSpan, br, new Span(description));
        return container;
    }
    
    private VerticalLayout createLeaderboardPreview() {
        VerticalLayout container = new VerticalLayout();
        container.setAlignItems(FlexComponent.Alignment.CENTER);
        container.addClassName(LumoUtility.Margin.Top.LARGE);
        
        H3 title = new H3("Top Players");
        Button viewFullButton = new Button("View Full Leaderboard", 
            e -> UI.getCurrent().navigate(LeaderboardView.class, eventId));
        viewFullButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        // TODO: Load and display top 3 players
        
        container.add(title, viewFullButton);
        return container;
    }
    
    private void startGame() {
        currentStage = 0;
        currentQuestion = 0;
        correctAnswers = 0;
        currentStreak = 0;
        highestStreak = 0;
        totalPoints = 0;
        
        updateStats();
        showNextQuestion();
    }
    
    private void showNextQuestion() {
        removeAll();
        add(statsBar, gameContainer);
        
        gameContainer.removeAll();
        gameContainer.setAlignItems(FlexComponent.Alignment.CENTER);
        
        if (currentStage == 0) {
            showLearnStage();
        } else if (currentStage == 1) {
            showMatchAvatarStage();
        } else if (currentStage == 2) {
            showMatchNameStage();
        } else {
            endGame();
        }
    }
    
    private void showLearnStage() {
        H2 stageTitle = new H2("Stage 1: Learn the Names");
        gameContainer.add(stageTitle);
        
        // Get a random participant
        ParticipantAvatar participant = getRandomParticipant();
        
        // Create large avatar
        Image avatar = new Image(participant.photoUrl(), participant.name());
        avatar.setWidth("200px");
        avatar.setHeight("200px");
        avatar.getStyle().set("border-radius", "50%");
        avatar.getStyle().set("object-fit", "cover");
        
        H3 name = new H3(participant.name());
        name.addClassName(LumoUtility.Margin.Top.MEDIUM);
        
        Button nextButton = new Button("Next", e -> {
            totalPoints += POINTS_STAGE_1;
            correctAnswers++;
            currentStreak++;
            updateStreak();
            progressToNext();
        });
        nextButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        
        gameContainer.add(avatar, name, nextButton);
    }
    
    private void showMatchAvatarStage() {
        H2 stageTitle = new H2("Stage 2: Match the Photo");
        gameContainer.add(stageTitle);
        
        // Get correct answer and wrong options
        ParticipantAvatar correct = getRandomParticipant();
        List<ParticipantAvatar> options = getWrongOptions(correct, 2);
        options.add(correct);
        Collections.shuffle(options);
        
        H3 question = new H3("Who is " + correct.name() + "?");
        gameContainer.add(question);
        
        HorizontalLayout avatarOptions = new HorizontalLayout();
        avatarOptions.setSpacing(true);
        
        for (ParticipantAvatar option : options) {
            VerticalLayout optionContainer = new VerticalLayout();
            optionContainer.setAlignItems(FlexComponent.Alignment.CENTER);
            optionContainer.addClassName(LumoUtility.Padding.MEDIUM);
            optionContainer.addClassName(LumoUtility.Background.CONTRAST_5);
            optionContainer.addClassName(LumoUtility.BorderRadius.MEDIUM);
            optionContainer.getStyle().set("cursor", "pointer");
            
            Image avatar = new Image(option.photoUrl(), "Participant");
            avatar.setWidth("150px");
            avatar.setHeight("150px");
            avatar.getStyle().set("border-radius", "50%");
            avatar.getStyle().set("object-fit", "cover");
            
            optionContainer.add(avatar);
            optionContainer.addClickListener(e -> checkAnswer(option.equals(correct), POINTS_STAGE_2));
            
            avatarOptions.add(optionContainer);
        }
        
        gameContainer.add(avatarOptions);
    }
    
    private void showMatchNameStage() {
        H2 stageTitle = new H2("Stage 3: Match the Name");
        gameContainer.add(stageTitle);
        
        // Get correct answer and wrong options
        ParticipantAvatar correct = getRandomParticipant();
        List<ParticipantAvatar> options = getWrongOptions(correct, 2);
        options.add(correct);
        Collections.shuffle(options);
        
        // Show the avatar
        Image avatar = new Image(correct.photoUrl(), "Who is this?");
        avatar.setWidth("200px");
        avatar.setHeight("200px");
        avatar.getStyle().set("border-radius", "50%");
        avatar.getStyle().set("object-fit", "cover");
        
        gameContainer.add(avatar);
        
        H3 question = new H3("Who is this participant?");
        gameContainer.add(question);
        
        // Name options
        for (ParticipantAvatar option : options) {
            Button nameButton = new Button(option.name(), 
                e -> checkAnswer(option.equals(correct), POINTS_STAGE_3));
            nameButton.addThemeVariants(ButtonVariant.LUMO_LARGE);
            nameButton.setWidthFull();
            nameButton.setMaxWidth("300px");
            gameContainer.add(nameButton);
        }
    }
    
    private void checkAnswer(boolean correct, int basePoints) {
        if (correct) {
            correctAnswers++;
            currentStreak++;
            updateStreak();
            
            int points = basePoints + (currentStreak > 1 ? STREAK_BONUS * (currentStreak - 1) : 0);
            totalPoints += points;
            
            Notification success = Notification.show("Correct! +" + points + " points", 
                2000, Notification.Position.TOP_CENTER);
            success.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } else {
            currentStreak = 0;
            Notification error = Notification.show("Wrong answer!", 
                2000, Notification.Position.TOP_CENTER);
            error.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
        
        updateStats();
        progressToNext();
    }
    
    private void progressToNext() {
        currentQuestion++;
        progressBar.setValue(currentStage * QUESTIONS_PER_STAGE + currentQuestion);
        
        if (currentQuestion >= QUESTIONS_PER_STAGE) {
            // Check for perfect stage bonus
            if (currentStage > 0 && isCurrentStagePerfect()) {
                totalPoints += PERFECT_STAGE_BONUS;
                Notification bonus = Notification.show("Perfect Stage! +" + PERFECT_STAGE_BONUS + " bonus points!", 
                    3000, Notification.Position.TOP_CENTER);
                bonus.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            }
            
            currentStage++;
            currentQuestion = 0;
        }
        
        updateStats();
        
        // Small delay before next question
        UI.getCurrent().getPage().executeJs(
            "setTimeout(() => $0.$server.showNextQuestion(), 1500)",
            getElement()
        );
    }
    
    private boolean isCurrentStagePerfect() {
        int stageStart = (currentStage - 1) * QUESTIONS_PER_STAGE;
        int stageEnd = currentStage * QUESTIONS_PER_STAGE;
        // This is simplified - in real implementation, track correct answers per stage
        return true; // Placeholder
    }
    
    private void updateStats() {
        pointsLabel.setText("Points: " + totalPoints);
        streakLabel.setText("Streak: " + currentStreak);
        
        if (currentStreak > 2) {
            streakLabel.addClassName(LumoUtility.TextColor.SUCCESS);
        } else {
            streakLabel.removeClassName(LumoUtility.TextColor.SUCCESS);
        }
    }
    
    private void updateStreak() {
        if (currentStreak > highestStreak) {
            highestStreak = currentStreak;
        }
    }
    
    private ParticipantAvatar getRandomParticipant() {
        return participantsWithPhotos.get(new Random().nextInt(participantsWithPhotos.size()));
    }
    
    private List<ParticipantAvatar> getWrongOptions(ParticipantAvatar correct, int count) {
        List<ParticipantAvatar> options = new ArrayList<>();
        List<ParticipantAvatar> available = participantsWithPhotos.stream()
            .filter(p -> !p.equals(correct) && !p.name().equals(correct.name()))
            .collect(Collectors.toList());
        
        Collections.shuffle(available);
        return available.stream().limit(count).collect(Collectors.toList());
    }
    
    private void endGame() {
        if (UserUtil.getCurrentUser().isPresent()) {
            saveGameScore();
        }
        
        showGameResults();
    }
    
    private void saveGameScore() {
        // TODO: Implement save game score
    }
    
    private void showGameResults() {
        removeAll();
        
        H1 title = new H1("Game Complete!");
        title.addClassName(LumoUtility.TextColor.SUCCESS);
        
        H2 score = new H2("Final Score: " + totalPoints + " points");
        
        Div stats = new Div();
        stats.add(new Paragraph("Correct Answers: " + correctAnswers + " / " + (QUESTIONS_PER_STAGE * 3)));
        stats.add(new Paragraph("Highest Streak: " + highestStreak));
        
        Button playAgain = new Button("Play Again", e -> startGame());
        playAgain.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        
        Button viewLeaderboard = new Button("View Leaderboard", 
            e -> UI.getCurrent().navigate(LeaderboardView.class, eventId));
        
        Button backToEvent = new Button("Back to Event", 
            e -> UI.getCurrent().navigate("event/" + eventId));
        
        HorizontalLayout buttons = new HorizontalLayout(playAgain, viewLeaderboard, backToEvent);
        
        add(title, score, stats, buttons);
    }
    
    private void quitGame() {
        UI.getCurrent().navigate("event/" + eventId);
    }
    
    private void showError(String message) {
        removeAll();
        add(new H2("Error"), new Paragraph(message));
        add(new Button("Back to Events", e -> UI.getCurrent().navigate("events")));
    }
    
    private void showNotEnoughParticipants() {
        removeAll();
        H2 message = new H2("Not Enough Participants");
        Paragraph explanation = new Paragraph(
            "This game requires at least 4 participants with profile photos. " +
            "Please check back closer to the event date."
        );
        Button backButton = new Button("Back to Event", 
            e -> UI.getCurrent().navigate("event/" + eventId));
        
        add(message, explanation, backButton);
    }
}