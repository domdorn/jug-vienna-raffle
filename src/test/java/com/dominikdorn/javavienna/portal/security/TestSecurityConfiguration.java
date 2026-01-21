package com.dominikdorn.javavienna.portal.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * Test-specific security configuration that provides the same authorization rules as
 * SecurityConfiguration but without OAuth2 dependencies. This allows tests to use
 * @WithMockUser annotations.
 *
 * <p>Activated when app.security.test=true is set in test properties.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@ConditionalOnProperty(name = "app.security.test", havingValue = "true")
@Order(1) // Higher priority than other security configurations
public class TestSecurityConfiguration {

  @Bean
  public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
    // Same authorization rules as SecurityConfiguration
    http.authorizeHttpRequests(
        auth ->
            auth.requestMatchers(
                    "/login/**",
                    "/oauth2/**",
                    "/vaadinServlet/**",
                    "/VAADIN/**",
                    "/public/**",
                    "/api/data/init",
                    "/images/**",
                    "/line-awesome/**",
                    "/favicon.ico",
                    "/cfp/register",
                    "/cfp/verify-email",
                    // PWA resources
                    "/sw.js",
                    "/manifest.webmanifest",
                    "/offline.html")
                .permitAll()
                // Allow public GET access to images
                .requestMatchers(HttpMethod.GET, "/api/images/**")
                .permitAll()
                // Restrict POST, DELETE, PATCH on /api/images/** to ADMIN
                .requestMatchers(HttpMethod.POST, "/api/images/**")
                .hasRole(Roles.ADMIN)
                .requestMatchers(HttpMethod.DELETE, "/api/images/**")
                .hasRole(Roles.ADMIN)
                .requestMatchers(HttpMethod.PATCH, "/api/images/**")
                .hasRole(Roles.ADMIN)
                // Admin-only paths
                .requestMatchers("/admin/**", "/admin/cfp-proposals/**", "/debug/**")
                .hasRole(Roles.ADMIN)
                // Speaker paths (accessible by speakers and admins)
                .requestMatchers("/cfp/dashboard/**", "/cfp/proposals/**", "/cfp/submit/**")
                .hasAnyRole(Roles.SPEAKER, Roles.ADMIN)
                // All other requests require authentication
                .anyRequest()
                .authenticated());

    // Configure exception handling for API endpoints
    var apiRequestMatcher = PathPatternRequestMatcher.withDefaults().matcher("/api/**");
    http.exceptionHandling(
        ex ->
            ex
                // Return 401 Unauthorized for unauthenticated API requests
                .defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), apiRequestMatcher)
                // Return 403 Forbidden for authenticated but unauthorized API requests
                .defaultAccessDeniedHandlerFor(
                    (request, response, accessDeniedException) -> {
                      response.setStatus(HttpStatus.FORBIDDEN.value());
                      response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                      response.getWriter().write("{\"error\":\"Access denied\"}");
                    },
                    apiRequestMatcher));

    // Configure exception handling for non-API endpoints (Vaadin views)
    // Return 401 for unauthenticated, 403 for unauthorized
    http.exceptionHandling(
        ex ->
            ex
                .authenticationEntryPoint(
                    (request, response, authException) -> {
                      response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    })
                .accessDeniedHandler(
                    (request, response, accessDeniedException) -> {
                      response.setStatus(HttpStatus.FORBIDDEN.value());
                    }));

    // Disable OAuth2 and other features not needed for tests
    http.oauth2Login(AbstractHttpConfigurer::disable)
        .oauth2Client(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable);

    // Enable CSRF (but will be handled via @WithMockUser + csrf() in tests)
    // CSRF is enabled by default

    return http.build();
  }
}
