package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import java.util.List;

public interface GetAllPrizeTemplatesUseCase {
    
    List<PrizeTemplateRecord> execute();
}