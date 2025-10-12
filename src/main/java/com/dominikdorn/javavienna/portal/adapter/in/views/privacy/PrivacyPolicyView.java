package com.dominikdorn.javavienna.portal.adapter.in.views.privacy;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

@Route(value = "privacy-policy", layout = MainLayout.class)
@PageTitle("Privacy Policy | Datenschutzerklärung")
@AnonymousAllowed
public class PrivacyPolicyView extends VerticalLayout {

    public PrivacyPolicyView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        setMaxWidth("900px");
        getStyle().set("margin", "0 auto");

        H1 title = new H1("Datenschutzerklärung");
        title.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.MEDIUM);

        Paragraph intro = new Paragraph(
            "Diese Datenschutzerklärung klärt Sie über die Art, den Umfang und Zweck der " +
            "Verarbeitung von personenbezogenen Daten (nachfolgend kurz \"Daten\") innerhalb unseres " +
            "Onlineangebotes und der mit ihm verbundenen Webseiten, Funktionen und Inhalte auf. " +
            "Die verwendeten Begrifflichkeiten wie \\\"Verarbeitung\\\" oder \\\"Verantwortlicher\\\" " +
            "werden entsprechend der Definitionen im Art. 4 der Datenschutzgrundverordnung (DSGVO) verwendet."
        );

        // Access Data Section
        Div accessDataSection = createSection(
            "Zugriffsdaten (Access Data)",
            "Wir erheben auf Grundlage unserer berechtigten Interessen Daten über jeden Zugriff auf den Server. " +
            "Zu den Zugriffsdaten gehören:",
            new String[]{
                "Name der abgerufenen Webseite",
                "Datum und Uhrzeit des Abrufs",
                "Übertragene Datenmenge in Byte",
                "Quelle/Verweis, von welchem Sie auf die Seite gelangten",
                "Verwendeter Browser",
                "Verwendetes Betriebssystem",
                "Verwendete IP-Adresse"
            },
            "Die Serverlogfiles werden für maximal 90 Tage gespeichert und anschließend gelöscht. " +
            "Die Speicherung der Daten erfolgt aus Sicherheitsgründen."
        );

        // Cookies Section
        Div cookiesSection = createSection(
            "Cookies",
            "\"Cookies\" sind kleine Dateien, die auf dem Rechner der Nutzer gespeichert werden. " +
            "Innerhalb der Cookies können unterschiedliche Angaben gespeichert werden. " +
            "Cookies dienen dazu, das Angebot nutzerfreundlicher, effektiver und sicherer zu machen.",
            null,
            "Cookies werden gesetzt wenn Sie sich einloggen. " +
            "Sie können Ihre Browser-Einstellung entsprechend Ihren Wünschen konfigurieren und die Annahme von Cookies ablehnen. " +
            "Dies kann jedoch die Funktionalität der Webseite einschränken."
        );

        // Meetup Integration Section
        Div meetupSection = createSection(
            "Integration mit Meetup",
            "Diese Webseite nutzt Keycloak als Identity Provider, welcher mit der Meetup API verbunden ist. " +
            "Folgende Daten werden dabei verarbeitet:",
            new String[]{
                "User ID (Meetup)",
                "Name",
                "E-Mail Adresse",
                "Profil URL",
                "Profilfoto URL",
                "Aktiver Membership Status"
            },
            "Diese Daten werden ausschließlich zur Authentifizierung und Autorisierung verwendet."
        );

        // Comments Section
        Div commentsSection = createSection(
            "Kommentare (Comments)",
            "Wenn Benutzer Kommentare hinterlassen, werden die Kommentare und deren Metadaten zeitlich unbegrenzt gespeichert. " +
            "Dies dient der automatischen Erkennung und Freigabe von Folgekommentaren. " +
            "Wenn Sie einen Kommentar hinterlassen, wird Ihre IP-Adresse an einen Spamschutzserver übertragen.",
            null,
            null
        );

        // User Rights Section
        Div userRightsSection = createSection(
            "Rechte der Nutzer",
            "Sie haben das Recht, eine Bestätigung darüber zu verlangen, ob betreffende Daten verarbeitet werden " +
            "und auf Auskunft über diese Daten sowie auf weitere Informationen und Kopie der Daten " +
            "entsprechend Art. 15 DSGVO.",
            null,
            "Sie haben das Recht, die Vervollständigung der Sie betreffenden Daten oder die Berichtigung " +
            "der Sie betreffenden unrichtigen Daten nach Art. 16 DSGVO zu verlangen."
        );

        add(title, intro, accessDataSection, cookiesSection, meetupSection, commentsSection, userRightsSection);
    }

    private Div createSection(String heading, String text, String[] listItems, String additionalText) {
        Div section = new Div();
        section.addClassName(LumoUtility.Margin.Bottom.LARGE);

        H2 h2 = new H2(heading);
        h2.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.SMALL);
        section.add(h2);

        if (text != null) {
            Paragraph p = new Paragraph(text);
            section.add(p);
        }

        if (listItems != null) {
            UnorderedList list = new UnorderedList();
            for (String item : listItems) {
                ListItem li = new ListItem(item);
                list.add(li);
            }
            section.add(list);
        }

        if (additionalText != null) {
            Paragraph p2 = new Paragraph(additionalText);
            section.add(p2);
        }

        return section;
    }
}
