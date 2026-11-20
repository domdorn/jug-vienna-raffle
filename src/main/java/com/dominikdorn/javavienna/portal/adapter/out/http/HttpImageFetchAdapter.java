package com.dominikdorn.javavienna.portal.adapter.out.http;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.springframework.stereotype.Component;

import com.dominikdorn.javavienna.portal.port.out.ImageFetchPort;

/**
 * Outbound adapter that downloads an external image over HTTP, isolating the one-time admin-side
 * fetch from the domain/use-case layer. Uses a generic browser User-Agent (same approach already
 * used by the curation photo endpoint) so hosts that reject the default Java UA still serve the
 * bytes; the UA reveals nothing about this app or its operator.
 */
@Component
public class HttpImageFetchAdapter implements ImageFetchPort {

  private static final String USER_AGENT =
      "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36"
          + " (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

  private final HttpClient httpClient =
      HttpClient.newBuilder()
          .connectTimeout(Duration.ofSeconds(15))
          // Follow redirects so github.com avatar URLs (https://github.com/<user>.png, which 302 to
          // avatars.githubusercontent.com) resolve to their final image. NORMAL follows
          // same-scheme redirects but refuses https->http downgrades.
          .followRedirects(HttpClient.Redirect.NORMAL)
          .build();

  @Override
  public FetchResult fetch(String url) {
    try {
      HttpResponse<byte[]> response =
          httpClient.send(
              HttpRequest.newBuilder(URI.create(url.trim()))
                  .header("User-Agent", USER_AGENT)
                  .timeout(Duration.ofSeconds(30))
                  .build(),
              HttpResponse.BodyHandlers.ofByteArray());
      if (response.statusCode() != 200 || response.body().length == 0) {
        return new FetchFailed("HTTP " + response.statusCode());
      }
      String contentType =
          response
              .headers()
              .firstValue("content-type")
              .filter(ct -> ct.startsWith("image/"))
              .map(ct -> ct.contains(";") ? ct.substring(0, ct.indexOf(';')).trim() : ct)
              .orElse("image/jpeg");
      return new Fetched(response.body(), contentType);
    } catch (Exception e) {
      return new FetchFailed(e.getClass().getSimpleName() + ": " + e.getMessage());
    }
  }
}
