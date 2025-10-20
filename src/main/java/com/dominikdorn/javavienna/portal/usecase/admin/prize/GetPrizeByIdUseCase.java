package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;

public interface GetPrizeByIdUseCase {

  record Input(Long prizeId) {}

  Optional<PrizeRecord> execute(Input input);
}
