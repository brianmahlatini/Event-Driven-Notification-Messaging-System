package com.example.notification.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class KafkaNotificationPublisher implements NotificationPublisher {
    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;
    private final String topic;

    public KafkaNotificationPublisher(
            KafkaTemplate<String, NotificationEvent> kafkaTemplate,
            @Value("${app.kafka.notification-topic}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publish(NotificationEntity notification) {
        notification.setStatus(NotificationStatus.QUEUED);
        kafkaTemplate.send(topic, notification.getId().toString(), new NotificationEvent(notification.getId(), Instant.now()));
    }
}
