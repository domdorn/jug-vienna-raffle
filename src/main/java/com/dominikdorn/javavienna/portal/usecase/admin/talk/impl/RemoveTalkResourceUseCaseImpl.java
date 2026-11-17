package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.RemoveTalkResourceUseCase;

@Service
@Transactional
public class RemoveTalkResourceUseCaseImpl implements RemoveTalkResourceUseCase {

  private static final Logger logger = LoggerFactory.getLogger(RemoveTalkResourceUseCaseImpl.class);

  private final TalkWritePort talkWritePort;

  public RemoveTalkResourceUseCaseImpl(TalkWritePort talkWritePort) {
    this.talkWritePort = talkWritePort;
  }

  @Override
  public Result execute(Input input) {
    try {
      if (input.resourceId() == null) {
        return Result.createFailure("Resource ID is required");
      }

      boolean removed = talkWritePort.removeResource(input.resourceId());
      if (!removed) {
        return Result.createFailure("Resource not found with ID: " + input.resourceId());
      }

      logger.info("Removed talk resource {}", input.resourceId());
      return Result.createSuccess();

    } catch (Exception e) {
      logger.error("Error removing talk resource {}", input.resourceId(), e);
      return Result.createFailure("Failed to remove resource: " + e.getMessage());
    }
  }
}
