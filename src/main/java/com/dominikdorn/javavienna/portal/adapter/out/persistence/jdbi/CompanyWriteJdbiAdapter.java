package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi.JdbiTimestampHelper.*;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.application.service.DomainEventService;
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyPort;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;

@Repository
public class CompanyWriteJdbiAdapter implements CompanyWritePort, CompanyPort {

  private final Jdbi jdbi;
  private final DomainEventService domainEventService;
  private final Clock clock;

  public CompanyWriteJdbiAdapter(
      Jdbi jdbi, DomainEventService domainEventService, Clock clock) {
    this.jdbi = jdbi;
    this.domainEventService = domainEventService;
    this.clock = clock;
  }

  @Override
  public CompanyRecord save(CompanyRecord company) {
    return jdbi.withHandle(
        handle -> {
          Long generatedId =
              handle
                  .createUpdate(
                      """
                INSERT INTO company (
                    name, description, website_url, logo_url, logo_image_uuid,
                    created_at, updated_at
                ) VALUES (
                    :name, :description, :websiteUrl, :logoUrl, :logoImageUuid,
                    :createdAt, :updatedAt
                )
                RETURNING id
                """)
                  .bind("name", company.name())
                  .bind("description", company.description())
                  .bind("websiteUrl", company.websiteUrl())
                  .bind("logoUrl", company.logoUrl())
                  .bind("logoImageUuid", company.logoImageUuid())
                  .bind("createdAt", toOffsetDateTime(company.createdAt(), clock))
                  .bind("updatedAt", toOffsetDateTime(company.updatedAt(), clock))
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();

          CompanyRecord savedCompany =
              new CompanyRecord(
                  generatedId,
                  company.name(),
                  company.logoUrl(),
                  company.logoImageUuid(),
                  company.websiteUrl(),
                  company.description(),
                  company.createdAt(),
                  company.updatedAt());

          // Publish domain event
          Map<String, Object> eventData = new java.util.HashMap<>();
          eventData.put("companyId", generatedId);
          eventData.put("name", company.name());
          eventData.put("websiteUrl", company.websiteUrl());
          eventData.put("description", company.description());
          if (company.logoImageUuid() != null) {
            eventData.put("logoImageUuid", company.logoImageUuid().toString());
          }

          domainEventService.publishEvent(
              DomainEventRecord.EventTypes.COMPANY_CREATED,
              DomainEventRecord.AggregateTypes.COMPANY,
              generatedId.toString(),
              eventData);

          return savedCompany;
        });
  }

  @Override
  public CompanyRecord update(CompanyRecord company) {
    return jdbi.withHandle(
        handle -> {
          int rowsUpdated =
              handle
                  .createUpdate(
                      """
                UPDATE company SET
                    name = :name,
                    description = :description,
                    website_url = :websiteUrl,
                    logo_url = :logoUrl,
                    logo_image_uuid = :logoImageUuid,
                    updated_at = :updatedAt
                WHERE id = :id
                """)
                  .bind("id", company.id())
                  .bind("name", company.name())
                  .bind("description", company.description())
                  .bind("websiteUrl", company.websiteUrl())
                  .bind("logoUrl", company.logoUrl())
                  .bind("logoImageUuid", company.logoImageUuid())
                  .bind("updatedAt", now(clock))
                  .execute();

          if (rowsUpdated == 0) {
            throw new IllegalArgumentException("Company not found with id: " + company.id());
          }

          CompanyRecord updatedCompany =
              new CompanyRecord(
                  company.id(),
                  company.name(),
                  company.logoUrl(),
                  company.logoImageUuid(),
                  company.websiteUrl(),
                  company.description(),
                  company.createdAt(),
                  LocalDateTime.now(clock));

          // Publish domain event
          Map<String, Object> eventData =
              Map.of(
                  "companyId", company.id(),
                  "name", company.name(),
                  "changes",
                      Map.of(
                          "name", company.name(),
                          "description", company.description(),
                          "websiteUrl", company.websiteUrl()));

          domainEventService.publishEvent(
              DomainEventRecord.EventTypes.COMPANY_UPDATED,
              DomainEventRecord.AggregateTypes.COMPANY,
              company.id().toString(),
              eventData);

          return updatedCompany;
        });
  }

  @Override
  public boolean deleteById(Long companyId) {
    return jdbi.withHandle(
        handle -> {
          int rowsDeleted =
              handle
                  .createUpdate("DELETE FROM company WHERE id = :id")
                  .bind("id", companyId)
                  .execute();
          return rowsDeleted > 0;
        });
  }

  @Override
  public Optional<CompanyRecord> findByName(String name) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, logo_url, logo_image_uuid, website_url, description,
                       created_at, updated_at
                FROM company
                WHERE LOWER(name) = LOWER(:name)
                """)
                .bind("name", name)
                .map(
                    (rs, ctx) ->
                        new CompanyRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("logo_url"),
                            rs.getObject("logo_image_uuid", UUID.class),
                            rs.getString("website_url"),
                            rs.getString("description"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .findOne());
  }

  @Override
  public Optional<CompanyRecord> findById(Long id) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, logo_url, logo_image_uuid, website_url, description,
                       created_at, updated_at
                FROM company
                WHERE id = :id
                """)
                .bind("id", id)
                .map(
                    (rs, ctx) ->
                        new CompanyRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("logo_url"),
                            rs.getObject("logo_image_uuid", UUID.class),
                            rs.getString("website_url"),
                            rs.getString("description"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .findOne());
  }

  @Override
  public List<CompanyRecord> findAll() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, logo_url, logo_image_uuid, website_url, description,
                       created_at, updated_at
                FROM company
                ORDER BY name
                """)
                .map(
                    (rs, ctx) ->
                        new CompanyRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("logo_url"),
                            rs.getObject("logo_image_uuid", UUID.class),
                            rs.getString("website_url"),
                            rs.getString("description"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .list());
  }

  @Override
  public List<CompanyRecord> findByNameContaining(String searchTerm) {
    if (searchTerm == null || searchTerm.trim().isEmpty()) {
      return findAll();
    }

    String searchPattern = "%" + searchTerm.toLowerCase() + "%";
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, logo_url, logo_image_uuid, website_url, description,
                       created_at, updated_at
                FROM company
                WHERE LOWER(name) LIKE :searchPattern
                ORDER BY name
                """)
                .bind("searchPattern", searchPattern)
                .map(
                    (rs, ctx) ->
                        new CompanyRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("logo_url"),
                            rs.getObject("logo_image_uuid", UUID.class),
                            rs.getString("website_url"),
                            rs.getString("description"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .list());
  }

  @Override
  public boolean existsByName(String name) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT COUNT(*) > 0
                FROM company
                WHERE LOWER(name) = LOWER(:name)
                """)
                .bind("name", name)
                .mapTo(Boolean.class)
                .one());
  }

  @Override
  public boolean existsByNameAndNotId(String name, Long excludeId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT COUNT(*) > 0
                FROM company
                WHERE LOWER(name) = LOWER(:name)
                AND id != :excludeId
                """)
                .bind("name", name)
                .bind("excludeId", excludeId)
                .mapTo(Boolean.class)
                .one());
  }

  @Override
  public List<SpeakerCompanyRecord> findSpeakerCompaniesBySpeakerId(Long speakerId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT sc.id, sc.speaker_id, sc.company_id, sc.job_title, sc.is_current,
                       sc.start_date, sc.end_date, sc.created_at, sc.updated_at,
                       c.name as company_name, c.logo_url as company_logo_url,
                       c.logo_image_uuid as company_logo_image_uuid, c.website_url as company_website_url,
                       c.description as company_description
                FROM speaker_company sc
                JOIN company c ON c.id = sc.company_id
                WHERE sc.speaker_id = :speakerId
                ORDER BY sc.start_date DESC NULLS LAST, c.name
                """)
                .bind("speakerId", speakerId)
                .map(
                    (rs, ctx) ->
                        new SpeakerCompanyRecord(
                            rs.getLong("id"),
                            rs.getLong("speaker_id"),
                            rs.getLong("company_id"),
                            rs.getObject("start_date", LocalDate.class),
                            rs.getObject("end_date", LocalDate.class),
                            rs.getString("job_title"),
                            rs.getBoolean("is_current"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .list());
  }

  @Override
  public List<SpeakerCompanyRecord> findSpeakerCompaniesByCompanyId(Long companyId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT sc.id, sc.speaker_id, sc.company_id, sc.job_title, sc.is_current,
                       sc.start_date, sc.end_date, sc.created_at, sc.updated_at,
                       c.name as company_name, c.logo_url as company_logo_url,
                       c.logo_image_uuid as company_logo_image_uuid, c.website_url as company_website_url,
                       c.description as company_description
                FROM speaker_company sc
                JOIN company c ON c.id = sc.company_id
                WHERE sc.company_id = :companyId
                ORDER BY sc.start_date DESC NULLS LAST
                """)
                .bind("companyId", companyId)
                .map(
                    (rs, ctx) ->
                        new SpeakerCompanyRecord(
                            rs.getLong("id"),
                            rs.getLong("speaker_id"),
                            rs.getLong("company_id"),
                            rs.getObject("start_date", LocalDate.class),
                            rs.getObject("end_date", LocalDate.class),
                            rs.getString("job_title"),
                            rs.getBoolean("is_current"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .list());
  }

  @Override
  public void updateSpeakerCompanies(Long speakerId, List<Long> companyIds) {
    jdbi.useTransaction(
        handle -> {
          // First delete existing speaker companies
          handle
              .createUpdate("DELETE FROM speaker_company WHERE speaker_id = :speakerId")
              .bind("speakerId", speakerId)
              .execute();

          // Then insert new companies if any
          if (companyIds != null && !companyIds.isEmpty()) {
            var batch =
                handle.prepareBatch(
                    """
                    INSERT INTO speaker_company (speaker_id, company_id, created_at, updated_at)
                    VALUES (:speakerId, :companyId, :createdAt, :updatedAt)
                    """);

            OffsetDateTime now = now(clock);
            for (Long companyId : companyIds) {
              batch
                  .bind("speakerId", speakerId)
                  .bind("companyId", companyId)
                  .bind("createdAt", now)
                  .bind("updatedAt", now)
                  .add();
            }
            batch.execute();
          }
        });
  }

  @Override
  public SpeakerCompanyRecord saveSpeakerCompany(SpeakerCompanyRecord speakerCompany) {
    if (speakerCompany.id() == null) {
      // Insert new
      return jdbi.withHandle(
          handle -> {
            Long generatedId =
                handle
                    .createUpdate(
                        """
                    INSERT INTO speaker_company (
                        speaker_id, company_id, start_date, end_date,
                        job_title, is_current, created_at, updated_at
                    ) VALUES (
                        :speakerId, :companyId, :startDate, :endDate,
                        :jobTitle, :isCurrent, :createdAt, :updatedAt
                    )
                    RETURNING id
                    """)
                    .bind("speakerId", speakerCompany.speakerId())
                    .bind("companyId", speakerCompany.companyId())
                    .bind("startDate", speakerCompany.startDate())
                    .bind("endDate", speakerCompany.endDate())
                    .bind("jobTitle", speakerCompany.jobTitle())
                    .bind("isCurrent", speakerCompany.current())
                    .bind("createdAt", speakerCompany.createdAt())
                    .bind("updatedAt", speakerCompany.updatedAt())
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            SpeakerCompanyRecord savedRecord =
                new SpeakerCompanyRecord(
                    generatedId,
                    speakerCompany.speakerId(),
                    speakerCompany.companyId(),
                    speakerCompany.startDate(),
                    speakerCompany.endDate(),
                    speakerCompany.jobTitle(),
                    speakerCompany.current(),
                    speakerCompany.createdAt(),
                    speakerCompany.updatedAt());

            // Publish domain event
            Map<String, Object> eventData = new java.util.HashMap<>();
            eventData.put("speakerId", speakerCompany.speakerId());
            eventData.put("companyId", speakerCompany.companyId());
            eventData.put("jobTitle", speakerCompany.jobTitle());
            eventData.put("isCurrent", speakerCompany.current());
            eventData.put("startDate", speakerCompany.startDate().toString());
            if (speakerCompany.endDate() != null) {
              eventData.put("endDate", speakerCompany.endDate().toString());
            }

            domainEventService.publishEvent(
                DomainEventRecord.EventTypes.SPEAKER_ASSIGNED_TO_COMPANY,
                DomainEventRecord.AggregateTypes.SPEAKER,
                speakerCompany.speakerId().toString(),
                eventData);

            return savedRecord;
          });
    } else {
      // Update existing
      return jdbi.withHandle(
          handle -> {
            int rowsUpdated =
                handle
                    .createUpdate(
                        """
                    UPDATE speaker_company SET
                        start_date = :startDate,
                        end_date = :endDate,
                        job_title = :jobTitle,
                        is_current = :isCurrent,
                        updated_at = :updatedAt
                    WHERE id = :id
                    """)
                    .bind("id", speakerCompany.id())
                    .bind("startDate", speakerCompany.startDate())
                    .bind("endDate", speakerCompany.endDate())
                    .bind("jobTitle", speakerCompany.jobTitle())
                    .bind("isCurrent", speakerCompany.current())
                    .bind("updatedAt", now(clock))
                    .execute();

            if (rowsUpdated == 0) {
              throw new IllegalArgumentException(
                  "Speaker-company relationship not found with id: " + speakerCompany.id());
            }

            return new SpeakerCompanyRecord(
                speakerCompany.id(),
                speakerCompany.speakerId(),
                speakerCompany.companyId(),
                speakerCompany.startDate(),
                speakerCompany.endDate(),
                speakerCompany.jobTitle(),
                speakerCompany.current(),
                speakerCompany.createdAt(),
                LocalDateTime.now(clock));
          });
    }
  }

  @Override
  public void deleteSpeakerCompany(Long speakerCompanyId) {
    jdbi.withHandle(
        handle -> {
          int rowsDeleted =
              handle
                  .createUpdate("DELETE FROM speaker_company WHERE id = :id")
                  .bind("id", speakerCompanyId)
                  .execute();

          if (rowsDeleted == 0) {
            throw new IllegalArgumentException(
                "Speaker-company relationship not found with id: " + speakerCompanyId);
          }

          return null;
        });
  }

  @Override
  public Optional<SpeakerCompanyRecord> findCompanyBySpeakerIdAndDate(
      Long speakerId, LocalDate date) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT sc.id, sc.speaker_id, sc.company_id, sc.job_title, sc.is_current,
                       sc.start_date, sc.end_date, sc.created_at, sc.updated_at
                FROM speaker_company sc
                WHERE sc.speaker_id = :speakerId
                AND (sc.start_date IS NULL OR sc.start_date <= :date)
                AND (sc.end_date IS NULL OR sc.end_date >= :date)
                ORDER BY sc.start_date DESC NULLS LAST
                LIMIT 1
                """)
                .bind("speakerId", speakerId)
                .bind("date", date)
                .map(
                    (rs, ctx) ->
                        new SpeakerCompanyRecord(
                            rs.getLong("id"),
                            rs.getLong("speaker_id"),
                            rs.getLong("company_id"),
                            rs.getObject("start_date", LocalDate.class),
                            rs.getObject("end_date", LocalDate.class),
                            rs.getString("job_title"),
                            rs.getBoolean("is_current"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .findOne());
  }

  @Override
  public Optional<SpeakerCompanyRecord> findCurrentCompanyBySpeakerId(Long speakerId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT sc.id, sc.speaker_id, sc.company_id, sc.job_title, sc.is_current,
                       sc.start_date, sc.end_date, sc.created_at, sc.updated_at
                FROM speaker_company sc
                WHERE sc.speaker_id = :speakerId
                AND sc.is_current = true
                ORDER BY sc.start_date DESC NULLS LAST
                LIMIT 1
                """)
                .bind("speakerId", speakerId)
                .map(
                    (rs, ctx) ->
                        new SpeakerCompanyRecord(
                            rs.getLong("id"),
                            rs.getLong("speaker_id"),
                            rs.getLong("company_id"),
                            rs.getObject("start_date", LocalDate.class),
                            rs.getObject("end_date", LocalDate.class),
                            rs.getString("job_title"),
                            rs.getBoolean("is_current"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .findOne());
  }

  @Override
  public List<SpeakerCompanyRecord> findCurrentSpeakersByCompanyId(Long companyId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT sc.id, sc.speaker_id, sc.company_id, sc.job_title, sc.is_current,
                       sc.start_date, sc.end_date, sc.created_at, sc.updated_at
                FROM speaker_company sc
                WHERE sc.company_id = :companyId
                AND sc.is_current = true
                ORDER BY sc.start_date DESC NULLS LAST
                """)
                .bind("companyId", companyId)
                .map(
                    (rs, ctx) ->
                        new SpeakerCompanyRecord(
                            rs.getLong("id"),
                            rs.getLong("speaker_id"),
                            rs.getLong("company_id"),
                            rs.getObject("start_date", LocalDate.class),
                            rs.getObject("end_date", LocalDate.class),
                            rs.getString("job_title"),
                            rs.getBoolean("is_current"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .list());
  }
}
