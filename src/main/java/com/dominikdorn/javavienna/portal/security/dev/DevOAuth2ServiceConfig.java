package com.dominikdorn.javavienna.portal.security.dev;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;

@Configuration
@ConditionalOnProperty(name = "app.security.enabled", havingValue = "false")
public class DevOAuth2ServiceConfig {

  @Bean
  public OAuth2AuthorizedClientService authorizedClientService() {
    return new OAuth2AuthorizedClientService() {
      @Override
      public <T extends OAuth2AuthorizedClient> T loadAuthorizedClient(
          String clientRegistrationId, String principalName) {
        return null; // Keine gespeicherten Clients im Dev-Modus
      }

      @Override
      public void saveAuthorizedClient(
          OAuth2AuthorizedClient authorizedClient, Authentication principal) {
        // Nichts speichern im Dev-Modus

      }

      @Override
      public void removeAuthorizedClient(String clientRegistrationId, String principalName) {
        // Nichts zu entfernen im Dev-Modus
      }
    };
  }
}
