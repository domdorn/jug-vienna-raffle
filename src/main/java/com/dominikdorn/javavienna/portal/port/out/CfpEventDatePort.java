package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpEventDateRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CfpEventDatePort {
    CfpEventDateRecord save(CfpEventDateRecord eventDate);
    Optional<CfpEventDateRecord> findById(Long id);
    Optional<CfpEventDateRecord> findByPotentialDate(LocalDate date);
    List<CfpEventDateRecord> findAllActive();
    List<CfpEventDateRecord> findAllFuture();
    List<CfpEventDateRecord> findAll();
    void delete(Long id);
}