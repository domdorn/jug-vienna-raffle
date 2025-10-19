package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.location.DisplayLocationListUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.location.CreateLocationUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.location.UpdateLocationUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.location.DeleteLocationUseCase;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.usecase.admin.location.dto.LocationListAdminViewData;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.ComponentEvent;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.ComponentEventListener;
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
import com.vaadin.flow.component.checkbox.Checkbox;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.dialog.Dialog;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.grid.Grid;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.H2;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.H3;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.html.Span;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.icon.Icon;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.icon.VaadinIcon;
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
import com.vaadin.flow.component.textfield.NumberField;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.textfield.TextArea;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.component.textfield.TextField;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.data.binder.Binder;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.data.binder.ValidationException;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import com.vaadin.flow.router.Menu;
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
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;
import org.vaadin.lineawesome.LineAwesomeIconUrl;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;

import java.util.List;
import com.dominikdorn.javavienna.portal.security.Roles;
import jakarta.annotation.security.RolesAllowed;
import com.dominikdorn.javavienna.portal.security.Roles;

@Route(value = "admin/locations", layout = MainLayout.class)
@PageTitle("Locations")
@Menu(order = 4, icon = LineAwesomeIconUrl.MAP_MARKER_ALT_SOLID, title = "Locations")
@RolesAllowed(Roles.ADMIN)
public class LocationsView extends VerticalLayout {

    private final Grid<LocationListAdminViewData.LocationAdminItem> locationGrid = new Grid<>(LocationListAdminViewData.LocationAdminItem.class);
    private final TextField searchField = new TextField();
    private final DisplayLocationListUseCase displayLocationListUseCase;
    private final CreateLocationUseCase createLocationUseCase;
    private final UpdateLocationUseCase updateLocationUseCase;
    private final DeleteLocationUseCase deleteLocationUseCase;
    private List<LocationListAdminViewData.LocationAdminItem> allLocations;

    public LocationsView(DisplayLocationListUseCase displayLocationListUseCase,
                        CreateLocationUseCase createLocationUseCase,
                        UpdateLocationUseCase updateLocationUseCase,
                        DeleteLocationUseCase deleteLocationUseCase) {
        this.displayLocationListUseCase = displayLocationListUseCase;
        this.createLocationUseCase = createLocationUseCase;
        this.updateLocationUseCase = updateLocationUseCase;
        this.deleteLocationUseCase = deleteLocationUseCase;

        // Breadcrumb navigation
        HorizontalLayout breadcrumb = new HorizontalLayout();
        breadcrumb.addClassName("breadcrumb");
        breadcrumb.getStyle().set("padding", "var(--lumo-space-s) var(--lumo-space-m)");
        breadcrumb.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        
        Span adminText = new Span("Admin");
        adminText.getStyle().set("color", "var(--lumo-primary-text-color)");
        
        Span separator = new Span("/");
        separator.getStyle().set("margin", "0 var(--lumo-space-s)");
        
        Span currentPage = new Span("Locations");
        currentPage.getStyle().set("color", "var(--lumo-secondary-text-color)");
        
        breadcrumb.add(adminText, separator, currentPage);

        H2 header = new H2("Locations");
        header.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.MEDIUM);

        configureGrid();
        configureSearch();

        Button addButton = new Button("Add Location", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openLocationDialog(null));

        HorizontalLayout toolbar = new HorizontalLayout(searchField, addButton);
        toolbar.setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        toolbar.expand(searchField);

        add(breadcrumb, header, toolbar, locationGrid);
        setSizeFull();

        refreshLocations();
    }

    private void configureGrid() {
        locationGrid.removeAllColumns();
        
        // Name column
        locationGrid.addColumn(LocationListAdminViewData.LocationAdminItem::name)
            .setHeader("Name")
            .setAutoWidth(true)
            .setSortable(true);
            
        // Address column
        locationGrid.addColumn(LocationListAdminViewData.LocationAdminItem::getFullAddress)
            .setHeader("Address")
            .setAutoWidth(true);
            
        // Default location indicator
        locationGrid.addColumn(new ComponentRenderer<>(location -> {
            if (location.isDefault()) {
                Icon icon = VaadinIcon.CHECK_CIRCLE.create();
                icon.setColor("var(--lumo-success-color)");
                icon.setTooltipText("Default Location");
                return icon;
            }
            return new Span();
        }))
            .setHeader("Default")
            .setAutoWidth(true)
            .setFlexGrow(0);
            
        // Meetup Venue ID
        locationGrid.addColumn(location -> 
            location.meetupVenueId() != null ? location.meetupVenueId() : "")
            .setHeader("Meetup ID")
            .setAutoWidth(true);

        // Actions column
        locationGrid.addColumn(new ComponentRenderer<>(location -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.setSpacing(false);
            
            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> openLocationDialog(location));
            editButton.setTooltipText("Edit Location");
            
            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            deleteButton.addClickListener(e -> confirmDelete(location));
            deleteButton.setTooltipText("Delete Location");
            deleteButton.setEnabled(!location.isDefault()); // Can't delete default location
            
            actions.add(editButton, deleteButton);
            return actions;
        }))
            .setHeader("Actions")
            .setAutoWidth(true)
            .setFlexGrow(0);

        locationGrid.setWidthFull();
        locationGrid.getStyle().set("flex-grow", "1");
    }

    private void configureSearch() {
        searchField.setPlaceholder("Search locations...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterLocations(e.getValue()));
        searchField.setWidthFull();
    }

    private void filterLocations(String searchTerm) {
        if (allLocations == null) {
            return;
        }
        
        if (searchTerm == null || searchTerm.isEmpty()) {
            locationGrid.setItems(allLocations);
        } else {
            String lowerSearchTerm = searchTerm.toLowerCase();
            List<LocationListAdminViewData.LocationAdminItem> filtered = allLocations.stream()
                .filter(location -> 
                    (location.name() != null && location.name().toLowerCase().contains(lowerSearchTerm)) ||
                    (location.address() != null && location.address().toLowerCase().contains(lowerSearchTerm)) ||
                    (location.city() != null && location.city().toLowerCase().contains(lowerSearchTerm)) ||
                    (location.country() != null && location.country().toLowerCase().contains(lowerSearchTerm))
                )
                .toList();
            locationGrid.setItems(filtered);
        }
    }

    private void refreshLocations() {
        LocationListAdminViewData data = displayLocationListUseCase.execute();
        allLocations = data.locations();
        filterLocations(searchField.getValue());
    }

    private void openLocationDialog(LocationListAdminViewData.LocationAdminItem location) {
        LocationDialog dialog = new LocationDialog(location, createLocationUseCase, updateLocationUseCase);
        dialog.addSaveListener(e -> {
            refreshLocations();
            Notification.show("Location saved successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });
        dialog.open();
    }

    private void confirmDelete(LocationListAdminViewData.LocationAdminItem location) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirm Delete");
        
        VerticalLayout content = new VerticalLayout();
        content.add(new Span("Are you sure you want to delete the location '" + location.name() + "'?"));
        confirmDialog.add(content);
        
        Button deleteButton = new Button("Delete", e -> {
            try {
                DeleteLocationUseCase.Input input = new DeleteLocationUseCase.Input(location.id());
                DeleteLocationUseCase.Result result = deleteLocationUseCase.execute(input);
                if (result.success()) {
                    refreshLocations();
                    Notification.show("Location deleted successfully", 3000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    confirmDialog.close();
                } else {
                    throw new RuntimeException(result.errorMessage());
                }
            } catch (Exception ex) {
                Notification.show("Error deleting location: " + ex.getMessage(), 5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        deleteButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        
        Button cancelButton = new Button("Cancel", e -> confirmDialog.close());
        
        confirmDialog.getFooter().add(cancelButton, deleteButton);
        confirmDialog.open();
    }

    // Inner class for Location Dialog
    private static class LocationDialog extends Dialog {
        private final Binder<LocationFormBean> binder = new Binder<>(LocationFormBean.class);
        private final CreateLocationUseCase createLocationUseCase;
        private final UpdateLocationUseCase updateLocationUseCase;
        private final LocationListAdminViewData.LocationAdminItem location;
        
        public LocationDialog(LocationListAdminViewData.LocationAdminItem location,
                            CreateLocationUseCase createLocationUseCase,
                            UpdateLocationUseCase updateLocationUseCase) {
            this.location = location;
            this.createLocationUseCase = createLocationUseCase;
            this.updateLocationUseCase = updateLocationUseCase;
            
            setHeaderTitle(location == null ? "Add Location" : "Edit Location");
            setModal(true);
            setDraggable(true);
            setResizable(true);
            setWidth("600px");
            
            add(createForm());
            
            Button saveButton = new Button("Save", e -> save());
            saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            
            Button cancelButton = new Button("Cancel", e -> close());
            
            getFooter().add(cancelButton, saveButton);
            
            if (location != null) {
                populateForm();
            }
        }
        
        private FormLayout createForm() {
            FormLayout form = new FormLayout();
            
            TextField nameField = new TextField("Name");
            nameField.setRequiredIndicatorVisible(true);
            binder.forField(nameField)
                .asRequired("Name is required")
                .bind(LocationFormBean::getName, LocationFormBean::setName);
            
            TextField addressField = new TextField("Address");
            binder.bind(addressField, LocationFormBean::getAddress, LocationFormBean::setAddress);
            
            TextField cityField = new TextField("City");
            binder.bind(cityField, LocationFormBean::getCity, LocationFormBean::setCity);
            
            TextField postalCodeField = new TextField("Postal Code");
            binder.bind(postalCodeField, LocationFormBean::getPostalCode, LocationFormBean::setPostalCode);
            
            TextField countryField = new TextField("Country");
            binder.bind(countryField, LocationFormBean::getCountry, LocationFormBean::setCountry);
            
            NumberField latitudeField = new NumberField("Latitude");
            latitudeField.setStep(0.000001);
            binder.bind(latitudeField, LocationFormBean::getLatitude, LocationFormBean::setLatitude);
            
            NumberField longitudeField = new NumberField("Longitude");
            longitudeField.setStep(0.000001);
            binder.bind(longitudeField, LocationFormBean::getLongitude, LocationFormBean::setLongitude);
            
            TextField meetupVenueIdField = new TextField("Meetup Venue ID");
            binder.bind(meetupVenueIdField, LocationFormBean::getMeetupVenueId, LocationFormBean::setMeetupVenueId);
            
            TextArea directionsArea = new TextArea("Directions");
            directionsArea.setMaxLength(1000);
            binder.bind(directionsArea, LocationFormBean::getDirections, LocationFormBean::setDirections);
            
            TextArea accessNotesArea = new TextArea("Access Notes");
            accessNotesArea.setMaxLength(1000);
            binder.bind(accessNotesArea, LocationFormBean::getAccessNotes, LocationFormBean::setAccessNotes);
            
            Checkbox isDefaultCheckbox = new Checkbox("Default Location");
            binder.bind(isDefaultCheckbox, LocationFormBean::isDefault, LocationFormBean::setDefault);
            
            form.add(nameField, addressField, cityField, postalCodeField, countryField, 
                    latitudeField, longitudeField, meetupVenueIdField);
            form.add(directionsArea, 2);
            form.add(accessNotesArea, 2);
            form.add(isDefaultCheckbox, 2);
            
            form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
            );
            
            return form;
        }
        
        private void populateForm() {
            LocationFormBean bean = new LocationFormBean();
            bean.setName(location.name());
            bean.setAddress(location.address());
            bean.setCity(location.city());
            bean.setPostalCode(location.postalCode());
            bean.setCountry(location.country());
            bean.setLatitude(location.latitude());
            bean.setLongitude(location.longitude());
            bean.setMeetupVenueId(location.meetupVenueId());
            bean.setDirections(location.directions());
            bean.setAccessNotes(location.accessNotes());
            bean.setDefault(location.isDefault());
            binder.setBean(bean);
        }
        
        private void save() {
            try {
                LocationFormBean bean = new LocationFormBean();
                binder.writeBean(bean);
                
                if (location == null) {
                    // Create new location
                    CreateLocationUseCase.Input input = new CreateLocationUseCase.Input(
                        bean.getMeetupVenueId(),
                        bean.getName(),
                        bean.getAddress(),
                        bean.getCity(),
                        bean.getCountry(),
                        bean.getPostalCode(),
                        bean.getLatitude(),
                        bean.getLongitude(),
                        bean.getDirections(),
                        bean.getAccessNotes(),
                        bean.isDefault()
                    );
                    CreateLocationUseCase.Result result = createLocationUseCase.execute(input);
                    if (!result.success()) {
                        throw new RuntimeException(result.errorMessage());
                    }
                } else {
                    // Update existing location
                    UpdateLocationUseCase.Input input = new UpdateLocationUseCase.Input(
                        location.id(),
                        bean.getName(),
                        bean.getAddress(),
                        bean.getCity(),
                        bean.getCountry(),
                        bean.getPostalCode(),
                        bean.getLatitude(),
                        bean.getLongitude(),
                        bean.getDirections(),
                        bean.getAccessNotes(),
                        bean.isDefault()
                    );
                    UpdateLocationUseCase.Result result = updateLocationUseCase.execute(input);
                    if (!result.success()) {
                        throw new RuntimeException(result.errorMessage());
                    }
                }
                
                fireEvent(new SaveEvent(this));
                close();
            } catch (ValidationException e) {
                Notification.show("Please check the form for errors", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        }
        
        public void addSaveListener(ComponentEventListener<SaveEvent> listener) {
            addListener(SaveEvent.class, listener);
        }
        
        public static class SaveEvent extends ComponentEvent<LocationDialog> {
            public SaveEvent(LocationDialog source) {
                super(source, false);
            }
        }
    }
    
    // Form bean for location data binding
    private static class LocationFormBean {
        private String name;
        private String address;
        private String city;
        private String postalCode;
        private String country;
        private Double latitude;
        private Double longitude;
        private String meetupVenueId;
        private String directions;
        private String accessNotes;
        private boolean isDefault;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        
        public String getPostalCode() { return postalCode; }
        public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
        
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
        
        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }
        
        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
        
        public String getMeetupVenueId() { return meetupVenueId; }
        public void setMeetupVenueId(String meetupVenueId) { this.meetupVenueId = meetupVenueId; }
        
        public String getDirections() { return directions; }
        public void setDirections(String directions) { this.directions = directions; }
        
        public String getAccessNotes() { return accessNotes; }
        public void setAccessNotes(String accessNotes) { this.accessNotes = accessNotes; }
        
        public boolean isDefault() { return isDefault; }
        public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
    }
}