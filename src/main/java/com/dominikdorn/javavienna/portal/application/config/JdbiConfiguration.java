package com.dominikdorn.javavienna.portal.application.config;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.ColumnMapper;
import org.jdbi.v3.core.mapper.ColumnMappers;
import org.jdbi.v3.postgres.PostgresPlugin;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Configuration
public class JdbiConfiguration {
    
    @Bean
    public Jdbi jdbi(DataSource dataSource) {
        // Wrap datasource to participate in Spring transactions
        TransactionAwareDataSourceProxy proxy = new TransactionAwareDataSourceProxy(dataSource);
        
        Jdbi jdbi = Jdbi.create(proxy);
        
        // Install plugins
        jdbi.installPlugin(new PostgresPlugin());
        jdbi.installPlugin(new SqlObjectPlugin());
        
        // Register column mapper for UUID
        jdbi.registerColumnMapper(UUID.class, new UUIDColumnMapper());
        
        return jdbi;
    }
    
    /**
     * Custom UUID mapper for JDBI
     */
    static class UUIDColumnMapper implements ColumnMapper<UUID> {
        @Override
        public UUID map(ResultSet rs, int columnNumber, org.jdbi.v3.core.statement.StatementContext ctx) throws SQLException {
            String uuidString = rs.getString(columnNumber);
            return uuidString != null ? UUID.fromString(uuidString) : null;
        }
    }
}