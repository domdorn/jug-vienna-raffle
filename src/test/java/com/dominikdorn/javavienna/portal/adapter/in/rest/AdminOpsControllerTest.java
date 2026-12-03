package com.dominikdorn.javavienna.portal.adapter.in.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.usecase.admin.company.ManageSpeakerCompanyUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Item;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Outcome;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Scope;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerLinksUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerPhotoFromUrlUseCase;

import java.time.LocalDate;

/**
 * Web-layer tests for the always-on operator ops API. Use cases are mocked; no network and no DB.
 * The ops key auth, param parsing, and JSON response shape are verified via MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(
    properties = {
      // Load the dev security chain (permitAll + CSRF disabled) so requests reach the controller;
      // the controller's own X-Ops-Key auth is what these tests exercise, matching how the real
      // always-on SecurityConfiguration exempts /api/admin/** from CSRF and OAuth.
      "app.security.enabled=false",
      "app.security.test=false",
      "curation.api-key=test-ops-key"
    })
class AdminOpsControllerTest {

  private static final String KEY = "test-ops-key";

  @Autowired private MockMvc mockMvc;

  @MockitoBean private LocalizeExternalImagesUseCase localizeExternalImagesUseCase;
  @MockitoBean private SetSpeakerPhotoFromUrlUseCase setSpeakerPhotoFromUrlUseCase;
  @MockitoBean private ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase;
  @MockitoBean private SetSpeakerLinksUseCase setSpeakerLinksUseCase;

  @Test
  void localizeImages_withoutKey_shouldReturn401() throws Exception {
    mockMvc
        .perform(post("/api/admin/localize-images"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(localizeExternalImagesUseCase);
  }

  @Test
  void localizeImages_wrongKey_shouldReturn401() throws Exception {
    mockMvc
        .perform(post("/api/admin/localize-images").header("X-Ops-Key", "nope"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(localizeExternalImagesUseCase);
  }

  @Test
  void localizeImages_withKey_shouldInvokeUseCaseWithParsedParamsAndReturnSummary()
      throws Exception {
    when(localizeExternalImagesUseCase.execute(any()))
        .thenReturn(
            new LocalizeExternalImagesUseCase.Result(
                List.of(
                    new Item("speaker", 3L, "Ada", "http://ex/a.png", Outcome.WOULD_LOCALIZE, null),
                    new Item("company", 9L, "Acme", "http://ex/b.svg", Outcome.WOULD_LOCALIZE, null))));

    mockMvc
        .perform(
            post("/api/admin/localize-images")
                .param("scope", "SPEAKERS")
                .param("dryRun", "true")
                .param("includeLinkedin", "true")
                .param("limit", "5")
                .header("X-Ops-Key", KEY))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dryRun").value(true))
        .andExpect(jsonPath("$.counts.would").value(2))
        .andExpect(jsonPath("$.items.length()").value(2))
        .andExpect(jsonPath("$.items[0].kind").value("speaker"))
        .andExpect(jsonPath("$.items[0].entityId").value(3))
        .andExpect(jsonPath("$.items[0].status").value("WOULD_LOCALIZE"));

    ArgumentCaptor<LocalizeExternalImagesUseCase.Input> captor =
        ArgumentCaptor.forClass(LocalizeExternalImagesUseCase.Input.class);
    verify(localizeExternalImagesUseCase).execute(captor.capture());
    LocalizeExternalImagesUseCase.Input in = captor.getValue();
    org.junit.jupiter.api.Assertions.assertEquals(Scope.SPEAKERS, in.scope());
    org.junit.jupiter.api.Assertions.assertTrue(in.dryRun());
    org.junit.jupiter.api.Assertions.assertTrue(in.includeLinkedIn());
    org.junit.jupiter.api.Assertions.assertEquals(5, in.limit());
  }

  @Test
  void setSpeakerPhoto_withoutKey_shouldReturn401() throws Exception {
    mockMvc
        .perform(
            post("/api/admin/speakers/3/photo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"http://ex/a.png\"}"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(setSpeakerPhotoFromUrlUseCase);
  }

  @Test
  void setSpeakerPhoto_withKey_shouldStoreLinkAndReturnUuidAndId() throws Exception {
    UUID uuid = UUID.randomUUID();
    when(setSpeakerPhotoFromUrlUseCase.execute(any()))
        .thenReturn(SetSpeakerPhotoFromUrlUseCase.Result.ok(uuid, 200, 200));

    mockMvc
        .perform(
            post("/api/admin/speakers/3/photo")
                .header("X-Ops-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"http://ex/a.png\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.imageUuid").value(uuid.toString()))
        .andExpect(jsonPath("$.speakerId").value(3));

    ArgumentCaptor<SetSpeakerPhotoFromUrlUseCase.Input> captor =
        ArgumentCaptor.forClass(SetSpeakerPhotoFromUrlUseCase.Input.class);
    verify(setSpeakerPhotoFromUrlUseCase).execute(captor.capture());
    org.junit.jupiter.api.Assertions.assertEquals(3L, captor.getValue().speakerId());
    org.junit.jupiter.api.Assertions.assertEquals("http://ex/a.png", captor.getValue().url());
  }

  @Test
  void addSpeakerCompany_withoutKey_shouldReturn401() throws Exception {
    mockMvc
        .perform(
            post("/api/admin/speakers/123/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"companyId\":1}"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(manageSpeakerCompanyUseCase);
  }

  @Test
  void addSpeakerCompany_withKey_shouldInvokeAddAndReturnRelationship() throws Exception {
    when(manageSpeakerCompanyUseCase.execute(any()))
        .thenReturn(
            ManageSpeakerCompanyUseCase.Result.createSuccess(
                new SpeakerCompanyRecord(
                    99L, 123L, 1L, LocalDate.parse("2025-06-01"), null,
                    "Senior Software Engineer Team Lead", true, null, null)));

    mockMvc
        .perform(
            post("/api/admin/speakers/123/companies")
                .header("X-Ops-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"companyId\":1,\"jobTitle\":\"Senior Software Engineer Team Lead\","
                        + "\"startDate\":\"2025-06-01\",\"endDate\":null}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(99))
        .andExpect(jsonPath("$.speakerId").value(123))
        .andExpect(jsonPath("$.companyId").value(1))
        .andExpect(jsonPath("$.current").value(true));

    ArgumentCaptor<ManageSpeakerCompanyUseCase.Input> captor =
        ArgumentCaptor.forClass(ManageSpeakerCompanyUseCase.Input.class);
    verify(manageSpeakerCompanyUseCase).execute(captor.capture());
    ManageSpeakerCompanyUseCase.Input in = captor.getValue();
    org.junit.jupiter.api.Assertions.assertEquals(
        ManageSpeakerCompanyUseCase.Action.ADD, in.action());
    org.junit.jupiter.api.Assertions.assertEquals(123L, in.speakerId());
    org.junit.jupiter.api.Assertions.assertEquals(1L, in.companyId());
    org.junit.jupiter.api.Assertions.assertEquals(LocalDate.parse("2025-06-01"), in.startDate());
    org.junit.jupiter.api.Assertions.assertNull(in.endDate());
  }

  @Test
  void setSpeakerLinks_withoutKey_shouldReturn401() throws Exception {
    mockMvc
        .perform(
            post("/api/admin/speakers/123/links")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"linkedinUrl\":\"https://linkedin.com/in/x\"}"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(setSpeakerLinksUseCase);
  }

  @Test
  void setSpeakerLinks_withKey_shouldInvokeUseCaseAndEcho() throws Exception {
    when(setSpeakerLinksUseCase.execute(any())).thenReturn(SetSpeakerLinksUseCase.Result.ok());

    mockMvc
        .perform(
            post("/api/admin/speakers/123/links")
                .header("X-Ops-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"linkedinUrl\":\"https://www.linkedin.com/in/lukas-berger-4ab990214/\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.speakerId").value(123))
        .andExpect(jsonPath("$.linkedinUrl").value("https://www.linkedin.com/in/lukas-berger-4ab990214/"));

    ArgumentCaptor<SetSpeakerLinksUseCase.Input> captor =
        ArgumentCaptor.forClass(SetSpeakerLinksUseCase.Input.class);
    verify(setSpeakerLinksUseCase).execute(captor.capture());
    org.junit.jupiter.api.Assertions.assertEquals(123L, captor.getValue().speakerId());
    org.junit.jupiter.api.Assertions.assertEquals(
        "https://www.linkedin.com/in/lukas-berger-4ab990214/", captor.getValue().linkedinUrl());
  }
}
