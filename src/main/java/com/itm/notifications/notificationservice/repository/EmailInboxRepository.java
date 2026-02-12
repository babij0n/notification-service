package com.itm.notifications.notificationservice.repository;

import com.itm.notifications.notificationservice.entity.EmailInboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EmailInboxRepository extends JpaRepository<EmailInboxEntity, UUID> {

    @Query(value = """
            SELECT * FROM notification_service.email_inbox
            WHERE processed=FALSE
            ORDER BY created_at ASC
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<EmailInboxEntity> lockNextBatch(@Param("limit") int limit);

    @Modifying(clearAutomatically = true)
    @Query(value = """
            UPDATE notification_service.email_inbox
            SET processed = TRUE
            WHERE id = :id AND processed = FALSE
            """, nativeQuery = true)
    int markProcessed(@Param("id") UUID id);

    @Modifying(clearAutomatically = true)
    @Query(value = """
            UPDATE notification_service.email_inbox
            SET attempt = attempt + 1
            WHERE id = :id AND processed = FALSE
            """, nativeQuery = true)
    int incrementAttempt(@Param("id") UUID id);
}
