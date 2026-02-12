package com.itm.notifications.notificationservice.listeners;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itm.notifications.notificationservice.dto.NotificationEvent;
import com.itm.notifications.notificationservice.entity.EmailInboxEntity;
import com.itm.notifications.notificationservice.repository.EmailInboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@RequiredArgsConstructor
public class EmailKafkaListener {

    private final EmailInboxRepository repository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "email-events")
    public void listen(@Payload String value,
                       @Header(KafkaHeaders.RECEIVED_KEY) String key,
                       @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                       Acknowledgment ack) {

        final NotificationEvent event;

        try {
            event = objectMapper.readValue(value, NotificationEvent.class);
        } catch (JsonProcessingException e) {
            log.warn("Ошибка при чтении Payload. Topic: {}, Key: {}, Value: {} ", topic, key, value);
            ack.acknowledge();
            return;
        }

        EmailInboxEntity entity = new EmailInboxEntity();
        entity.setId(event.getId());
        entity.setTopic(topic);
        entity.setKey(key);
        entity.setValue(value);
        entity.setProcessed(false);
        entity.setAttempt(1);

        try {
            repository.save(entity);
            log.info("Запись обработана. ID: {}, Topic: {}, Key: {},", event.getId(), topic, key);
            ack.acknowledge();
        } catch (DataIntegrityViolationException e) {
            log.info("Дубликат.  ID: {}, Topic: {}, Key: {},", event.getId(), topic, key);
            ack.acknowledge();
        } catch (Exception e) {
            log.warn("Ошибка сохранения. ID: {}, Topic: {}, Key: {},", event.getId(), topic, key, e);
        }
    }
}
