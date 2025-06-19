package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.ConfettiComponent;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.PrivacyToggle;
import com.dominikdorn.javavienna.portal.adapter.in.views.util.PrivacyUtil;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord.RsvpStatus;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord.AttendanceStatus;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.RaffleRecord;
import com.dominikdorn.javavienna.portal.port.in.ParticipantApplicationService;
import com.dominikdorn.javavienna.portal.port.in.RaffleApplicationService;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.details.DetailsMainLayout;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.details.PrizesCrudSubView;
import com.dominikdorn.javavienna.portal.adapter.in.views.spinwheel.component.ReactSpinWheel;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@PageTitle("JUG Vienna General Raffle")
@Route("admin/raffle-admin/general-raffle/:raffleId([0-9]+)")
@com.vaadin.flow.server.auth.AnonymousAllowed
public class GeneralRaffleView extends Div implements BeforeEnterObserver {

    private final RaffleApplicationService raffleService;
    private final ParticipantApplicationService meetupService;
    private final ReactSpinWheel reactSpinWheel;
    private final PrivacyToggle privacyToggle;

    private Map<String, ParticipantRecord> participants = new HashMap<>();
    private Optional<RaffleRecord> currentRaffle = Optional.empty();
    private boolean privacyMode = true; // Default to privacy mode enabled

    public GeneralRaffleView(RaffleApplicationService raffleService, ParticipantApplicationService meetupService) {
        this.raffleService = raffleService;
        this.meetupService = meetupService;

        // Create privacy toggle
        this.privacyToggle = new PrivacyToggle("Hide Sensitive Data", true);
        this.privacyToggle.addPrivacyModeChangedListener(enabled -> {
            this.privacyMode = enabled;
        });

        reactSpinWheel = new ReactSpinWheel();
        reactSpinWheel.addOnFinishSpin(this::handleSpinResult);
        reactSpinWheel.setSizeFull();
        
        add(privacyToggle, reactSpinWheel);
    }

    private void handleSpinResult(String participantId) {
        var winner = participants.get(participantId);
        if (winner != null) {
            var winnerDialog = new WinnerDialog(winner, privacyMode);
            winnerDialog.open();
        }
    }

    public class WinnerDialog extends Dialog {
        private final H1 winnerTitle;
        private final ParticipantRecord winner;
        private final ComboBox<PrizeRecord> prizeSelector;
        private boolean dialogPrivacyMode;
        
        public WinnerDialog(ParticipantRecord winner, boolean privacyMode) {
            this.winner = winner;
            this.dialogPrivacyMode = privacyMode;
            
            // Create privacy toggle for the dialog
            PrivacyToggle dialogPrivacyToggle = new PrivacyToggle("Hide Sensitive Data", privacyMode);
            dialogPrivacyToggle.addPrivacyModeChangedListener(enabled -> {
                this.dialogPrivacyMode = enabled;
                updateWinnerDisplay();
            });
            
            // Create winner title that will be updated when privacy mode changes
            this.winnerTitle = new H1();
            updateWinnerDisplay();
            
            // Create prize selector
            this.prizeSelector = new ComboBox<>("Select Prize");
            List<PrizeRecord> availablePrizes = getAvailablePrizes();
            prizeSelector.setItems(availablePrizes);
            prizeSelector.setItemLabelGenerator(prize -> prize.name() + " - " + prize.description());
            prizeSelector.setWidthFull();
            prizeSelector.setPlaceholder("Choose a prize for the winner...");
            
            if (availablePrizes.isEmpty()) {
                prizeSelector.setHelperText("No prizes available. Create prizes first.");
            }
            
            VerticalLayout content = new VerticalLayout(dialogPrivacyToggle, winnerTitle, prizeSelector);

            var acceptButton = new Button("Accept Prize", e -> {
                PrizeRecord selectedPrize = prizeSelector.getValue();
                if (selectedPrize == null) {
                    Notification.show("Please select a prize first", 3000, Notification.Position.MIDDLE);
                    return;
                }
                
                try {
                    System.out.println("DEBUG: Accept Prize - Participant ID: " + winner.id());
                    System.out.println("DEBUG: Selected Prize: " + selectedPrize.name());

                    // Award the selected prize
                    PrizeRecord updatedPrize = raffleService.awardPrize(selectedPrize, winner);
                    System.out.println("DEBUG: Prize awarded successfully");

                    playConfettiAnimation();
                    close();
                    currentRaffle.ifPresent(raffle -> {
                        RouteParam routeParam = new RouteParam(DetailsMainLayout.RAFFLE_ID_PARAMETER, raffle.id());
                        UI.getCurrent().navigate(PrizesCrudSubView.class, routeParam);
                    });
                } catch (Exception ex) {
                    System.err.println("ERROR when accepting prize: " + ex.getMessage());
                    ex.printStackTrace();
                    Notification.show("Error awarding prize: " + ex.getMessage(),
                                    5000, Notification.Position.MIDDLE);
                }
            });
            acceptButton.addThemeVariants(
                    ButtonVariant.LUMO_PRIMARY,
                    ButtonVariant.LUMO_SUCCESS,
                    ButtonVariant.LUMO_LARGE);

            var declineButton = new Button("Decline Prize", e -> {
                try {
                    System.out.println("DEBUG: Decline Prize - Participant ID: " + winner.id());
                    ParticipantRecord updated = meetupService.markParticipantAttendedAndEnteredRaffle(winner.id());
                    System.out.println("DEBUG: Participant marked as attended");
                    close();
                } catch (Exception ex) {
                    System.err.println("ERROR when declining prize: " + ex.getMessage());
                    ex.printStackTrace();
                    Notification.show("Error updating participant: " + ex.getMessage(),
                                    5000, Notification.Position.MIDDLE);
                }
            });
            declineButton.addThemeVariants(
                    ButtonVariant.LUMO_ERROR,
                    ButtonVariant.LUMO_PRIMARY,
                    ButtonVariant.LUMO_LARGE);

            var noShowButton = new Button("No show", e -> {
                try {
                    System.out.println("DEBUG: No Show - Participant ID: " + winner.id());
                    ParticipantRecord updated = meetupService.markParticipantNoShowAndEnteredRaffle(winner.id());
                    System.out.println("DEBUG: Participant marked as no-show");
                    close();
                } catch (Exception ex) {
                    System.err.println("ERROR when marking no-show: " + ex.getMessage());
                    ex.printStackTrace();
                    Notification.show("Error updating participant: " + ex.getMessage(),
                                    5000, Notification.Position.MIDDLE);
                }
            });
            noShowButton.addThemeVariants(
                ButtonVariant.LUMO_WARNING,
                ButtonVariant.LUMO_LARGE
            );

            var doesntMeetRequirementsButton = new Button("Doesn't meet requirements", e -> {
                try {
                    System.out.println("DEBUG: Doesn't meet requirements - Participant ID: " + winner.id());
                    ParticipantRecord updated = meetupService.markParticipantAttendedAndEnteredRaffle(winner.id());
                    System.out.println("DEBUG: Participant marked as attended (doesn't meet requirements)");
                    close();
                } catch (Exception ex) {
                    System.err.println("ERROR when marking doesn't meet requirements: " + ex.getMessage());
                    ex.printStackTrace();
                    Notification.show("Error updating participant: " + ex.getMessage(),
                                    5000, Notification.Position.MIDDLE);
                }
            });
            doesntMeetRequirementsButton.addThemeVariants(
                ButtonVariant.LUMO_WARNING,
                ButtonVariant.LUMO_LARGE
            );

            content.add(new HorizontalLayout(declineButton, acceptButton, noShowButton, doesntMeetRequirementsButton));
            add(content);
            setModal(true);
            setCloseOnEsc(true);
            setCloseOnOutsideClick(true);
        }
        
        private List<PrizeRecord> getAvailablePrizes() {
            return currentRaffle.map(raffle -> 
                raffleService.getPrizesForRaffle(raffle).stream()
                    .filter(prize -> prize.winner() == null) // Only unawarded prizes
                    .collect(Collectors.toList())
            ).orElse(List.of());
        }
        
        private void updateWinnerDisplay() {
            String rawName = winner.member() != null ? winner.member().name() : "Unknown";
            String rawMemberId = winner.member() != null ? winner.member().meetupId() : "Unknown";
            
            String memberName = PrivacyUtil.applyNamePrivacy(rawName, dialogPrivacyMode);
            String memberId = PrivacyUtil.applyMeetupIdPrivacy(rawMemberId, dialogPrivacyMode);
            
            winnerTitle.setText("Winner: " + memberName + " (" + memberId + ")");
        }
    }

    private void playConfettiAnimation() {
        var confettiComponent = new ConfettiComponent("/static/confetti.lottie", true, false, null, null);
        UI.getCurrent().add(confettiComponent);
        confettiComponent.makeFullOverlay();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Get the raffle ID from the URL parameter
        Optional<String> raffleIdParam = event.getRouteParameters().get("raffleId");

        if (raffleIdParam.isEmpty()) {
            Notification.show("No raffle selected", 3000, Notification.Position.MIDDLE);
            event.forwardTo("admin/raffle-admin");
            return;
        }

        try {
            Long raffleId = Long.parseLong(raffleIdParam.get());

            // Get the raffle from the database
            Optional<RaffleRecord> optionalRaffle = raffleService.getRaffleById(raffleId);
            if (optionalRaffle.isEmpty()) {
                Notification.show("Raffle not found: " + raffleId, 3000, Notification.Position.MIDDLE);
                event.forwardTo("admin/raffle-admin");
                return;
            }

            this.currentRaffle = optionalRaffle;

            // Load raffle participants from the database
            optionalRaffle.ifPresent(raffle -> {
                if (raffle.event() != null) {
                    System.out.println("DEBUG: Raffle has event: " + raffle.event().id() + " / " + raffle.event().meetupId());

                    // Get all participants for the event
                    List<ParticipantRecord> allParticipants = meetupService.getParticipantsForEvent(raffle.event());
                    System.out.println("DEBUG: Total participants for event: " + allParticipants.size());

                    // Clear previous participants
                    this.participants.clear();

                    // Add all participants to the map
                    for (ParticipantRecord participant : allParticipants) {
                        if (participant.member() != null && participant.member().meetupId() != null) {
                            this.participants.put(participant.member().meetupId(), participant);
                        }
                    }

                    // Filter participants for the raffle - only eligible ones
                    List<String> eligibleMemberIds = allParticipants.stream()
                        .filter(p -> p.member() != null)
                        .filter(p -> p.rsvpStatus() == RsvpStatus.YES) // Only YES RSVPs
                        .filter(p -> !p.isOrganizer()) // Exclude organizers
                        .filter(p -> !p.hasEnteredRaffle()) // Exclude those who already participated
                        .filter(p -> p.attendanceStatus() != AttendanceStatus.NO_SHOW) // Exclude no-shows
                        .filter(p -> p.wonPrize() == null) // Exclude those who already won a prize
                        .map(p -> p.member().meetupId())
                        .collect(Collectors.toList());

                    System.out.println("DEBUG: Setting spin wheel with " + eligibleMemberIds.size() + " eligible participants");

                    // Set the wheel with our eligible participants
                    reactSpinWheel.setItems(eligibleMemberIds);
                } else {
                    System.out.println("DEBUG: Raffle has no event associated with it: " + raffle.id());
                }
            });

        } catch (NumberFormatException e) {
            Notification.show("Invalid raffle ID: " + raffleIdParam.get(), 3000, Notification.Position.MIDDLE);
            event.forwardTo("admin/raffle-admin");
        }
    }
}