package com.dominikdorn.javavienna.portal.port.out;

import java.util.Map;
import java.util.Optional;

/**
 * Port for per-talk speaker bio overrides. A speaker's default bio lives on the speaker; this stores
 * the bio as it was for a specific talk. Absence of an entry means "use the speaker's default bio".
 */
public interface TalkSpeakerBioPort {

  /**
   * Set (insert or replace) the bio override for a speaker on a talk.
   *
   * @param talkId the talk id
   * @param speakerId the speaker id
   * @param bio the per-talk bio (must not be null/blank)
   */
  void setBio(Long talkId, Long speakerId, String bio);

  /**
   * Remove the bio override for a speaker on a talk, falling back to the default speaker bio.
   *
   * @return true if an override was removed, false if none existed
   */
  boolean clearBio(Long talkId, Long speakerId);

  /** Get the bio override for one speaker on a talk, if any. */
  Optional<String> getBio(Long talkId, Long speakerId);

  /** Get all bio overrides for a talk as speakerId -> bio. */
  Map<Long, String> getBios(Long talkId);
}
