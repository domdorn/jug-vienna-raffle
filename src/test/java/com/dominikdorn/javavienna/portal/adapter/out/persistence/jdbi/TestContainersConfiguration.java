package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import javax.sql.DataSource;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestContainersConfiguration {

  @Bean
  public PostgreSQLContainer<?> postgresContainer() {
    PostgreSQLContainer<?> container =
        new PostgreSQLContainer<>(DockerImageName.parse("postgres:15"))
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");
    container.start();
    return container;
  }

  @Bean
  public DataSource dataSource(PostgreSQLContainer<?> postgresContainer) {
    return DataSourceBuilder.create()
        .driverClassName("org.postgresql.Driver")
        .url(postgresContainer.getJdbcUrl())
        .username(postgresContainer.getUsername())
        .password(postgresContainer.getPassword())
        .build();
  }
}
