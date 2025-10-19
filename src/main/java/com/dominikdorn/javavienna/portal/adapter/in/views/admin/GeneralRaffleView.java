package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.ConfettiComponent;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.PrivacyToggle;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.adapter.in.views.util.PrivacyUtil;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.adapter.in.views.spinwheel.component.ReactSpinWheel;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.raffle.GetRaffleDataUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.raffle.AwardPrizeToParticipantUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.raffle.UpdateParticipantRaffleStatusUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.raffle.dto.RaffleDataViewData;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.raffle.dto.RaffleDataViewData.ParticipantData;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.raffle.dto.RaffleDataViewData.PrizeData;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.UI;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.button.Button;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.button.ButtonVariant;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.dialog.Dialog;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.grid.Grid;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.grid.GridVariant;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.Div;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.H1;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.H2;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.Span;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.notification.Notification;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.RouterLink;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.PageTitle;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.Route;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;

import java.util.List;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.Map;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import java.util.Optional;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;

@PageTitle("General Raffle - JUG Vienna")
@Route("admin/raffle-admin/general/:eventId([0-9]+)")
@RolesAllowed(Roles.ADMIN)
public class GeneralRaffleView extends Div implements BeforeEnterObserver {

    private final GetRaffleDataUseCase getRaffleDataUseCase;
    private final AwardPrizeToParticipantUseCase awardPrizeUseCase;
    private final UpdateParticipantRaffleStatusUseCase updateParticipantStatusUseCase;
    private final ReactSpinWheel reactSpinWheel;
    private final PrivacyToggle privacyToggle;

    private Map<String, ParticipantData> participants;
    private Long eventId;
    private String eventTitle;
    private List<PrizeData> availablePrizes;
    private VerticalLayout mainLayout;
    private boolean privacyMode = true; // Default to privacy mode enabled

    public GeneralRaffleView(GetRaffleDataUseCase getRaffleDataUseCase,
                           AwardPrizeToParticipantUseCase awardPrizeUseCase,
                           UpdateParticipantRaffleStatusUseCase updateParticipantStatusUseCase) {
        this.getRaffleDataUseCase = getRaffleDataUseCase;
        this.awardPrizeUseCase = awardPrizeUseCase;
        this.updateParticipantStatusUseCase = updateParticipantStatusUseCase;

        // Create privacy toggle
        this.privacyToggle = new PrivacyToggle("Hide Sensitive Data", true);
        this.privacyToggle.addPrivacyModeChangedListener(enabled -> {
            this.privacyMode = enabled;
        });

        reactSpinWheel = new ReactSpinWheel();
        reactSpinWheel.addOnFinishSpin(this::handleSpinResult);
        reactSpinWheel.setSizeFull();
        
        // Create main layout
        mainLayout = new VerticalLayout();
        mainLayout.setSizeFull();
        mainLayout.setPadding(false);
        mainLayout.setSpacing(false);
        
        setSizeFull();
    }

    private void handleSpinResult(String participantId) {
        var winner = participants.get(participantId);
        if (winner != null) {
            var prizeSelectionDialog = new PrizeSelectionDialog(winner, availablePrizes, privacyMode);
            prizeSelectionDialog.open();
        }
    }

    public class PrizeSelectionDialog extends Dialog {
        private final H1 winnerTitle;
        private final ParticipantData winner;
        private final List<PrizeData> prizes;
        private boolean dialogPrivacyMode;
        private Grid<PrizeData> prizeGrid;
        
        public PrizeSelectionDialog(ParticipantData winner, List<PrizeData> prizes, boolean privacyMode) {
            this.winner = winner;
            this.prizes = prizes;
            this.dialogPrivacyMode = privacyMode;
            
            setWidth("800px");
            setHeight("600px");
            
            VerticalLayout content = new VerticalLayout();
            content.setSizeFull();
            
            // Create privacy toggle for the dialog
            PrivacyToggle dialogPrivacyToggle = new PrivacyToggle("Hide Sensitive Data", privacyMode);
            dialogPrivacyToggle.addPrivacyModeChangedListener(enabled -> {
                this.dialogPrivacyMode = enabled;
                updateWinnerDisplay();
            });
            
            // Create winner title that will be updated when privacy mode changes
            this.winnerTitle = new H1();
            updateWinnerDisplay();
            
            H2 instruction = new H2("Please select a prize:");
            
            // Create prize grid
            prizeGrid = new Grid<>(PrizeData.class);
            prizeGrid.removeAllColumns();
            prizeGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
            prizeGrid.setSelectionMode(Grid.SelectionMode.SINGLE);
            
            prizeGrid.addColumn(PrizeData::name)
                .setHeader("Prize Name")
                .setAutoWidth(true);
                
            prizeGrid.addColumn(prize -> {
                if (prize.description() != null && prize.description().length() > 60) {
                    return prize.description().substring(0, 60) + "...";
                }
                return prize.description() != null ? prize.description() : "";
            })
                .setHeader("Description")
                .setAutoWidth(true);
                
            prizeGrid.addColumn(prize -> prize.voucherCode() != null ? "Has voucher" : "No voucher")
                .setHeader("Voucher")
                .setAutoWidth(true);
            
            prizeGrid.setItems(prizes);
            prizeGrid.setHeightFull();
            
            content.add(dialogPrivacyToggle, winnerTitle, instruction, prizeGrid);
            add(content);

            // Action buttons
            HorizontalLayout buttonLayout = new HorizontalLayout();
            
            var declineButton = new Button("Decline All Prizes", e -> {
                handleDecline();
            });
            declineButton.addThemeVariants(
                    ButtonVariant.LUMO_ERROR,
                    ButtonVariant.LUMO_LARGE);

            var acceptButton = new Button("Accept Selected Prize", e -> {
                PrizeData selectedPrize = prizeGrid.asSingleSelect().getValue();
                if (selectedPrize != null) {
                    handleAcceptPrize(selectedPrize);
                } else {
                    Notification.show("Please select a prize first", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
                }
            });
            acceptButton.addThemeVariants(
                    ButtonVariant.LUMO_PRIMARY,
                    ButtonVariant.LUMO_SUCCESS,
                    ButtonVariant.LUMO_LARGE);

            var noShowButton = new Button("No Show", e -> {
                handleNoShow();
            });
            noShowButton.addThemeVariants(
                ButtonVariant.LUMO_WARNING,
                ButtonVariant.LUMO_LARGE
            );

            var doesntMeetRequirementsButton = new Button("Doesn't Meet Requirements", e -> {
                handleDoesntMeetRequirements();
            });
            doesntMeetRequirementsButton.addThemeVariants(
                ButtonVariant.LUMO_WARNING,
                ButtonVariant.LUMO_LARGE
            );
            
            buttonLayout.add(declineButton, acceptButton, noShowButton, doesntMeetRequirementsButton);
            getFooter().add(buttonLayout);
            
            setModal(true);
            setCloseOnEsc(false);
            setCloseOnOutsideClick(false);
        }
        
        private void updateWinnerDisplay() {
            String rawName = winner.name();
            String rawMemberId = winner.meetupId();
            
            String memberName = PrivacyUtil.applyNamePrivacy(rawName, dialogPrivacyMode);
            String memberId = PrivacyUtil.applyMeetupIdPrivacy(rawMemberId, dialogPrivacyMode);
            
            winnerTitle.setText("Winner: " + memberName + " (" + memberId + ")");
        }
        
        private void handleAcceptPrize(PrizeData selectedPrize) {
            try {
                // Award the selected prize to the winner
                awardPrizeUseCase.execute(new AwardPrizeToParticipantUseCase.Input(
                    selectedPrize.id(),
                    winner.id()
                ));
                
                playConfettiAnimation();
                close();
                
                Notification.show("Prize awarded successfully!", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                
                // Navigate back to event details on the prizes tab
                UI.getCurrent().navigate("admin/events/detail/" + eventId + "/prizes");
            } catch (Exception ex) {
                Notification.show("Error awarding prize: " + ex.getMessage(),
                                5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        }
        
        private void handleDecline() {
            try {
                updateParticipantStatusUseCase.execute(new UpdateParticipantRaffleStatusUseCase.Input(
                    winner.id(),
                    UpdateParticipantRaffleStatusUseCase.RaffleAction.MARK_ATTENDED_AND_ENTERED
                ));
                close();
                
                // Restart the raffle
                loadParticipants();
            } catch (Exception ex) {
                Notification.show("Error updating participant: " + ex.getMessage(),
                                5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        }
        
        private void handleNoShow() {
            try {
                updateParticipantStatusUseCase.execute(new UpdateParticipantRaffleStatusUseCase.Input(
                    winner.id(),
                    UpdateParticipantRaffleStatusUseCase.RaffleAction.MARK_NO_SHOW
                ));
                close();
                
                // Restart the raffle
                loadParticipants();
            } catch (Exception ex) {
                Notification.show("Error updating participant: " + ex.getMessage(),
                                5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        }
        
        private void handleDoesntMeetRequirements() {
            try {
                updateParticipantStatusUseCase.execute(new UpdateParticipantRaffleStatusUseCase.Input(
                    winner.id(),
                    UpdateParticipantRaffleStatusUseCase.RaffleAction.MARK_ATTENDED_AND_ENTERED
                ));
                close();
                
                // Restart the raffle
                loadParticipants();
            } catch (Exception ex) {
                Notification.show("Error updating participant: " + ex.getMessage(),
                                5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        }
    }

    private void playConfettiAnimation() {
        var confettiComponent = new ConfettiComponent("/static/confetti.lottie", true, false, null, null);
        UI.getCurrent().add(confettiComponent);
        confettiComponent.makeFullOverlay();
    }
    
    private void setupUI() {
        removeAll();
        
        // Breadcrumb navigation
        HorizontalLayout breadcrumb = new HorizontalLayout();
        breadcrumb.addClassName("breadcrumb");
        breadcrumb.getStyle().set("padding", "var(--lumo-space-s) var(--lumo-space-m)");
        breadcrumb.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        
        Span adminText = new Span("Admin");
        adminText.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        Span separator1 = new Span("/");
        separator1.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        RouterLink eventsLink = new RouterLink("Events", EventsConsolidatedView.class);
        eventsLink.getStyle().set("text-decoration", "none");
        eventsLink.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        Span separator2 = new Span("/");
        separator2.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        RouterLink eventLink = new RouterLink(eventId.toString(), EventDetailView.class, eventId + "/prizes");
        eventLink.getStyle().set("text-decoration", "none");
        eventLink.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        Span separator3 = new Span("/");
        separator3.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        Span raffleText = new Span("Raffle");
        raffleText.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        Span separator4 = new Span("/");
        separator4.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        Span currentPage = new Span("General");
        currentPage.getStyle().set("color", "var(--lumo-secondary-text-color)");
        
        breadcrumb.add(adminText, separator1, eventsLink, separator2, eventLink, separator3, raffleText, separator4, currentPage);
        
        mainLayout.add(breadcrumb, privacyToggle, reactSpinWheel);
        add(mainLayout);
    }
    
    private void loadParticipants() {
        // Load all raffle data in one call
        RaffleDataViewData raffleData = getRaffleDataUseCase.execute(
            new GetRaffleDataUseCase.Input(eventId)
        );
        
        this.eventTitle = raffleData.eventTitle();
        this.participants = raffleData.allParticipants();
        this.availablePrizes = raffleData.availablePrizes();
        
        // Set the wheel with eligible participants
        reactSpinWheel.setItems(raffleData.eligibleParticipantIds());
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Get the event ID from the URL parameter
        Optional<String> eventIdParam = event.getRouteParameters().get("eventId");

        if (eventIdParam.isEmpty()) {
            Notification.show("No event selected for raffle", 3000, Notification.Position.MIDDLE);
            event.forwardTo(EventsConsolidatedView.class);
            return;
        }

        try {
            this.eventId = Long.parseLong(eventIdParam.get());

            // Load raffle data
            RaffleDataViewData raffleData = getRaffleDataUseCase.execute(
                new GetRaffleDataUseCase.Input(eventId)
            );
            
            this.eventTitle = raffleData.eventTitle();
            this.participants = raffleData.allParticipants();
            this.availablePrizes = raffleData.availablePrizes();
            
            if (availablePrizes.isEmpty()) {
                Notification.show("No available prizes for this event", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
                event.forwardTo("admin/events/detail/" + eventId + "/prizes");
                return;
            }
            
            // Set the wheel with eligible participants
            reactSpinWheel.setItems(raffleData.eligibleParticipantIds());
            
            // Setup UI after loading data
            setupUI();

        } catch (NumberFormatException e) {
            Notification.show("Invalid event ID: " + eventIdParam.get(), 3000, Notification.Position.MIDDLE);
            event.forwardTo(EventsConsolidatedView.class);
        }
    }
}