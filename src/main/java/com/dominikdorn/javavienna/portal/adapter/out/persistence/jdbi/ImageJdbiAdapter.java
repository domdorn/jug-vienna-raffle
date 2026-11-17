package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.jdbi.v3.core.Jdbi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.port.out.ImagePort;

@Repository
public class ImageJdbiAdapter implements ImagePort {

  private static final Logger log = LoggerFactory.getLogger(ImageJdbiAdapter.class);
  private final Jdbi jdbi;
  private final Clock clock;

  public ImageJdbiAdapter(Jdbi jdbi, Clock clock) {
    this.jdbi = jdbi;
    this.clock = clock;
  }

  @Override
  public ImageRecord save(ImageRecord image) {
    log.debug("Saving image: {}", image.uuid());

    return jdbi.withHandle(
        handle -> {
          Long generatedId =
              handle
                  .createUpdate(
                      """
                INSERT INTO image (
                    uuid, original_filename, content_type,
                    file_size, width, height,
                    relative_path, alt_text, caption,
                    uploaded_at, uploaded_by
                ) VALUES (
                    :uuid, :originalFilename, :contentType,
                    :fileSize, :width, :height,
                    :relativePath, :altText, :caption,
                    :uploadedAt, :uploadedBy
                )
                RETURNING id
                """)
                  .bind("uuid", image.uuid())
                  .bind("originalFilename", image.originalFilename())
                  .bind("contentType", image.contentType())
                  .bind("fileSize", image.fileSize())
                  .bind("width", image.width())
                  .bind("height", image.height())
                  .bind("relativePath", image.relativePath())
                  .bind("altText", image.altText())
                  .bind("caption", image.caption())
                  .bind(
                      "uploadedAt",
                      image.uploadedAt() != null
                          ? image.uploadedAt().atOffset(java.time.ZoneOffset.UTC)
                          : OffsetDateTime.now(clock))
                  .bind("uploadedBy", image.uploadedBy())
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();

          log.info("Saved image with id: {}", generatedId);

          return new ImageRecord(
              generatedId,
              image.uuid(),
              image.originalFilename(),
              image.contentType(),
              image.fileSize(),
              image.width(),
              image.height(),
              image.relativePath(),
              image.altText(),
              image.caption(),
              image.uploadedAt() != null ? image.uploadedAt() : Instant.now(clock),
              image.uploadedBy());
        });
  }

  @Override
  public Optional<ImageRecord> findByUuid(UUID uuid) {
    log.debug("Finding image by UUID: {}", uuid);

    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, uuid, original_filename, content_type,
                       file_size, width, height,
                       relative_path, alt_text, caption,
                       uploaded_at, uploaded_by
                FROM image
                WHERE uuid = :uuid
                """)
                .bind("uuid", uuid)
                .map(
                    (rs, ctx) ->
                        new ImageRecord(
                            rs.getLong("id"),
                            rs.getObject("uuid", UUID.class),
                            rs.getString("original_filename"),
                            rs.getString("content_type"),
                            rs.getLong("file_size"),
                            rs.getInt("width"),
                            rs.getInt("height"),
                            rs.getString("relative_path"),
                            rs.getString("alt_text"),
                            rs.getString("caption"),
                            rs.getObject("uploaded_at", OffsetDateTime.class).toInstant(),
                            rs.getString("uploaded_by")))
                .findOne());
  }

  @Override
  public void deleteByUuid(UUID uuid) {
    log.info("Deleting image with UUID: {}", uuid);

    jdbi.withHandle(
        handle -> {
          int rowsDeleted =
              handle
                  .createUpdate("DELETE FROM image WHERE uuid = :uuid")
                  .bind("uuid", uuid)
                  .execute();

          if (rowsDeleted > 0) {
            log.info("Successfully deleted image with UUID: {}", uuid);
          } else {
            log.debug("No image found with UUID: {}", uuid);
          }

          return null;
        });
  }

  @Override
  public ImageRecord update(ImageRecord image) {
    log.debug("Updating image: {}", image.uuid());

    return jdbi.withHandle(
        handle -> {
          int rowsUpdated =
              handle
                  .createUpdate(
                      """
                UPDATE image SET
                    alt_text = :altText,
                    caption = :caption
                WHERE uuid = :uuid
                """)
                  .bind("uuid", image.uuid())
                  .bind("altText", image.altText())
                  .bind("caption", image.caption())
                  .execute();

          if (rowsUpdated == 0) {
            throw new IllegalArgumentException("Image not found: " + image.uuid());
          }

          log.info("Updated image with UUID: {}", image.uuid());

          return findByUuid(image.uuid()).orElseThrow();
        });
  }
}
