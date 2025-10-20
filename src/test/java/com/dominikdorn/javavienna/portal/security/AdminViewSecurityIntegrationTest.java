package com.dominikdorn.javavienna.portal.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Security regression tests for admin view access control.
 *
 * <p>Verifies that:
 *
 * <ul>
 *   <li>Anonymous users are redirected to login when accessing admin routes
 *   <li>SPEAKER role users receive 403 Forbidden for admin routes
 *   <li>ADMIN role users can successfully access admin routes
 * </ul>
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.security.enabled=true")
class AdminViewSecurityIntegrationTest {

  @Autowired private MockMvc mockMvc;

  // Admin routes that should be protected
  private static final String[] ADMIN_ROUTES = {
    "/admin/events",
    "/admin/events/detail",
    "/admin/locations",
    "/admin/companies",
    "/admin/sponsorships",
    "/admin/speakers",
    "/admin/speaker-badges",
    "/admin/prize-templates",
    "/admin/raffle-admin/general/1",
    "/admin/raffle-admin/spin-wheel/1",
    "/admin/cfp-proposals"
  };

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/admin/events",
        "/admin/events/detail",
        "/admin/locations",
        "/admin/companies",
        "/admin/sponsorships",
        "/admin/speakers",
        "/admin/speaker-badges",
        "/admin/prize-templates",
        "/admin/raffle-admin/general/1",
        "/admin/raffle-admin/spin-wheel/1",
        "/admin/cfp-proposals"
      })
  @WithAnonymousUser
  void anonymousUser_shouldBeUnauthorized(String route) throws Exception {
    mockMvc
        .perform(get(route).with(csrf()))
        .andExpect(status().isUnauthorized()); // 401 for API security
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/admin/events",
        "/admin/events/detail",
        "/admin/locations",
        "/admin/companies",
        "/admin/sponsorships",
        "/admin/speakers",
        "/admin/speaker-badges",
        "/admin/prize-templates",
        "/admin/raffle-admin/general/1",
        "/admin/raffle-admin/spin-wheel/1",
        "/admin/cfp-proposals"
      })
  @WithMockUser(roles = {"SPEAKER"})
  void speakerRole_shouldReceive403(String route) throws Exception {
    mockMvc.perform(get(route).with(csrf())).andExpect(status().isForbidden());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/admin/events",
        "/admin/locations",
        "/admin/companies",
        "/admin/sponsorships",
        "/admin/speakers",
        "/admin/speaker-badges",
        "/admin/prize-templates",
        "/admin/cfp-proposals"
      })
  @WithMockUser(roles = {"ADMIN"})
  void adminRole_shouldBeAllowed(String route) throws Exception {
    mockMvc.perform(get(route).with(csrf())).andExpect(status().isOk()); // Vaadin views return 200
  }

  @Test
  @WithMockUser(roles = {"ADMIN"})
  void adminRole_eventDetailView_shouldBeAllowed() throws Exception {
    // Event detail view might require an ID parameter
    mockMvc.perform(get("/admin/events/detail").with(csrf())).andExpect(status().isOk());
  }

  @Test
  @WithMockUser(roles = {"ADMIN"})
  void adminRole_generalRaffleView_shouldBeAllowed() throws Exception {
    // Raffle views require an event ID
    mockMvc.perform(get("/admin/raffle-admin/general/1").with(csrf())).andExpect(status().isOk());
  }

  @Test
  @WithMockUser(roles = {"ADMIN"})
  void adminRole_spinWheelView_shouldBeAllowed() throws Exception {
    // Spin wheel view requires an event ID
    mockMvc
        .perform(get("/admin/raffle-admin/spin-wheel/1").with(csrf()))
        .andExpect(status().isOk());
  }
}
