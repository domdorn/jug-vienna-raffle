package com.dominikdorn.javavienna.portal.adapter.out.storage;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.dominikdorn.javavienna.portal.port.out.ImagePort;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Adapter for handling image storage on the file system. This adapter implements the
 * ImageServicePort and manages both file storage and database persistence through the ImagePort.
 */
@Component
public class ImageStorageAdapter implements ImageServicePort {

  private static final Logger log = LoggerFactory.getLogger(ImageStorageAdapter.class);

  private final ImagePort imagePort;
  private final Clock clock;

  public ImageStorageAdapter(ImagePort imagePort, Clock clock) {
    this.imagePort = imagePort;
    this.clock = clock;
  }

  @Value("${app.images.storage-path:./images}")
  private String storageBasePath;

  @Value("${app.images.max-file-size:10485760}") // 10MB default
  private Long maxFileSize;

  @Override
  @Transactional
  public ImageRecord uploadImage(MultipartFile file, String uploadedBy) throws IOException {
    validateFile(file);
    return uploadImage(
        file.getInputStream(), file.getOriginalFilename(), file.getContentType(), uploadedBy);
  }

  @Override
  @Transactional
  public ImageRecord uploadImage(
      InputStream inputStream, String originalFilename, String contentType, String uploadedBy)
      throws IOException {
    UUID uuid = UUID.randomUUID();
    String extension = getFileExtension(originalFilename);
    String relativePath = generateRelativePath(uuid, extension);
    Path absolutePath = Paths.get(storageBasePath, relativePath);

    // Create directories if they don't exist
    Files.createDirectories(absolutePath.getParent());

    // Save file to disk
    File tempFile = File.createTempFile("upload", extension);
    try (FileOutputStream fos = new FileOutputStream(tempFile)) {
      inputStream.transferTo(fos);
    }

    // Get image dimensions. SVG is a vector format ImageIO cannot decode (returns null); accept it
    // as-is so company logos stay re-hosted instead of hot-linking a third party, and read its
    // declared size from the <svg> width/height attributes (0/0 when absent).
    int width;
    int height;
    if (isSvg(contentType)) {
      int[] svgSize = readSvgDimensions(tempFile);
      width = svgSize[0];
      height = svgSize[1];
    } else {
      BufferedImage bufferedImage = ImageIO.read(tempFile);
      if (bufferedImage == null) {
        tempFile.delete();
        throw new IllegalArgumentException("Invalid image file");
      }
      width = bufferedImage.getWidth();
      height = bufferedImage.getHeight();
    }

    // Move temp file to final destination
    Files.move(tempFile.toPath(), absolutePath, StandardCopyOption.REPLACE_EXISTING);

    // Create database entry through port
    ImageRecord newImage =
        new ImageRecord(
            null,
            uuid,
            originalFilename,
            contentType,
            Files.size(absolutePath),
            width,
            height,
            relativePath,
            null,
            null,
            Instant.now(clock),
            uploadedBy);

    return imagePort.save(newImage);
  }

  @Override
  public Optional<ImageRecord> findByUuid(UUID uuid) {
    return imagePort.findByUuid(uuid);
  }

  @Override
  public Optional<byte[]> getImageData(UUID uuid) throws IOException {
    return imagePort
        .findByUuid(uuid)
        .map(
            image -> {
              try {
                Path path = Paths.get(storageBasePath, image.relativePath());
                return Files.readAllBytes(path);
              } catch (IOException e) {
                log.error("Failed to read image file: {}", uuid, e);
                return null;
              }
            })
        .filter(data -> data != null);
  }

  @Override
  public Optional<InputStream> getImageStream(UUID uuid) throws IOException {
    return imagePort
        .findByUuid(uuid)
        .map(
            image -> {
              try {
                Path path = Paths.get(storageBasePath, image.relativePath());
                return (InputStream) new FileInputStream(path.toFile());
              } catch (IOException e) {
                log.error("Failed to open image stream: {}", uuid, e);
                return null;
              }
            })
        .filter(stream -> stream != null);
  }

  @Override
  @Transactional
  public void deleteImage(UUID uuid) throws IOException {
    imagePort
        .findByUuid(uuid)
        .ifPresent(
            image -> {
              try {
                Path path = Paths.get(storageBasePath, image.relativePath());
                Files.deleteIfExists(path);
                imagePort.deleteByUuid(uuid);
              } catch (IOException e) {
                log.error("Failed to delete image file: {}", uuid, e);
                throw new RuntimeException("Failed to delete image", e);
              }
            });
  }

  @Override
  @Transactional
  public ImageRecord updateImageMetadata(UUID uuid, String altText, String caption) {
    ImageRecord existing =
        imagePort
            .findByUuid(uuid)
            .orElseThrow(() -> new IllegalArgumentException("Image not found: " + uuid));

    ImageRecord updated =
        new ImageRecord(
            existing.id(),
            existing.uuid(),
            existing.originalFilename(),
            existing.contentType(),
            existing.fileSize(),
            existing.width(),
            existing.height(),
            existing.relativePath(),
            altText,
            caption,
            existing.uploadedAt(),
            existing.uploadedBy());

    return imagePort.update(updated);
  }

  @Override
  public String getImagePath(UUID uuid) {
    return imagePort.findByUuid(uuid).map(ImageRecord::relativePath).orElse(null);
  }

  private void validateFile(MultipartFile file) {
    if (file.isEmpty()) {
      throw new IllegalArgumentException("File is empty");
    }
    if (file.getSize() > maxFileSize) {
      throw new IllegalArgumentException("File size exceeds maximum allowed size");
    }
    String contentType = file.getContentType();
    if (contentType == null || !contentType.startsWith("image/")) {
      throw new IllegalArgumentException("File must be an image");
    }
  }

  private static boolean isSvg(String contentType) {
    return contentType != null && contentType.toLowerCase().startsWith("image/svg");
  }

  private static final java.util.regex.Pattern SVG_TAG =
      java.util.regex.Pattern.compile("<svg\\b[^>]*>", java.util.regex.Pattern.CASE_INSENSITIVE);
  private static final java.util.regex.Pattern SVG_WIDTH =
      java.util.regex.Pattern.compile(
          "\\bwidth\\s*=\\s*[\"']\\s*(\\d+(?:\\.\\d+)?)", java.util.regex.Pattern.CASE_INSENSITIVE);
  private static final java.util.regex.Pattern SVG_HEIGHT =
      java.util.regex.Pattern.compile(
          "\\bheight\\s*=\\s*[\"']\\s*(\\d+(?:\\.\\d+)?)", java.util.regex.Pattern.CASE_INSENSITIVE);

  /**
   * Best-effort pixel size for an SVG from its root {@code <svg>} tag's width/height attributes.
   * Returns {@code {0, 0}} when the attributes are missing (viewBox-only SVGs) — SVG has no
   * intrinsic raster size, and 0/0 is a safe sentinel the UI can treat as "scale to fit".
   */
  private int[] readSvgDimensions(File file) {
    try {
      String head = new String(Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8);
      var tag = SVG_TAG.matcher(head);
      if (!tag.find()) {
        return new int[] {0, 0};
      }
      String svgTag = tag.group();
      return new int[] {parseFirstInt(SVG_WIDTH, svgTag), parseFirstInt(SVG_HEIGHT, svgTag)};
    } catch (IOException e) {
      log.warn("Could not read SVG dimensions, defaulting to 0x0", e);
      return new int[] {0, 0};
    }
  }

  private static int parseFirstInt(java.util.regex.Pattern pattern, String text) {
    var m = pattern.matcher(text);
    return m.find() ? (int) Math.round(Double.parseDouble(m.group(1))) : 0;
  }

  private String getFileExtension(String filename) {
    if (filename != null && filename.contains(".")) {
      return filename.substring(filename.lastIndexOf(".")).toLowerCase();
    }
    return ".jpg"; // default extension
  }

  private String generateRelativePath(UUID uuid, String extension) {
    String uuidStr = uuid.toString();
    return String.format(
        "%s/%s/%s/%s%s",
        uuidStr.substring(0, 1),
        uuidStr.substring(0, 2),
        uuidStr.substring(0, 3),
        uuidStr,
        extension);
  }

  @Override
  @Transactional
  public ImageRecord saveImage(
      InputStream inputStream, String filename, String contentType, long fileSize)
      throws IOException {
    // Use the system user or current user for uploadedBy
    String uploadedBy = "system";
    return uploadImage(inputStream, filename, contentType, uploadedBy);
  }

  @Override
  public ImageRecord getImage(UUID uuid) throws IOException {
    return findByUuid(uuid).orElseThrow(() -> new IOException("Image not found: " + uuid));
  }
}
