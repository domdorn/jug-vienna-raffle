package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkSpeakerBioPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.GetTalkSpeakerBiosUseCase;

@Service
@Transactional(readOnly = true)
public class GetTalkSpeakerBiosUseCaseImpl implements GetTalkSpeakerBiosUseCase {

  private final TalkWritePort talkWritePort;
  private final SpeakerWritePort speakerWritePort;
  private final TalkSpeakerBioPort talkSpeakerBioPort;

  public GetTalkSpeakerBiosUseCaseImpl(
      TalkWritePort talkWritePort,
      SpeakerWritePort speakerWritePort,
      TalkSpeakerBioPort talkSpeakerBioPort) {
    this.talkWritePort = talkWritePort;
    this.speakerWritePort = speakerWritePort;
    this.talkSpeakerBioPort = talkSpeakerBioPort;
  }

  @Override
  public List<SpeakerBio> execute(Long talkId) {
    if (talkId == null) {
      return List.of();
    }
    List<Long> speakerIds = talkWritePort.getSpeakerIds(talkId);
    if (speakerIds.isEmpty()) {
      return List.of();
    }
    Map<Long, String> overrides = talkSpeakerBioPort.getBios(talkId);
    List<SpeakerRecord> speakers = speakerWritePort.findByIds(speakerIds);

    List<SpeakerBio> result = new ArrayList<>();
    for (SpeakerRecord speaker : speakers) {
      String override = overrides.get(speaker.id());
      boolean overridden = override != null;
      String effective = overridden ? override : speaker.bio();
      result.add(new SpeakerBio(speaker.id(), speaker.name(), effective, overridden));
    }
    return result;
  }
}
