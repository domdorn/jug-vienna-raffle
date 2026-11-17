package com.dominikdorn.javavienna.portal.application.service;

import java.time.Clock;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;
import com.dominikdorn.javavienna.portal.port.out.DomainEventPort;

/**
 * Service for publishing domain events. This service handles the common logic of capturing the
 * current user and delegating to the port for persistence.
 */
@Service
public class DomainEventService {

  private final DomainEventPort domainEventPort;
  private final Clock clock;

  public DomainEventService(DomainEventPort domainEventPort, Clock clock) {
    this.domainEventPort = domainEventPort;
    this.clock = clock;
  }

  /** Publish a domain event with automatic user detection. */
  public void publishEvent(DomainEventRecord event) {
    // Try to get current user from security context
    String userId = getCurrentUserId();

    // Create event with user ID if not already set
    DomainEventRecord eventWithUser =
        event.userId() == null
            ? new DomainEventRecord(
                event.id(),
                event.eventType(),
                event.aggregateType(),
                event.aggregateId(),
                event.eventData(),
                event.metadata(),
                userId,
                event.occurredAt())
            : event;

    domainEventPort.save(eventWithUser);
  }

  /** Convenience method for publishing a simple event. */
  public void publishEvent(
      String eventType, String aggregateType, String aggregateId, Map<String, Object> eventData) {
    publishEvent(
        new DomainEventRecord(
            null,
            eventType,
            aggregateType,
            aggregateId,
            eventData,
            null,
            getCurrentUserId(),
            java.time.OffsetDateTime.now(clock)));
  }

  /** Convenience method for publishing an event with metadata. */
  public void publishEvent(
      String eventType,
      String aggregateType,
      String aggregateId,
      Map<String, Object> eventData,
      Map<String, Object> metadata) {
    publishEvent(
        new DomainEventRecord(
            null,
            eventType,
            aggregateType,
            aggregateId,
            eventData,
            metadata,
            getCurrentUserId(),
            java.time.OffsetDateTime.now(clock)));
  }

  private String getCurrentUserId() {
    try {
      Authentication auth = SecurityContextHolder.getContext().getAuthentication();
      if (auth != null && auth.isAuthenticated() && auth.getPrincipal() != null) {
        return auth.getName();
      }
    } catch (Exception e) {
      // Ignore - return null if we can't get user
    }
    return null;
  }
}
