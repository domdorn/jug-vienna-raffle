package com.dominikdorn.javavienna.portal.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

@TestConfiguration
public class TestSchemaInitializer {
    
    @Bean
    public DataSourceInitializer dataSourceInitializer(@Autowired DataSource dataSource) {
        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);
        
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("db/test-schema-init.sql"));
        populator.setSeparator(";");
        populator.setContinueOnError(true); // Continue if schema already exists
        
        initializer.setDatabasePopulator(populator);
        return initializer;
    }
}