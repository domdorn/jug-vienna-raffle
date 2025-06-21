package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.TalkResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TalkResourceRepository extends JpaRepository<TalkResource, Long> {
    
    List<TalkResource> findByTalkIdOrderByOrderIndex(Long talkId);
    
    void deleteByTalkId(Long talkId);
}