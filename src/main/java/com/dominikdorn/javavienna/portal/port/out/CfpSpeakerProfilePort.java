package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;

import java.util.List;
import java.util.Optional;

public interface CfpSpeakerProfilePort {
    CfpSpeakerProfileRecord save(CfpSpeakerProfileRecord profile);
    Optional<CfpSpeakerProfileRecord> findById(Long id);
    Optional<CfpSpeakerProfileRecord> findByUserId(String userId);
    Optional<CfpSpeakerProfileRecord> findByEmail(String email);
    List<CfpSpeakerProfileRecord> findAll();
    boolean existsByUserId(String userId);
    void delete(Long id);
}