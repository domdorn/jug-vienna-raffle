package com.dominikdorn.javavienna.portal.security.data;

import java.net.URL;
import java.util.*;
import java.util.function.Predicate;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class KeycloakUser implements OidcUser {
  private String id;
  private String email;
  private String firstName;
  private String lastName;
  private Collection<String> roles;

  private String locale;

  private Collection<? extends GrantedAuthority> authorities;

  @JsonIgnore private OidcIdToken idToken;
  private String sessionId;
  private String avatarUrl;
  private String subject;
  private URL issuer;
  @JsonIgnore private Map<String, Object> claims;

  public OidcUserInfo getUserInfo() {
    return null;
  }

  public Map<String, Object> getAttributes() {
    return Collections.emptyMap();
  }

  public String getName() {
    return "%s %s".formatted(firstName, lastName);
  }

  public String getLocale() {
    return Optional.ofNullable(locale)
        .map(String::strip)
        .filter(Predicate.not(String::isEmpty))
        .orElse(Locale.ENGLISH.getLanguage());
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public Collection<String> getRoles() {
    return roles;
  }

  public void setRoles(Collection<String> roles) {
    this.roles = roles;
  }

  public void setLocale(String locale) {
    this.locale = locale;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }

  public void setAuthorities(Collection<? extends GrantedAuthority> authorities) {
    this.authorities = authorities;
  }

  @Override
  public OidcIdToken getIdToken() {
    return idToken;
  }

  public void setIdToken(OidcIdToken idToken) {
    this.idToken = idToken;
  }

  public String getSessionId() {
    return sessionId;
  }

  public void setSessionId(String sessionId) {
    this.sessionId = sessionId;
  }

  public String getAvatarUrl() {
    return avatarUrl;
  }

  public void setAvatarUrl(String avatarUrl) {
    this.avatarUrl = avatarUrl;
  }

  public String getSubject() {
    return subject;
  }

  public void setSubject(String subject) {
    this.subject = subject;
  }

  public URL getIssuer() {
    return issuer;
  }

  public void setIssuer(URL issuer) {
    this.issuer = issuer;
  }

  @Override
  public Map<String, Object> getClaims() {
    return claims;
  }

  public void setClaims(Map<String, Object> claims) {
    this.claims = claims;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof KeycloakUser)) {
      return false;
    }
    KeycloakUser that = (KeycloakUser) o;
    return Objects.equals(id, that.id)
        && Objects.equals(email, that.email)
        && Objects.equals(firstName, that.firstName)
        && Objects.equals(lastName, that.lastName)
        && Objects.equals(roles, that.roles)
        && Objects.equals(locale, that.locale)
        && Objects.equals(authorities, that.authorities)
        && Objects.equals(idToken, that.idToken)
        && Objects.equals(sessionId, that.sessionId)
        && Objects.equals(avatarUrl, that.avatarUrl)
        && Objects.equals(subject, that.subject)
        && Objects.equals(issuer, that.issuer)
        && Objects.equals(claims, that.claims);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        email,
        firstName,
        lastName,
        roles,
        locale,
        authorities,
        idToken,
        sessionId,
        avatarUrl,
        subject,
        issuer,
        claims);
  }

  @Override
  public String toString() {
    return "KeycloakUser("
        + "id=" + id
        + ", email=" + email
        + ", firstName=" + firstName
        + ", lastName=" + lastName
        + ", roles=" + roles
        + ", locale=" + locale
        + ", authorities=" + authorities
        + ", idToken=" + idToken
        + ", sessionId=" + sessionId
        + ", avatarUrl=" + avatarUrl
        + ", subject=" + subject
        + ", issuer=" + issuer
        + ", claims=" + claims
        + ")";
  }
}
