package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.port.out.SpeakerListQueryPort.SpeakerListItem;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.flywaydb.core.Flyway;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class SpeakerListJdbiAdapterTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:15"))
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");
    
    static Jdbi jdbi;
    
    private SpeakerListJdbiAdapter adapter;
    
    @BeforeAll
    static void setupDatabase() {
        // Run Flyway migrations
        Flyway flyway = Flyway.configure()
                .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .locations("classpath:db/migration")
                .load();
        flyway.migrate();
        
        // Create JDBI instance
        jdbi = Jdbi.create(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbi.installPlugin(new org.jdbi.v3.postgres.PostgresPlugin());
    }
    
    @BeforeEach
    void setUp() {
        adapter = new SpeakerListJdbiAdapter(jdbi);
        
        // Clean up test data
        jdbi.useHandle(handle -> {
            handle.execute("DELETE FROM talk_speaker");
            handle.execute("DELETE FROM talk");
            handle.execute("DELETE FROM event");
            handle.execute("DELETE FROM speaker_company");
            handle.execute("DELETE FROM speaker");
            handle.execute("DELETE FROM company");
        });
    }
    
    @Test
    void shouldFetchAllActiveSpeakersInSingleQuery() {
        // Insert test data
        jdbi.useHandle(handle -> {
            handle.execute("INSERT INTO company (id, name, logo_url, website_url, description) VALUES " +
                "(100, 'Tech Corp', 'logo.png', 'http://techcorp.com', 'Tech company')");
            
            handle.execute("INSERT INTO speaker (id, name, bio, profile_pic_url, active, github_handle, linkedin_url, twitter_handle) VALUES " +
                "(1, 'John Doe', 'Java expert', 'john.jpg', true, 'johndoe', 'linkedin.com/johndoe', '@john')," +
                "(2, 'Jane Smith', 'Spring specialist', 'jane.jpg', true, null, 'linkedin.com/jane', null)," +
                "(3, 'Bob Wilson', 'Cloud architect', null, false, 'bobwilson', null, '@bob')");
            
            handle.execute("INSERT INTO speaker_company (speaker_id, company_id, job_title, is_current) VALUES " +
                "(1, 100, 'Senior Developer', true)," +
                "(2, 100, 'Tech Lead', true)");
            
            handle.execute("INSERT INTO event (id, title, start_date_time) VALUES " +
                "(1, 'Future Event', CURRENT_TIMESTAMP + INTERVAL '1 day')," +
                "(2, 'Past Event', CURRENT_TIMESTAMP - INTERVAL '1 day')");
            
            handle.execute("INSERT INTO talk (id, title, event_id) VALUES " +
                "(1, 'Java 21 Features', 1)," +
                "(2, 'Spring Boot 3', 1)," +
                "(3, 'Microservices', 2)");
            
            handle.execute("INSERT INTO talk_speaker (talk_id, speaker_id) VALUES " +
                "(1, 1)," +
                "(2, 1)," +
                "(3, 2)");
        });
        
        // Execute
        List<SpeakerListItem> speakers = adapter.findAllActiveSpeakersForListView();
        
        // Verify results
        assertThat(speakers).hasSize(2);
        
        // Check first speaker (John Doe - has more upcoming talks)
        SpeakerListItem john = speakers.stream()
            .filter(s -> s.name().equals("John Doe"))
            .findFirst()
            .orElseThrow();
        
        assertThat(john.id()).isEqualTo(1L);
        assertThat(john.bio()).isEqualTo("Java expert");
        assertThat(john.profilePicUrl()).isEqualTo("john.jpg");
        assertThat(john.profileImageUuid()).isNull(); // No image in test data
        assertThat(john.currentCompanyName()).isEqualTo("Tech Corp");
        assertThat(john.jobTitle()).isEqualTo("Senior Developer");
        assertThat(john.talkCount()).isEqualTo(2);
        assertThat(john.upcomingTalkCount()).isEqualTo(2);
        assertThat(john.hasGithub()).isTrue();
        assertThat(john.hasLinkedIn()).isTrue();
        assertThat(john.hasTwitter()).isTrue();
        
        // Check second speaker (Jane Smith)
        SpeakerListItem jane = speakers.stream()
            .filter(s -> s.name().equals("Jane Smith"))
            .findFirst()
            .orElseThrow();
        
        assertThat(jane.talkCount()).isEqualTo(1);
        assertThat(jane.upcomingTalkCount()).isEqualTo(0);
        assertThat(jane.hasGithub()).isFalse();
        assertThat(jane.hasLinkedIn()).isTrue();
        assertThat(jane.hasTwitter()).isFalse();
    }
    
    @Test
    void shouldSearchSpeakersByNameCompanyAndBio() {
        // Insert test data
        jdbi.useHandle(handle -> {
            handle.execute("INSERT INTO company (id, name) VALUES " +
                "(100, 'Tech Corp')," +
                "(101, 'Data Corp')");
            
            handle.execute("INSERT INTO speaker (id, name, bio, active) VALUES " +
                "(1, 'John Developer', 'Works with Java', true)," +
                "(2, 'Jane Tech', 'Python developer', true)," +
                "(3, 'Bob Data', 'Data scientist at Data Corp', true)");
            
            handle.execute("INSERT INTO speaker_company (speaker_id, company_id, job_title, is_current) VALUES " +
                "(1, 100, 'Developer', true)," +
                "(2, 100, 'Senior Developer', true)," +
                "(3, 101, 'Data Scientist', true)");
        });
        
        // Search by name
        List<SpeakerListItem> byName = adapter.searchSpeakersForListView("John");
        assertThat(byName).hasSize(1);
        assertThat(byName.get(0).name()).isEqualTo("John Developer");
        
        // Search by company name
        List<SpeakerListItem> byCompany = adapter.searchSpeakersForListView("Tech Corp");
        assertThat(byCompany).hasSize(2);
        assertThat(byCompany).extracting(SpeakerListItem::name)
            .containsExactlyInAnyOrder("John Developer", "Jane Tech");
        
        // Search by bio content
        List<SpeakerListItem> byBio = adapter.searchSpeakersForListView("Data");
        assertThat(byBio).hasSize(1);
        assertThat(byBio.get(0).name()).isEqualTo("Bob Data");
        
        // Case insensitive search
        List<SpeakerListItem> caseInsensitive = adapter.searchSpeakersForListView("JAVA");
        assertThat(caseInsensitive).hasSize(1);
        assertThat(caseInsensitive.get(0).name()).isEqualTo("John Developer");
    }
    
    @Test
    void shouldReturnEmptyListWhenNoSpeakersExist() {
        List<SpeakerListItem> speakers = adapter.findAllActiveSpeakersForListView();
        assertThat(speakers).isEmpty();
    }
    
    @Test
    void shouldReturnEmptyListWhenSearchFindsNoMatches() {
        List<SpeakerListItem> speakers = adapter.searchSpeakersForListView("nonexistent");
        assertThat(speakers).isEmpty();
    }
}