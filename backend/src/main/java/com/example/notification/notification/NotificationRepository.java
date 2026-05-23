package com.example.notification.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<NotificationEntity, UUID> {
    List<NotificationEntity> findTop50ByCreatedByIdOrderByCreatedAtDesc(UUID userId);

    List<NotificationEntity> findTop100ByOrderByCreatedAtDesc();

    List<NotificationEntity> findTop50ByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(
            NotificationStatus status,
            Instant now
    );

    List<NotificationEntity> findTop50ByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
            NotificationStatus status,
            Instant now
    );
}
