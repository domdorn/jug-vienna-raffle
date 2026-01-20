package com.dominikdorn.javavienna.portal.adapter.out.meetupclient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;

@Configuration
public class MeetupServiceConfig {

  @Bean
  @ConditionalOnProperty(name = "app.meetup.use-direct-api", havingValue = "true")
  public MeetupAPIClient directMeetupService(
      @Value("${app.meetup.bearer-token}") String bearerToken) {
    return new DirectMeetupAPIClientImpl(bearerToken);
  }

  @Bean
  @ConditionalOnExpression("${app.security.enabled:true} && !${app.meetup.use-direct-api:false}")
  public MeetupAPIClient keycloakMeetupService(
      @Value("${keycloak.server-url}") String keycloakServerUrl,
      @Value("${keycloak.realm}") String keycloakRealm,
      OAuth2AuthorizedClientService authorizedClientService) {

    return new KeycloakMeetupAPIClientImpl(
        keycloakServerUrl, keycloakRealm, authorizedClientService);
  }

  @Bean
  @ConditionalOnExpression("!${app.security.enabled:true} && !${app.meetup.use-direct-api:false}")
  public MeetupAPIClient devMeetupService() {
    return new DevMeetupAPIClientImpl();
  }
}
