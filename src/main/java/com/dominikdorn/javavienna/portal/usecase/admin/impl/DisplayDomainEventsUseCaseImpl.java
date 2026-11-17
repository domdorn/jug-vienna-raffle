package com.dominikdorn.javavienna.portal.usecase.admin.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;
import com.dominikdorn.javavienna.portal.port.in.admin.DisplayDomainEventsUseCase;
import com.dominikdorn.javavienna.portal.port.out.DomainEventPort;

/**
 * Implementation of the DisplayDomainEventsUseCase. Delegates to the DomainEventPort to retrieve
 * domain events.
 */
@Service
@Transactional(readOnly = true)
public class DisplayDomainEventsUseCaseImpl implements DisplayDomainEventsUseCase {

  private final DomainEventPort domainEventPort;

  public DisplayDomainEventsUseCaseImpl(DomainEventPort domainEventPort) {
    this.domainEventPort = domainEventPort;
  }

  @Override
  public List<DomainEventRecord> findRecent(int limit) {
    // Validate the limit parameter
    if (limit <= 0) {
      throw new IllegalArgumentException("Limit must be greater than 0");
    }

    // Delegate to the domain event port
    return domainEventPort.findRecent(limit);
  }
}
