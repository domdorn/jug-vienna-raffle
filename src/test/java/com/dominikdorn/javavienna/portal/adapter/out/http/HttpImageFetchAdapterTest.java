package com.dominikdorn.javavienna.portal.adapter.out.http;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.OutputStream;
import java.net.InetSocketAddress;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dominikdorn.javavienna.portal.port.out.ImageFetchPort.FetchFailed;
import com.dominikdorn.javavienna.portal.port.out.ImageFetchPort.FetchResult;
import com.dominikdorn.javavienna.portal.port.out.ImageFetchPort.Fetched;
import com.sun.net.httpserver.HttpServer;

/**
 * Drives the real adapter against a tiny in-process HTTP server (no network). Proves the adapter
 * follows a 302 redirect to the final 2xx response and returns the final bytes — the GitHub-avatar
 * failure mode ({@code https://github.com/<user>.png} 302s to avatars.githubusercontent.com).
 */
class HttpImageFetchAdapterTest {

  private static final byte[] PNG_BYTES = {(byte) 0x89, 'P', 'N', 'G', 1, 2, 3};

  private HttpServer server;
  private final HttpImageFetchAdapter adapter = new HttpImageFetchAdapter();

  @BeforeEach
  void startServer() throws Exception {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

    server.createContext(
        "/redirect",
        exchange -> {
          exchange.getResponseHeaders().add("Location", baseUrl() + "/final.png");
          exchange.sendResponseHeaders(302, -1);
          exchange.close();
        });

    server.createContext(
        "/final.png",
        exchange -> {
          exchange.getResponseHeaders().add("Content-Type", "image/png");
          exchange.sendResponseHeaders(200, PNG_BYTES.length);
          try (OutputStream os = exchange.getResponseBody()) {
            os.write(PNG_BYTES);
          }
        });

    server.start();
  }

  @AfterEach
  void stopServer() {
    server.stop(0);
  }

  private String baseUrl() {
    return "http://127.0.0.1:" + server.getAddress().getPort();
  }

  @Test
  void followsRedirectAndReturnsFinalBytes() {
    FetchResult result = adapter.fetch(baseUrl() + "/redirect");

    assertThat(result).isInstanceOf(Fetched.class);
    Fetched fetched = (Fetched) result;
    assertThat(fetched.bytes()).isEqualTo(PNG_BYTES);
    assertThat(fetched.contentType()).isEqualTo("image/png");
  }

  @Test
  void returnsFailureWhenFinalResponseIsNot2xx() {
    FetchResult result = adapter.fetch(baseUrl() + "/does-not-exist");

    assertThat(result).isInstanceOf(FetchFailed.class);
    assertThat(((FetchFailed) result).reason()).contains("404");
  }
}
