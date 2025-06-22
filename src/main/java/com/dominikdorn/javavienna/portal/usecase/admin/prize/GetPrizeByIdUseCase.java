package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import java.util.Optional;

public interface GetPrizeByIdUseCase {
    
    record Input(Long prizeId) {}
    
    Optional<PrizeRecord> execute(Input input);
}