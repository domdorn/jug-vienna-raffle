package com.dominikdorn.javavienna.portal.port.out;

import java.util.List;
import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;

/** Port for talk write operations using JDBI. */
public interface TalkWritePort {

  /**
   * Add a single resource to a talk without touching the talk's other resources.
   *
   * @param talkId the talk id the resource belongs to
   * @param resource the resource to insert (id is ignored)
   * @return the inserted resource with its generated id
   */
  TalkResourceRecord addResource(Long talkId, TalkResourceRecord resource);

  /**
   * Remove a single talk resource by its id.
   *
   * @param resourceId the resource id
   * @return true if a resource was deleted, false if none matched
   */
  boolean removeResource(Long resourceId);

  /**
   * Save a new talk.
   *
   * @param talk the talk to save (id should be null)
   * @param eventId the event id this talk belongs to
   * @return the saved talk with generated id
   */
  TalkRecord save(TalkRecord talk, Long eventId);

  /**
   * Update an existing talk.
   *
   * @param talk the talk to update (id must not be null)
   * @param eventId the event id this talk belongs to (can be null to keep existing)
   * @return the updated talk
   */
  TalkRecord update(TalkRecord talk, Long eventId);

  /**
   * Delete a talk by id.
   *
   * @param talkId the id of the talk to delete
   * @return true if deleted, false if not found
   */
  boolean deleteById(Long talkId);

  /**
   * Find a talk by id.
   *
   * @param id the talk id
   * @return the talk if found
   */
  Optional<TalkRecord> findById(Long id);

  /**
   * Find talks by event id.
   *
   * @param eventId the event id
   * @return list of talks for the event
   */
  List<TalkRecord> findByEventId(Long eventId);

  /**
   * Find talks by speaker id.
   *
   * @param speakerId the speaker id
   * @return list of talks for the speaker
   */
  List<TalkRecord> findBySpeakerId(Long speakerId);

  /**
   * Find all talks.
   *
   * @return all talks
   */
  List<TalkRecord> findAll();

  /**
   * Update talk order position.
   *
   * @param talkId the talk id
   * @param orderPosition the new order position
   */
  void updateOrderPosition(Long talkId, Integer orderPosition);

  /**
   * Assign speakers to a talk.
   *
   * @param talkId the talk id
   * @param speakerIds the speaker ids to assign
   */
  void assignSpeakers(Long talkId, List<Long> speakerIds);

  /**
   * Get speaker ids for a talk.
   *
   * @param talkId the talk id
   * @return list of speaker ids
   */
  List<Long> getSpeakerIds(Long talkId);

  /**
   * Find the event id for a talk.
   *
   * @param talkId the talk id
   * @return the event id if found
   */
  Long findEventIdForTalk(Long talkId);

  /**
   * Reorder talks for an event.
   *
   * @param eventId the event id
   * @param talkIds the talk ids in the new order
   */
  void reorderTalks(Long eventId, List<Long> talkIds);
}
