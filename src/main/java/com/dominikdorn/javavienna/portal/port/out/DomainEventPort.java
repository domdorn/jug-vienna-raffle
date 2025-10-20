package com.dominikdorn.javavienna.portal.port.out;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;

/** Port for persisting and querying domain events. */
public interface DomainEventPort {

  /** Save a domain event. */
  DomainEventRecord save(DomainEventRecord event);

  /** Find an event by ID. */
  Optional<DomainEventRecord> findById(Long id);

  /** Find all events for a specific aggregate. */
  List<DomainEventRecord> findByAggregate(String aggregateType, String aggregateId);

  /** Find all events of a specific type. */
  List<DomainEventRecord> findByEventType(String eventType);

  /** Find all events within a time range. */
  List<DomainEventRecord> findByTimeRange(OffsetDateTime from, OffsetDateTime to);

  /** Find all events for a specific user. */
  List<DomainEventRecord> findByUserId(String userId);

  /** Find recent events (last N events). */
  List<DomainEventRecord> findRecent(int limit);

  /** Count events by type. */
  long countByEventType(String eventType);

  /** Count events for an aggregate. */
  long countByAggregate(String aggregateType, String aggregateId);
}
