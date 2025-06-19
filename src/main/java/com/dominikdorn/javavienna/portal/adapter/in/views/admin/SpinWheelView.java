package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.ConfettiComponent;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.PrivacyToggle;
import com.dominikdorn.javavienna.portal.adapter.in.views.util.PrivacyUtil;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord.RsvpStatus;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord.AttendanceStatus;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.port.in.ParticipantApplicationService;
import com.dominikdorn.javavienna.portal.port.in.RaffleApplicationService;
import com.dominikdorn.javavienna.portal.adapter.in.views.spinwheel.component.ReactSpinWheel;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@PageTitle("JUG Vienna Raffle Spin Wheel")
@Route("admin/raffle-admin/spin-wheel/:prizeId([0-9]+)")
@com.vaadin.flow.server.auth.AnonymousAllowed
public class SpinWheelView extends Div implements BeforeEnterObserver {

    private final RaffleApplicationService raffleService;
    private final ParticipantApplicationService meetupService;
    private final ReactSpinWheel reactSpinWheel;
    private final PrivacyToggle privacyToggle;

    private Map<String, ParticipantRecord> participants = new HashMap<>();
    private Optional<PrizeRecord> currentPrize;
    private boolean privacyMode = true; // Default to privacy mode enabled

    public SpinWheelView(RaffleApplicationService raffleService, ParticipantApplicationService meetupService) {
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
            
            add(dialogPrivacyToggle, winnerTitle);

            var acceptButton = new Button("Accept Prize", e -> {
                try {
                    System.out.println("DEBUG: Accept Prize - Participant ID: " + winner.id());
                    System.out.println("DEBUG: Before update - Attendance status: " + winner.attendanceStatus());

                    // Note: Records are immutable so we use withX methods instead
                    // The updatedWinner won't be used here directly as the service call below will handle
                    // the actual database update with the participant ID
                    var updatedWinner = winner.withAttendanceStatus(AttendanceStatus.ATTENDED).withEnteredRaffle();

                    // Award prize - this should also save the participant
                    currentPrize.ifPresent(prize -> {
                        System.out.println("DEBUG: Awarding prize ID " + prize.id() + " to participant");
                        PrizeRecord updatedPrize = raffleService.awardPrize(prize, winner);
                        System.out.println("DEBUG: Prize updated, winner attendance status: " +
                                (updatedPrize.winner() != null ? updatedPrize.winner().attendanceStatus() : "null"));
                    });

                    System.out.println("DEBUG: After update - Attendance status: " + winner.attendanceStatus());

                    playConfettiAnimation();
                    close();
                    // Navigate back to event details on the prizes tab
                    if (currentPrize.isPresent() && currentPrize.get().raffle() != null && 
                        currentPrize.get().raffle().event() != null) {
                        Long eventId = currentPrize.get().raffle().event().id();
                        UI.getCurrent().navigate(EventDetailView.class, eventId);
                    }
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
                    System.out.println("DEBUG: Before update - Attendance status: " + winner.attendanceStatus());

                    // Records are immutable - we'll let the service call below
                    // handle the actual database update
                    ParticipantRecord updated = meetupService.markParticipantAttendedAndEnteredRaffle(winner.id());

                    System.out.println("DEBUG: After update - Attendance status: " + updated.attendanceStatus());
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
                    System.out.println("DEBUG: Before update - Attendance status: " + winner.attendanceStatus());

                    // Records are immutable - we'll let the service call below
                    // handle the actual database update
                    ParticipantRecord updated = meetupService.markParticipantNoShowAndEnteredRaffle(winner.id());

                    System.out.println("DEBUG: After update - Attendance status: " + updated.attendanceStatus());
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
                    System.out.println("DEBUG: Before update - Attendance status: " + winner.attendanceStatus());

                    // Records are immutable - we'll let the service call below
                    // handle the actual database update
                    ParticipantRecord updated = meetupService.markParticipantAttendedAndEnteredRaffle(winner.id());

                    System.out.println("DEBUG: After update - Attendance status: " + updated.attendanceStatus());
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

            add(new HorizontalLayout(declineButton, acceptButton, noShowButton, doesntMeetRequirementsButton));
            setModal(true);
            setCloseOnEsc(true);
            setCloseOnOutsideClick(true);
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
        // Get the prize ID from the URL parameter
        Optional<String> prizeIdParam = event.getRouteParameters().get("prizeId");

        if (prizeIdParam.isEmpty()) {
            // If no prize ID is provided, show an error and redirect back
            Notification.show("No prize selected for raffle", 3000, Notification.Position.MIDDLE);
            event.forwardTo("admin/raffle-admin");
            return;
        }

        try {
            Long prizeId = Long.parseLong(prizeIdParam.get());

            // Get the prize from the database
            Optional<PrizeRecord> optionalPrize = raffleService.getPrizeById(prizeId);
            if (optionalPrize.isEmpty()) {
                Notification.show("Prize not found: " + prizeId, 3000, Notification.Position.MIDDLE);
                event.forwardTo("admin/raffle-admin");
                return;
            }

            this.currentPrize = optionalPrize;

            // Load raffle participants from the database
            optionalPrize.flatMap(prize -> {
                if (prize.raffle() == null) {
                    System.out.println("DEBUG: Prize has no raffle associated with it: " + prize.id());
                    return Optional.empty();
                }
                System.out.println("DEBUG: Found raffle: " + prize.raffle().id());
                return Optional.of(prize.raffle());
            })
            .ifPresent(raffle -> {
                // Get eligible participants for the raffle
                if (raffle.event() != null) {
                    System.out.println("DEBUG: Raffle has event: " + raffle.event().id() + " / " + raffle.event().meetupId());

                    // For testing, let's get all participants first regardless of eligibility
                    List<ParticipantRecord> allParticipants = meetupService.getParticipantsForEvent(raffle.event());
                    System.out.println("DEBUG: Total participants for event: " + allParticipants.size());

                    // Now get eligible participants
                    List<ParticipantRecord> eligibleParticipants = meetupService.getRaffleEligibleParticipants(raffle.event());
                    System.out.println("DEBUG: Eligible participants: " + eligibleParticipants.size());

                    // Clear previous participants
                    this.participants.clear();

                    // Add all participants to the map for now (temporarily for testing)
                    for (ParticipantRecord participant : allParticipants) {
                        if (participant.member() != null && participant.member().meetupId() != null) {
                            this.participants.put(participant.member().meetupId(), participant);
                            System.out.println("DEBUG: Added participant: " + participant.member().name() +
                                ", RSVP: " + participant.rsvpStatus() +
                                ", Attendance: " + participant.attendanceStatus() +
                                ", Organizer: " + participant.isOrganizer() +
                                ", Entered Raffle: " + participant.hasEnteredRaffle());
                        }
                    }

                    // Filter participants for the raffle - only those who RSVP'd YES and haven't been in raffle already
                    List<String> eligibleMemberIds = allParticipants.stream()
                        .filter(p -> p.member() != null)
                        .filter(p -> p.rsvpStatus() == RsvpStatus.YES) // Only include YES RSVPs
                        .filter(p -> !p.isOrganizer()) // Exclude organizers
                        .filter(p -> !p.hasEnteredRaffle()) // Exclude those who already participated (declined, no-show, etc.)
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
            Notification.show("Invalid prize ID: " + prizeIdParam.get(), 3000, Notification.Position.MIDDLE);
            event.forwardTo("admin/raffle-admin");
        }
    }
}