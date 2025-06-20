package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeDialogFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import java.util.List;
import java.util.Optional;

public interface PrizeApplicationService {

  // Prize management
  Optional<PrizeRecord> getPrizeById(Long id);
  
  List<PrizeRecord> getPrizesForEvent(Long eventId);

  PrizeRecord savePrize(PrizeRecord prize);
  
  PrizeFormRecord savePrizeFormForEvent(PrizeFormRecord prizeForm, Long eventId);

  void deletePrize(Long prizeId);
  
  PrizeRecord awardPrize(PrizeRecord prize, ParticipantRecord participant);

  // Prize template management
  List<PrizeTemplateRecord> getAllPrizeTemplateRecords();

  List<PrizeTemplateRecord> getPrizeTemplateRecordsByName(String namePattern);

  Optional<PrizeTemplateRecord> getPrizeTemplateRecordById(Long id);
      
  PrizeRecord createPrizeFromTemplateForEvent(Long templateId, Long eventId,
      String voucherCode);

  PrizeTemplateRecord savePrizeTemplateRecord(PrizeTemplateRecord prizeTemplate);

  void deletePrizeTemplate(Long templateId);
  
  // Prize dialog forms
  Optional<PrizeFormRecord> getPrizeFormById(Long id);

  Optional<PrizeDialogFormRecord> getPrizeDialogFormById(Long id);

  Optional<PrizeDialogFormRecord> getPrizeTemplateDialogFormById(Long id);

  PrizeDialogFormRecord createEmptyPrizeDialogForm(boolean isTemplate);

  void deletePrizeDialogForm(PrizeDialogFormRecord form);
}
