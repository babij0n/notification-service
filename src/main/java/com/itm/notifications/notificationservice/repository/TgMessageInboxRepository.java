package com.itm.notifications.notificationservice.repository;

import com.itm.notifications.notificationservice.entity.TgMessageInboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TgMessageInboxRepository extends JpaRepository<TgMessageInboxEntity, UUID> {
    @Query(value = """
            SELECT * FROM notification_service.tg_message_inbox
            WHERE processed=FALSE
            ORDER BY created_at ASC
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<TgMessageInboxEntity> lockNextBatch(@Param("limit") int limit);

    @Modifying(clearAutomatically = true)
    @Query(value = """
            UPDATE notification_service.tg_message_inbox
            SET processed = TRUE
            WHERE id = :id AND processed = FALSE
            """, nativeQuery = true)
    int markProcessed(@Param("id") UUID id);

    @Modifying(clearAutomatically = true)
    @Query(value = """
            UPDATE notification_service.tg_message_inbox
            SET attempt = attempt + 1
            WHERE id = :id AND processed = FALSE
            """, nativeQuery = true)
    int incrementAttempt(@Param("id") UUID id);
}
