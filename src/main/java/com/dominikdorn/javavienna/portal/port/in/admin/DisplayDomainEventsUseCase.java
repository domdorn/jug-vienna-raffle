package com.dominikdorn.javavienna.portal.port.in.admin;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;

/**
 * Use case for displaying domain events in the admin view. This provides a controlled interface for
 * the UI layer to access domain events without directly depending on outgoing ports.
 */
public interface DisplayDomainEventsUseCase {

  /**
   * Find the most recent domain events.
   *
   * @param limit the maximum number of events to return
   * @return list of recent domain events, ordered by occurrence time (most recent first)
   */
  List<DomainEventRecord> findRecent(int limit);
}
