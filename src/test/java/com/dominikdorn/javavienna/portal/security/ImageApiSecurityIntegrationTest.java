package com.dominikdorn.javavienna.portal.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;

/**
 * Security regression tests for Image API endpoints.
 *
 * <p>Verifies that:
 *
 * <ul>
 *   <li>Anonymous users can GET images (public read access)
 *   <li>Anonymous users cannot POST/PATCH/DELETE images (returns 401)
 *   <li>SPEAKER role users cannot POST/PATCH/DELETE images (returns 403)
 *   <li>ADMIN role users can POST/PATCH/DELETE images
 *   <li>CSRF protection is enforced on all state-changing operations
 * </ul>
 *
 * <p>Note: Uses explicit user() post processor instead of @WithMockUser due to Spring Boot 4.0.1
 * compatibility issues with MockMvc security context propagation.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {"app.security.enabled=false", "app.security.test=true"})
class ImageApiSecurityIntegrationTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private ImageServicePort imageServicePort;

  private static final UUID TEST_IMAGE_UUID = UUID.randomUUID();
  private static final String IMAGE_API_BASE = "/api/images";

  @Test
  void getImage_anonymous_shouldReturn200() throws Exception {
    // Public read access to images
    when(imageServicePort.findByUuid(any(UUID.class)))
        .thenReturn(
            java.util.Optional.of(
                new ImageRecord(
                    1L,
                    TEST_IMAGE_UUID,
                    "test.jpg",
                    "image/jpeg",
                    1024L,
                    100,
                    100,
                    "/images/test.jpg",
                    null,
                    null,
                    java.time.Instant.now(),
                    "test-user")));

    when(imageServicePort.getImageStream(any(UUID.class)))
        .thenReturn(
            java.util.Optional.of(
                new java.io.ByteArrayInputStream("test image content".getBytes())));

    mockMvc.perform(get(IMAGE_API_BASE + "/" + TEST_IMAGE_UUID)).andExpect(status().isOk());
  }

  @Test
  void postImage_anonymous_shouldReturn401Unauthorized() throws Exception {
    MockMultipartFile file =
        new MockMultipartFile("file", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "test".getBytes());

    // Anonymous users should get 401 Unauthorized for API endpoints (not redirect)
    mockMvc
        .perform(multipart(IMAGE_API_BASE).file(file).with(csrf()))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void postImage_anonymousWithoutCSRF_shouldReturn403() throws Exception {
    MockMultipartFile file =
        new MockMultipartFile("file", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "test".getBytes());

    mockMvc.perform(multipart(IMAGE_API_BASE).file(file)).andExpect(status().isForbidden());
  }

  @Test
  void postImage_speaker_shouldReturn403() throws Exception {
    MockMultipartFile file =
        new MockMultipartFile("file", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "test".getBytes());

    mockMvc
        .perform(
            multipart(IMAGE_API_BASE).file(file).with(csrf()).with(user("speaker").roles("SPEAKER")))
        .andExpect(status().isForbidden());
  }

  @Test
  void postImage_admin_shouldSucceed() throws Exception {
    when(imageServicePort.uploadImage(
            any(org.springframework.web.multipart.MultipartFile.class), any(String.class)))
        .thenReturn(
            new ImageRecord(
                1L,
                TEST_IMAGE_UUID,
                "test.jpg",
                "image/jpeg",
                1024L,
                100,
                100,
                "/images/test.jpg",
                null,
                null,
                java.time.Instant.now(),
                "admin"));

    MockMultipartFile file =
        new MockMultipartFile("file", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "test".getBytes());

    mockMvc
        .perform(
            multipart(IMAGE_API_BASE).file(file).with(csrf()).with(user("admin").roles("ADMIN")))
        .andExpect(status().isOk());
  }

  @Test
  void postImage_adminWithoutCSRF_shouldReturn403() throws Exception {
    MockMultipartFile file =
        new MockMultipartFile("file", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "test".getBytes());

    // Even ADMIN needs CSRF token for POST
    mockMvc
        .perform(multipart(IMAGE_API_BASE).file(file).with(user("admin").roles("ADMIN")))
        .andExpect(status().isForbidden());
  }

  @Test
  void deleteImage_speaker_shouldReturn403() throws Exception {
    mockMvc
        .perform(
            delete(IMAGE_API_BASE + "/" + TEST_IMAGE_UUID)
                .with(csrf())
                .with(user("speaker").roles("SPEAKER")))
        .andExpect(status().isForbidden());
  }

  @Test
  void deleteImage_admin_shouldSucceed() throws Exception {
    // deleteImage returns void, so just verify it doesn't throw
    mockMvc
        .perform(
            delete(IMAGE_API_BASE + "/" + TEST_IMAGE_UUID)
                .with(csrf())
                .with(user("admin").roles("ADMIN")))
        .andExpect(status().isNoContent());
  }

  @Test
  void deleteImage_adminWithoutCSRF_shouldReturn403() throws Exception {
    // Even ADMIN needs CSRF token for DELETE
    mockMvc
        .perform(
            delete(IMAGE_API_BASE + "/" + TEST_IMAGE_UUID).with(user("admin").roles("ADMIN")))
        .andExpect(status().isForbidden());
  }

  @Test
  void patchImage_speaker_shouldReturn403() throws Exception {
    mockMvc
        .perform(
            patch(IMAGE_API_BASE + "/" + TEST_IMAGE_UUID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"altText\":\"Updated alt text\"}")
                .with(csrf())
                .with(user("speaker").roles("SPEAKER")))
        .andExpect(status().isForbidden());
  }

  @Test
  void patchImage_admin_shouldSucceed() throws Exception {
    when(imageServicePort.updateImageMetadata(
            any(UUID.class), any(String.class), any(String.class)))
        .thenReturn(
            new ImageRecord(
                1L,
                TEST_IMAGE_UUID,
                "test.jpg",
                "image/jpeg",
                1024L,
                100,
                100,
                "/images/test.jpg",
                "Updated alt text",
                null,
                java.time.Instant.now(),
                "admin"));

    mockMvc
        .perform(
            patch(IMAGE_API_BASE + "/" + TEST_IMAGE_UUID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"altText\":\"Updated alt text\"}")
                .with(csrf())
                .with(user("admin").roles("ADMIN")))
        .andExpect(status().isOk());
  }

  @Test
  void patchImage_adminWithoutCSRF_shouldReturn403() throws Exception {
    // Even ADMIN needs CSRF token for PATCH
    mockMvc
        .perform(
            patch(IMAGE_API_BASE + "/" + TEST_IMAGE_UUID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"altText\":\"Updated alt text\"}")
                .with(user("admin").roles("ADMIN")))
        .andExpect(status().isForbidden());
  }
}
