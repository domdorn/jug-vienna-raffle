package com.dominikdorn.javavienna.portal.adapter.in.views.debug;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import jakarta.annotation.security.RolesAllowed;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.security.data.KeycloakUser;
import com.dominikdorn.javavienna.portal.security.util.UserUtil;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.details.DetailsVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

@PageTitle("Auth Debug Info")
@Route(value = "debug/auth", layout = MainLayout.class)
@RolesAllowed("ADMIN")
@ConditionalOnProperty(
    name = "app.debug.auth-view-enabled",
    havingValue = "true",
    matchIfMissing = false)
public class AuthDebugView extends VerticalLayout {

  private static final DateTimeFormatter DATE_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());
  private static final org.slf4j.Logger logger =
      org.slf4j.LoggerFactory.getLogger(AuthDebugView.class);
  private static final org.slf4j.Marker AUDIT = org.slf4j.MarkerFactory.getMarker("AUDIT");

  private final Environment environment;
  private final Clock clock;

  public AuthDebugView(Environment environment, Clock clock) {
    this.environment = environment;
    this.clock = clock;

    setWidthFull();
    setPadding(true);
    setSpacing(true);
    setDefaultHorizontalComponentAlignment(Alignment.START);

    // Add warning banner
    add(createWarningBanner());

    H1 title = new H1("Authentication Debug Information");
    title.addClassNames(LumoUtility.Margin.Bottom.LARGE);
    add(title);

    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    Optional<KeycloakUser> currentUser = UserUtil.getCurrentUser();

    // Audit logging
    String username =
        authentication != null && authentication.isAuthenticated()
            ? authentication.getName()
            : "anonymous";
    String activeProfiles = String.join(", ", environment.getActiveProfiles());
    logger.info(
        AUDIT,
        "Auth debug view accessed by user='{}' with profiles=[{}] from IP={}",
        username,
        activeProfiles,
        com.vaadin.flow.server.VaadinService.getCurrentRequest() != null
            ? com.vaadin.flow.server.VaadinService.getCurrentRequest().getRemoteAddr()
            : "unknown");

    if (authentication == null
        || !authentication.isAuthenticated()
        || authentication.getPrincipal().equals("anonymousUser")) {
      add(createNotAuthenticatedSection());
    } else {
      add(createAuthenticatedSection(authentication, currentUser));
    }
  }

  private Component createWarningBanner() {
    Div banner = new Div();
    banner.setWidthFull();
    banner
        .getStyle()
        .set("background-color", "var(--lumo-error-color-10pct)")
        .set("border-left", "4px solid var(--lumo-error-color)")
        .set("padding", "1rem")
        .set("margin-bottom", "1.5rem");

    H3 warningTitle = new H3("⚠️ DEBUG VIEW - NOT FOR PRODUCTION USE");
    warningTitle
        .getStyle()
        .set("color", "var(--lumo-error-text-color)")
        .set("margin", "0 0 0.5rem 0");

    Paragraph warningText = new Paragraph();
    warningText.getStyle().set("margin", "0");

    String activeProfiles = String.join(", ", environment.getActiveProfiles());
    String profileText = activeProfiles.isEmpty() ? "default" : activeProfiles;

    warningText.setText(
        "This view exposes sensitive authentication information and should only be enabled in "
            + "controlled development/test environments. Current active profiles: "
            + profileText
            + ". "
            + "Access to this view is logged for security auditing.");

    banner.add(warningTitle, warningText);
    return banner;
  }

  private Component createNotAuthenticatedSection() {
    Div container = new Div();
    container.addClassNames(
        LumoUtility.Padding.LARGE,
        LumoUtility.Background.CONTRAST_5,
        LumoUtility.BorderRadius.MEDIUM);

    H2 status = new H2("Not Authenticated");
    status.addClassNames(LumoUtility.TextColor.ERROR);

    Paragraph info =
        new Paragraph(
            "You are not currently authenticated. Please log in to see your authentication details.");

    Anchor loginLink = new Anchor("/oauth2/authorization/keycloak", "Login with Keycloak");
    loginLink.addClassNames(LumoUtility.FontSize.LARGE);

    container.add(status, info, loginLink);
    return container;
  }

  private Component createAuthenticatedSection(
      Authentication authentication, Optional<KeycloakUser> currentUser) {
    VerticalLayout container = new VerticalLayout();
    container.setWidthFull();
    container.setSpacing(true);
    container.setPadding(false);
    container.setDefaultHorizontalComponentAlignment(Alignment.START);

    // Basic Authentication Info
    container.add(createBasicInfoSection(authentication, currentUser));

    // Roles and Authorities
    container.add(createRolesSection(authentication));

    // Token Details
    if (currentUser.isPresent() && currentUser.get().getIdToken() != null) {
      container.add(createTokenDetailsSection(currentUser.get()));
    }

    // All Claims
    if (currentUser.isPresent() && currentUser.get().getClaims() != null) {
      container.add(createClaimsSection(currentUser.get()));
    }

    // Meetup-specific attributes
    if (currentUser.isPresent()) {
      Component meetupSection = createMeetupAttributesSection(currentUser.get());
      if (meetupSection != null) {
        container.add(meetupSection);
      }
    }

    return container;
  }

  private Component createBasicInfoSection(
      Authentication authentication, Optional<KeycloakUser> currentUser) {
    Details details = new Details("Basic Information");
    details.setOpened(true);
    details.addThemeVariants(DetailsVariant.FILLED);
    details.setWidthFull();

    VerticalLayout content = new VerticalLayout();
    content.setWidthFull();
    content.setPadding(true);
    content.setSpacing(true);

    content.add(createInfoRow("Authenticated", "Yes", true));
    content.add(
        createInfoRow("Principal Type", authentication.getPrincipal().getClass().getSimpleName()));
    content.add(createInfoRow("Authentication Type", authentication.getClass().getSimpleName()));

    if (currentUser.isPresent()) {
      KeycloakUser user = currentUser.get();
      content.add(createInfoRow("Name", user.getName()));
      content.add(createInfoRow("Email", user.getEmail()));
      content.add(createInfoRow("User ID", user.getId()));
      content.add(createInfoRow("Subject", user.getSubject()));

      // Try to get username from claims
      if (user.getClaims() != null && user.getClaims().containsKey("preferred_username")) {
        content.add(createInfoRow("Username", user.getClaims().get("preferred_username")));
      }
    }

    details.add(content);
    return details;
  }

  private Component createRolesSection(Authentication authentication) {
    Details details = new Details("Roles and Authorities");
    details.setOpened(true);
    details.addThemeVariants(DetailsVariant.FILLED);
    details.setWidthFull();

    VerticalLayout content = new VerticalLayout();
    content.setWidthFull();
    content.setPadding(true);
    content.setSpacing(true);

    // Authorities
    List<String> authorities =
        authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .sorted()
            .collect(Collectors.toList());

    if (!authorities.isEmpty()) {
      H4 authHeader = new H4("Granted Authorities:");
      content.add(authHeader);

      UnorderedList authList = new UnorderedList();
      authorities.forEach(
          auth -> {
            ListItem item = new ListItem(auth);
            if (auth.startsWith("ROLE_")) {
              item.addClassNames(LumoUtility.FontWeight.SEMIBOLD);
            }
            authList.add(item);
          });
      content.add(authList);
    }

    // Roles only (without ROLE_ prefix)
    List<String> roles =
        authorities.stream()
            .filter(auth -> auth.startsWith("ROLE_"))
            .map(auth -> auth.substring(5))
            .sorted()
            .collect(Collectors.toList());

    if (!roles.isEmpty()) {
      H4 rolesHeader = new H4("Roles (without prefix):");
      content.add(rolesHeader);

      UnorderedList rolesList = new UnorderedList();
      roles.forEach(role -> rolesList.add(new ListItem(role)));
      content.add(rolesList);
    }

    details.add(content);
    return details;
  }

  private Component createTokenDetailsSection(KeycloakUser user) {
    Details details = new Details("Token Information");
    details.addThemeVariants(DetailsVariant.FILLED);
    details.setWidthFull();

    VerticalLayout content = new VerticalLayout();
    content.setWidthFull();
    content.setPadding(true);
    content.setSpacing(true);

    OidcIdToken idToken = user.getIdToken();

    content.add(createInfoRow("Token ID (jti)", idToken.getClaim("jti")));
    content.add(createInfoRow("Subject", idToken.getSubject()));
    content.add(createInfoRow("Issuer", idToken.getIssuer().toString()));
    content.add(createInfoRow("Audience", String.join(", ", idToken.getAudience())));

    if (idToken.getIssuedAt() != null) {
      content.add(createInfoRow("Issued At", DATE_FORMATTER.format(idToken.getIssuedAt())));
    }

    if (idToken.getExpiresAt() != null) {
      content.add(createInfoRow("Expires At", DATE_FORMATTER.format(idToken.getExpiresAt())));

      boolean isExpired = Instant.now(clock).isAfter(idToken.getExpiresAt());
      content.add(createInfoRow("Token Expired", isExpired ? "Yes" : "No", isExpired));
    }

    if (idToken.getClaim("session_state") != null) {
      content.add(createInfoRow("Session State", idToken.getClaim("session_state")));
    }

    details.add(content);
    return details;
  }

  private Component createClaimsSection(KeycloakUser user) {
    Details details = new Details("All Token Claims");
    details.addThemeVariants(DetailsVariant.FILLED);
    details.setWidthFull();

    Grid<Map.Entry<String, Object>> grid = new Grid<>();
    grid.setWidthFull();
    grid.setHeight("400px");
    grid.addColumn(Map.Entry::getKey).setHeader("Claim").setSortable(true).setAutoWidth(true);
    grid.addColumn(entry -> formatClaimValue(entry.getValue()))
        .setHeader("Value")
        .setAutoWidth(true);

    List<Map.Entry<String, Object>> claims = new ArrayList<>(user.getClaims().entrySet());
    claims.sort(Map.Entry.comparingByKey());
    grid.setItems(claims);

    details.add(grid);
    return details;
  }

  private Component createInfoRow(String label, Object value) {
    return createInfoRow(label, value, false);
  }

  private Component createInfoRow(String label, Object value, boolean highlight) {
    Div row = new Div();
    row.setWidthFull();
    row.getStyle()
        .set("display", "flex")
        .set("align-items", "flex-start")
        .set("gap", "1rem")
        .set("padding", "0.5rem 0")
        .set("border-bottom", "1px solid var(--lumo-contrast-10pct)");

    Span labelSpan = new Span(label + ":");
    labelSpan
        .getStyle()
        .set("font-weight", "600")
        .set("min-width", "200px")
        .set("flex-shrink", "0");

    Span valueSpan = new Span(String.valueOf(value != null ? value : "N/A"));
    valueSpan.getStyle().set("word-break", "break-word").set("flex-grow", "1");

    if (highlight) {
      valueSpan.getStyle().set("color", "var(--lumo-success-text-color)").set("font-weight", "600");
    }

    row.add(labelSpan, valueSpan);
    return row;
  }

  private String formatClaimValue(Object value) {
    if (value == null) {
      return "null";
    } else if (value instanceof Collection) {
      return ((Collection<?>) value)
          .stream().map(Object::toString).collect(Collectors.joining(", "));
    } else if (value instanceof Map) {
      return formatMap((Map<?, ?>) value);
    } else if (value instanceof Instant) {
      return DATE_FORMATTER.format((Instant) value);
    } else {
      return value.toString();
    }
  }

  private String formatMap(Map<?, ?> map) {
    return map.entrySet().stream()
        .map(e -> e.getKey() + ": " + formatClaimValue(e.getValue()))
        .collect(Collectors.joining(", ", "{", "}"));
  }

  private Component createMeetupAttributesSection(KeycloakUser user) {
    // Check if user has any Meetup-related claims
    Map<String, Object> meetupClaims =
        user.getClaims().entrySet().stream()
            .filter(
                e ->
                    e.getKey().toLowerCase().contains("meetup")
                        || e.getKey().equals("memberUrl")
                        || e.getKey().equals("memberPhotoUrl")
                        || e.getKey().equals("isMember")
                        || e.getKey().equals("isOrganizer")
                        || e.getKey().equals("isCoorganizer")
                        || e.getKey().equals("isAsstOrganizer")
                        || e.getKey().equals("isEventOrganizer")
                        || e.getKey().equals("meetupRole")
                        || e.getKey().equals("meetupLeadershipTeam"))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

    if (meetupClaims.isEmpty()) {
      return null;
    }

    Details details = new Details("Meetup Integration");
    details.addThemeVariants(DetailsVariant.FILLED);
    details.setWidthFull();

    VerticalLayout content = new VerticalLayout();
    content.setWidthFull();
    content.setPadding(true);
    content.setSpacing(true);

    // Sort claims for consistent display
    List<Map.Entry<String, Object>> sortedClaims = new ArrayList<>(meetupClaims.entrySet());
    sortedClaims.sort(Map.Entry.comparingByKey());

    for (Map.Entry<String, Object> claim : sortedClaims) {
      String label = formatMeetupClaimLabel(claim.getKey());
      Object value = claim.getValue();
      boolean highlight =
          "meetupRole".equals(claim.getKey()) || "true".equals(String.valueOf(value));
      content.add(createInfoRow(label, value, highlight));
    }

    details.add(content);
    return details;
  }

  private String formatMeetupClaimLabel(String claimKey) {
    switch (claimKey) {
      case "meetupRole":
        return "Meetup Role";
      case "meetupLeadershipTeam":
        return "Leadership Team Member";
      case "isMember":
        return "Is Member";
      case "isOrganizer":
        return "Is Organizer";
      case "isCoorganizer":
        return "Is Co-organizer";
      case "isAsstOrganizer":
        return "Is Assistant Organizer";
      case "isEventOrganizer":
        return "Is Event Organizer";
      case "memberUrl":
        return "Member URL";
      case "memberPhotoUrl":
        return "Member Photo URL";
      default:
        // Convert camelCase to Title Case
        return claimKey.replaceAll("([a-z])([A-Z])", "$1 $2").substring(0, 1).toUpperCase()
            + claimKey.replaceAll("([a-z])([A-Z])", "$1 $2").substring(1);
    }
  }
}
