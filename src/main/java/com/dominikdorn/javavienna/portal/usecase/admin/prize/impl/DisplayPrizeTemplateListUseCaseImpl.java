package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.DisplayPrizeTemplateListUseCase;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplayPrizeTemplateListUseCaseImpl implements DisplayPrizeTemplateListUseCase {

  private final PrizePort prizePort;

  @Override
  public List<PrizeTemplateRecord> execute() {
    return prizePort.getAllPrizeTemplateRecords();
  }
}
