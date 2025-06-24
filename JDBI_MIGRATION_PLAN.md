# JDBI Migration Plan - Use Case Driven Approach

## Overview
Migrate from Hibernate/JPA to JDBI with a use-case-first approach where each use case has its own tailored repository methods that fetch exactly the required data in 1-3 optimized SQL queries.

## Core Principles

1. **Use Case First**: Each use case defines exactly what data it needs
2. **No Generic Repositories**: No `findById`, `save`, etc. - only use-case-specific methods
3. **Explicit SQL**: Every query is visible and optimized for its specific use case
4. **Immutable DTOs**: Use Java records for all data transfer
5. **No Entity Relationships**: No lazy loading, no cascading, no magic

## Architecture Pattern

```
UI Layer
    ↓
Use Case (defines data requirements)
    ↓
Port Interface (use-case-specific methods)
    ↓
JDBI Adapter (implements the SQL queries)
    ↓
Database
```

## Migration Strategy

### Phase 1: Setup and Proof of Concept
1. Add JDBI dependencies
2. Configure JDBI with Spring Boot
3. Migrate ONE complete flow as proof of concept:
   - **Selected Flow**: Company List Display (Public View)
   - UI: `CompaniesView`
   - Use Case: `DisplayCompanyCardsWithSpeakersUseCase`
   - New Port: `CompanyCardsQueryPort`
   - New Adapter: `CompanyCardsJdbiAdapter`

### Phase 2: Categorize Use Cases by Complexity
Group all use cases into categories:

#### A. Read-Heavy Display Use Cases (Migrate First)
- Company list with speakers and stats
- Speaker list with companies and talk counts
- Event details with talks and speakers
- Speaker detail view with full history

#### B. Simple Write Operations (Migrate Second)
- Create speaker
- Create company
- Create event draft
- Update basic entity properties

#### C. Complex Write Operations (Migrate Third)
- Link speakers to talks
- Manage speaker company affiliations
- Event state transitions
- Raffle operations

#### D. Reporting/Analytics (Migrate Last)
- Statistics views
- Historical data queries
- Complex aggregations

### Phase 3: Migration Pattern for Each Use Case

For each use case:

1. **Analyze Current Data Access**
   - Document all entities touched
   - Count current SQL queries (using hibernate logging)
   - Identify N+1 problems

2. **Design Optimal Query**
   - Write the ideal SQL query/queries
   - Create specific DTO/record for result

3. **Create New Port**
   ```java
   public interface SpeakerListQueryPort {
       List<SpeakerCardData> findActiveSpeakersWithCurrentCompanyAndTalkCount();
       List<SpeakerCardData> searchSpeakers(String searchTerm);
   }
   ```

4. **Implement JDBI Adapter**
   ```java
   @Repository
   public class SpeakerListJdbiAdapter implements SpeakerListQueryPort {
       // One query that gets everything needed for the use case
   }
   ```

5. **Update Use Case**
   - Remove entity-to-DTO mapping
   - Use new query port
   - Delete old repository calls

6. **Test and Verify**
   - Ensure same functionality
   - Verify query count reduction
   - Performance test

### Phase 4: Remove JPA Infrastructure
Once all use cases are migrated:
1. Remove JPA entities
2. Remove JPA repositories
3. Remove EntityToDomainMapper
4. Remove Hibernate dependencies
5. Clean up transaction management

## Detailed Example: Company List Display

### Current State (JPA)
```java
// Multiple queries due to lazy loading:
// 1. SELECT * FROM companies
// 2. SELECT * FROM speaker_company WHERE company_id = ? (N times)
// 3. SELECT * FROM speakers WHERE id = ? (M times)
// 4. SELECT * FROM talks WHERE speaker_id = ? (M times)
// Total: 1 + N + M + M queries
```

### Target State (JDBI)
```java
public interface CompanyCardsQueryPort {
    record CompanyCard(
        Long id,
        String name,
        String logoUrl,
        UUID logoImageUuid,
        String websiteUrl,
        String description,
        boolean currentSponsor,
        boolean pastSponsor,
        List<CurrentSpeaker> currentSpeakers,
        int totalTalkCount
    ) {}
    
    record CurrentSpeaker(
        Long id,
        String name,
        String jobTitle,
        int talkCount
    ) {}
    
    List<CompanyCard> findAllCompaniesWithSpeakersAndStats();
    List<CompanyCard> findSponsorCompaniesWithSpeakersAndStats();
}
```

### JDBI Implementation
```java
@Repository
public class CompanyCardsJdbiAdapter implements CompanyCardsQueryPort {
    private final Jdbi jdbi;
    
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
                .map((rs, ctx) -> new CompanyCard(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("logo_url"),
                    rs.getObject("logo_image_uuid", UUID.class),
                    rs.getString("website_url"),
                    rs.getString("description"),
                    rs.getBoolean("current_sponsor"),
                    rs.getBoolean("past_sponsor"),
                    new ArrayList<>(), // Will be filled in second query
                    rs.getInt("total_talk_count")
                ))
                .collectToMap(CompanyCard::id);
            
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
                WHERE sc.current = true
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
}
```

## Benefits of This Approach

1. **Predictable Performance**: Know exactly how many queries run
2. **Optimized for Use Case**: Each query fetches exactly what's needed
3. **No Surprises**: No lazy loading, no hidden queries
4. **Easier Testing**: Can test with real SQL queries
5. **Better Performance**: Typically 10-100x fewer queries
6. **Clearer Code**: SQL is visible and can be optimized

## Migration Order Recommendation

1. **Week 1-2**: Setup + First Read Use Case
   - Company list display
   - Measure performance improvement
   - Establish patterns

2. **Week 3-4**: All Read-Heavy Use Cases
   - Speaker lists
   - Event lists
   - Detail views

3. **Week 5-6**: Simple Writes
   - Create operations
   - Simple updates

4. **Week 7-8**: Complex Writes
   - Relationship management
   - State transitions

5. **Week 9-10**: Cleanup
   - Remove JPA
   - Performance testing
   - Documentation

## Success Metrics

- Reduce average queries per request from ~50 to <5
- Improve page load times by 50%+
- Eliminate all N+1 query problems
- Achieve predictable, consistent performance

## Tools for Migration

1. **Query Analysis**: Enable Hibernate SQL logging to count current queries
2. **Performance Testing**: Create benchmarks before/after
3. **Migration Tracking**: Track each use case migration status
4. **SQL Optimization**: Use EXPLAIN ANALYZE for query optimization

## Risks and Mitigations

1. **Risk**: More boilerplate code
   - **Mitigation**: Create code generators for common patterns

2. **Risk**: SQL duplication
   - **Mitigation**: Use SQL fragments and composition in JDBI

3. **Risk**: Lost domain logic
   - **Mitigation**: Move all logic to use cases before migration

4. **Risk**: Transaction management
   - **Mitigation**: Explicit transaction boundaries in use cases