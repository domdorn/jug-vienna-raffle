package com.dominikdorn.javavienna.portal.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;

@TestConfiguration
@Import(TestSchemaInitializer.class)
public class IntegrationTestConfiguration {
    // This configuration includes the TestSchemaInitializer to create the test schema
    // The @TestConfiguration annotation ensures it's only loaded during tests
}