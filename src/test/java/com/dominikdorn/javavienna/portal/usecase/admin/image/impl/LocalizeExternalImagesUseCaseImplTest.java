package com.dominikdorn.javavienna.portal.usecase.admin.image.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.port.out.ImageFetchPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.company.UpdateCompanyUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Input;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Outcome;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Result;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Scope;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerPhotoUseCase;

@ExtendWith(MockitoExtension.class)
class LocalizeExternalImagesUseCaseImplTest {

  @Mock private SpeakerWritePort speakerWritePort;
  @Mock private CompanyWritePort companyWritePort;
  @Mock private ImageFetchPort imageFetchPort;
  @Mock private ImageServicePort imageService;
  @Mock private SetSpeakerPhotoUseCase setSpeakerPhotoUseCase;
  @Mock private UpdateCompanyUseCase updateCompanyUseCase;

  private LocalizeExternalImagesUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase =
        new LocalizeExternalImagesUseCaseImpl(
            speakerWritePort,
            companyWritePort,
            imageFetchPort,
            imageService,
            setSpeakerPhotoUseCase,
            updateCompanyUseCase);
  }

  private SpeakerRecord speaker(Long id, String name, String picUrl, UUID imageUuid) {
    return new SpeakerRecord(
        id, name, "bio", picUrl, imageUuid, null, null, null, null, true,
        LocalDateTime.now(), LocalDateTime.now());
  }

  private CompanyRecord company(Long id, String name, String logoUrl, UUID logoImageUuid) {
    return new CompanyRecord(
        id, name, logoUrl, logoImageUuid, "https://x", "desc",
        LocalDateTime.now(), LocalDateTime.now());
  }

  private ImageRecord storedImage(UUID uuid) {
    return new ImageRecord(
        1L, uuid, "speaker-1.jpg", "image/jpeg", 123L, 100, 100, "a/ab/abc/" + uuid + ".jpg",
        null, null, java.time.Instant.now(), "localize-images");
  }

  @Test
  void localizesSpeakerExternalUrlAndLinksStoredImage() throws IOException {
    UUID newUuid = UUID.randomUUID();
    when(speakerWritePort.findAll())
        .thenReturn(List.of(speaker(7L, "Ada", "https://github.com/ada.png", null)));
    when(companyWritePort.findAll()).thenReturn(List.of());
    when(imageFetchPort.fetch("https://github.com/ada.png"))
        .thenReturn(new ImageFetchPort.Fetched(new byte[] {1, 2, 3}, "image/png"));
    when(imageService.uploadImage(any(InputStream.class), anyString(), anyString(), anyString()))
        .thenReturn(storedImage(newUuid));
    when(setSpeakerPhotoUseCase.execute(any())).thenReturn(SetSpeakerPhotoUseCase.Result.ok());

    Result result = useCase.execute(new Input(Scope.BOTH, false, false, null));

    assertThat(result.count(Outcome.LOCALIZED)).isEqualTo(1);

    ArgumentCaptor<SetSpeakerPhotoUseCase.Input> captor =
        ArgumentCaptor.forClass(SetSpeakerPhotoUseCase.Input.class);
    verify(setSpeakerPhotoUseCase).execute(captor.capture());
    assertThat(captor.getValue().speakerId()).isEqualTo(7L);
    assertThat(captor.getValue().imageUuid()).isEqualTo(newUuid);
  }

  @Test
  void skipsSpeakerThatAlreadyHasLocalImage() {
    when(speakerWritePort.findAll())
        .thenReturn(
            List.of(speaker(7L, "Ada", "https://github.com/ada.png", UUID.randomUUID())));
    when(companyWritePort.findAll()).thenReturn(List.of());

    Result result = useCase.execute(new Input(Scope.BOTH, false, false, null));

    assertThat(result.count(Outcome.SKIPPED_ALREADY_LOCAL)).isEqualTo(1);
    verify(imageFetchPort, never()).fetch(anyString());
    verify(setSpeakerPhotoUseCase, never()).execute(any());
  }

  @Test
  void skipsLinkedInByDefaultButReportsIt() {
    when(speakerWritePort.findAll())
        .thenReturn(
            List.of(speaker(7L, "Ada", "https://media.licdn.com/dms/image/abc?token=xyz", null)));
    when(companyWritePort.findAll()).thenReturn(List.of());

    Result result = useCase.execute(new Input(Scope.BOTH, false, false, null));

    assertThat(result.count(Outcome.SKIPPED_LINKEDIN)).isEqualTo(1);
    verify(imageFetchPort, never()).fetch(anyString());
  }

  @Test
  void dryRunFetchesNothingAndWritesNothing() {
    when(speakerWritePort.findAll())
        .thenReturn(List.of(speaker(7L, "Ada", "https://github.com/ada.png", null)));
    when(companyWritePort.findAll()).thenReturn(List.of());

    Result result = useCase.execute(new Input(Scope.BOTH, true, false, null));

    assertThat(result.count(Outcome.WOULD_LOCALIZE)).isEqualTo(1);
    verify(imageFetchPort, never()).fetch(anyString());
    verify(setSpeakerPhotoUseCase, never()).execute(any());
  }

  @Test
  void localizesCompanyLogoThroughUpdateCompanyUseCase() throws IOException {
    UUID newUuid = UUID.randomUUID();
    when(speakerWritePort.findAll()).thenReturn(List.of());
    when(companyWritePort.findAll())
        .thenReturn(
            List.of(company(3L, "Dynatrace", "https://secure.meetupstatic.com/x.jpg", null)));
    when(imageFetchPort.fetch("https://secure.meetupstatic.com/x.jpg"))
        .thenReturn(new ImageFetchPort.Fetched(new byte[] {9}, "image/jpeg"));
    when(imageService.uploadImage(any(InputStream.class), anyString(), anyString(), anyString()))
        .thenReturn(storedImage(newUuid));
    when(updateCompanyUseCase.execute(any()))
        .thenReturn(UpdateCompanyUseCase.Result.createSuccess(null));

    Result result = useCase.execute(new Input(Scope.BOTH, false, false, null));

    assertThat(result.count(Outcome.LOCALIZED)).isEqualTo(1);

    ArgumentCaptor<UpdateCompanyUseCase.Input> captor =
        ArgumentCaptor.forClass(UpdateCompanyUseCase.Input.class);
    verify(updateCompanyUseCase).execute(captor.capture());
    assertThat(captor.getValue().id()).isEqualTo(3L);
    assertThat(captor.getValue().logoImageUuid()).isEqualTo(newUuid);
  }
}
