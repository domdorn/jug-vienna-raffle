package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.RemoveTalkResourceUseCase;

@ExtendWith(MockitoExtension.class)
class RemoveTalkResourceUseCaseImplTest {

  @Mock private TalkWritePort talkWritePort;

  private RemoveTalkResourceUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase = new RemoveTalkResourceUseCaseImpl(talkWritePort);
  }

  @Test
  void shouldRemoveExistingResource() {
    when(talkWritePort.removeResource(42L)).thenReturn(true);

    var result = useCase.execute(new RemoveTalkResourceUseCase.Input(42L));

    assertThat(result.success()).isTrue();
  }

  @Test
  void shouldFailWhenResourceMissing() {
    when(talkWritePort.removeResource(42L)).thenReturn(false);

    var result = useCase.execute(new RemoveTalkResourceUseCase.Input(42L));

    assertThat(result.success()).isFalse();
    assertThat(result.errorMessage()).contains("not found");
  }
}
