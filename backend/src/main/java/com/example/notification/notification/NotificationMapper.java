package com.example.notification.notification;

import com.example.notification.notification.NotificationDtos.NotificationResponse;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {
    public NotificationResponse toResponse(NotificationEntity entity) {
        return new NotificationResponse(
                entity.getId(),
                entity.getChannel(),
                entity.getPriority(),
                entity.getStatus(),
                entity.getRecipient(),
                entity.getSubject(),
                entity.getBody(),
                entity.getScheduledAt(),
                entity.getNextAttemptAt(),
                entity.getSentAt(),
                entity.getRetryCount(),
                entity.getMaxRetries(),
                entity.getLastError(),
                entity.getCreatedAt()
        );
    }
}
