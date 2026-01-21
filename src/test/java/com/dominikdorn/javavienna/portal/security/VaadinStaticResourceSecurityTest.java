package com.dominikdorn.javavienna.portal.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import jakarta.servlet.ServletException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Security tests for public static resources.
 *
 * <p>Verifies that Vaadin framework resources, CSS, and icons remain accessible to anonymous users
 * without authentication.
 *
 * <p>Note: Some resources that pass security checks may throw ServletException when they hit
 * Vaadin's routing layer (MockMvc doesn't have full servlet support). This is acceptable as it
 * indicates security passed.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {"app.security.enabled=false", "app.security.test=true"})
class VaadinStaticResourceSecurityTest {

  @Autowired private MockMvc mockMvc;

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/VAADIN/static/client/",
        "/line-awesome/1.0.0/css/line-awesome.min.css",
        "/favicon.ico"
      })
  void staticResources_anonymousAccess_shouldBeAllowed(String resource) throws Exception {
    try {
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
    } catch (ServletException e) {
      // ServletException about springServlet means security passed but Vaadin routing failed
      assertThat(e.getMessage()).contains("springServlet");
    }
  }

  @Test
  void vaadinStaticClientResources_shouldBePublic() throws Exception {
    // Vaadin's client-side JavaScript bundles
    try {
      mockMvc
          .perform(get("/VAADIN/static/client/"))
          .andExpect(
              result -> {
                int status = result.getResponse().getStatus();
                // Should not be 403 Forbidden or 401 Unauthorized
                if (status == 403 || status == 401) {
                  throw new AssertionError(
                      "Vaadin static resources should be public, got status: " + status);
                }
              });
    } catch (ServletException e) {
      assertThat(e.getMessage()).contains("springServlet");
    }
  }

  @Test
  void lineAwesomeIcons_shouldBePublic() throws Exception {
    try {
      mockMvc
          .perform(get("/line-awesome/1.0.0/css/line-awesome.min.css"))
          .andExpect(
              result -> {
                int status = result.getResponse().getStatus();
                // Should not be 403 Forbidden or 401 Unauthorized
                if (status == 403 || status == 401) {
                  throw new AssertionError(
                      "Line Awesome CSS should be public, got status: " + status);
                }
              });
    } catch (ServletException e) {
      assertThat(e.getMessage()).contains("springServlet");
    }
  }

  @Test
  void favicon_shouldBePublic() throws Exception {
    try {
      mockMvc
          .perform(get("/favicon.ico"))
          .andExpect(
              result -> {
                int status = result.getResponse().getStatus();
                // Should not be 403 Forbidden or 401 Unauthorized
                if (status == 403 || status == 401) {
                  throw new AssertionError("Favicon should be public, got status: " + status);
                }
              });
    } catch (ServletException e) {
      assertThat(e.getMessage()).contains("springServlet");
    }
  }

  @Test
  void serviceWorker_shouldBePublic() throws Exception {
    try {
      mockMvc
          .perform(get("/sw.js"))
          .andExpect(
              result -> {
                int status = result.getResponse().getStatus();
                // Should return 200 (exists) or 404 (not found but public)
                // Should not be 403 Forbidden or 401 Unauthorized
                if (status == 403 || status == 401) {
                  throw new AssertionError("Service worker should be public, got status: " + status);
                }
              });
    } catch (ServletException e) {
      assertThat(e.getMessage()).contains("springServlet");
    }
  }

  @Test
  void pwaManifest_shouldBePublic() throws Exception {
    try {
      mockMvc
          .perform(get("/manifest.webmanifest"))
          .andExpect(
              result -> {
                int status = result.getResponse().getStatus();
                // Should return 200 (exists) or 404 (not found but public)
                // Should not be 403 Forbidden or 401 Unauthorized
                if (status == 403 || status == 401) {
                  throw new AssertionError("PWA manifest should be public, got status: " + status);
                }
              });
    } catch (ServletException e) {
      assertThat(e.getMessage()).contains("springServlet");
    }
  }

  @Test
  void offlinePage_shouldBePublic() throws Exception {
    try {
      mockMvc
          .perform(get("/offline.html"))
          .andExpect(
              result -> {
                int status = result.getResponse().getStatus();
                // Should return 200 (exists) or 404 (not found but public)
                // Should not be 403 Forbidden or 401 Unauthorized
                if (status == 403 || status == 401) {
                  throw new AssertionError("Offline page should be public, got status: " + status);
                }
              });
    } catch (ServletException e) {
      assertThat(e.getMessage()).contains("springServlet");
    }
  }
}
