package com.dominikdorn.javavienna.portal.application.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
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

  /**
   * The single application clock. All time reads (now()/currentTimeMillis) go through an injected
   * Clock so time is controllable in tests. systemDefaultZone() preserves the previous behavior of
   * bare LocalDateTime.now()/OffsetDateTime.now() calls.
   */
  @Bean
  public Clock clock() {
    return Clock.systemDefaultZone();
  }
}
