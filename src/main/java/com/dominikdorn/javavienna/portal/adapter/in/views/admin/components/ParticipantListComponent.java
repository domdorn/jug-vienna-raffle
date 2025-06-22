package com.dominikdorn.javavienna.portal.adapter.in.views.admin.components;

import com.dominikdorn.javavienna.portal.adapter.in.views.util.PrivacyUtil;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord.AttendanceStatus;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord.RsvpStatus;
import com.dominikdorn.javavienna.portal.usecase.participant.SyncEventMembersUseCase;
import com.dominikdorn.javavienna.portal.usecase.participant.GetEventByMeetupIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.participant.GetParticipantsForEventUseCase;
import com.dominikdorn.javavienna.portal.usecase.participant.ImportParticipantsFromCsvUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ParticipantListComponent extends VerticalLayout {
    
    private final SyncEventMembersUseCase syncEventMembersUseCase;
    private final GetEventByMeetupIdUseCase getEventByMeetupIdUseCase;
    private final GetParticipantsForEventUseCase getParticipantsForEventUseCase;
    private final ImportParticipantsFromCsvUseCase importParticipantsFromCsvUseCase;
    private final Grid<ParticipantRecord> participantGrid = new Grid<>(ParticipantRecord.class);
    private final TextField searchField = new TextField();
    private final ComboBox<RsvpStatus> rsvpFilter = new ComboBox<>("RSVP Status");
    private final ComboBox<AttendanceStatus> attendanceFilter = new ComboBox<>("Attendance");
    private final Checkbox privacyModeCheckbox = new Checkbox("Privacy Mode");
    private final Button markAttendedButton = new Button("Mark Attended");
    private final Button markNotAttendedButton = new Button("Mark Not Attended");
    private final Span statsLabel = new Span();
    
    private List<ParticipantRecord> allParticipants = new ArrayList<>();
    private ListDataProvider<ParticipantRecord> dataProvider;
    private boolean privacyMode = true;
    private final String meetupEventId;
    private final Runnable refreshCallback;
    
    public ParticipantListComponent(SyncEventMembersUseCase syncEventMembersUseCase,
                                  GetEventByMeetupIdUseCase getEventByMeetupIdUseCase,
                                  GetParticipantsForEventUseCase getParticipantsForEventUseCase,
                                  ImportParticipantsFromCsvUseCase importParticipantsFromCsvUseCase,
                                  String meetupEventId,
                                  List<ParticipantRecord> participants,
                                  Runnable refreshCallback) {
        this.syncEventMembersUseCase = syncEventMembersUseCase;
        this.getEventByMeetupIdUseCase = getEventByMeetupIdUseCase;
        this.getParticipantsForEventUseCase = getParticipantsForEventUseCase;
        this.importParticipantsFromCsvUseCase = importParticipantsFromCsvUseCase;
        this.meetupEventId = meetupEventId;
        this.allParticipants = new ArrayList<>(participants);
        this.refreshCallback = refreshCallback;
        
        setSizeFull();
        setPadding(false);
        
        configureGrid();
        createToolbar();
        updateStats();
        
        // Set data provider
        dataProvider = new ListDataProvider<>(allParticipants);
        participantGrid.setDataProvider(dataProvider);
        configureFilters();
    }
    
    private void configureGrid() {
        participantGrid.removeAllColumns();
        participantGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        participantGrid.setSelectionMode(Grid.SelectionMode.MULTI);
        
        // Add selection listener
        participantGrid.addSelectionListener(e -> updateButtonStates());
        
        // Name column
        participantGrid.addColumn(participant -> 
            privacyMode ? PrivacyUtil.obfuscateName(participant.member().name()) : participant.member().name()
        ).setHeader("Name").setSortable(true).setAutoWidth(true);
        
        // Email column
        participantGrid.addColumn(participant -> 
            privacyMode ? PrivacyUtil.obfuscateEmail(participant.member().email()) : participant.member().email()
        ).setHeader("Email").setSortable(true).setAutoWidth(true);
        
        // RSVP Status column
        participantGrid.addColumn(new ComponentRenderer<>(participant -> {
            Span badge = new Span(participant.rsvpStatus().toString());
            badge.getElement().getThemeList().add("badge");
            if (participant.rsvpStatus() == RsvpStatus.YES) {
                badge.getElement().getThemeList().add("success");
            } else if (participant.rsvpStatus() == RsvpStatus.NO) {
                badge.getElement().getThemeList().add("error");
            }
            return badge;
        })).setHeader("RSVP").setAutoWidth(true);
        
        // Attendance Status column
        participantGrid.addColumn(new ComponentRenderer<>(participant -> {
            Span badge = new Span(getAttendanceLabel(participant.attendanceStatus()));
            badge.getElement().getThemeList().add("badge");
            if (participant.attendanceStatus() == AttendanceStatus.ATTENDED) {
                badge.getElement().getThemeList().add("success");
            } else if (participant.attendanceStatus() == AttendanceStatus.NO_SHOW) {
                badge.getElement().getThemeList().add("error");
            }
            return badge;
        })).setHeader("Attendance").setAutoWidth(true);
        
        // Source column
        participantGrid.addColumn(participant -> 
            participant.source() != null ? participant.source().toString() : "-"
        ).setHeader("Source").setSortable(true).setAutoWidth(true);
        
        // Prize Winner column
        participantGrid.addColumn(participant -> 
            participant.wonPrize() != null ? "Winner" : ""
        ).setHeader("Prize").setAutoWidth(true);
        
        // Actions column
        participantGrid.addComponentColumn(this::createActionButtons)
            .setHeader("Actions")
            .setAutoWidth(true)
            .setFlexGrow(0);
            
        participantGrid.setHeightFull();
    }
    
    private HorizontalLayout createActionButtons(ParticipantRecord participant) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        
        // Mark attended button
        Button attendedButton = new Button(VaadinIcon.CHECK.create());
        attendedButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        attendedButton.setTooltipText("Mark as Attended");
        attendedButton.setEnabled(participant.attendanceStatus() != AttendanceStatus.ATTENDED);
        attendedButton.addClickListener(e -> updateAttendance(participant, AttendanceStatus.ATTENDED));
        
        // Mark not attended button
        Button notAttendedButton = new Button(VaadinIcon.CLOSE.create());
        notAttendedButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        notAttendedButton.setTooltipText("Mark as No Show");
        notAttendedButton.setEnabled(participant.attendanceStatus() != AttendanceStatus.NO_SHOW);
        notAttendedButton.addClickListener(e -> updateAttendance(participant, AttendanceStatus.NO_SHOW));
        
        // Reset button
        Button resetButton = new Button(VaadinIcon.REFRESH.create());
        resetButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        resetButton.setTooltipText("Reset Attendance");
        resetButton.setEnabled(participant.attendanceStatus() != AttendanceStatus.UNKNOWN);
        resetButton.addClickListener(e -> updateAttendance(participant, AttendanceStatus.UNKNOWN));
        
        actions.add(attendedButton, notAttendedButton, resetButton);
        return actions;
    }
    
    private void createToolbar() {
        HorizontalLayout topToolbar = new HorizontalLayout();
        topToolbar.setWidthFull();
        topToolbar.setAlignItems(Alignment.CENTER);
        topToolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        
        H3 title = new H3("Participants");
        
        // Search and filters
        searchField.setPlaceholder("Search by name or email...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.setWidth("300px");
        
        rsvpFilter.setItems(RsvpStatus.values());
        rsvpFilter.setPlaceholder("All RSVP");
        rsvpFilter.setClearButtonVisible(true);
        rsvpFilter.setWidth("150px");
        
        attendanceFilter.setItems(AttendanceStatus.values());
        attendanceFilter.setPlaceholder("All Attendance");
        attendanceFilter.setClearButtonVisible(true);
        attendanceFilter.setWidth("150px");
        
        HorizontalLayout searchLayout = new HorizontalLayout(searchField, rsvpFilter, attendanceFilter, privacyModeCheckbox);
        searchLayout.setAlignItems(Alignment.END);
        
        topToolbar.add(title, searchLayout);
        
        // Action toolbar
        HorizontalLayout actionToolbar = new HorizontalLayout();
        actionToolbar.setWidthFull();
        actionToolbar.setAlignItems(Alignment.CENTER);
        actionToolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        
        // Stats
        updateStats();
        
        // Bulk action buttons
        HorizontalLayout bulkActions = new HorizontalLayout();
        
        markAttendedButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        markAttendedButton.setEnabled(false);
        markAttendedButton.addClickListener(e -> bulkUpdateAttendance(AttendanceStatus.ATTENDED));
        
        markNotAttendedButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        markNotAttendedButton.setEnabled(false);
        markNotAttendedButton.addClickListener(e -> bulkUpdateAttendance(AttendanceStatus.NO_SHOW));
        
        Button syncButton = new Button("Sync from Meetup", new Icon(VaadinIcon.REFRESH));
        syncButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        syncButton.addClickListener(e -> syncParticipants());
        
        Button importCsvButton = new Button("Import CSV", new Icon(VaadinIcon.UPLOAD));
        importCsvButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        importCsvButton.addClickListener(e -> openCsvImportDialog());
        
        bulkActions.add(markAttendedButton, markNotAttendedButton,
                       syncButton, importCsvButton);
        
        actionToolbar.add(statsLabel, bulkActions);
        
        add(topToolbar, actionToolbar, participantGrid);
        
        // Privacy mode listener
        privacyModeCheckbox.setValue(privacyMode); // Set initial value to true
        privacyModeCheckbox.addValueChangeListener(e -> {
            privacyMode = e.getValue();
            participantGrid.getDataProvider().refreshAll();
        });
    }
    
    private void configureFilters() {
        searchField.addValueChangeListener(e -> applyFilters());
        rsvpFilter.addValueChangeListener(e -> applyFilters());
        attendanceFilter.addValueChangeListener(e -> applyFilters());
    }
    
    private void applyFilters() {
        dataProvider.clearFilters();
        
        String searchTerm = searchField.getValue().toLowerCase();
        if (!searchTerm.isEmpty()) {
            dataProvider.addFilter(participant -> 
                participant.member().name().toLowerCase().contains(searchTerm) ||
                participant.member().email().toLowerCase().contains(searchTerm)
            );
        }
        
        if (rsvpFilter.getValue() != null) {
            dataProvider.addFilter(participant -> 
                participant.rsvpStatus() == rsvpFilter.getValue()
            );
        }
        
        if (attendanceFilter.getValue() != null) {
            dataProvider.addFilter(participant -> 
                participant.attendanceStatus() == attendanceFilter.getValue()
            );
        }
        
        updateStats();
    }
    
    private void updateStats() {
        long total = allParticipants.size();
        long yesRsvp = allParticipants.stream().filter(p -> p.rsvpStatus() == RsvpStatus.YES).count();
        long attended = allParticipants.stream().filter(p -> p.attendanceStatus() == AttendanceStatus.ATTENDED).count();
        long noShow = allParticipants.stream().filter(p -> p.attendanceStatus() == AttendanceStatus.NO_SHOW).count();
        
        statsLabel.setText(String.format("Total: %d | RSVP Yes: %d | Attended: %d | No Show: %d", 
                                       total, yesRsvp, attended, noShow));
    }
    
    private void updateButtonStates() {
        Set<ParticipantRecord> selectedParticipants = participantGrid.getSelectedItems();
        boolean hasSelection = !selectedParticipants.isEmpty();
        markAttendedButton.setEnabled(hasSelection);
        markNotAttendedButton.setEnabled(hasSelection);
        
        if (hasSelection) {
            markAttendedButton.setText("Mark Attended (" + selectedParticipants.size() + ")");
            markNotAttendedButton.setText("Mark Not Attended (" + selectedParticipants.size() + ")");
        } else {
            markAttendedButton.setText("Mark Attended");
            markNotAttendedButton.setText("Mark Not Attended");
        }
    }
    
    
    private void updateAttendance(ParticipantRecord participant, AttendanceStatus newStatus) {
        try {
            // For now, we'll just update locally and notify that backend update is needed
            // Update local record
            int index = allParticipants.indexOf(participant);
            if (index >= 0) {
                ParticipantRecord updated = participant.withAttendanceStatus(newStatus);
                allParticipants.set(index, updated);
                dataProvider.refreshItem(updated);
            }
            
            Notification.show("Attendance updated locally (backend update needs implementation)", 
                             3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_WARNING);
                
            updateStats();
            if (refreshCallback != null) {
                refreshCallback.run();
            }
        } catch (Exception e) {
            Notification.show("Error updating attendance: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private void bulkUpdateAttendance(AttendanceStatus newStatus) {
        Set<ParticipantRecord> selectedParticipants = participantGrid.getSelectedItems();
        if (selectedParticipants.isEmpty()) {
            return;
        }
        
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Update Attendance");
        confirmDialog.add(new Span("Update attendance status for " + selectedParticipants.size() + " participants?"));
        
        Button cancelButton = new Button("Cancel", e -> confirmDialog.close());
        Button confirmButton = new Button("Update", e -> {
            for (ParticipantRecord participant : selectedParticipants) {
                updateAttendance(participant, newStatus);
            }
            participantGrid.deselectAll();
            participantGrid.getDataProvider().refreshAll();
            updateButtonStates();
            confirmDialog.close();
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        confirmDialog.getFooter().add(cancelButton, confirmButton);
        confirmDialog.open();
    }
    
    private void syncParticipants() {
        try {
            int count = syncEventMembersUseCase.executeByMeetupId(meetupEventId);
            Notification.show("Synced " + count + " participants", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            
            loadParticipants();
            
            if (refreshCallback != null) {
                refreshCallback.run();
            }
        } catch (Exception e) {
            Notification.show("Error syncing participants: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private void openCsvImportDialog() {
        CsvImportDialog dialog = new CsvImportDialog(csvData -> {
            try {
                int imported = importFromCsv(csvData);
                Notification.show("Imported " + imported + " participants", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                
                loadParticipants();
                
                if (refreshCallback != null) {
                    refreshCallback.run();
                }
            } catch (Exception e) {
                Notification.show("Error importing CSV: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        dialog.open();
    }
    
    private int importFromCsv(CsvImportDialog.CsvImportData csvData) {
        return getEventByMeetupIdUseCase.execute(meetupEventId)
            .map(event -> {
                ImportParticipantsFromCsvUseCase.Input input = new ImportParticipantsFromCsvUseCase.Input(
                    event,
                    csvData.getRecords(),
                    csvData.getIdColumn(),
                    csvData.getNameColumn(),
                    csvData.getEmailColumn(),
                    csvData.isSkipDuplicates()
                );
                
                ImportParticipantsFromCsvUseCase.Result result = importParticipantsFromCsvUseCase.execute(input);
                
                if (!result.success()) {
                    throw new RuntimeException(result.errorMessage());
                }
                
                return result.importedCount();
            })
            .orElseThrow(() -> new RuntimeException("Event not found"));
    }
    
    private void loadParticipants() {
        getEventByMeetupIdUseCase.execute(meetupEventId).ifPresent(event -> {
            allParticipants = new ArrayList<>(getParticipantsForEventUseCase.execute(event));
            dataProvider = new ListDataProvider<>(allParticipants);
            participantGrid.setDataProvider(dataProvider);
            configureFilters();
            updateStats();
        });
    }
    
    private String getAttendanceLabel(AttendanceStatus status) {
        return switch (status) {
            case ATTENDED -> "Attended";
            case NO_SHOW -> "No Show";
            case UNKNOWN -> "Not Set";
        };
    }
}