package com.dominikdorn.javavienna.portal.adapter.in.views.countries;

import com.dominikdorn.javavienna.portal.domain.model.CountryRecord;
import com.dominikdorn.javavienna.portal.application.service.CountryService;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;


@AnonymousAllowed
@Route("country-list")
public class CountryListView extends VerticalLayout {

    private final Grid<CountryRecord> grid = new Grid<>(CountryRecord.class);

    public CountryListView(CountryService countryService) {

        var filterField = new TextField();
        filterField.setPlaceholder("Filter by name");
        filterField.setValueChangeMode(ValueChangeMode.EAGER);
        filterField.addValueChangeListener(event -> {
            grid.setItems(countryService.searchCountriesByPrefix(event.getValue()));
        });

        grid.setItems(countryService.fetchCountryList());
        add(filterField, grid);
        setSizeFull();
    }
}
