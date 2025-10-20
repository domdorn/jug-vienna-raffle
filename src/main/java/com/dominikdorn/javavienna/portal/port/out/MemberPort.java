package com.dominikdorn.javavienna.portal.port.out;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dominikdorn.javavienna.portal.domain.model.MemberFilter;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;

/**
 * Port for Member operations This defines the interface for interacting with Member-related
 * functionality
 */
public interface MemberPort {

  /** Get a member by ID */
  Optional<MemberRecord> getMemberById(Long id);

  /** Get a member by Meetup ID */
  Optional<MemberRecord> getMemberByMeetupId(String meetupId);

  /** Get all members with pagination */
  Page<MemberRecord> getAllMembers(Pageable pageable);

  /** Get members matching a filter with pagination */
  Page<MemberRecord> getMembers(Pageable pageable, MemberFilter filter);

  /** Save a member */
  MemberRecord saveMember(MemberRecord member);

  /** Delete a member by ID */
  void deleteMember(Long id);

  /** Count all members */
  int countMembers();
}
