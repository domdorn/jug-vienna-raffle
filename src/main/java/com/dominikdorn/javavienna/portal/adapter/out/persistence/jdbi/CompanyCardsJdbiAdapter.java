package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.util.*;

import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.port.out.CompanyCardsQueryPort;

@Repository
public class CompanyCardsJdbiAdapter implements CompanyCardsQueryPort {
  private final Jdbi jdbi;

  public CompanyCardsJdbiAdapter(Jdbi jdbi) {
    this.jdbi = jdbi;
  }

  @Override
  public List<CompanyCard> findAllCompaniesWithSpeakersAndStats() {
    return jdbi.withHandle(
        handle -> {
          // First query: Get companies with aggregated stats
          Map<Long, CompanyCard> companies =
              handle
                  .createQuery(
                      """
                SELECT
                    c.id,
                    c.name,
                    c.logo_url,
                    c.logo_image_uuid,
                    c.website_url,
                    c.description,
                    EXISTS(SELECT 1 FROM sponsorship sp
                           WHERE sp.company_id = c.id
                           AND sp.from_date <= CURRENT_DATE
                           AND (sp.to_date IS NULL OR sp.to_date >= CURRENT_DATE)) as current_sponsor,
                    EXISTS(SELECT 1 FROM sponsorship sp
                           WHERE sp.company_id = c.id
                           AND sp.to_date IS NOT NULL
                           AND sp.to_date < CURRENT_DATE) as past_sponsor,
                    COUNT(DISTINCT CASE
                        WHEN e.start_date_time::date >= sc.start_date
                        AND (sc.end_date IS NULL OR e.start_date_time::date <= sc.end_date)
                        THEN t.id
                    END) as total_talk_count
                FROM company c
                LEFT JOIN speaker_company sc ON c.id = sc.company_id
                LEFT JOIN speaker s ON sc.speaker_id = s.id
                LEFT JOIN talk_speaker ts ON s.id = ts.speaker_id
                LEFT JOIN talk t ON ts.talk_id = t.id
                LEFT JOIN event e ON t.event_id = e.id
                GROUP BY c.id, c.name, c.logo_url, c.logo_image_uuid,
                         c.website_url, c.description
                HAVING COUNT(DISTINCT CASE
                        WHEN e.start_date_time::date >= sc.start_date
                        AND (sc.end_date IS NULL OR e.start_date_time::date <= sc.end_date)
                        THEN t.id
                    END) > 0
                    OR EXISTS(SELECT 1 FROM sponsorship sp
                              WHERE sp.company_id = c.id)
                ORDER BY c.name
                """)
                  .map(
                      (rs, ctx) -> {
                        Long id = rs.getLong("id");
                        return Map.entry(
                            id,
                            new CompanyCard(
                                id,
                                rs.getString("name"),
                                rs.getString("logo_url"),
                                rs.getObject("logo_image_uuid", UUID.class),
                                rs.getString("website_url"),
                                rs.getString("description"),
                                rs.getBoolean("current_sponsor"),
                                rs.getBoolean("past_sponsor"),
                                new ArrayList<>(), // Will be filled in second query
                                rs.getInt("total_talk_count")));
                      })
                  .collectToMap(Map.Entry::getKey, Map.Entry::getValue);

          // Second query: Get current speakers for all companies
          handle
              .createQuery(
                  """
                SELECT
                    sc.company_id,
                    s.id as speaker_id,
                    s.name as speaker_name,
                    sc.job_title,
                    COUNT(DISTINCT CASE
                        WHEN e.start_date_time::date >= sc.start_date
                        AND (sc.end_date IS NULL OR e.start_date_time::date <= sc.end_date)
                        THEN t.id
                    END) as talk_count
                FROM speaker_company sc
                INNER JOIN speaker s ON sc.speaker_id = s.id
                LEFT JOIN talk_speaker ts ON s.id = ts.speaker_id
                LEFT JOIN talk t ON ts.talk_id = t.id
                LEFT JOIN event e ON t.event_id = e.id
                WHERE sc.is_current = true AND s.active = true
                GROUP BY sc.company_id, s.id, s.name, sc.job_title
                ORDER BY sc.company_id, s.name
                """)
              .map(
                  (rs, ctx) -> {
                    Long companyId = rs.getLong("company_id");
                    CurrentSpeaker speaker =
                        new CurrentSpeaker(
                            rs.getLong("speaker_id"),
                            rs.getString("speaker_name"),
                            rs.getString("job_title"),
                            rs.getInt("talk_count"));
                    return Map.entry(companyId, speaker);
                  })
              .forEach(
                  entry -> {
                    CompanyCard company = companies.get(entry.getKey());
                    if (company != null) {
                      company.currentSpeakers().add(entry.getValue());
                    }
                  });

          return new ArrayList<>(companies.values());
        });
  }

  @Override
  public List<CompanyCard> findSponsorCompaniesWithSpeakersAndStats() {
    return jdbi.withHandle(
        handle -> {
          // First query: Get sponsor companies with aggregated stats
          Map<Long, CompanyCard> companies =
              handle
                  .createQuery(
                      """
                SELECT
                    c.id,
                    c.name,
                    c.logo_url,
                    c.logo_image_uuid,
                    c.website_url,
                    c.description,
                    EXISTS(SELECT 1 FROM sponsorship sp2
                           WHERE sp2.company_id = c.id
                           AND sp2.from_date <= CURRENT_DATE
                           AND (sp2.to_date IS NULL OR sp2.to_date >= CURRENT_DATE)) as current_sponsor,
                    EXISTS(SELECT 1 FROM sponsorship sp3
                           WHERE sp3.company_id = c.id
                           AND sp3.to_date IS NOT NULL
                           AND sp3.to_date < CURRENT_DATE) as past_sponsor,
                    COUNT(DISTINCT CASE
                        WHEN e.start_date_time::date >= sc.start_date
                        AND (sc.end_date IS NULL OR e.start_date_time::date <= sc.end_date)
                        THEN t.id
                    END) as total_talk_count
                FROM company c
                INNER JOIN sponsorship sp ON c.id = sp.company_id
                LEFT JOIN speaker_company sc ON c.id = sc.company_id
                LEFT JOIN speaker s ON sc.speaker_id = s.id
                LEFT JOIN talk_speaker ts ON s.id = ts.speaker_id
                LEFT JOIN talk t ON ts.talk_id = t.id
                LEFT JOIN event e ON t.event_id = e.id
                GROUP BY c.id, c.name, c.logo_url, c.logo_image_uuid,
                         c.website_url, c.description
                ORDER BY c.name
                """)
                  .map(
                      (rs, ctx) -> {
                        Long id = rs.getLong("id");
                        return Map.entry(
                            id,
                            new CompanyCard(
                                id,
                                rs.getString("name"),
                                rs.getString("logo_url"),
                                rs.getObject("logo_image_uuid", UUID.class),
                                rs.getString("website_url"),
                                rs.getString("description"),
                                rs.getBoolean("current_sponsor"),
                                rs.getBoolean("past_sponsor"),
                                new ArrayList<>(), // Will be filled in second query
                                rs.getInt("total_talk_count")));
                      })
                  .collectToMap(Map.Entry::getKey, Map.Entry::getValue);

          if (companies.isEmpty()) {
            return new ArrayList<>();
          }

          // Second query: Get current speakers for sponsor companies
          handle
              .createQuery(
                  """
                SELECT
                    sc.company_id,
                    s.id as speaker_id,
                    s.name as speaker_name,
                    sc.job_title,
                    COUNT(DISTINCT CASE
                        WHEN e.start_date_time::date >= sc.start_date
                        AND (sc.end_date IS NULL OR e.start_date_time::date <= sc.end_date)
                        THEN t.id
                    END) as talk_count
                FROM speaker_company sc
                INNER JOIN speaker s ON sc.speaker_id = s.id
                LEFT JOIN talk_speaker ts ON s.id = ts.speaker_id
                LEFT JOIN talk t ON ts.talk_id = t.id
                LEFT JOIN event e ON t.event_id = e.id
                WHERE sc.is_current = true
                    AND s.active = true
                    AND sc.company_id IN (<companyIds>)
                GROUP BY sc.company_id, s.id, s.name, sc.job_title
                ORDER BY sc.company_id, s.name
                """)
              .bindList("companyIds", new ArrayList<>(companies.keySet()))
              .map(
                  (rs, ctx) -> {
                    Long companyId = rs.getLong("company_id");
                    CurrentSpeaker speaker =
                        new CurrentSpeaker(
                            rs.getLong("speaker_id"),
                            rs.getString("speaker_name"),
                            rs.getString("job_title"),
                            rs.getInt("talk_count"));
                    return Map.entry(companyId, speaker);
                  })
              .forEach(
                  entry -> {
                    CompanyCard company = companies.get(entry.getKey());
                    if (company != null) {
                      company.currentSpeakers().add(entry.getValue());
                    }
                  });

          return new ArrayList<>(companies.values());
        });
  }
}
