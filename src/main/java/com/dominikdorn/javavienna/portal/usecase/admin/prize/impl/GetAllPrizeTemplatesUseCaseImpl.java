package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.GetAllPrizeTemplatesUseCase;

@Service
@Transactional(readOnly = true)
public class GetAllPrizeTemplatesUseCaseImpl implements GetAllPrizeTemplatesUseCase {

  private final PrizePort prizePort;

  public GetAllPrizeTemplatesUseCaseImpl(PrizePort prizePort) {
    this.prizePort = prizePort;
  }

  @Override
  public List<PrizeTemplateRecord> execute() {
    return prizePort.getAllPrizeTemplateRecords();
  }
}
