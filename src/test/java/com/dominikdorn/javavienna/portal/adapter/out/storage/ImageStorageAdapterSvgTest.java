package com.dominikdorn.javavienna.portal.adapter.out.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.port.out.ImagePort;

/**
 * Proves the image store accepts an SVG byte[] and persists it with content-type
 * {@code image/svg+xml} instead of rejecting it as "Invalid image file" (ImageIO cannot decode
 * SVG). Covers the company-logo localization case (Azul, Oracle, …). Raster uploads are unaffected
 * and still validated by ImageIO — see {@link #rejectsNonSvgThatImageIoCannotDecode()}.
 */
@ExtendWith(MockitoExtension.class)
class ImageStorageAdapterSvgTest {

  private static final String SVG =
      "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"240\" height=\"80\">"
          + "<rect width=\"240\" height=\"80\"/></svg>";

  @Mock private ImagePort imagePort;

  private ImageStorageAdapter adapter;
  private Path tempStorage;

  @BeforeEach
  void setUp() throws Exception {
    tempStorage = Files.createTempDirectory("img-store-test");
    Clock clock = Clock.fixed(Instant.parse("2026-11-20T00:00:00Z"), ZoneOffset.UTC);
    adapter = new ImageStorageAdapter(imagePort, clock);
    ReflectionTestUtils.setField(adapter, "storageBasePath", tempStorage.toString());
    ReflectionTestUtils.setField(adapter, "maxFileSize", 10_485_760L);
  }

  @AfterEach
  void tearDown() throws Exception {
    if (tempStorage != null && Files.exists(tempStorage)) {
      try (var paths = Files.walk(tempStorage)) {
        paths.sorted((a, b) -> b.compareTo(a)).forEach(p -> p.toFile().delete());
      }
    }
  }

  @Test
  void acceptsSvgAndStoresItWithSvgContentType() throws Exception {
    when(imagePort.save(any(ImageRecord.class))).thenAnswer(inv -> inv.getArgument(0));

    ImageRecord stored =
        adapter.uploadImage(
            new ByteArrayInputStream(SVG.getBytes(StandardCharsets.UTF_8)),
            "logo.svg",
            "image/svg+xml",
            "localize-images");

    assertThat(stored.contentType()).isEqualTo("image/svg+xml");
    // Dimensions parsed from the <svg> width/height attributes.
    assertThat(stored.width()).isEqualTo(240);
    assertThat(stored.height()).isEqualTo(80);

    Path onDisk = Paths.get(tempStorage.toString(), stored.relativePath());
    assertThat(Files.exists(onDisk)).isTrue();
    assertThat(Files.readString(onDisk)).contains("<svg");
  }

  @Test
  void rejectsNonSvgThatImageIoCannotDecode() {
    byte[] garbage = "not an image".getBytes(StandardCharsets.UTF_8);

    try {
      adapter.uploadImage(
          new ByteArrayInputStream(garbage), "x.png", "image/png", "localize-images");
      org.junit.jupiter.api.Assertions.fail("expected IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertThat(e.getMessage()).contains("Invalid image file");
    } catch (Exception e) {
      org.junit.jupiter.api.Assertions.fail("unexpected: " + e);
    }
  }
}
