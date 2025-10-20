package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import java.util.function.Consumer;

import org.springframework.stereotype.Component;

import com.dominikdorn.javavienna.portal.adapter.in.views.admin.components.MeetupImportDialog;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;

/**
 * Dialog service optimized for GraalVM native image compilation.
 *
 * <p>Key principles for GraalVM compatibility: 1. No runtime reflection (no
 * ApplicationContext.getBean) 2. No dynamic proxy creation 3. All dependencies resolved at compile
 * time 4. Simple, direct instantiation
 *
 * <p>This service uses a modular approach where each dialog type has its own dedicated service to
 * avoid a single service with too many dependencies.
 */
@Component
public class GraalVMFriendlyDialogService {

  private final TalkDialogService talkDialogService;
  private final MeetupDialogService meetupDialogService;

  public GraalVMFriendlyDialogService(
      TalkDialogService talkDialogService, MeetupDialogService meetupDialogService) {
    this.talkDialogService = talkDialogService;
    this.meetupDialogService = meetupDialogService;
  }

  public TalkDialog createTalkDialog(
      TalkRecord talk, String eventDescription, Consumer<TalkRecord> saveHandler) {
    return talkDialogService.createDialog(talk, eventDescription, saveHandler);
  }

  public MeetupImportDialog createMeetupImportDialog(Runnable onImportComplete) {
    return meetupDialogService.createImportDialog(onImportComplete);
  }

  // Delegate other dialog creation to specific services
}
