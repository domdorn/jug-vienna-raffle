package com.dominikdorn.javavienna.portal.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Security tests for public static resources.
 *
 * <p>Verifies that Vaadin framework resources, CSS, and icons remain accessible to anonymous users
 * without authentication.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.security.enabled=true")
class VaadinStaticResourceSecurityTest {

  @Autowired private MockMvc mockMvc;

  // Common static resource patterns that should be publicly accessible
  private static final String[] PUBLIC_RESOURCES = {
    "/VAADIN/",
    "/line-awesome/",
    "/favicon.ico",
    "/icons/",
    "/images/",
    "/styles/",
    "/sw.js", // Service worker
    "/manifest.webmanifest", // PWA manifest
    "/offline.html" // Offline page
  };

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/VAADIN/static/client/",
        "/line-awesome/1.0.0/css/line-awesome.min.css",
        "/favicon.ico"
      })
  @WithAnonymousUser
  void staticResources_anonymousAccess_shouldBeAllowed(String resource) throws Exception {
    mockMvc
        .perform(get(resource))
        // Accept either 200 (resource exists) or 404 (resource doesn't exist but is public)
        .andExpect(
            result -> {
              int status = result.getResponse().getStatus();
              if (status != 200 && status != 404) {
                throw new AssertionError(
                    "Expected status 200 or 404 but got " + status + " for resource: " + resource);
              }
            });
  }

  @Test
  @WithAnonymousUser
  void vaadinStaticClientResources_shouldBePublic() throws Exception {
    // Vaadin's client-side JavaScript bundles
    mockMvc
        .perform(get("/VAADIN/static/client/"))
        .andExpect(
            result -> {
              int status = result.getResponse().getStatus();
              // Should not be 403 Forbidden or 302 Redirect to login
              if (status == 403 || status == 302) {
                throw new AssertionError(
                    "Vaadin static resources should be public, got status: " + status);
              }
            });
  }

  @Test
  @WithAnonymousUser
  void lineAwesomeIcons_shouldBePublic() throws Exception {
    mockMvc
        .perform(get("/line-awesome/1.0.0/css/line-awesome.min.css"))
        .andExpect(
            result -> {
              int status = result.getResponse().getStatus();
              // Should not be 403 Forbidden or 302 Redirect to login
              if (status == 403 || status == 302) {
                throw new AssertionError(
                    "Line Awesome CSS should be public, got status: " + status);
              }
            });
  }

  @Test
  @WithAnonymousUser
  void favicon_shouldBePublic() throws Exception {
    mockMvc
        .perform(get("/favicon.ico"))
        .andExpect(
            result -> {
              int status = result.getResponse().getStatus();
              // Should not be 403 Forbidden or 302 Redirect to login
              if (status == 403 || status == 302) {
                throw new AssertionError("Favicon should be public, got status: " + status);
              }
            });
  }

  @Test
  @WithAnonymousUser
  void serviceWorker_shouldBePublic() throws Exception {
    mockMvc
        .perform(get("/sw.js"))
        .andExpect(
            result -> {
              int status = result.getResponse().getStatus();
              // Should not be 403 Forbidden or 302 Redirect to login
              if (status == 403 || status == 302) {
                throw new AssertionError("Service worker should be public, got status: " + status);
              }
            });
  }

  @Test
  @WithAnonymousUser
  void pwaManifest_shouldBePublic() throws Exception {
    mockMvc
        .perform(get("/manifest.webmanifest"))
        .andExpect(
            result -> {
              int status = result.getResponse().getStatus();
              // Should not be 403 Forbidden or 302 Redirect to login
              if (status == 403 || status == 302) {
                throw new AssertionError("PWA manifest should be public, got status: " + status);
              }
            });
  }

  @Test
  @WithAnonymousUser
  void offlinePage_shouldBePublic() throws Exception {
    mockMvc
        .perform(get("/offline.html"))
        .andExpect(
            result -> {
              int status = result.getResponse().getStatus();
              // Should not be 403 Forbidden or 302 Redirect to login
              if (status == 403 || status == 302) {
                throw new AssertionError("Offline page should be public, got status: " + status);
              }
            });
  }
}
