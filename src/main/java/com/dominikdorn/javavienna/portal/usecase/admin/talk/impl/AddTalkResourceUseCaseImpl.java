package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import java.time.Clock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.AddTalkResourceUseCase;

@Service
@Transactional
public class AddTalkResourceUseCaseImpl implements AddTalkResourceUseCase {

  private static final Logger logger = LoggerFactory.getLogger(AddTalkResourceUseCaseImpl.class);

  private final TalkWritePort talkWritePort;
  private final Clock clock;

  public AddTalkResourceUseCaseImpl(TalkWritePort talkWritePort, Clock clock) {
    this.talkWritePort = talkWritePort;
    this.clock = clock;
  }

  @Override
  public Result execute(Input input) {
    try {
      if (input.talkId() == null) {
        return Result.createFailure("Talk ID is required");
      }
      if (input.resourceType() == null) {
        return Result.createFailure("Resource type is required");
      }
      if (input.url() == null || input.url().trim().isEmpty()) {
        return Result.createFailure("Resource URL is required");
      }

      var existingTalk = talkWritePort.findById(input.talkId());
      if (existingTalk.isEmpty()) {
        return Result.createFailure("Talk not found with ID: " + input.talkId());
      }

      int nextOrderIndex = nextOrderIndex(existingTalk.get());

      TalkResourceRecord resource =
          TalkResourceRecord.createNew(
              input.talkId(),
              input.resourceType(),
              input.url().trim(),
              input.title() != null ? input.title().trim() : null,
              nextOrderIndex,
              clock);

      TalkResourceRecord saved = talkWritePort.addResource(input.talkId(), resource);

      logger.info(
          "Added {} resource to talk {}: {}",
          saved.resourceType(),
          input.talkId(),
          saved.url());

      return Result.createSuccess(saved);

    } catch (Exception e) {
      logger.error("Error adding resource to talk {}", input.talkId(), e);
      return Result.createFailure("Failed to add resource: " + e.getMessage());
    }
  }

  private int nextOrderIndex(TalkRecord talk) {
    if (talk.resources() == null || talk.resources().isEmpty()) {
      return 0;
    }
    return talk.resources().stream()
            .mapToInt(r -> r.orderIndex() != null ? r.orderIndex() : 0)
            .max()
            .orElse(-1)
        + 1;
  }
}
