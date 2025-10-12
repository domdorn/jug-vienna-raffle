package com.dominikdorn.javavienna.portal.adapter.in.views.impressum;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

@Route(value = "impressum", layout = MainLayout.class)
@PageTitle("Impressum")
@AnonymousAllowed
public class ImpressumView extends VerticalLayout {

    public ImpressumView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 title = new H1("Impressum");
        title.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.MEDIUM);

        // Publisher section
        Div publisherSection = createSection(
            "Herausgeber",
            "Java Student User Group",
            "Döblerhofstraße 10/128",
            "A-1030 Wien",
            "ZVR-Zahl: 633642864"
        );

        // Technical implementation section
        Div technicalSection = createSection(
            "Technische Umsetzung",
            "Dominik Dorn",
            "greyflower GmbH",
            "Döblerhofstraße 10/128",
            "A-1030 Wien"
        );

        add(title, publisherSection, technicalSection);
    }

    private Div createSection(String heading, String... lines) {
        Div section = new Div();
        section.addClassName(LumoUtility.Margin.Bottom.LARGE);

        H2 h2 = new H2(heading);
        h2.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.SMALL);
        section.add(h2);

        for (String line : lines) {
            Paragraph p = new Paragraph(line);
            p.addClassName(LumoUtility.Margin.NONE);
            section.add(p);
        }

        return section;
    }
}
