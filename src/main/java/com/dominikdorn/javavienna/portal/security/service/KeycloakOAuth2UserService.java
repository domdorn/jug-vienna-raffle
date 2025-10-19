package com.dominikdorn.javavienna.portal.security.service;

import com.dominikdorn.javavienna.portal.security.data.KeycloakUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class KeycloakOAuth2UserService extends OidcUserService {

    private static final Logger log = LoggerFactory.getLogger(KeycloakOAuth2UserService.class);
    private static final Marker SENSITIVE = MarkerFactory.getMarker("SENSITIVE");

    @Override
    public OidcUser loadUser(final OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        final OidcUser oidcUser = super.loadUser(userRequest);

        final var realmRoles = this.findRoles(oidcUser.getAuthorities());
        final Collection<? extends GrantedAuthority> mappedAuthorities = realmRoles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();

        // Extract role names without ROLE_ prefix for the user's roles set
        final Set<String> roleNames = realmRoles.stream()
                .map(role -> role.startsWith("ROLE_") ? role.substring(5) : role)
                .collect(Collectors.toSet());

        final var user = new KeycloakUser();
        user.setId(oidcUser.getUserInfo().getSubject());
        user.setEmail(oidcUser.getEmail());
        user.setFirstName(oidcUser.getGivenName());
        user.setLastName(oidcUser.getFamilyName());
        user.setAuthorities(mappedAuthorities);
        user.setRoles(roleNames);

        user.setIdToken(oidcUser.getIdToken());
        user.setSessionId(oidcUser.getAttribute("sid"));
        user.setSubject(oidcUser.getSubject());
        user.setIssuer(oidcUser.getIssuer());
        user.setClaims(oidcUser.getClaims());
        user.setAvatarUrl((String) oidcUser.getAttributes().get("picture"));

        log.debug(SENSITIVE, "User authenticated with authorities: {}", user.getAuthorities());

        return user;
    }

    private List<String> findRoles(final Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream()
                .filter(OidcUserAuthority.class::isInstance)
                .map(OidcUserAuthority.class::cast)
                .findFirst()
                .map(this::extractRoles)
                .orElseGet(Collections::emptyList)
                .stream()
                .filter(Objects::nonNull)
                .map(this::mapToSpringSecurityRole)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private List<String> extractRoles(final OidcUserAuthority oauthAuthority) {
        List<String> roles = new ArrayList<>();

        // Try to extract from realm_access.roles
        roles.addAll(extractRealmRoles(oauthAuthority));

        // Also extract from groups claim
        roles.addAll(extractGroupRoles(oauthAuthority));

        return roles;
    }

    @SuppressWarnings("unchecked")
    private List<String> extractRealmRoles(final OidcUserAuthority oauthAuthority) {
        return Optional.ofNullable(oauthAuthority.getUserInfo().getClaimAsMap("realm_access"))
                .map(realm -> (Collection<String>) realm.get("roles"))
                .stream()
                .flatMap(Collection::stream)
                .toList();
    }

    @SuppressWarnings("unchecked")
    private List<String> extractGroupRoles(final OidcUserAuthority oauthAuthority) {
        Object groupsClaim = oauthAuthority.getUserInfo().getClaim("groups");
        if (groupsClaim instanceof Collection) {
            return ((Collection<String>) groupsClaim).stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private String mapToSpringSecurityRole(String role) {
        // Map Keycloak group names to Spring Security roles
        if ("meetup-admin".equals(role)) {
            return "ROLE_ADMIN";
        }
        // If it doesn't start with ROLE_, add the prefix
        if (!role.startsWith("ROLE_")) {
            return "ROLE_" + role.toUpperCase();
        }
        return role;
    }
}
