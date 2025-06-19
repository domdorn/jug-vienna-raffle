package com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Member;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.domain.model.MemberFilter;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.port.out.MemberPort;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.criteria.Predicate;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * Adapter implementation of the MemberPort interface
 * This service is responsible for all Member-related operations
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MemberPersistenceAdapter implements MemberPort {

    private final MemberRepository memberRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<MemberRecord> getMemberById(Long id) {
        return memberRepository.findById(id)
                .map(EntityToDomainMapper::toMemberRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MemberRecord> getMemberByMeetupId(String meetupId) {
        return memberRepository.findByMeetupId(meetupId)
                .map(EntityToDomainMapper::toMemberRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MemberRecord> getAllMembers(Pageable pageable) {
        return memberRepository.findAll(pageable)
                .map(EntityToDomainMapper::toMemberRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MemberRecord> getMembers(Pageable pageable, MemberFilter filter) {
        Specification<Member> spec = toSpecification(filter);
        return memberRepository.findAll(spec, pageable)
                .map(EntityToDomainMapper::toMemberRecord);
    }
    
    private Specification<Member> toSpecification(MemberFilter filter) {
        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<Predicate>();
            
            if (filter.name() != null && !filter.name().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filter.name().toLowerCase() + "%"));
            }
            
            if (filter.email() != null && !filter.email().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + filter.email().toLowerCase() + "%"));
            }
            
            if (filter.meetupId() != null && !filter.meetupId().isEmpty()) {
                predicates.add(cb.equal(root.get("meetupId"), filter.meetupId()));
            }
            
            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    @Transactional
    public MemberRecord saveMember(MemberRecord memberRecord) {
        Member memberEntity;

        if (memberRecord.id() != null) {
            // Update existing member
            Optional<Member> existingMember = memberRepository.findById(memberRecord.id());
            if (existingMember.isPresent()) {
                memberEntity = existingMember.get();
                updateMemberFromRecord(memberEntity, memberRecord);
            } else {
                memberEntity = createMemberFromRecord(memberRecord);
            }
        } else {
            // Create new member
            memberEntity = createMemberFromRecord(memberRecord);
        }

        memberEntity.setLastUpdated(OffsetDateTime.now());
        Member savedMember = memberRepository.save(memberEntity);
        return EntityToDomainMapper.toMemberRecord(savedMember);
    }

    @Override
    @Transactional
    public void deleteMember(Long id) {
        memberRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public int countMembers() {
        return (int) memberRepository.count();
    }

    private Member createMemberFromRecord(MemberRecord record) {
        Member member = new Member();
        updateMemberFromRecord(member, record);
        return member;
    }

    private void updateMemberFromRecord(Member member, MemberRecord record) {
        if (record.id() != null) {
            member.setId(record.id());
        }
        member.setMeetupId(record.meetupId());
        member.setName(record.name());
        member.setEmail(record.email());
    }
}