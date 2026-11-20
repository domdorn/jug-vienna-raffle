package com.dominikdorn.javavienna.portal.security.conf;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.FormLoginConfigurer;
import org.springframework.security.config.annotation.web.configurers.HttpBasicConfigurer;
import org.springframework.security.config.annotation.web.configurers.RememberMeConfigurer;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import com.dominikdorn.javavienna.portal.security.Roles;
import com.dominikdorn.javavienna.portal.security.properties.KeycloakProperties;
import com.dominikdorn.javavienna.portal.security.service.KeycloakOAuth2UserService;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import com.vaadin.flow.spring.security.VaadinSavedRequestAwareAuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@ConditionalOnProperty(name = "app.security.enabled", havingValue = "true", matchIfMissing = true)
public class SecurityConfiguration {

  private final KeycloakProperties keycloakProperties;
  private final ClientRegistrationRepository clientRegistrationRepository;
  private final KeycloakOAuth2UserService keycloakOAuth2UserService;

  public SecurityConfiguration(
      KeycloakProperties keycloakProperties,
      ClientRegistrationRepository clientRegistrationRepository,
      KeycloakOAuth2UserService keycloakOAuth2UserService) {
    this.keycloakProperties = keycloakProperties;
    this.clientRegistrationRepository = clientRegistrationRepository;
    this.keycloakOAuth2UserService = keycloakOAuth2UserService;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    /*
     Configure your static resources with public access before calling
     VaadinSecurityConfigurer.configure(http) as it adds final anyRequest matcher
    */
    // The curation + admin-ops APIs are stateless, key-authenticated JSON endpoints; exclude them
    // from CSRF so operators/sub-agents can POST to them with a plain curl. The curation controller
    // only exists under the 'curation' profile; the admin-ops controller is always on and does its
    // own X-Ops-Key auth (see AdminOpsController).
    http.csrf(csrf -> csrf.ignoringRequestMatchers("/api/curation/**", "/api/admin/**"));
    http.authorizeHttpRequests(
        auth ->
            auth.requestMatchers(
                    "/login/**",
                    "/oauth2/**",
                    "/vaadinServlet/**",
                    "/VAADIN/**",
                    "/public/**",
                    "/api/data/init", // Allow access to data initialization endpoint
                    "/api/curation/**", // Dev-only curation API (controller gated by 'curation' profile + X-Curation-Key)
                    "/api/admin/**", // Always-on operator ops API (controller enforces its own X-Ops-Key auth)
                    "/images/**", // Allow access to static images (e.g., java-vienna-logo.png)
                    "/line-awesome/**", // Allow access to line-awesome icons
                    "/favicon.ico", // Allow access to favicon
                    "/cfp/register", // Public CFP registration
                    "/cfp/verify-email" // Email verification
                    )
                .permitAll()
                // Allow public GET access to images (for sponsor logos on welcome page)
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
                .requestMatchers("/admin/**", "/admin/cfp-proposals/**")
                .hasRole(Roles.ADMIN)
                // Speaker paths (accessible by speakers and admins)
                .requestMatchers("/cfp/dashboard/**", "/cfp/proposals/**", "/cfp/submit/**")
                .hasAnyRole(Roles.SPEAKER, Roles.ADMIN));

    // Configure exception handling for API endpoints to return proper HTTP status codes
    // instead of redirecting to OAuth2 login page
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

    http.with(VaadinSecurityConfigurer.vaadin(), configurer -> {
      // Vaadin security configuration is applied automatically
    });

    // disable spring security features which are not required
    http.httpBasic(HttpBasicConfigurer::disable)
        .formLogin(FormLoginConfigurer::disable)
        .rememberMe(RememberMeConfigurer::disable);

    http.oauth2Login(
            oauth ->
                oauth
                    .userInfoEndpoint(
                        userInfo -> userInfo.oidcUserService(keycloakOAuth2UserService))
                    .successHandler(new VaadinSavedRequestAwareAuthenticationSuccessHandler())
                    .permitAll())
        .logout(
            logout ->
                logout
                    .logoutSuccessHandler(this.logoutSuccessHandler())
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID"))
        .oidcLogout(logout -> logout.backChannel(Customizer.withDefaults()));

    return http.build();
  }

  private OidcClientInitiatedLogoutSuccessHandler logoutSuccessHandler() {
    final var logoutSuccessHandler =
        new OidcClientInitiatedLogoutSuccessHandler(this.clientRegistrationRepository);
    logoutSuccessHandler.setRedirectStrategy(new VaadinRedirectStrategy());
    logoutSuccessHandler.setPostLogoutRedirectUri(keycloakProperties.appBaseUrl());
    return logoutSuccessHandler;
  }
}
