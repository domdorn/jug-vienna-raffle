package com.dominikdorn.javavienna.portal.adapter.in.views.admin.components;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import com.dominikdorn.javavienna.portal.port.in.PrizeApplicationService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class PrizeListComponent extends VerticalLayout {
    
    private final PrizeApplicationService prizeApplicationService;
    private final Long eventId;
    private final Grid<PrizeRecord> prizeGrid = new Grid<>(PrizeRecord.class);
    private final Runnable refreshCallback;
    
    public PrizeListComponent(PrizeApplicationService prizeApplicationService, 
                              Long eventId,
                              Runnable refreshCallback) {
        this.prizeApplicationService = prizeApplicationService;
        this.eventId = eventId;
        this.refreshCallback = refreshCallback;
        
        setSizeFull();
        setPadding(false);
        
        configureGrid();
        createToolbar();
        loadPrizes();
    }
    
    private void configureGrid() {
        prizeGrid.removeAllColumns();
        prizeGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        
        // Name column
        prizeGrid.addColumn(PrizeRecord::name)
            .setHeader("Prize Name")
            .setAutoWidth(true)
            .setSortable(true);
            
        // Description column  
        prizeGrid.addColumn(prize -> {
            if (prize.description() != null && prize.description().length() > 50) {
                return prize.description().substring(0, 50) + "...";
            }
            return prize.description() != null ? prize.description() : "";
        })
            .setHeader("Description")
            .setAutoWidth(true);
            
        // Status column
        prizeGrid.addColumn(new ComponentRenderer<>(prize -> {
            if (prize.winner() != null) {
                Span badge = new Span("Won by " + prize.winner().member().name());
                badge.getElement().getThemeList().add("badge");
                badge.getElement().getThemeList().add("success");
                return badge;
            } else {
                Span badge = new Span("Available");
                badge.getElement().getThemeList().add("badge");
                return badge;
            }
        })).setHeader("Status").setAutoWidth(true);
        
        // Voucher column
        prizeGrid.addColumn(prize -> prize.voucherCode() != null ? "Has voucher" : "No voucher")
            .setHeader("Voucher")
            .setAutoWidth(true);
            
        // Valid until column
        prizeGrid.addColumn(prize -> prize.validUntil() != null ? 
            prize.validUntil().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) : "-")
            .setHeader("Valid Until")
            .setAutoWidth(true);
            
        // Actions column
        prizeGrid.addComponentColumn(this::createActionButtons)
            .setHeader("Actions")
            .setWidth("200px")
            .setFlexGrow(0);
            
        prizeGrid.setHeightFull();
        prizeGrid.getStyle().set("overflow-x", "auto");
    }
    
    private HorizontalLayout createActionButtons(PrizeRecord prize) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        
        // Edit button
        Button editButton = new Button(VaadinIcon.EDIT.create());
        editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        editButton.setTooltipText("Edit Prize");
        editButton.addClickListener(e -> editPrize(prize));
        
        // Duplicate button
        Button duplicateButton = new Button(VaadinIcon.COPY.create());
        duplicateButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        duplicateButton.setTooltipText("Duplicate Prize");
        duplicateButton.addClickListener(e -> duplicatePrize(prize));
        
        // Delete button (only if not won)
        Button deleteButton = new Button(VaadinIcon.TRASH.create());
        deleteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        deleteButton.setTooltipText("Delete Prize");
        deleteButton.setEnabled(prize.winner() == null);
        deleteButton.addClickListener(e -> deletePrize(prize));
        
        // Raffle button (only if not won)
        if (prize.winner() == null) {
            Button raffleButton = new Button(VaadinIcon.TROPHY.create());
            raffleButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_PRIMARY);
            raffleButton.setTooltipText("Raffle This Prize");
            raffleButton.addClickListener(e -> rafflePrize(prize));
            actions.add(raffleButton);
        }
        
        actions.add(editButton, duplicateButton, deleteButton);
        return actions;
    }
    
    private void createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        
        H3 title = new H3("Prizes");
        
        HorizontalLayout buttons = new HorizontalLayout();
        
        // Add prize button with options
        Button addPrizeButton = new Button("Add Prize", new Icon(VaadinIcon.PLUS));
        addPrizeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addPrizeButton.addClickListener(e -> showAddPrizeOptions());
        
        Button refreshButton = new Button("Refresh", new Icon(VaadinIcon.REFRESH));
        refreshButton.addClickListener(e -> loadPrizes());
        
        // General raffle button for spinning wheel to pick winner first
        Button generalRaffleButton = new Button("General Raffle", new Icon(VaadinIcon.TROPHY));
        generalRaffleButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        generalRaffleButton.setTooltipText("Spin wheel to pick a winner and let them choose a prize");
        generalRaffleButton.addClickListener(e -> startGeneralRaffle());
        
        buttons.add(addPrizeButton, generalRaffleButton, refreshButton);
        toolbar.add(title, buttons);
        
        add(toolbar, prizeGrid);
    }
    
    private void showAddPrizeOptions() {
        Dialog optionDialog = new Dialog();
        optionDialog.setHeaderTitle("Add Prize");
        
        VerticalLayout content = new VerticalLayout();
        
        Button fromTemplateButton = new Button("Create from Template", new Icon(VaadinIcon.CLIPBOARD_TEXT));
        fromTemplateButton.setWidthFull();
        fromTemplateButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        fromTemplateButton.addClickListener(e -> {
            optionDialog.close();
            showTemplateSelection();
        });
        
        Button customPrizeButton = new Button("Create Custom Prize", new Icon(VaadinIcon.EDIT));
        customPrizeButton.setWidthFull();
        customPrizeButton.addClickListener(e -> {
            optionDialog.close();
            createCustomPrize();
        });
        
        content.add(
            new Span("Choose how to create your prize:"),
            fromTemplateButton,
            customPrizeButton
        );
        
        optionDialog.add(content);
        
        Button cancelButton = new Button("Cancel", e -> optionDialog.close());
        optionDialog.getFooter().add(cancelButton);
        
        optionDialog.open();
    }
    
    private void showTemplateSelection() {
        Dialog templateDialog = new Dialog();
        templateDialog.setHeaderTitle("Select Prize Template");
        templateDialog.setWidth("600px");
        
        List<PrizeTemplateRecord> templates = prizeApplicationService.getAllPrizeTemplateRecords();
        
        if (templates.isEmpty()) {
            templateDialog.add(new Span("No templates available. Please create templates in the Prize Templates section."));
            Button closeButton = new Button("Close", e -> templateDialog.close());
            templateDialog.getFooter().add(closeButton);
        } else {
            Select<PrizeTemplateRecord> templateSelect = new Select<>();
            templateSelect.setLabel("Prize Template");
            templateSelect.setWidthFull();
            templateSelect.setItems(templates);
            templateSelect.setItemLabelGenerator(template -> 
                template.name() + (template.description() != null ? " - " + template.description() : ""));
            
            VerticalLayout templateInfo = new VerticalLayout();
            templateInfo.setPadding(false);
            
            templateSelect.addValueChangeListener(e -> {
                PrizeTemplateRecord template = e.getValue();
                if (template != null) {
                    templateInfo.removeAll();
                    if (template.description() != null) {
                        templateInfo.add(new Span("Description: " + template.description()));
                    }
                    if (template.voucherCode() != null) {
                        templateInfo.add(new Span("Default Voucher: " + template.voucherCode()));
                    }
                    if (template.validUntil() != null) {
                        templateInfo.add(new Span("Valid Until: " + template.validUntil()));
                    }
                }
            });
            
            templateDialog.add(templateSelect, templateInfo);
            
            Button cancelButton = new Button("Cancel", e -> templateDialog.close());
            Button createButton = new Button("Create Prize", e -> {
                PrizeTemplateRecord selected = templateSelect.getValue();
                if (selected != null) {
                    createPrizeFromTemplate(selected);
                    templateDialog.close();
                } else {
                    Notification.show("Please select a template", 3000, Notification.Position.MIDDLE);
                }
            });
            createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            
            templateDialog.getFooter().add(cancelButton, createButton);
        }
        
        templateDialog.open();
    }
    
    private void createPrizeFromTemplate(PrizeTemplateRecord template) {
        // Show dialog to enter voucher code if needed
        Dialog voucherDialog = new Dialog();
        voucherDialog.setHeaderTitle("Prize Details");
        
        com.vaadin.flow.component.textfield.TextField voucherField = 
            new com.vaadin.flow.component.textfield.TextField("Voucher Code");
        voucherField.setWidthFull();
        voucherField.setPlaceholder("Enter voucher code if applicable");
        
        voucherDialog.add(voucherField);
        
        Button cancelButton = new Button("Cancel", e -> voucherDialog.close());
        Button createButton = new Button("Create Prize", e -> {
            try {
                prizeApplicationService.createPrizeFromTemplateForEvent(
                    template.id(), eventId, voucherField.getValue());
                    
                Notification.show("Prize created from template", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    
                voucherDialog.close();
                loadPrizes();
                if (refreshCallback != null) {
                    refreshCallback.run();
                }
            } catch (Exception ex) {
                Notification.show("Error creating prize: " + ex.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        voucherDialog.getFooter().add(cancelButton, createButton);
        voucherDialog.open();
    }
    
    private void createCustomPrize() {
        PrizeFormDialog dialog = new PrizeFormDialog(
            prizeFormRecord -> {
                try {
                    prizeApplicationService.savePrizeFormForEvent(prizeFormRecord, eventId);
                    Notification.show("Prize created successfully", 3000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    loadPrizes();
                    if (refreshCallback != null) {
                        refreshCallback.run();
                    }
                } catch (Exception e) {
                    Notification.show("Error creating prize: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            },
            null // No delete for new prizes
        );
        dialog.open();
    }
    
    private void editPrize(PrizeRecord prize) {
        // Convert PrizeRecord to PrizeFormRecord for editing
        PrizeFormRecord formRecord = PrizeFormRecord.fromPrizeRecord(prize);
        
        PrizeFormDialog dialog = new PrizeFormDialog(
            updatedFormRecord -> {
                try {
                    prizeApplicationService.savePrizeFormForEvent(updatedFormRecord, eventId);
                    Notification.show("Prize updated successfully", 3000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    loadPrizes();
                    if (refreshCallback != null) {
                        refreshCallback.run();
                    }
                } catch (Exception e) {
                    Notification.show("Error updating prize: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            },
            prizeId -> deletePrize(prize)
        );
        
        // Pre-populate the dialog with existing data
        dialog.setPrizeForm(formRecord);
        dialog.open();
    }
    
    private void deletePrize(PrizeRecord prize) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Delete Prize");
        confirmDialog.add(new Span("Are you sure you want to delete '" + prize.name() + "'?"));
        
        Button cancelButton = new Button("Cancel", e -> confirmDialog.close());
        Button deleteButton = new Button("Delete", e -> {
            try {
                prizeApplicationService.deletePrize(prize.id());
                Notification.show("Prize deleted", 3000, Notification.Position.BOTTOM_CENTER);
                confirmDialog.close();
                loadPrizes();
                if (refreshCallback != null) {
                    refreshCallback.run();
                }
            } catch (Exception ex) {
                Notification.show("Error deleting prize: " + ex.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        deleteButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        
        confirmDialog.getFooter().add(cancelButton, deleteButton);
        confirmDialog.open();
    }
    
    private void duplicatePrize(PrizeRecord prize) {
        // Create a copy of the prize without the winner
        PrizeFormRecord duplicatedFormRecord = new PrizeFormRecord(
            null, // New prize will get a new ID
            prize.name() + " (Copy)",
            prize.description(),
            prize.templateText(),
            prize.voucherCode(),
            prize.validUntil(),
            null // No winner for the duplicate
        );
        
        // Show dialog for editing the duplicated prize
        PrizeFormDialog dialog = new PrizeFormDialog(
            formRecord -> {
                try {
                    prizeApplicationService.savePrizeFormForEvent(formRecord, eventId);
                    Notification.show("Prize duplicated successfully", 3000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    loadPrizes();
                    if (refreshCallback != null) {
                        refreshCallback.run();
                    }
                } catch (Exception e) {
                    Notification.show("Error duplicating prize: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            },
            null // No delete for duplicates
        );
        
        dialog.setHeaderTitle("Duplicate Prize");
        dialog.setPrizeForm(duplicatedFormRecord);
        dialog.open();
    }
    
    private void rafflePrize(PrizeRecord prize) {
        // Navigate to spin wheel view for this specific prize
        getUI().ifPresent(ui -> ui.navigate("admin/raffle-admin/spin-wheel/" + prize.id()));
    }
    
    private void loadPrizes() {
        List<PrizeRecord> prizes = prizeApplicationService.getPrizesForEvent(eventId);
        prizeGrid.setItems(prizes);
    }
    
    private void startGeneralRaffle() {
        // Navigate to general raffle view where winner is selected first, then they choose a prize
        getUI().ifPresent(ui -> ui.navigate("admin/raffle-admin/general/" + eventId));
    }
}