package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.usecase.admin.prize.DisplayPrizeTemplateListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.SavePrizeTemplateUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.DeletePrizeTemplateUseCase;
import com.dominikdorn.javavienna.portal.domain.model.PrizeDialogFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.IconButton;
import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.PrizeDialog;
import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import jakarta.annotation.security.RolesAllowed;
import java.time.format.DateTimeFormatter;

@Route(value = "admin/prize-templates", layout = MainLayout.class)
@PageTitle("Prize Templates")
@Menu(order = 3, icon = LineAwesomeIconUrl.GIFT_SOLID, title = "Prize Templates")
@RolesAllowed(Roles.ADMIN)
public class PrizeTemplatesView extends VerticalLayout {

    private final Grid<PrizeTemplateRecord> templateGrid = new Grid<>(PrizeTemplateRecord.class);
    private final DisplayPrizeTemplateListUseCase displayPrizeTemplateListUseCase;
    private final SavePrizeTemplateUseCase savePrizeTemplateUseCase;
    private final DeletePrizeTemplateUseCase deletePrizeTemplateUseCase;

    public PrizeTemplatesView(
            DisplayPrizeTemplateListUseCase displayPrizeTemplateListUseCase,
            SavePrizeTemplateUseCase savePrizeTemplateUseCase,
            DeletePrizeTemplateUseCase deletePrizeTemplateUseCase) {
        this.displayPrizeTemplateListUseCase = displayPrizeTemplateListUseCase;
        this.savePrizeTemplateUseCase = savePrizeTemplateUseCase;
        this.deletePrizeTemplateUseCase = deletePrizeTemplateUseCase;

        // Breadcrumb navigation
        HorizontalLayout breadcrumb = new HorizontalLayout();
        breadcrumb.addClassName("breadcrumb");
        breadcrumb.getStyle().set("padding", "var(--lumo-space-s) var(--lumo-space-m)");
        breadcrumb.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        
        com.vaadin.flow.component.html.Span adminText = new com.vaadin.flow.component.html.Span("Admin");
        adminText.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        com.vaadin.flow.component.html.Span separator = new com.vaadin.flow.component.html.Span("/");
        separator.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        com.vaadin.flow.component.html.Span currentPage = new com.vaadin.flow.component.html.Span("Prize Templates");
        currentPage.getStyle().set("color", "var(--lumo-secondary-text-color)");
        
        breadcrumb.add(adminText, separator, currentPage);

        H2 header = new H2("Prize Templates");
        header.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.MEDIUM);

        configureGrid();

        Button addButton = new IconButton(VaadinIcon.PLUS.create(), this::addTemplate);
        addButton.setText("Add Template");
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.END);

        add(breadcrumb, header, toolbar, templateGrid);
        setSizeFull();

        refreshTemplates();
    }

    private void configureGrid() {
        templateGrid.setColumns("id", "name", "description");
        templateGrid.getColumnByKey("id").setHeader("ID").setAutoWidth(true).setFlexGrow(0);
        templateGrid.getColumnByKey("name").setHeader("Template Name").setAutoWidth(true);
        templateGrid.getColumnByKey("description").setHeader("Description").setAutoWidth(true);

        // Add custom columns for voucher and valid until
        templateGrid.addColumn(template -> template.voucherCode() != null ?
                "Yes" : "No")
            .setHeader("Has Voucher")
            .setAutoWidth(true);

        templateGrid.addColumn(template -> template.validUntil() != null ?
                template.validUntil().format(DateTimeFormatter.ISO_LOCAL_DATE) : "")
            .setHeader("Valid Until")
            .setAutoWidth(true);

        templateGrid.addComponentColumn(this::createPreviewButton)
            .setHeader("Preview")
            .setAutoWidth(true)
            .setFlexGrow(0);

        templateGrid.asSingleSelect().addValueChangeListener(this::selectTemplate);
        templateGrid.setWidthFull();
    }

    private Button createPreviewButton(PrizeTemplateRecord template) {
        Button button = new Button("Preview", VaadinIcon.EYE.create());
        button.addClickListener(event -> {
            // Create a form record for preview (read-only)
            PrizeDialogFormRecord previewForm = PrizeDialogFormRecord.fromPrizeTemplateRecord(template);

            PrizeDialog previewDialog = new PrizeDialog(
                // No-op functions since this is read-only
                form -> {},
                form -> {}
            );

            previewDialog.setPrizeForm(previewForm);
            previewDialog.setHeaderTitle("Preview Template");
            previewDialog.open();
        });
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        return button;
    }

    private void selectTemplate(AbstractField.ComponentValueChangeEvent<Grid<PrizeTemplateRecord>, PrizeTemplateRecord> event) {
        PrizeTemplateRecord template = event.getValue();
        if (template == null) {
            return;
        }

        // Convert directly to form record
        PrizeDialogFormRecord formRecord = PrizeDialogFormRecord.fromPrizeTemplateRecord(template);

        PrizeDialog dialog = new PrizeDialog(this::saveTemplate, this::deleteTemplate);
        dialog.setPrizeForm(formRecord);
        dialog.open();
    }

    private void addTemplate(ClickEvent<Button> event) {
        // Create an empty template form
        PrizeDialogFormRecord emptyForm = PrizeDialogFormRecord.emptyTemplate();

        PrizeDialog dialog = new PrizeDialog(this::saveTemplate, this::deleteTemplate);
        dialog.setPrizeForm(emptyForm);
        dialog.setTemplateMode(true);
        dialog.open();
    }

    private void saveTemplate(PrizeDialogFormRecord formRecord) {
        // Convert to PrizeTemplateRecord and save
        PrizeTemplateRecord templateRecord = formRecord.toPrizeTemplateRecord();
        SavePrizeTemplateUseCase.Input input = new SavePrizeTemplateUseCase.Input(templateRecord);
        SavePrizeTemplateUseCase.Result result = savePrizeTemplateUseCase.execute(input);
        
        if (!result.success()) {
            com.vaadin.flow.component.notification.Notification.show(
                result.errorMessage(), 
                3000, 
                com.vaadin.flow.component.notification.Notification.Position.MIDDLE
            ).addThemeVariants(com.vaadin.flow.component.notification.NotificationVariant.LUMO_ERROR);
        }
        refreshTemplates();
    }

    private void deleteTemplate(PrizeDialogFormRecord formRecord) {
        if (formRecord.id() != null) {
            DeletePrizeTemplateUseCase.Input input = new DeletePrizeTemplateUseCase.Input(formRecord.id());
            DeletePrizeTemplateUseCase.Result result = deletePrizeTemplateUseCase.execute(input);
            
            if (!result.success()) {
                com.vaadin.flow.component.notification.Notification.show(
                    result.errorMessage(), 
                    3000, 
                    com.vaadin.flow.component.notification.Notification.Position.MIDDLE
                ).addThemeVariants(com.vaadin.flow.component.notification.NotificationVariant.LUMO_ERROR);
            }
        }
        refreshTemplates();
    }

    private void refreshTemplates() {
        templateGrid.setItems(displayPrizeTemplateListUseCase.execute());
    }
}