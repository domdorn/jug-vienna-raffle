package com.dominikdorn.javavienna.portal.adapter.in.views;

import com.dominikdorn.javavienna.portal.security.data.KeycloakUser;
import com.dominikdorn.javavienna.portal.security.util.UserUtil;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.RouteBaseData;
import com.vaadin.flow.router.RouteConfiguration;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.apache.commons.io.IOUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

/**
 * The main view is a top-level placeholder for other views.
 */
@Layout
@AnonymousAllowed
public class MainLayout extends AppLayout {

    private H1 viewTitle;

    private final AuthenticationContext authenticationContext;

    protected final Log logger = LogFactory.getLog(getClass());

    public MainLayout(AuthenticationContext authenticationContext) {
        this.authenticationContext = authenticationContext;

        setPrimarySection(Section.DRAWER);
        addDrawerContent();
        addHeaderContent();
    }

    private void addHeaderContent() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu toggle");

        viewTitle = new H1();
        viewTitle.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE);

        addToNavbar(true, toggle, viewTitle);
    }

    private void addDrawerContent() {
        Span appName = new Span("Java Vienna Portal");
        appName.addClassNames(LumoUtility.FontWeight.SEMIBOLD, LumoUtility.FontSize.LARGE);
        Header header = new Header(appName);

        Scroller scroller = new Scroller(createNavigation());

        addToDrawer(header, scroller, createFooter());
    }

    private SideNav createNavigation() {
        SideNav nav = new SideNav();

        Optional<KeycloakUser> currentUser = UserUtil.getCurrentUser();
        boolean isAuthenticated = currentUser.isPresent();
        boolean isAdmin = isAuthenticated && currentUser.get().getRoles() != null && currentUser.get().getRoles().contains("ADMIN");

        // Menu items visible to everyone
        SideNavItem welcome = new SideNavItem("Welcome", "",
            new SvgIcon(LineAwesomeIconUrl.HOME_SOLID));
        nav.addItem(welcome);

        SideNavItem speakers = new SideNavItem("Speakers", "speakers",
            new SvgIcon(LineAwesomeIconUrl.USERS_SOLID));
        nav.addItem(speakers);

        SideNavItem companies = new SideNavItem("Companies", "companies",
            new SvgIcon(LineAwesomeIconUrl.BUILDING_SOLID));
        nav.addItem(companies);

        SideNavItem sponsors = new SideNavItem("Sponsors", "sponsors",
            new SvgIcon(LineAwesomeIconUrl.HAND_HOLDING_USD_SOLID));
        nav.addItem(sponsors);

        // External Meetup link
        SideNavItem meetup = new SideNavItem("Meetup.com");
        meetup.setPrefixComponent(new SvgIcon(LineAwesomeIconUrl.MEETUP));
        meetup.getElement().addEventListener("click", e -> {
            meetup.getUI().ifPresent(ui -> ui.getPage().open("https://www.meetup.com/java-Vienna/", "_blank"));
        });
        nav.addItem(meetup);

        SideNavItem impressum = new SideNavItem("Impressum", "impressum",
            new SvgIcon(LineAwesomeIconUrl.INFO_CIRCLE_SOLID));
        nav.addItem(impressum);

        SideNavItem privacyPolicy = new SideNavItem("Privacy Policy", "privacy-policy",
            new SvgIcon(LineAwesomeIconUrl.SHIELD_ALT_SOLID));
        nav.addItem(privacyPolicy);

        // Only show these items to authenticated users
        if (isAuthenticated) {
            SideNavItem events = new SideNavItem("Events", "events",
                new SvgIcon(LineAwesomeIconUrl.CALENDAR_SOLID));
            nav.addItem(events);

            // Call for Papers Section
            SideNavItem cfpSection = new SideNavItem("Call for Papers");
            cfpSection.setPrefixComponent(new SvgIcon(LineAwesomeIconUrl.MICROPHONE_SOLID));

            SideNavItem cfpDashboard = new SideNavItem("My Dashboard", "cfp/dashboard",
                new SvgIcon(LineAwesomeIconUrl.TACHOMETER_ALT_SOLID));
            cfpSection.addItem(cfpDashboard);

            SideNavItem cfpProfile = new SideNavItem("Speaker Profile", "cfp/speaker-profile",
                new SvgIcon(LineAwesomeIconUrl.USER_CIRCLE_SOLID));
            cfpSection.addItem(cfpProfile);

            SideNavItem cfpSubmit = new SideNavItem("Submit Proposal", "cfp/submit",
                new SvgIcon(LineAwesomeIconUrl.PLUS_CIRCLE_SOLID));
            cfpSection.addItem(cfpSubmit);

            nav.addItem(cfpSection);
        }

        // Debug Section (only show to admins)
        if (isAdmin) {
            SideNavItem debugSection = new SideNavItem("Debug");
            debugSection.setPrefixComponent(new SvgIcon(LineAwesomeIconUrl.BUG_SOLID));

            SideNavItem authDebug = new SideNavItem("Auth Info", "debug/auth",
                new SvgIcon(LineAwesomeIconUrl.USER_SECRET_SOLID));
            debugSection.addItem(authDebug);

            nav.addItem(debugSection);
        }

        // Admin Section (only show to admins)
        if (isAdmin) {
            SideNavItem adminSection = new SideNavItem("Admin");
            adminSection.setPrefixComponent(new SvgIcon(LineAwesomeIconUrl.USER_SHIELD_SOLID));

            // Get auto-generated menu entries and filter/add admin ones
            List<MenuEntry> menuEntries = MenuConfiguration.getMenuEntries();
            menuEntries.forEach(entry -> {
                if (entry.path() != null && entry.path().startsWith("admin/")) {
                    SideNavItem sideNavItem = createSideNavItem(entry);
                    adminSection.addItem(sideNavItem);
                }
            });

            // Add manually configured admin views
            SideNavItem eventsAdmin = new SideNavItem("Events", "admin/events",
                new SvgIcon(LineAwesomeIconUrl.CALENDAR_ALT_SOLID));
            adminSection.addItem(eventsAdmin);

            SideNavItem speakersAdmin = new SideNavItem("Speakers Management", "admin/speakers",
                new SvgIcon(LineAwesomeIconUrl.USER_TIE_SOLID));
            adminSection.addItem(speakersAdmin);

            SideNavItem prizeTemplates = new SideNavItem("Prize Templates", "admin/prize-templates",
                new SvgIcon(LineAwesomeIconUrl.GIFT_SOLID));
            adminSection.addItem(prizeTemplates);

            SideNavItem companiesAdmin = new SideNavItem("Companies", "admin/companies",
                new SvgIcon(LineAwesomeIconUrl.BUILDING_SOLID));
            adminSection.addItem(companiesAdmin);

            SideNavItem sponsorshipsAdmin = new SideNavItem("Sponsorships", "admin/sponsorships",
                new SvgIcon(LineAwesomeIconUrl.HAND_HOLDING_USD_SOLID));
            adminSection.addItem(sponsorshipsAdmin);

            SideNavItem speakerBadgesAdmin = new SideNavItem("Speaker Badges", "admin/speaker-badges",
                new SvgIcon(LineAwesomeIconUrl.MEDAL_SOLID));
            adminSection.addItem(speakerBadgesAdmin);

            SideNavItem cfpProposalsAdmin = new SideNavItem("CFP Proposals", "admin/cfp-proposals",
                new SvgIcon(LineAwesomeIconUrl.CLIPBOARD_LIST_SOLID));
            adminSection.addItem(cfpProposalsAdmin);

            nav.addItem(adminSection);
        }

        return nav;
    }

    private SideNavItem createSideNavItem(MenuEntry entry) {
        SideNavItem sideNavItem = entry.icon() != null
                ? new SideNavItem(entry.title(), entry.path(), new SvgIcon(entry.icon()))
                : new SideNavItem(entry.title(), entry.path());
        sideNavItem.setMatchNested(true);
        return sideNavItem;
    }


    public byte[] recoverImageFromUrl(String urlText) {
        try {
            URL url = new URL(urlText);
            try (InputStream is = url.openStream()) {
                return IOUtils.toByteArray(is);
            }
        } catch (IOException ioException) {
            logger.error(ioException.getMessage());
        }

        return null;
    }


    private Footer createFooter() {
        Footer layout = new Footer();

        Optional<KeycloakUser> maybeUser = UserUtil.getCurrentUser();
        if (maybeUser.isPresent()) {
            KeycloakUser user = maybeUser.get();

            Avatar avatar = new Avatar(user.getName());

            if (user.getAvatarUrl() != null) {
                StreamResource resource = new StreamResource("profile-pic",
                        () -> new ByteArrayInputStream(recoverImageFromUrl(user.getAvatarUrl())));

                avatar.setImageResource(resource);
            }

            avatar.setThemeName("xsmall");
            avatar.getElement().setAttribute("tabindex", "-1");

            MenuBar userMenu = new MenuBar();
            userMenu.setThemeName("tertiary-inline contrast");

            MenuItem userName = userMenu.addItem("");
            Div div = new Div();
            div.add(avatar);
            div.add(user.getName());
            div.add(new Icon("lumo", "dropdown"));
            div.addClassNames(LumoUtility.Display.FLEX, LumoUtility.AlignItems.CENTER, LumoUtility.Gap.SMALL);
            userName.add(div);
            userName.getSubMenu().addItem("Sign out", e -> authenticationContext.logout());

            layout.add(userMenu);
        } else {
            Anchor loginLink = new Anchor("/oauth2/authorization/keycloak", "Sign in");
            loginLink.getElement().setAttribute("router-ignore", true);
            layout.add(loginLink);
        }

        return layout;
    }

    @Override
    protected void afterNavigation() {
        super.afterNavigation();
        viewTitle.setText(getCurrentPageTitle());
    }

    private String getCurrentPageTitle() {
        return MenuConfiguration.getPageHeader(getContent()).orElse("");
    }
}
