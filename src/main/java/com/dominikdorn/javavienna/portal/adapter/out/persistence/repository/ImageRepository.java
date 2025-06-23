package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ImageRepository extends JpaRepository<Image, Long>, JpaSpecificationExecutor<Image> {
    
    Optional<Image> findByUuid(UUID uuid);
    
    boolean existsByUuid(UUID uuid);
    
    void deleteByUuid(UUID uuid);
}