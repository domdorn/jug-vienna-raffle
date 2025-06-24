package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.port.out.CompanyCardsQueryPort;
import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class CompanyCardsJdbiAdapter implements CompanyCardsQueryPort {
    private final Jdbi jdbi;
    
    public CompanyCardsJdbiAdapter(Jdbi jdbi) {
        this.jdbi = jdbi;
    }
    
    @Override
    public List<CompanyCard> findAllCompaniesWithSpeakersAndStats() {
        return jdbi.withHandle(handle -> {
            // First query: Get companies with aggregated stats
            Map<Long, CompanyCard> companies = handle.createQuery("""
                SELECT 
                    c.id,
                    c.name,
                    c.logo_url,
                    c.logo_image_uuid,
                    c.website_url,
                    c.description,
                    EXISTS(SELECT 1 FROM sponsorships sp 
                           WHERE sp.company_id = c.id 
                           AND CURRENT_DATE BETWEEN sp.start_date AND sp.end_date) as current_sponsor,
                    EXISTS(SELECT 1 FROM sponsorships sp 
                           WHERE sp.company_id = c.id) as past_sponsor,
                    COUNT(DISTINCT t.id) as total_talk_count
                FROM companies c
                LEFT JOIN speaker_company sc ON c.id = sc.company_id
                LEFT JOIN speakers s ON sc.speaker_id = s.id
                LEFT JOIN talk_speakers ts ON s.id = ts.speaker_id
                LEFT JOIN talks t ON ts.talk_id = t.id
                GROUP BY c.id, c.name, c.logo_url, c.logo_image_uuid, 
                         c.website_url, c.description
                ORDER BY c.name
                """)
                .map((rs, ctx) -> {
                    Long id = rs.getLong("id");
                    return Map.entry(id, new CompanyCard(
                        id,
                        rs.getString("name"),
                        rs.getString("logo_url"),
                        rs.getObject("logo_image_uuid", UUID.class),
                        rs.getString("website_url"),
                        rs.getString("description"),
                        rs.getBoolean("current_sponsor"),
                        rs.getBoolean("past_sponsor"),
                        new ArrayList<>(), // Will be filled in second query
                        rs.getInt("total_talk_count")
                    ));
                })
                .collectToMap(Map.Entry::getKey, Map.Entry::getValue);
            
            // Second query: Get current speakers for all companies
            handle.createQuery("""
                SELECT 
                    sc.company_id,
                    s.id as speaker_id,
                    s.name as speaker_name,
                    sc.job_title,
                    COUNT(DISTINCT t.id) as talk_count
                FROM speaker_company sc
                INNER JOIN speakers s ON sc.speaker_id = s.id
                LEFT JOIN talk_speakers ts ON s.id = ts.speaker_id
                LEFT JOIN talks t ON ts.talk_id = t.id
                WHERE sc.current = true AND s.active = true
                GROUP BY sc.company_id, s.id, s.name, sc.job_title
                ORDER BY sc.company_id, s.name
                """)
                .map((rs, ctx) -> {
                    Long companyId = rs.getLong("company_id");
                    CurrentSpeaker speaker = new CurrentSpeaker(
                        rs.getLong("speaker_id"),
                        rs.getString("speaker_name"),
                        rs.getString("job_title"),
                        rs.getInt("talk_count")
                    );
                    return Map.entry(companyId, speaker);
                })
                .forEach(entry -> {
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
        return jdbi.withHandle(handle -> {
            // First query: Get sponsor companies with aggregated stats
            Map<Long, CompanyCard> companies = handle.createQuery("""
                SELECT 
                    c.id,
                    c.name,
                    c.logo_url,
                    c.logo_image_uuid,
                    c.website_url,
                    c.description,
                    EXISTS(SELECT 1 FROM sponsorships sp 
                           WHERE sp.company_id = c.id 
                           AND CURRENT_DATE BETWEEN sp.start_date AND sp.end_date) as current_sponsor,
                    true as past_sponsor, -- If they're in sponsorships table, they're past sponsors
                    COUNT(DISTINCT t.id) as total_talk_count
                FROM companies c
                INNER JOIN sponsorships sp ON c.id = sp.company_id
                LEFT JOIN speaker_company sc ON c.id = sc.company_id
                LEFT JOIN speakers s ON sc.speaker_id = s.id
                LEFT JOIN talk_speakers ts ON s.id = ts.speaker_id
                LEFT JOIN talks t ON ts.talk_id = t.id
                GROUP BY c.id, c.name, c.logo_url, c.logo_image_uuid, 
                         c.website_url, c.description
                ORDER BY c.name
                """)
                .map((rs, ctx) -> {
                    Long id = rs.getLong("id");
                    return Map.entry(id, new CompanyCard(
                        id,
                        rs.getString("name"),
                        rs.getString("logo_url"),
                        rs.getObject("logo_image_uuid", UUID.class),
                        rs.getString("website_url"),
                        rs.getString("description"),
                        rs.getBoolean("current_sponsor"),
                        rs.getBoolean("past_sponsor"),
                        new ArrayList<>(), // Will be filled in second query
                        rs.getInt("total_talk_count")
                    ));
                })
                .collectToMap(Map.Entry::getKey, Map.Entry::getValue);
            
            if (companies.isEmpty()) {
                return new ArrayList<>();
            }
            
            // Second query: Get current speakers for sponsor companies
            handle.createQuery("""
                SELECT 
                    sc.company_id,
                    s.id as speaker_id,
                    s.name as speaker_name,
                    sc.job_title,
                    COUNT(DISTINCT t.id) as talk_count
                FROM speaker_company sc
                INNER JOIN speakers s ON sc.speaker_id = s.id
                LEFT JOIN talk_speakers ts ON s.id = ts.speaker_id
                LEFT JOIN talks t ON ts.talk_id = t.id
                WHERE sc.current = true 
                    AND s.active = true 
                    AND sc.company_id IN (<companyIds>)
                GROUP BY sc.company_id, s.id, s.name, sc.job_title
                ORDER BY sc.company_id, s.name
                """)
                .bindList("companyIds", new ArrayList<>(companies.keySet()))
                .map((rs, ctx) -> {
                    Long companyId = rs.getLong("company_id");
                    CurrentSpeaker speaker = new CurrentSpeaker(
                        rs.getLong("speaker_id"),
                        rs.getString("speaker_name"),
                        rs.getString("job_title"),
                        rs.getInt("talk_count")
                    );
                    return Map.entry(companyId, speaker);
                })
                .forEach(entry -> {
                    CompanyCard company = companies.get(entry.getKey());
                    if (company != null) {
                        company.currentSpeakers().add(entry.getValue());
                    }
                });
            
            return new ArrayList<>(companies.values());
        });
    }
}