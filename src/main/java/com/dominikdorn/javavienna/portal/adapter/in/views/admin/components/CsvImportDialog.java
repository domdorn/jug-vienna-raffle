package com.dominikdorn.javavienna.portal.adapter.in.views.admin.components;

import com.dominikdorn.javavienna.portal.adapter.in.views.util.PrivacyUtil;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;

public class CsvImportDialog extends Dialog {
    
    public static class CsvImportData {
        private final List<Map<String, String>> records;
        private final String idColumn;
        private final String nameColumn;
        private final String emailColumn;
        private final boolean skipDuplicates;
        
        public CsvImportData(List<Map<String, String>> records, String idColumn, 
                           String nameColumn, String emailColumn, boolean skipDuplicates) {
            this.records = records;
            this.idColumn = idColumn;
            this.nameColumn = nameColumn;
            this.emailColumn = emailColumn;
            this.skipDuplicates = skipDuplicates;
        }
        
        public List<Map<String, String>> getRecords() { return records; }
        public String getIdColumn() { return idColumn; }
        public String getNameColumn() { return nameColumn; }
        public String getEmailColumn() { return emailColumn; }
        public boolean isSkipDuplicates() { return skipDuplicates; }
    }
    
    private final MemoryBuffer buffer = new MemoryBuffer();
    private final Upload upload = new Upload(buffer);
    private final VerticalLayout content = new VerticalLayout();
    private final PrivacyToggle privacyToggle;
    
    private List<String> csvHeaders = new ArrayList<>();
    private List<Map<String, String>> csvData = new ArrayList<>();
    private Grid<Map<String, String>> previewGrid;
    private boolean privacyMode = true; // Default to privacy mode enabled
    
    private ComboBox<String> idColumnCombo;
    private ComboBox<String> nameColumnCombo;
    private ComboBox<String> emailColumnCombo;
    private CheckboxGroup<String> skipOptions;
    
    private final Consumer<CsvImportData> onImport;
    
    public CsvImportDialog(Consumer<CsvImportData> onImport) {
        this.onImport = onImport;
        
        // Create privacy toggle
        this.privacyToggle = new PrivacyToggle("Hide Sensitive Data in Preview", true);
        this.privacyToggle.addPrivacyModeChangedListener(enabled -> {
            this.privacyMode = enabled;
            refreshPreviewGrid(); // Refresh preview grid with new privacy setting
        });
        
        initializeDialog();
        setupUpload();
        setupContent();
    }
    
    private void initializeDialog() {
        setHeaderTitle("Import Participants from CSV");
        setModal(true);
        setDraggable(false);
        setResizable(true);
        setWidth("80%");
        setHeight("80%");
    }
    
    private void setupUpload() {
        upload.setAcceptedFileTypes(".csv", "text/csv");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024); // 5MB
        
        upload.addSucceededListener(event -> {
            try {
                processCsvFile();
            } catch (IOException e) {
                showError("Error reading CSV file: " + e.getMessage());
            }
        });
        
        upload.addFileRejectedListener(event -> {
            showError("File rejected: " + event.getErrorMessage());
        });
    }
    
    private void setupContent() {
        content.add(new H3("Step 1: Upload CSV File"));
        content.add(new Paragraph("Select a CSV file containing participant data."));
        content.add(upload);
        
        add(content);
    }
    
    private void processCsvFile() throws IOException {
        csvHeaders.clear();
        csvData.clear();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(buffer.getInputStream(), StandardCharsets.UTF_8))) {
            
            String headerLine = reader.readLine();
            if (headerLine == null) {
                showError("CSV file is empty");
                return;
            }
            
            // Parse headers
            csvHeaders = Arrays.asList(headerLine.split(","));
            csvHeaders = csvHeaders.stream()
                    .map(header -> header.trim().replaceAll("\"", ""))
                    .toList();
            
            // Parse data rows
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                Map<String, String> record = new HashMap<>();
                
                for (int i = 0; i < csvHeaders.size() && i < values.length; i++) {
                    String value = values[i].trim().replaceAll("\"", "");
                    record.put(csvHeaders.get(i), value);
                }
                csvData.add(record);
            }
        }
        
        showColumnMapping();
    }
    
    private void showColumnMapping() {
        content.removeAll();
        
        content.add(new H3("Step 2: Map Columns"));
        content.add(new Paragraph(String.format("Found %d records with %d columns. Please map the columns:", 
                csvData.size(), csvHeaders.size())));
        
        FormLayout mappingForm = new FormLayout();
        
        // ID Column mapping
        idColumnCombo = new ComboBox<>("ID Column");
        idColumnCombo.setItems(csvHeaders);
        idColumnCombo.setPlaceholder("Select column containing unique ID");
        mappingForm.add(idColumnCombo);
        
        // Name Column mapping
        nameColumnCombo = new ComboBox<>("Name Column");
        nameColumnCombo.setItems(csvHeaders);
        nameColumnCombo.setPlaceholder("Select column containing participant name");
        mappingForm.add(nameColumnCombo);
        
        // Email Column mapping
        emailColumnCombo = new ComboBox<>("Email Column");
        emailColumnCombo.setItems(csvHeaders);
        emailColumnCombo.setPlaceholder("Select column containing email address");
        mappingForm.add(emailColumnCombo);
        
        content.add(mappingForm);
        
        // Skip options
        skipOptions = new CheckboxGroup<>();
        skipOptions.setLabel("Import Options");
        skipOptions.setItems("Skip records with same ID as existing participants");
        skipOptions.select("Skip records with same ID as existing participants");
        content.add(skipOptions);
        
        // Add privacy toggle
        content.add(privacyToggle);
        
        // Preview data
        showDataPreview();
        
        // Action buttons
        HorizontalLayout buttons = new HorizontalLayout();
        
        Button importButton = new Button("Import Data");
        importButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        importButton.addClickListener(e -> performImport());
        
        Button cancelButton = new Button("Cancel");
        cancelButton.addClickListener(e -> close());
        
        buttons.add(importButton, cancelButton);
        content.add(buttons);
    }
    
    private void showDataPreview() {
        content.add(new H3("Data Preview"));
        
        previewGrid = new Grid<>();
        previewGrid.setHeight("300px");
        
        // Add columns dynamically with privacy-aware rendering
        for (String header : csvHeaders) {
            previewGrid.addColumn(record -> {
                String value = record.get(header);
                // Apply privacy based on column type
                if (isNameColumn(header)) {
                    return PrivacyUtil.applyNamePrivacy(value, privacyMode);
                } else if (isEmailColumn(header)) {
                    return PrivacyUtil.applyEmailPrivacy(value, privacyMode);
                } else if (isIdColumn(header)) {
                    return PrivacyUtil.applyMeetupIdPrivacy(value, privacyMode);
                } else {
                    return value; // Other columns shown as-is
                }
            })
            .setHeader(header)
            .setAutoWidth(true);
        }
        
        refreshPreviewGrid();
        
        content.add(previewGrid);
        
        if (csvData.size() > 10) {
            content.add(new Paragraph(String.format("Showing first 10 of %d records", csvData.size())));
        }
    }
    
    private void refreshPreviewGrid() {
        if (previewGrid != null && csvData != null) {
            // Show first 10 records for preview
            List<Map<String, String>> previewData = csvData.stream()
                    .limit(10)
                    .toList();
            previewGrid.setItems(previewData);
        }
    }
    
    private boolean isNameColumn(String header) {
        return header.toLowerCase().contains("name") || header.toLowerCase().contains("fname") || 
               header.toLowerCase().contains("firstname") || header.toLowerCase().contains("lastname");
    }
    
    private boolean isEmailColumn(String header) {
        return header.toLowerCase().contains("email") || header.toLowerCase().contains("mail");
    }
    
    private boolean isIdColumn(String header) {
        return header.toLowerCase().contains("id") || header.toLowerCase().contains("member") ||
               header.toLowerCase().contains("user");
    }
    
    private void performImport() {
        // Validate required fields
        if (idColumnCombo.getValue() == null) {
            showError("Please select an ID column");
            return;
        }
        if (nameColumnCombo.getValue() == null) {
            showError("Please select a Name column");
            return;
        }
        if (emailColumnCombo.getValue() == null) {
            showError("Please select an Email column");
            return;
        }
        
        boolean skipDuplicates = skipOptions.getSelectedItems().contains("Skip records with same ID as existing participants");
        
        CsvImportData importData = new CsvImportData(
                csvData,
                idColumnCombo.getValue(),
                nameColumnCombo.getValue(),
                emailColumnCombo.getValue(),
                skipDuplicates
        );
        
        close();
        onImport.accept(importData);
    }
    
    private void showError(String message) {
        // For now, just add error as paragraph - in real app would use notification
        content.add(new Paragraph("Error: " + message));
    }
}