package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * Helper class for handling timestamp conversions in JDBI adapters.
 * PostgreSQL TIMESTAMPTZ columns map to OffsetDateTime in Java,
 * but our domain models use LocalDateTime.
 */
public class JdbiTimestampHelper {
    
    /**
     * Reads a TIMESTAMPTZ column as LocalDateTime.
     * Handles null values gracefully.
     */
    public static LocalDateTime getTimestamp(ResultSet rs, String columnName) throws SQLException {
        OffsetDateTime offsetDateTime = rs.getObject(columnName, OffsetDateTime.class);
        return offsetDateTime != null ? offsetDateTime.toLocalDateTime() : null;
    }
    
    /**
     * Converts LocalDateTime to OffsetDateTime for binding to TIMESTAMPTZ columns.
     * Uses the system's current timezone offset.
     */
    public static OffsetDateTime toOffsetDateTime(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return OffsetDateTime.of(localDateTime, OffsetDateTime.now().getOffset());
    }
    
    /**
     * Gets current timestamp as OffsetDateTime for database inserts.
     */
    public static OffsetDateTime now() {
        return OffsetDateTime.now();
    }
}