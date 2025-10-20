package com.dominikdorn.javavienna.portal.application.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/** Service configuration to ensure our hexagonal architecture services are discovered */
@Configuration
@ComponentScan(
    basePackages = {
      "com.dominikdorn.javavienna.portal.port",
      "com.dominikdorn.javavienna.portal.application.service",
      "com.dominikdorn.javavienna.portal.adapter",
    })
public class ServiceConfig {
  // Configuration class to ensure component scanning picks up our services
}
