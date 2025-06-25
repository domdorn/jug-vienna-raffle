package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;
import com.dominikdorn.javavienna.portal.port.out.DomainEventPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.result.ResultSetScanner;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class DomainEventJdbiAdapter implements DomainEventPort {
    
    private final Jdbi jdbi;
    private final ObjectMapper objectMapper;
    
    public DomainEventJdbiAdapter(Jdbi jdbi, ObjectMapper objectMapper) {
        this.jdbi = jdbi;
        this.objectMapper = objectMapper;
    }
    
    @Override
    public DomainEventRecord save(DomainEventRecord event) {
        return jdbi.withHandle(handle -> {
            try {
                String eventDataJson = objectMapper.writeValueAsString(event.eventData());
                String metadataJson = event.metadata() != null 
                    ? objectMapper.writeValueAsString(event.metadata()) 
                    : null;
                
                Long generatedId = handle.createUpdate("""
                    INSERT INTO domain_event (
                        event_type, aggregate_type, aggregate_id,
                        event_data, metadata, user_id, occurred_at
                    ) VALUES (
                        :eventType, :aggregateType, :aggregateId,
                        CAST(:eventData AS jsonb), CAST(:metadata AS jsonb), :userId, :occurredAt
                    )
                    RETURNING id
                    """)
                    .bind("eventType", event.eventType())
                    .bind("aggregateType", event.aggregateType())
                    .bind("aggregateId", event.aggregateId())
                    .bind("eventData", eventDataJson)
                    .bind("metadata", metadataJson)
                    .bind("userId", event.userId())
                    .bind("occurredAt", event.occurredAt())
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();
                
                return new DomainEventRecord(
                    generatedId,
                    event.eventType(),
                    event.aggregateType(),
                    event.aggregateId(),
                    event.eventData(),
                    event.metadata(),
                    event.userId(),
                    event.occurredAt()
                );
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to save domain event", e);
            }
        });
    }
    
    @Override
    public Optional<DomainEventRecord> findById(Long id) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, event_type, aggregate_type, aggregate_id,
                       event_data, metadata, user_id, occurred_at
                FROM domain_event
                WHERE id = :id
                """)
                .bind("id", id)
                .map(this::mapDomainEvent)
                .findOne()
        );
    }
    
    @Override
    public List<DomainEventRecord> findByAggregate(String aggregateType, String aggregateId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, event_type, aggregate_type, aggregate_id,
                       event_data, metadata, user_id, occurred_at
                FROM domain_event
                WHERE aggregate_type = :aggregateType
                  AND aggregate_id = :aggregateId
                ORDER BY occurred_at ASC
                """)
                .bind("aggregateType", aggregateType)
                .bind("aggregateId", aggregateId)
                .map(this::mapDomainEvent)
                .list()
        );
    }
    
    @Override
    public List<DomainEventRecord> findByEventType(String eventType) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, event_type, aggregate_type, aggregate_id,
                       event_data, metadata, user_id, occurred_at
                FROM domain_event
                WHERE event_type = :eventType
                ORDER BY occurred_at DESC
                """)
                .bind("eventType", eventType)
                .map(this::mapDomainEvent)
                .list()
        );
    }
    
    @Override
    public List<DomainEventRecord> findByTimeRange(OffsetDateTime from, OffsetDateTime to) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, event_type, aggregate_type, aggregate_id,
                       event_data, metadata, user_id, occurred_at
                FROM domain_event
                WHERE occurred_at BETWEEN :from AND :to
                ORDER BY occurred_at DESC
                """)
                .bind("from", from)
                .bind("to", to)
                .map(this::mapDomainEvent)
                .list()
        );
    }
    
    @Override
    public List<DomainEventRecord> findByUserId(String userId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, event_type, aggregate_type, aggregate_id,
                       event_data, metadata, user_id, occurred_at
                FROM domain_event
                WHERE user_id = :userId
                ORDER BY occurred_at DESC
                """)
                .bind("userId", userId)
                .map(this::mapDomainEvent)
                .list()
        );
    }
    
    @Override
    public List<DomainEventRecord> findRecent(int limit) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, event_type, aggregate_type, aggregate_id,
                       event_data, metadata, user_id, occurred_at
                FROM domain_event
                ORDER BY occurred_at DESC
                LIMIT :limit
                """)
                .bind("limit", limit)
                .map(this::mapDomainEvent)
                .list()
        );
    }
    
    @Override
    public long countByEventType(String eventType) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT COUNT(*)
                FROM domain_event
                WHERE event_type = :eventType
                """)
                .bind("eventType", eventType)
                .mapTo(Long.class)
                .one()
        );
    }
    
    @Override
    public long countByAggregate(String aggregateType, String aggregateId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT COUNT(*)
                FROM domain_event
                WHERE aggregate_type = :aggregateType
                  AND aggregate_id = :aggregateId
                """)
                .bind("aggregateType", aggregateType)
                .bind("aggregateId", aggregateId)
                .mapTo(Long.class)
                .one()
        );
    }
    
    private DomainEventRecord mapDomainEvent(java.sql.ResultSet rs, 
                                            org.jdbi.v3.core.statement.StatementContext ctx) {
        try {
            String eventDataJson = rs.getString("event_data");
            String metadataJson = rs.getString("metadata");
            
            Map<String, Object> eventData = objectMapper.readValue(
                eventDataJson, new TypeReference<Map<String, Object>>() {}
            );
            
            Map<String, Object> metadata = null;
            if (metadataJson != null) {
                metadata = objectMapper.readValue(
                    metadataJson, new TypeReference<Map<String, Object>>() {}
                );
            }
            
            return new DomainEventRecord(
                rs.getLong("id"),
                rs.getString("event_type"),
                rs.getString("aggregate_type"),
                rs.getString("aggregate_id"),
                eventData,
                metadata,
                rs.getString("user_id"),
                rs.getObject("occurred_at", OffsetDateTime.class)
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to map domain event", e);
        }
    }
}