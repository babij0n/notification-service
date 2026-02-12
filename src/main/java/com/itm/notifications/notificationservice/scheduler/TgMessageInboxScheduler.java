package com.itm.notifications.notificationservice.scheduler;

import com.itm.notifications.notificationservice.config.InboxProperties;
import com.itm.notifications.notificationservice.entity.PushInboxEntity;
import com.itm.notifications.notificationservice.entity.TgMessageInboxEntity;
import com.itm.notifications.notificationservice.repository.PushInboxRepository;
import com.itm.notifications.notificationservice.repository.TgMessageInboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Component
@Slf4j
public class TgMessageInboxScheduler {
    private final InboxProperties properties;
    private final TgMessageInboxRepository repository;

    @Scheduled(fixedDelayString = "${inbox.delay-ms}")
    @Transactional
    public void readEmailInbox() {
        List<TgMessageInboxEntity> tgMessageInboxEntities
                = repository.lockNextBatch(properties.getBatchSize());

        for (TgMessageInboxEntity entity : tgMessageInboxEntities) {
            try {
                int marked = repository.markProcessed(entity.getId());
                if (marked == 0) {
                    log.info("Событие уже было обработано Key: {}, Payload: {}, topic: {}",
                            entity.getKey(), entity.getValue(), entity.getTopic());
                } else {
                    log.info("Обработано событие: Key: {}, Payload: {}, topic: {}",
                            entity.getKey(), entity.getValue(), entity.getTopic());
                }
            } catch (Exception e) {
                log.warn("Произошла ошибка обработки.  Key: {}, Payload: {}, topic: {}",
                        entity.getKey(), entity.getValue(), entity.getTopic(), e);
                try {
                    repository.incrementAttempt(entity.getId());
                } catch (Exception ex) {
                    log.warn("Ошибка обновления счетчика попыток", ex);
                }
            }
        }
    }
}
