package com.dominikdorn.javavienna.portal.port.in;

import java.util.List;
import java.util.Map;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;

/** Service for generating event descriptions */
public interface DescriptionGeneratorService {

  /** Generate a description for an event with talks and speakers */
  String generateDescription(
      EventDraftRecord event, List<TalkRecord> talks, Map<Long, SpeakerRecord> speakers);
}
