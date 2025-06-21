package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import java.util.List;
import java.util.Optional;

public interface PrizeApplicationService {

  // Prize management
  // Methods below have been partially replaced by use cases:
  // - Use DisplayPrizeListUseCase instead of getPrizesForEvent
  // - Use CreatePrizeUseCase instead of savePrize for new prizes
  // - Use UpdatePrizeUseCase instead of savePrize for updates
  // - Use DeletePrizeUseCase instead of deletePrize
  Optional<PrizeRecord> getPrizeById(Long id);

  List<PrizeRecord> getPrizesForEvent(Long eventId);

  // Still used by PrizeListComponent
  PrizeFormRecord savePrizeFormForEvent(PrizeFormRecord prizeForm, Long eventId);

  void deletePrize(Long prizeId);

  PrizeRecord awardPrize(PrizeRecord prize, ParticipantRecord participant);

  // Prize template management
  List<PrizeTemplateRecord> getAllPrizeTemplateRecords();

  PrizeRecord createPrizeFromTemplateForEvent(Long templateId, Long eventId,
      String voucherCode);

  PrizeTemplateRecord savePrizeTemplateRecord(PrizeTemplateRecord prizeTemplate);

  void deletePrizeTemplate(Long templateId);

}
