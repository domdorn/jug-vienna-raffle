package com.dominikdorn.javavienna.portal.port.out;

/**
 * Port for fetching an image from an external URL. Keeps the network call out of the domain / use
 * case layer so it can be stubbed in tests. The one real implementation
 * ({@code HttpImageFetchAdapter}) performs the one-time, admin-side download used to re-host
 * third-party images in the app's own image store.
 */
public interface ImageFetchPort {

  /** Result of a fetch: either the downloaded bytes + content type, or a failure reason. */
  sealed interface FetchResult permits Fetched, FetchFailed {}

  record Fetched(byte[] bytes, String contentType) implements FetchResult {}

  record FetchFailed(String reason) implements FetchResult {}

  /**
   * Download the image at {@code url}. Never throws for network/HTTP problems — those come back as a
   * {@link FetchFailed} so the caller can log and continue with the next image.
   *
   * @param url the external image URL
   * @return the fetched bytes/content-type, or a failure reason
   */
  FetchResult fetch(String url);
}
