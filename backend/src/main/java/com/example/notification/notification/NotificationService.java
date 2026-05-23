package com.example.notification.notification;

import com.example.notification.notification.NotificationDtos.CreateNotificationRequest;
import com.example.notification.security.UserEntity;
import com.example.notification.security.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final NotificationPublisher publisher;
    private final UserRepository users;

    public NotificationService(NotificationRepository notifications, NotificationPublisher publisher, UserRepository users) {
        this.notifications = notifications;
        this.publisher = publisher;
        this.users = users;
    }

    @Transactional
    public NotificationEntity create(CreateNotificationRequest request, String userEmail) {
        UserEntity user = users.findByEmailIgnoreCase(userEmail).orElseThrow();

        NotificationEntity notification = new NotificationEntity();
        notification.setChannel(request.channel());
        notification.setPriority(request.priority() == null ? NotificationPriority.NORMAL : request.priority());
        notification.setRecipient(request.recipient().trim());
        notification.setSubject(request.subject());
        notification.setBody(request.body());
        notification.setMaxRetries(request.maxRetries() == null ? 3 : request.maxRetries());
        notification.setCreatedBy(user);

        if (request.scheduledAt() != null && request.scheduledAt().isAfter(Instant.now())) {
            notification.setScheduledAt(request.scheduledAt());
            notification.setStatus(NotificationStatus.SCHEDULED);
            return notifications.save(notification);
        }

        NotificationEntity saved = notifications.save(notification);
        publisher.publish(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<NotificationEntity> listMine(UUID userId) {
        return notifications.findTop50ByCreatedByIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<NotificationEntity> listAll() {
        return notifications.findTop100ByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public NotificationEntity getVisible(UUID id, UUID userId, boolean admin) {
        NotificationEntity notification = notifications.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!admin && !notification.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("You cannot access this notification");
        }
        return notification;
    }
}
