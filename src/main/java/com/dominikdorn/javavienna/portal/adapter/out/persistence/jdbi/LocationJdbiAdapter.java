package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;
import com.dominikdorn.javavienna.portal.port.out.LocationPersistencePort;

@Repository
public class LocationJdbiAdapter implements LocationPersistencePort {

  private static final Logger log = LoggerFactory.getLogger(LocationJdbiAdapter.class);
  private final Jdbi jdbi;
  private final Clock clock;

  public LocationJdbiAdapter(Jdbi jdbi, Clock clock) {
    this.jdbi = jdbi;
    this.clock = clock;
  }

  @Override
  public LocationRecord save(LocationRecord location) {
    log.info("Saving location: {}", location.name());

    if (location.id() != null) {
      // Update existing location
      return jdbi.withHandle(
          handle -> {
            // If setting as default, unset all other defaults first
            if (location.isDefault() != null && location.isDefault()) {
              handle
                  .createUpdate("UPDATE location SET is_default = false WHERE is_default = true")
                  .execute();
            }

            handle
                .createUpdate(
                    """
                    UPDATE location SET
                        meetup_venue_id = :meetupVenueId,
                        name = :name,
                        address = :address,
                        city = :city,
                        country = :country,
                        postal_code = :postalCode,
                        latitude = :latitude,
                        longitude = :longitude,
                        directions = :directions,
                        access_notes = :accessNotes,
                        is_default = :isDefault,
                        updated_at = :updatedAt
                    WHERE id = :id
                    """)
                .bind("id", location.id())
                .bind("meetupVenueId", location.meetupVenueId())
                .bind("name", location.name())
                .bind("address", location.address())
                .bind("city", location.city())
                .bind("country", location.country())
                .bind("postalCode", location.postalCode())
                .bind("latitude", location.latitude())
                .bind("longitude", location.longitude())
                .bind("directions", location.directions())
                .bind("accessNotes", location.accessNotes())
                .bind("isDefault", location.isDefault())
                .bind("updatedAt", LocalDateTime.now(clock))
                .execute();

            log.info("Successfully updated location with ID: {}", location.id());
            return findById(location.id()).orElseThrow();
          });
    } else {
      // Insert new location
      return jdbi.withHandle(
          handle -> {
            // If setting as default, unset all other defaults first
            if (location.isDefault() != null && location.isDefault()) {
              handle
                  .createUpdate("UPDATE location SET is_default = false WHERE is_default = true")
                  .execute();
            }

            Long generatedId =
                handle
                    .createUpdate(
                        """
                    INSERT INTO location (
                        meetup_venue_id, name, address, city, country,
                        postal_code, latitude, longitude, directions,
                        access_notes, is_default, created_at, updated_at
                    ) VALUES (
                        :meetupVenueId, :name, :address, :city, :country,
                        :postalCode, :latitude, :longitude, :directions,
                        :accessNotes, :isDefault, :createdAt, :updatedAt
                    )
                    RETURNING id
                    """)
                    .bind("meetupVenueId", location.meetupVenueId())
                    .bind("name", location.name())
                    .bind("address", location.address())
                    .bind("city", location.city())
                    .bind("country", location.country())
                    .bind("postalCode", location.postalCode())
                    .bind("latitude", location.latitude())
                    .bind("longitude", location.longitude())
                    .bind("directions", location.directions())
                    .bind("accessNotes", location.accessNotes())
                    .bind("isDefault", location.isDefault())
                    .bind("createdAt", LocalDateTime.now(clock))
                    .bind("updatedAt", LocalDateTime.now(clock))
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            log.info("Successfully created location with ID: {}", generatedId);
            return findById(generatedId).orElseThrow();
          });
    }
  }

  @Override
  public Optional<LocationRecord> findById(Long id) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, meetup_venue_id, name, address, city, country,
                       postal_code, latitude, longitude, directions,
                       access_notes, is_default, created_at, updated_at
                FROM location
                WHERE id = :id
                """)
                .bind("id", id)
                .map(
                    (rs, ctx) ->
                        new LocationRecord(
                            rs.getLong("id"),
                            rs.getString("meetup_venue_id"),
                            rs.getString("name"),
                            rs.getString("address"),
                            rs.getString("city"),
                            rs.getString("country"),
                            rs.getString("postal_code"),
                            rs.getObject("latitude", Double.class),
                            rs.getObject("longitude", Double.class),
                            rs.getString("directions"),
                            rs.getString("access_notes"),
                            rs.getObject("is_default", Boolean.class),
                            rs.getObject("created_at", OffsetDateTime.class),
                            rs.getObject("updated_at", OffsetDateTime.class)))
                .findOne());
  }

  @Override
  public Optional<LocationRecord> findByMeetupVenueId(String meetupVenueId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, meetup_venue_id, name, address, city, country,
                       postal_code, latitude, longitude, directions,
                       access_notes, is_default, created_at, updated_at
                FROM location
                WHERE meetup_venue_id = :meetupVenueId
                """)
                .bind("meetupVenueId", meetupVenueId)
                .map(
                    (rs, ctx) ->
                        new LocationRecord(
                            rs.getLong("id"),
                            rs.getString("meetup_venue_id"),
                            rs.getString("name"),
                            rs.getString("address"),
                            rs.getString("city"),
                            rs.getString("country"),
                            rs.getString("postal_code"),
                            rs.getObject("latitude", Double.class),
                            rs.getObject("longitude", Double.class),
                            rs.getString("directions"),
                            rs.getString("access_notes"),
                            rs.getObject("is_default", Boolean.class),
                            rs.getObject("created_at", OffsetDateTime.class),
                            rs.getObject("updated_at", OffsetDateTime.class)))
                .findOne());
  }

  @Override
  public List<LocationRecord> findAll() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, meetup_venue_id, name, address, city, country,
                       postal_code, latitude, longitude, directions,
                       access_notes, is_default, created_at, updated_at
                FROM location
                ORDER BY name
                """)
                .map(
                    (rs, ctx) ->
                        new LocationRecord(
                            rs.getLong("id"),
                            rs.getString("meetup_venue_id"),
                            rs.getString("name"),
                            rs.getString("address"),
                            rs.getString("city"),
                            rs.getString("country"),
                            rs.getString("postal_code"),
                            rs.getObject("latitude", Double.class),
                            rs.getObject("longitude", Double.class),
                            rs.getString("directions"),
                            rs.getString("access_notes"),
                            rs.getObject("is_default", Boolean.class),
                            rs.getObject("created_at", OffsetDateTime.class),
                            rs.getObject("updated_at", OffsetDateTime.class)))
                .list());
  }

  @Override
  public Optional<LocationRecord> findDefaultLocation() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, meetup_venue_id, name, address, city, country,
                       postal_code, latitude, longitude, directions,
                       access_notes, is_default, created_at, updated_at
                FROM location
                WHERE is_default = true
                LIMIT 1
                """)
                .map(
                    (rs, ctx) ->
                        new LocationRecord(
                            rs.getLong("id"),
                            rs.getString("meetup_venue_id"),
                            rs.getString("name"),
                            rs.getString("address"),
                            rs.getString("city"),
                            rs.getString("country"),
                            rs.getString("postal_code"),
                            rs.getObject("latitude", Double.class),
                            rs.getObject("longitude", Double.class),
                            rs.getString("directions"),
                            rs.getString("access_notes"),
                            rs.getObject("is_default", Boolean.class),
                            rs.getObject("created_at", OffsetDateTime.class),
                            rs.getObject("updated_at", OffsetDateTime.class)))
                .findOne());
  }

  @Override
  public void deleteById(Long id) {
    log.info("Deleting location with ID: {}", id);

    jdbi.withHandle(
        handle -> {
          // Check if location is used by any events
          Long eventCount =
              handle
                  .createQuery(
                      """
                SELECT COUNT(*)
                FROM event
                WHERE location_id = :locationId
                """)
                  .bind("locationId", id)
                  .mapTo(Long.class)
                  .one();

          if (eventCount > 0) {
            throw new IllegalStateException(
                "Cannot delete location that is used by " + eventCount + " events");
          }

          int rowsDeleted =
              handle.createUpdate("DELETE FROM location WHERE id = :id").bind("id", id).execute();

          if (rowsDeleted == 0) {
            throw new IllegalArgumentException("Location not found: " + id);
          }

          log.info("Successfully deleted location with ID: {}", id);
          return null;
        });
  }

  @Override
  public boolean existsByMeetupVenueId(String meetupVenueId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT COUNT(*) > 0
                FROM location
                WHERE meetup_venue_id = :meetupVenueId
                """)
                .bind("meetupVenueId", meetupVenueId)
                .mapTo(Boolean.class)
                .one());
  }
}
