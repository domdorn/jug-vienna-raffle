package com.dominikdorn.javavienna.portal.adapter.out.meetupclient;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.client.RestClient;

import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.impl.GetEventWrapper;
import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.impl.MeetupEventWithRsvpWrapper;
import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.impl.MeetupEventsWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KeycloakMeetupAPIClientImpl implements MeetupAPIClient {

  private static final Logger log = LoggerFactory.getLogger(KeycloakMeetupAPIClientImpl.class);

  private final HttpSyncGraphQlClient httpSyncGraphQlClient;
  private RestClient restClient;
  private final OAuth2AuthorizedClientService authorizedClientService;

  public KeycloakMeetupAPIClientImpl(
      @Value("${keycloak.server-url}") String keycloakServerUrl,
      @Value("${keycloak.realm}") String keycloakRealm,
      OAuth2AuthorizedClientService authorizedClientService) {
    this.authorizedClientService = authorizedClientService;

    String baseUrl = keycloakServerUrl + "/realms/" + keycloakRealm;
    this.restClient = RestClient.create(baseUrl);
    this.httpSyncGraphQlClient =
        HttpSyncGraphQlClient.create(
            this.restClient.mutate().baseUrl(baseUrl + "/meetup-proxy/gql").build());
  }

  private String getAccessToken() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();

    if (auth instanceof OAuth2AuthenticationToken oauth2Token) {
      String clientRegistrationId = oauth2Token.getAuthorizedClientRegistrationId();
      OAuth2AuthorizedClient client =
          authorizedClientService.loadAuthorizedClient(clientRegistrationId, oauth2Token.getName());

      if (client != null && client.getAccessToken() != null) {
        return client.getAccessToken().getTokenValue();
      }
    }

    throw new IllegalStateException("User is not authenticated with OAuth2 or token is missing.");
  }

  @Override
  public Optional<MeetupEvent> getEvent(String meetupEventId) {
    var query =
        "query { event(id:\""
            + meetupEventId
            + "\") { id dateTime title description eventType eventUrl status token }  }";
    var body = queryNew(query);
    try {
      ObjectMapper mapper = new ObjectMapper();
      mapper.registerModule(new JavaTimeModule());
      return Optional.ofNullable(GetEventWrapper.parse(body, mapper));

    } catch (RuntimeException e) {
      log.error("Error parsing event response for event ID: {}", meetupEventId, e);
      return Optional.empty();
    }
  }

  @Override
  public Optional<MeetupEventWithRSVPs> getEventWithRSVPs(String meetupEventId) {

    var query =
        "query { event(id:\""
            + meetupEventId
            + "\") { id dateTime title description eventType eventUrl status token rsvps (first: 300) { edges { node { id isFirstEvent isHost member { id email gender memberUrl name state status username memberPhoto { baseUrl highResUrl id standardUrl thumbUrl }  }} }  }  }}";

    var body = queryNew(query);
    log.debug("Meetup event with RSVPs response: {}", body);
    try {
      ObjectMapper mapper = new ObjectMapper();
      mapper.registerModule(new JavaTimeModule());
      return Optional.ofNullable(MeetupEventWithRsvpWrapper.parse(body, mapper));

    } catch (RuntimeException e) {
      log.error("Error parsing event with RSVPs for event ID: {}", meetupEventId, e);
      return Optional.empty();
    }
  }

  @Override
  public Set<MeetupEvent> getEvents() {
    Set<MeetupEvent> allEvents = new HashSet<>();
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());

    String cursor = null;
    boolean hasNextPage = true;
    int pageCount = 0;
    final int MAX_PAGES = 50; // Safety limit to prevent infinite loops

    while (hasNextPage && pageCount < MAX_PAGES) {
      String afterClause = cursor != null ? ", after: \"" + cursor + "\"" : "";
      var query =
          "query { groupByUrlname (urlname: \"java-vienna\") { id events (first: 100"
              + afterClause
              + ", filter: { status: [ACTIVE, PAST] }) { edges { node { id token title dateTime description eventType eventUrl status }} pageInfo { hasNextPage endCursor } }  } }";

      var body = queryNew(query);
      try {
        MeetupEventsWrapper wrapper = mapper.readValue(body, MeetupEventsWrapper.class);
        Set<MeetupEvent> pageEvents = wrapper.getEvents();
        allEvents.addAll(pageEvents);

        // Check pagination info
        hasNextPage = wrapper.hasNextPage();
        cursor = wrapper.getEndCursor();
        pageCount++;

        log.info(
            "Fetched page {} with {} events. Total so far: {}. Has next page: {}",
            pageCount,
            pageEvents.size(),
            allEvents.size(),
            hasNextPage);

        // If we got fewer events than requested, we're probably at the end
        if (pageEvents.size() < 100) {
          hasNextPage = false;
        }

      } catch (JsonProcessingException e) {
        log.error("Error parsing events response for page {}", pageCount, e);
        break;
      }
    }

    log.info(
        "Finished fetching events. Total pages: {}, Total events: {}", pageCount, allEvents.size());
    return allEvents;
  }

  public MeResponse getMe() {
    /*
    entspricht query:
    query { self { id email name memberUrl memberPhotoUrl } }
     */
    String token = getAccessToken();

    RestClient authClient =
        this.restClient.mutate().defaultHeader("Authorization", "Bearer " + token).build();

    return authClient.get().uri("/meetup-proxy/me").retrieve().body(MeResponse.class);
  }

  public String getMeInGroup() {
    /*
    entspricht
          return new GraphQLQuery(
          String.format(
              "query { groupByUrlname(urlname: \"%s\") { id isMember isOrganizer isPrimaryOrganizer urlname } self { id email name memberUrl memberPhotoUrl } }",
              groupUrlName));
     */
    String token = getAccessToken();

    RestClient authClient =
        this.restClient.mutate().defaultHeader("Authorization", "Bearer " + token).build();

    return authClient.get().uri("/meetup-proxy/me-in-group").retrieve().body(String.class);
  }

  public String getMyGroups() {
    /*

         return new GraphQLQuery(
         "query { self { id memberships(filter: { status: [ACTIVE, LEADER], groupStatus: [PAID] }) { edges { node { id name urlname description isMember isOrganizer isPrimaryOrganizer membershipMetadata { preferences { name value booleanValue } } } } } } }"
     );

    */
    String token = getAccessToken();

    RestClient authClient =
        this.restClient.mutate().defaultHeader("Authorization", "Bearer " + token).build();

    return authClient.get().uri("/meetup-proxy/my-groups").retrieve().body(String.class);
  }

  public class GraphQLQuery {

    private String query;

    public GraphQLQuery(String query) {
      this.query = query;
    }

    public String getQuery() {
      return query;
    }
  }

  // diese Methode kommt in Zukunft weg, jetzt fuer entwicklung ok.
  public String legacyQuery(String query) {
    String token = getAccessToken();

    RestClient authClient =
        this.restClient.mutate().defaultHeader("Authorization", "Bearer " + token).build();

    query = query.replaceAll("\r\n", " ").replaceAll("\n", " ");

    return authClient
        .post()
        .uri("/meetup-proxy/gql")
        .body(new GraphQLQuery(query))
        .retrieve()
        .body(String.class);
  }

  @Override
  public String queryNew(String query) {
    String token = getAccessToken();
    RestClient authClient =
        this.restClient.mutate().defaultHeader("Authorization", "Bearer " + token).build();
    query = query.replaceAll("\r\n", " ").replaceAll("\n", " ");

    return authClient
        .post()
        .uri("/meetup-proxy/gql-ext")
        .body(new GraphQLQuery(query))
        .retrieve()
        .body(String.class);
  }
}
