package com.dominikdorn.javavienna.portal;

import com.dominikdorn.javavienna.portal.security.properties.KeycloakProperties;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

import jakarta.annotation.PostConstruct;
import java.util.TimeZone;

/**
 * The entry point of the Spring Boot application.
 * <p>
 * Use the @PWA annotation make the application installable on phones, tablets and some desktop
 * browsers.
 */
@SpringBootApplication
@Theme(value = "jug-vienna-raffle")
@ConfigurationPropertiesScan(basePackageClasses = KeycloakProperties.class)
@Push
public class Application implements AppShellConfigurator {

  public static void main(String[] args) {
    SpringApplication.run(Application.class, args);
  }
  
  @PostConstruct
  public void init() {
    // Set default timezone to Europe/Vienna for the entire application
    TimeZone.setDefault(TimeZone.getTimeZone("Europe/Vienna"));
  }
  
  // Removed automatic data initialization - now using HTTP endpoint
  // Use: curl -X POST http://localhost:8080/api/data/init
}
