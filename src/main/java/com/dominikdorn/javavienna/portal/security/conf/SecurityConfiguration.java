package com.dominikdorn.javavienna.portal.security.conf;


import com.dominikdorn.javavienna.portal.security.properties.KeycloakProperties;
import com.dominikdorn.javavienna.portal.security.service.KeycloakOAuth2UserService;
import com.vaadin.flow.spring.security.VaadinSavedRequestAwareAuthenticationSuccessHandler;
import com.vaadin.flow.spring.security.VaadinWebSecurity;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configurers.FormLoginConfigurer;
import org.springframework.security.config.annotation.web.configurers.HttpBasicConfigurer;
import org.springframework.security.config.annotation.web.configurers.RememberMeConfigurer;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.security.enabled", havingValue = "true", matchIfMissing = true)
public class SecurityConfiguration extends VaadinWebSecurity {

    private final KeycloakProperties keycloakProperties;
    private final ClientRegistrationRepository clientRegistrationRepository;
    private final KeycloakOAuth2UserService keycloakOAuth2UserService;

    public SecurityConfiguration(KeycloakProperties keycloakProperties,
                                 ClientRegistrationRepository clientRegistrationRepository,
                                 KeycloakOAuth2UserService keycloakOAuth2UserService) {
        this.keycloakProperties = keycloakProperties;
        this.clientRegistrationRepository = clientRegistrationRepository;
        this.keycloakOAuth2UserService = keycloakOAuth2UserService;
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
        // Customize your WebSecurity configuration.
        super.configure(web);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        /*
         Configure your static resources with public access before calling
         super.configure(HttpSecurity) as it adds final anyRequest matcher
        */
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers(
                "/login/**",
                "/oauth2/**",
                "/vaadinServlet/**",
                "/VAADIN/**",
                "/public/**",
                "/api/data/init", // Allow access to data initialization endpoint
                "/api/images/**",  // Allow access to images for sponsor logos on welcome page
                "/images/**",      // Allow access to static images (e.g., java-vienna-logo.png)
                "/line-awesome/**", // Allow access to line-awesome icons
                "/favicon.ico",    // Allow access to favicon
                "/cfp/register",  // Public CFP registration
                "/cfp/verify-email" // Email verification
            ).permitAll()
            // Admin-only paths
            .requestMatchers(
                "/admin/**",
                "/admin/cfp-proposals/**"
            ).hasRole("ADMIN")
            // Speaker paths (accessible by speakers and admins)
            .requestMatchers(
                "/cfp/dashboard/**",
                "/cfp/proposals/**",
                "/cfp/submit/**"
            ).hasAnyRole("SPEAKER", "ADMIN")
        );

        super.configure(http);

        // disable spring security features which are not required
        http.httpBasic(HttpBasicConfigurer::disable)
                .formLogin(FormLoginConfigurer::disable)
                .rememberMe(RememberMeConfigurer::disable);

        http.oauth2Login(oauth -> oauth
                .userInfoEndpoint(userInfo -> userInfo
                    .oidcUserService(keycloakOAuth2UserService)
                )
                .successHandler(new VaadinSavedRequestAwareAuthenticationSuccessHandler())
                .permitAll()

            )
//                .exceptionHandling(exp -> exp.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint(keycloakProperties.loginUrl())))
                .logout(logout -> logout.logoutSuccessHandler(this.logoutSuccessHandler())
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                ).oidcLogout(logout -> logout.backChannel(Customizer.withDefaults()));
    }

    private OidcClientInitiatedLogoutSuccessHandler logoutSuccessHandler() {
        final var logoutSuccessHandler = new OidcClientInitiatedLogoutSuccessHandler(this.clientRegistrationRepository);
        logoutSuccessHandler.setRedirectStrategy(new VaadinRedirectStrategy());
        logoutSuccessHandler.setPostLogoutRedirectUri(keycloakProperties.appBaseUrl());
        return logoutSuccessHandler;
    }
}
