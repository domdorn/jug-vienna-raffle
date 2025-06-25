package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import org.flywaydb.core.Flyway;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;

@SpringBootTest(classes = {TestContainersConfiguration.class, JdbiTestConfiguration.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@ContextConfiguration
public abstract class BaseJdbiIntegrationTest {
    
    @Autowired
    protected Jdbi jdbi;
    
    @Autowired
    protected DataSource dataSource;
    
    @BeforeEach
    void runMigrations() {
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .load();
        flyway.migrate();
    }
    
    protected void clearDatabase() {
        jdbi.withHandle(handle -> {
            // Delete in order to respect foreign key constraints
            // First delete from tables that reference other tables
            handle.execute("DELETE FROM domain_event");
            handle.execute("DELETE FROM participant");
            handle.execute("DELETE FROM prize");
            handle.execute("DELETE FROM talk_resource");
            handle.execute("DELETE FROM talk_speaker");
            handle.execute("DELETE FROM talk");
            handle.execute("DELETE FROM event");
            handle.execute("DELETE FROM speaker_company");
            handle.execute("DELETE FROM speaker");
            handle.execute("DELETE FROM sponsorship");
            handle.execute("DELETE FROM company");
            handle.execute("DELETE FROM locations");
            handle.execute("DELETE FROM member");
            handle.execute("DELETE FROM image");
            return null;
        });
    }
}