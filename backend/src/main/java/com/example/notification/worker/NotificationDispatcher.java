package com.example.notification.worker;

import com.example.notification.notification.NotificationEntity;
import com.example.notification.notification.NotificationEvent;
import com.example.notification.notification.NotificationRepository;
import com.example.notification.notification.NotificationStatus;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationDispatcher {
    private final NotificationRepository notifications;
    private final Map<com.example.notification.notification.Channel, NotificationSender> senders;
    private final StringRedisTemplate redis;

    public NotificationDispatcher(
            NotificationRepository notifications,
            List<NotificationSender> senders,
            StringRedisTemplate redis
    ) {
        this.notifications = notifications;
        this.redis = redis;
        this.senders = new EnumMap<>(com.example.notification.notification.Channel.class);
        senders.forEach(sender -> this.senders.put(sender.channel(), sender));
    }

    @KafkaListener(topics = "${app.kafka.notification-topic}")
    @Transactional
    public void onNotificationRequested(NotificationEvent event) {
        String idempotencyKey = "notification:processing:" + event.notificationId();
        Boolean firstWorker = redis.opsForValue().setIfAbsent(idempotencyKey, "1", Duration.ofMinutes(10));
        if (!Boolean.TRUE.equals(firstWorker)) {
            return;
        }

        NotificationEntity notification = notifications.findById(event.notificationId()).orElseThrow();
        if (notification.getStatus() == NotificationStatus.SENT) {
            return;
        }

        notification.setStatus(NotificationStatus.PROCESSING);
        try {
            NotificationSender sender = senders.get(notification.getChannel());
            if (sender == null) {
                throw new IllegalStateException("No sender configured for channel " + notification.getChannel());
            }
            sender.send(notification);
            notification.setSentAt(Instant.now());
            notification.setLastError(null);
            notification.setStatus(NotificationStatus.SENT);
        } catch (RuntimeException ex) {
            int nextRetry = notification.getRetryCount() + 1;
            notification.setRetryCount(nextRetry);
            notification.setLastError(ex.getMessage());
            if (nextRetry <= notification.getMaxRetries()) {
                notification.setNextAttemptAt(Instant.now().plus(Duration.ofSeconds((long) Math.pow(2, nextRetry) * 30)));
                notification.setStatus(NotificationStatus.RETRY_PENDING);
            } else {
                notification.setStatus(NotificationStatus.FAILED);
            }
        } finally {
            redis.delete(idempotencyKey);
        }
    }
}
