package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.security.annotations.RequiresAdmin;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.junit.jupiter.api.Test;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;

import java.lang.annotation.Annotation;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Security test to ensure all admin views are properly protected with @RolesAllowed(Roles.ADMIN).
 * This test uses reflection to find all classes in the admin package and verify they have
 * the correct security annotation.
 */
class AdminViewsSecurityTest {

    private static final String ADMIN_VIEWS_PACKAGE = "com.dominikdorn.javavienna.portal.adapter.in.views.admin";

    @Test
    void allAdminViews_shouldHaveRolesAllowedAnnotation() {
        // Use reflection to find all @Route annotated classes in the admin views package
        Reflections reflections = new Reflections(ADMIN_VIEWS_PACKAGE, Scanners.SubTypes, Scanners.TypesAnnotated);
        Set<Class<?>> adminViews = reflections.getTypesAnnotatedWith(Route.class);

        assertThat(adminViews)
                .as("Admin views package should contain at least one view with @Route")
                .isNotEmpty();

        // Verify each view has @RolesAllowed or @RequiresAdmin annotation
        Set<Class<?>> viewsWithoutSecurity = adminViews.stream()
                .filter(viewClass -> !hasSecurityAnnotation(viewClass))
                .collect(Collectors.toSet());

        assertThat(viewsWithoutSecurity)
                .as("All admin views must have @RolesAllowed or @RequiresAdmin annotation")
                .isEmpty();
    }

    private boolean hasSecurityAnnotation(Class<?> clazz) {
        return clazz.isAnnotationPresent(RolesAllowed.class) ||
               clazz.isAnnotationPresent(RequiresAdmin.class);
    }

    @Test
    void allAdminViews_shouldRequireAdminRole() {
        // Use reflection to find all @Route annotated classes in the admin views package
        Reflections reflections = new Reflections(ADMIN_VIEWS_PACKAGE, Scanners.SubTypes, Scanners.TypesAnnotated);
        Set<Class<?>> adminViews = reflections.getTypesAnnotatedWith(Route.class);

        // Verify each view requires ADMIN role
        Set<Class<?>> viewsWithWrongRole = adminViews.stream()
                .filter(viewClass -> viewClass.isAnnotationPresent(RolesAllowed.class))
                .filter(viewClass -> {
                    RolesAllowed annotation = viewClass.getAnnotation(RolesAllowed.class);
                    String[] roles = annotation.value();
                    // Check that ADMIN role is required (can be along with other roles)
                    boolean hasAdminRole = false;
                    for (String role : roles) {
                        if (Roles.ADMIN.equals(role)) {
                            hasAdminRole = true;
                            break;
                        }
                    }
                    return !hasAdminRole;
                })
                .collect(Collectors.toSet());

        assertThat(viewsWithWrongRole)
                .as("All admin views with @RolesAllowed must require ADMIN role")
                .isEmpty();

        // @RequiresAdmin is a meta-annotation that includes @RolesAllowed("ADMIN"), so it's automatically correct
    }

    @Test
    void specificAdminViews_shouldBeSecured() {
        // Verify specific admin views are properly secured
        verifyViewIsSecured(EventsConsolidatedView.class);
        verifyViewIsSecured(EventDetailView.class);
        verifyViewIsSecured(PrizeTemplatesView.class);
        verifyViewIsSecured(SpinWheelView.class);
        verifyViewIsSecured(SponsorshipsView.class);
        verifyViewIsSecured(SpeakerBadgesView.class);
        verifyViewIsSecured(SpeakerView.class);
        verifyViewIsSecured(CompaniesView.class);
        verifyViewIsSecured(GeneralRaffleView.class);
        verifyViewIsSecured(LocationsView.class);
    }

    private void verifyViewIsSecured(Class<?> viewClass) {
        assertThat(viewClass.isAnnotationPresent(RolesAllowed.class))
                .as("%s must have @RolesAllowed annotation", viewClass.getSimpleName())
                .isTrue();

        RolesAllowed annotation = viewClass.getAnnotation(RolesAllowed.class);
        String[] roles = annotation.value();

        boolean hasAdminRole = false;
        for (String role : roles) {
            if (Roles.ADMIN.equals(role)) {
                hasAdminRole = true;
                break;
            }
        }

        assertThat(hasAdminRole)
                .as("%s must require ADMIN role", viewClass.getSimpleName())
                .isTrue();
    }
}
