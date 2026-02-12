package com.itm.notifications.notificationservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "inbox")
@Getter
@Setter
public class InboxProperties {

    int batchSize;
    long delayMs;
}
