package com.itm.notifications.notificationservice.dto;

import com.itm.notifications.notificationservice.enums.NotificationType;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class NotificationEvent {
    private UUID id;
    private NotificationType type;
    private String message;
    private Instant createdAt;
}
