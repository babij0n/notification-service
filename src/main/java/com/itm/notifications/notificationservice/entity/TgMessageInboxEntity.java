package com.itm.notifications.notificationservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tg_message_inbox", schema = "notification_service")
@Getter
@NoArgsConstructor
@Setter
public class TgMessageInboxEntity {
    @Id
    private UUID id;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "topic", nullable = false)
    private String topic;

    @Column(name = "key", nullable = false)
    private String key;

    @Column(name = "value", nullable = false)
    private String value;

    @Column(name = "processed")
    private boolean processed;

    @Column(name = "attempt")
    private int attempt;
}
