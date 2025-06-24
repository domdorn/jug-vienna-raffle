package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.postgres.PostgresPlugin;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import javax.sql.DataSource;

@TestConfiguration
@Import(DataSourceAutoConfiguration.class)
public class JdbiTestConfiguration {
    
    @Bean
    public Jdbi testJdbi(DataSource dataSource) {
        return Jdbi.create(dataSource)
            .installPlugin(new PostgresPlugin());
    }
}