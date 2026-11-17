package com.dominikdorn.javavienna.portal.adapter.out.meetupclient;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.web.client.RestClient;

import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.impl.GetEventWrapper;
import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.impl.MeetupEventWithRsvpWrapper;
import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.impl.MeetupEventsWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Direct implementation of MeetupAPIClient that calls Meetup API directly without Keycloak proxy.
 *
 * <p>Uses bearer token from application configuration instead of OAuth2 flow through Keycloak.
 */
public class DirectMeetupAPIClientImpl implements MeetupAPIClient {

  private static final Logger log = LoggerFactory.getLogger(DirectMeetupAPIClientImpl.class);

  private static final String MEETUP_API_BASE_URL = "https://api.meetup.com";
  private static final String MEETUP_GRAPHQL_ENDPOINT = MEETUP_API_BASE_URL + "/gql-ext";

  private final HttpSyncGraphQlClient httpSyncGraphQlClient;
  private RestClient restClient;
  private final String bearerToken;

  public DirectMeetupAPIClientImpl(String bearerToken) {
    this.bearerToken = bearerToken;
    this.restClient = RestClient.create(MEETUP_API_BASE_URL);
    this.httpSyncGraphQlClient =
        HttpSyncGraphQlClient.create(
            this.restClient.mutate().baseUrl(MEETUP_GRAPHQL_ENDPOINT).build());
  }

  private String getAccessToken() {
    if (bearerToken == null || bearerToken.isBlank()) {
      throw new IllegalStateException(
          "No Meetup bearer token configured. Please set 'app.meetup.bearer-token' in your configuration.");
    }
    return bearerToken;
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

  @Override
  public MeResponse getMe() {
    String token = getAccessToken();

    RestClient authClient =
        this.restClient.mutate().defaultHeader("Authorization", "Bearer " + token).build();

    String query = "query { self { id email name memberUrl memberPhotoUrl } }";
    GraphQLQuery graphQLQuery = new GraphQLQuery(query);

    return authClient.post().uri("/gql-ext").body(graphQLQuery).retrieve().body(MeResponse.class);
  }

  @Override
  public String getMeInGroup() {
    String token = getAccessToken();

    RestClient authClient =
        this.restClient.mutate().defaultHeader("Authorization", "Bearer " + token).build();

    String query =
        "query { groupByUrlname(urlname: \"java-vienna\") { id isMember isOrganizer isPrimaryOrganizer urlname } self { id email name memberUrl memberPhotoUrl } }";
    GraphQLQuery graphQLQuery = new GraphQLQuery(query);

    return authClient.post().uri("/gql-ext").body(graphQLQuery).retrieve().body(String.class);
  }

  @Override
  public String getMyGroups() {
    String token = getAccessToken();

    RestClient authClient =
        this.restClient.mutate().defaultHeader("Authorization", "Bearer " + token).build();

    String query =
        "query { self { id memberships(filter: { status: [ACTIVE, LEADER], groupStatus: [PAID] }) { edges { node { id name urlname description isMember isOrganizer isPrimaryOrganizer membershipMetadata { preferences { name value booleanValue } } } } } } }";
    GraphQLQuery graphQLQuery = new GraphQLQuery(query);

    return authClient.post().uri("/gql-ext").body(graphQLQuery).retrieve().body(String.class);
  }

  @Override
  public String legacyQuery(String query) {
    String token = getAccessToken();

    RestClient authClient =
        this.restClient.mutate().defaultHeader("Authorization", "Bearer " + token).build();

    query = query.replaceAll("\r\n", " ").replaceAll("\n", " ");

    return authClient
        .post()
        .uri("/gql-ext")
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
        .uri("/gql-ext")
        .body(new GraphQLQuery(query))
        .retrieve()
        .body(String.class);
  }

  public static class GraphQLQuery {

    private String query;

    public GraphQLQuery(String query) {
      this.query = query;
    }

    public String getQuery() {
      return query;
    }

    public void setQuery(String query) {
      this.query = query;
    }
  }
}
