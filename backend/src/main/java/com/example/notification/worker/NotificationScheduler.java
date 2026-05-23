package com.example.notification.worker;

import com.example.notification.notification.NotificationEntity;
import com.example.notification.notification.NotificationPublisher;
import com.example.notification.notification.NotificationRepository;
import com.example.notification.notification.NotificationStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class NotificationScheduler {
    private final NotificationRepository notifications;
    private final NotificationPublisher publisher;

    public NotificationScheduler(NotificationRepository notifications, NotificationPublisher publisher) {
        this.notifications = notifications;
        this.publisher = publisher;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.delay-ms:15000}")
    @Transactional
    public void enqueueDueWork() {
        Instant now = Instant.now();
        List<NotificationEntity> scheduled = notifications
                .findTop50ByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(NotificationStatus.SCHEDULED, now);
        List<NotificationEntity> retries = notifications
                .findTop50ByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(NotificationStatus.RETRY_PENDING, now);

        scheduled.forEach(publisher::publish);
        retries.forEach(publisher::publish);
    }
}
