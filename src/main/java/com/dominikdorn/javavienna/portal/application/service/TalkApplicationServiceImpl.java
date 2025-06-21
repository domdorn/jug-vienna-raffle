package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.in.TalkApplicationService;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TalkApplicationServiceImpl implements TalkApplicationService {

    private final TalkPort talkPort;

    @Override
    @Transactional(readOnly = true)
    public Long getEventIdForTalk(Long talkId) {
        return talkPort.findEventIdForTalk(talkId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TalkRecord> getTalksBySpeakerId(Long speakerId) {
        log.debug("Getting talks for speaker: {}", speakerId);
        return talkPort.findBySpeakerId(speakerId);
    }
}