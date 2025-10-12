package com.dominikdorn.javavienna.portal.security.util;

import com.dominikdorn.javavienna.portal.security.data.KeycloakUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class UserUtil {
    public static Optional<KeycloakUser> getCurrentUser() {
        try {
            return Optional.ofNullable(SecurityContextHolder.getContext())
                    .map(SecurityContext::getAuthentication)
                    .filter(Authentication::isAuthenticated)
                    .map(Authentication::getPrincipal)
                    .map(KeycloakUser.class::cast);
        } catch (ClassCastException e) {
            // Principal is not a KeycloakUser
            return Optional.empty();
        }
    }
}
