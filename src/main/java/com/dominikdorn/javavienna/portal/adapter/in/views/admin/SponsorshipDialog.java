package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.usecase.company.GetAllCompaniesUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.GetSponsorshipLevelsUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class SponsorshipDialog extends Dialog {

    private final ComboBox<CompanyRecord> companyField = new ComboBox<>("Company");
    private final DatePicker fromDateField = new DatePicker("From Date");
    private final DatePicker toDateField = new DatePicker("To Date");
    private final ComboBox<String> levelField = new ComboBox<>("Sponsorship Level");
    private final TextArea notesField = new TextArea("Notes");

    private final Binder<SponsorshipFormBean> binder = new Binder<>(SponsorshipFormBean.class);
    private final Consumer<SponsorshipRecord> saveHandler;
    private final GetAllCompaniesUseCase getAllCompaniesUseCase;
    private final GetCompanyByIdUseCase getCompanyByIdUseCase;
    private final GetSponsorshipLevelsUseCase getSponsorshipLevelsUseCase;
    private SponsorshipRecord originalSponsorship;

    public SponsorshipDialog(SponsorshipRecord sponsorship,
                           Consumer<SponsorshipRecord> saveHandler,
                           GetAllCompaniesUseCase getAllCompaniesUseCase,
                           GetCompanyByIdUseCase getCompanyByIdUseCase,
                           GetSponsorshipLevelsUseCase getSponsorshipLevelsUseCase) {
        this.saveHandler = saveHandler;
        this.getAllCompaniesUseCase = getAllCompaniesUseCase;
        this.getCompanyByIdUseCase = getCompanyByIdUseCase;
        this.getSponsorshipLevelsUseCase = getSponsorshipLevelsUseCase;
        this.originalSponsorship = sponsorship;
        
        setHeaderTitle(sponsorship == null ? "Add Sponsorship" : "Edit Sponsorship");
        setModal(true);
        setDraggable(false);
        setResizable(false);
        setWidth("500px");
        
        add(createFormLayout());
        
        Button saveButton = new Button("Save", e -> save());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", e -> close());
        
        getFooter().add(cancelButton, saveButton);
        
        configureBinder();
        loadCompanies();
        loadSponsorshipLevels();

        if (sponsorship != null) {
            populateForm(sponsorship);
        }
    }

    private FormLayout createFormLayout() {
        companyField.setRequired(true);
        companyField.setWidthFull();
        companyField.setItemLabelGenerator(CompanyRecord::name);
        
        fromDateField.setRequired(true);
        fromDateField.setWidthFull();
        
        toDateField.setWidthFull();
        toDateField.setPlaceholder("Leave empty for ongoing sponsorship");

        levelField.setWidthFull();
        levelField.setRequired(true);
        levelField.setPlaceholder("Select sponsorship level");

        notesField.setWidthFull();
        notesField.setHeight("100px");
        
        FormLayout formLayout = new FormLayout();
        formLayout.add(companyField, 2);
        formLayout.add(fromDateField);
        formLayout.add(toDateField);
        formLayout.add(levelField, 2);
        formLayout.add(notesField, 2);
        
        return formLayout;
    }
    
    private void configureBinder() {
        binder.forField(companyField)
            .asRequired("Company is required")
            .bind(SponsorshipFormBean::getCompany, SponsorshipFormBean::setCompany);
            
        binder.forField(fromDateField)
            .asRequired("From date is required")
            .withValidator(date -> date == null || toDateField.getValue() == null || 
                         !date.isAfter(toDateField.getValue()), 
                         "From date must be before or equal to To date")
            .bind(SponsorshipFormBean::getFromDate, SponsorshipFormBean::setFromDate);
            
        binder.forField(toDateField)
            .withValidator(date -> date == null || fromDateField.getValue() == null || 
                         !date.isBefore(fromDateField.getValue()), 
                         "To date must be after or equal to From date")
            .bind(SponsorshipFormBean::getToDate, SponsorshipFormBean::setToDate);
            
        binder.forField(levelField)
            .asRequired("Sponsorship level is required")
            .withValidator(level -> level != null && !level.trim().isEmpty(), 
                         "Sponsorship level cannot be empty")
            .bind(SponsorshipFormBean::getLevel, SponsorshipFormBean::setLevel);
            
        binder.bind(notesField, SponsorshipFormBean::getNotes, SponsorshipFormBean::setNotes);
        
        // Add cross-field validation listeners
        fromDateField.addValueChangeListener(e -> binder.validate());
        toDateField.addValueChangeListener(e -> binder.validate());
    }
    
    private void loadCompanies() {
        List<CompanyRecord> companies = getAllCompaniesUseCase.execute();
        companyField.setItems(companies);
    }

    private void loadSponsorshipLevels() {
        List<String> levels = getSponsorshipLevelsUseCase.execute();
        levelField.setItems(levels);
    }

    private void populateForm(SponsorshipRecord sponsorship) {
        SponsorshipFormBean bean = new SponsorshipFormBean();
        
        CompanyRecord company = getCompanyByIdUseCase.execute(new GetCompanyByIdUseCase.Input(sponsorship.companyId()));
        if (company != null) {
            bean.setCompany(company);
        }
        
        bean.setFromDate(sponsorship.fromDate());
        bean.setToDate(sponsorship.toDate());
        bean.setLevel(sponsorship.sponsorshipLevel());
        bean.setNotes(sponsorship.notes());
        
        binder.setBean(bean);
        
        // Disable company selection when editing
        companyField.setReadOnly(true);
    }
    
    private void save() {
        try {
            SponsorshipFormBean bean = new SponsorshipFormBean();
            binder.writeBean(bean);
            
            SponsorshipRecord sponsorship;
            if (originalSponsorship == null) {
                // Creating new sponsorship
                sponsorship = SponsorshipRecord.createNew(
                    bean.getCompany().id(),
                    bean.getFromDate(),
                    bean.getToDate(),
                    bean.getLevel(),
                    bean.getNotes()
                );
            } else {
                // Updating existing sponsorship
                sponsorship = new SponsorshipRecord(
                    originalSponsorship.id(),
                    originalSponsorship.companyId(), // Keep original company
                    bean.getFromDate(),
                    bean.getToDate(),
                    bean.getLevel(),
                    bean.getNotes(),
                    originalSponsorship.createdAt(),
                    originalSponsorship.updatedAt()
                );
            }
            
            saveHandler.accept(sponsorship);
            // Note: Dialog will be closed by the saveHandler if save is successful
        } catch (ValidationException e) {
            Notification.show("Please fix the validation errors", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    // Form bean for data binding
    public static class SponsorshipFormBean {
        private CompanyRecord company;
        private LocalDate fromDate;
        private LocalDate toDate;
        private String level;
        private String notes;
        
        // Getters and setters
        public CompanyRecord getCompany() { return company; }
        public void setCompany(CompanyRecord company) { this.company = company; }
        
        public LocalDate getFromDate() { return fromDate; }
        public void setFromDate(LocalDate fromDate) { this.fromDate = fromDate; }
        
        public LocalDate getToDate() { return toDate; }
        public void setToDate(LocalDate toDate) { this.toDate = toDate; }
        
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}