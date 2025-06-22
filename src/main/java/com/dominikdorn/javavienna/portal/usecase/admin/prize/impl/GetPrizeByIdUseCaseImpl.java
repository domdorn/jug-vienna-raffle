package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.GetPrizeByIdUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetPrizeByIdUseCaseImpl implements GetPrizeByIdUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(GetPrizeByIdUseCaseImpl.class);
    
    private final PrizePort prizePort;
    
    @Override
    public Optional<PrizeRecord> execute(Input input) {
        if (input.prizeId() == null) {
            logger.warn("Prize ID is null");
            return Optional.empty();
        }
        
        return prizePort.getPrizeById(input.prizeId());
    }
}