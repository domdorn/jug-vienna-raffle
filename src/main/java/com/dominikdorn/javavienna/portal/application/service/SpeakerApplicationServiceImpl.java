package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpeakerApplicationServiceImpl implements SpeakerApplicationService {

    private final SpeakerPort speakerPort;

    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> getAllActiveSpeakers() {
        log.debug("Getting all active speakers");
        return speakerPort.findAllActive();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SpeakerRecord> getSpeakerById(Long id) {
        log.debug("Getting speaker by id: {}", id);
        return speakerPort.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> getSpeakersByIds(List<Long> ids) {
        log.debug("Getting speakers by ids: {}", ids);
        return speakerPort.findByIds(ids);
    }

    @Override
    @Transactional
    public SpeakerRecord saveSpeaker(SpeakerRecord speaker) {
        log.debug("Saving speaker: {}", speaker.name());
        return speakerPort.save(speaker);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndNotId(String name, Long excludeId) {
        log.debug("Checking if speaker exists with name {} excluding id {}", name, excludeId);
        return speakerPort.existsByNameAndNotId(name, excludeId);
    }

}