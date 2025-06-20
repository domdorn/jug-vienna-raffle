package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Prize;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface PrizeRepository extends
        JpaRepository<Prize, Long>,
        JpaSpecificationExecutor<Prize> {

    List<Prize> findByEvent(Event event);
    
    List<Prize> findByEventId(Long eventId);

}
