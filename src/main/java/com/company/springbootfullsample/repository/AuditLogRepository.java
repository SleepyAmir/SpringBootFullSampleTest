package com.company.springbootfullsample.repository;

import com.company.springbootfullsample.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface AuditLogRepository extends BaseEntityRepository<AuditLog,Long> {


    List<AuditLog> findByActorUsernameAndDeletedFalse(String actorUsername);

    List<AuditLog> findByEntityTypeAndEntityIdAndDeletedFalse(String entityType, Long entityId);

    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :start AND :end AND a.deleted = false")
    List<AuditLog> findByDateRange(@Param("start") LocalDateTime start,
                                   @Param("end") LocalDateTime end);

    Page<AuditLog> findAllByDeletedFalse(Pageable pageable);

}
