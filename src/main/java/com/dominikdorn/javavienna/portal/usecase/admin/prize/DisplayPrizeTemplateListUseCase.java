package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;

public interface DisplayPrizeTemplateListUseCase {

  List<PrizeTemplateRecord> execute();
}
