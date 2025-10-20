package com.dominikdorn.javavienna.portal.adapter.in.rest;

import java.util.Map;

import jakarta.annotation.security.RolesAllowed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Emergency endpoint to store/override Meetup bearer token for current user.
 *
 * <p>TEMPORARY: Created for emergency token management. Should be replaced with proper OAuth2 token
 * refresh flow.
 */
@RestController
@RequestMapping("/api/meetup-token")
@RolesAllowed("ADMIN")
public class MeetupTokenController {

  private static final Logger logger = LoggerFactory.getLogger(MeetupTokenController.class);
  private static final org.slf4j.Marker AUDIT = org.slf4j.MarkerFactory.getMarker("AUDIT");

  // In-memory storage (NOT PERSISTENT - will be lost on restart)
  // TODO: Replace with proper database storage
  private static final java.util.concurrent.ConcurrentHashMap<String, String> tokenStorage =
      new java.util.concurrent.ConcurrentHashMap<>();

  @PostMapping("/set")
  public ResponseEntity<Map<String, String>> setToken(
      @AuthenticationPrincipal OAuth2User principal, @RequestBody Map<String, String> request) {

    if (principal == null) {
      return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
    }

    String token = request.get("token");
    if (token == null || token.isBlank()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Token is required"));
    }

    String userId = principal.getAttribute("sub");
    String username = principal.getAttribute("preferred_username");

    tokenStorage.put(userId, token);

    logger.info(
        AUDIT,
        "Meetup token updated for user='{}' (id={}) from IP={}",
        username,
        userId,
        getClientIp());

    return ResponseEntity.ok(
        Map.of(
            "message",
            "Token stored successfully",
            "userId",
            userId,
            "username",
            username != null ? username : "unknown"));
  }

  @PostMapping("/get")
  public ResponseEntity<Map<String, String>> getToken(
      @AuthenticationPrincipal OAuth2User principal) {

    if (principal == null) {
      return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
    }

    String userId = principal.getAttribute("sub");
    String token = tokenStorage.get(userId);

    if (token == null) {
      return ResponseEntity.status(404).body(Map.of("error", "No token stored for this user"));
    }

    return ResponseEntity.ok(Map.of("token", token, "userId", userId));
  }

  @PostMapping("/clear")
  public ResponseEntity<Map<String, String>> clearToken(
      @AuthenticationPrincipal OAuth2User principal) {

    if (principal == null) {
      return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
    }

    String userId = principal.getAttribute("sub");
    String username = principal.getAttribute("preferred_username");

    tokenStorage.remove(userId);

    logger.info(
        AUDIT,
        "Meetup token cleared for user='{}' (id={}) from IP={}",
        username,
        userId,
        getClientIp());

    return ResponseEntity.ok(Map.of("message", "Token cleared successfully"));
  }

  private String getClientIp() {
    try {
      var request = com.vaadin.flow.server.VaadinService.getCurrentRequest();
      if (request != null) {
        return request.getRemoteAddr();
      }
    } catch (Exception e) {
      // Ignore if not in Vaadin context
    }
    return "unknown";
  }
}
