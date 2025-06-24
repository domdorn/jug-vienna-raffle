package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.port.out.SpeakerListQueryPort.SpeakerListItem;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class SpeakerListJdbiAdapterTest {
    
    @Autowired
    private Jdbi jdbi;
    
    @Autowired
    private DataSource dataSource;
    
    private SpeakerListJdbiAdapter adapter;
    private JdbcTemplate jdbcTemplate;
    
    @BeforeEach
    void setUp() {
        adapter = new SpeakerListJdbiAdapter(jdbi);
        jdbcTemplate = new JdbcTemplate(dataSource);
    }
    
    @Test
    @Sql(statements = {
        "INSERT INTO companies (id, name, logo_url, website_url, description) VALUES " +
        "(100, 'Tech Corp', 'logo.png', 'http://techcorp.com', 'Tech company')",
        
        "INSERT INTO speakers (id, name, bio, profile_pic_url, profile_image_uuid, active, github_handle, linkedin_url, twitter_handle) VALUES " +
        "(1, 'John Doe', 'Java expert', 'john.jpg', '550e8400-e29b-41d4-a716-446655440000', true, 'johndoe', 'linkedin.com/johndoe', '@john')," +
        "(2, 'Jane Smith', 'Spring specialist', 'jane.jpg', null, true, null, 'linkedin.com/jane', null)," +
        "(3, 'Bob Wilson', 'Cloud architect', null, null, false, 'bobwilson', null, '@bob')",
        
        "INSERT INTO speaker_company (speaker_id, company_id, job_title, current) VALUES " +
        "(1, 100, 'Senior Developer', true)," +
        "(2, 100, 'Tech Lead', true)",
        
        "INSERT INTO events (id, name, event_date) VALUES " +
        "(1, 'Future Event', CURRENT_DATE + INTERVAL '1 day')," +
        "(2, 'Past Event', CURRENT_DATE - INTERVAL '1 day')",
        
        "INSERT INTO talks (id, title, event_id) VALUES " +
        "(1, 'Java 21 Features', 1)," +
        "(2, 'Spring Boot 3', 1)," +
        "(3, 'Microservices', 2)",
        
        "INSERT INTO talk_speakers (talk_id, speaker_id) VALUES " +
        "(1, 1)," +
        "(2, 1)," +
        "(3, 2)"
    })
    void shouldFetchAllActiveSpeakersInSingleQuery() {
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
        assertThat(john.profileImageUuid()).isNotNull();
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
    @Sql(statements = {
        "INSERT INTO companies (id, name) VALUES " +
        "(100, 'Tech Corp')," +
        "(101, 'Data Corp')",
        
        "INSERT INTO speakers (id, name, bio, active) VALUES " +
        "(1, 'John Developer', 'Works with Java', true)," +
        "(2, 'Jane Tech', 'Python developer', true)," +
        "(3, 'Bob Data', 'Data scientist at Data Corp', true)",
        
        "INSERT INTO speaker_company (speaker_id, company_id, job_title, current) VALUES " +
        "(1, 100, 'Developer', true)," +
        "(2, 100, 'Senior Developer', true)," +
        "(3, 101, 'Data Scientist', true)"
    })
    void shouldSearchSpeakersByNameCompanyAndBio() {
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