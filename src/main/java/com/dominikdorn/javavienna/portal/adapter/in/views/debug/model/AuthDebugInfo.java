package com.dominikdorn.javavienna.portal.adapter.in.views.debug.model;

import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Model class containing authentication debug information
 */
@Getter
@Builder
public class AuthDebugInfo {
    private final boolean authenticated;
    private final String principalType;
    private final String authenticationType;
    private final String username;
    private final String name;
    private final String email;
    private final String userId;
    private final String subject;
    private final List<String> authorities;
    private final List<String> roles;
    private final Map<String, Object> tokenInfo;
    private final Map<String, Object> allClaims;
    private final Map<String, Object> meetupClaims;
    
    public static AuthDebugInfo fromAuthentication(Authentication auth, 
                                                   Optional<com.dominikdorn.javavienna.portal.security.data.KeycloakUser> user) {
        AuthDebugInfoBuilder builder = AuthDebugInfo.builder()
                .authenticated(auth != null && auth.isAuthenticated() && 
                             !auth.getPrincipal().equals("anonymousUser"));
        
        if (auth != null) {
            builder.principalType(auth.getPrincipal().getClass().getSimpleName())
                   .authenticationType(auth.getClass().getSimpleName());
            
            List<String> authorities = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .sorted()
                    .collect(Collectors.toList());
            
            builder.authorities(authorities)
                   .roles(authorities.stream()
                           .filter(a -> a.startsWith("ROLE_"))
                           .map(a -> a.substring(5))
                           .sorted()
                           .collect(Collectors.toList()));
        }
        
        if (user.isPresent()) {
            var keycloakUser = user.get();
            builder.name(keycloakUser.getName())
                   .email(keycloakUser.getEmail())
                   .userId(keycloakUser.getId())
                   .subject(keycloakUser.getSubject());
            
            if (keycloakUser.getClaims() != null) {
                builder.allClaims(new HashMap<>(keycloakUser.getClaims()));
                
                // Extract username from claims
                if (keycloakUser.getClaims().containsKey("preferred_username")) {
                    builder.username(String.valueOf(keycloakUser.getClaims().get("preferred_username")));
                }
                
                // Extract Meetup claims
                builder.meetupClaims(extractMeetupClaims(keycloakUser.getClaims()));
            }
            
            // Extract token info
            if (keycloakUser.getIdToken() != null) {
                builder.tokenInfo(extractTokenInfo(keycloakUser.getIdToken()));
            }
        }
        
        return builder.build();
    }
    
    private static Map<String, Object> extractTokenInfo(OidcIdToken token) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("jti", token.getClaim("jti"));
        info.put("subject", token.getSubject());
        info.put("issuer", token.getIssuer().toString());
        info.put("audience", String.join(", ", token.getAudience()));
        info.put("issuedAt", token.getIssuedAt());
        info.put("expiresAt", token.getExpiresAt());
        info.put("sessionState", token.getClaim("session_state"));
        info.put("expired", token.getExpiresAt() != null && 
                           Instant.now().isAfter(token.getExpiresAt()));
        return info;
    }
    
    private static Map<String, Object> extractMeetupClaims(Map<String, Object> claims) {
        Set<String> meetupKeys = Set.of(
            "memberUrl", "memberPhotoUrl", "isMember", "isOrganizer",
            "isCoorganizer", "isAsstOrganizer", "isEventOrganizer",
            "meetupRole", "meetupLeadershipTeam"
        );
        
        return claims.entrySet().stream()
                .filter(e -> e.getKey().toLowerCase().contains("meetup") || 
                           meetupKeys.contains(e.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }
}