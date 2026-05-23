package com.example.notification.notification;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class NotificationDtos {
    private NotificationDtos() {
    }

    public record CreateNotificationRequest(
            @NotNull Channel channel,
            NotificationPriority priority,
            @NotBlank String recipient,
            String subject,
            @NotBlank String body,
            Instant scheduledAt,
            @Min(0) @Max(10) Integer maxRetries
    ) {
    }

    public record NotificationResponse(
            UUID id,
            Channel channel,
            NotificationPriority priority,
            NotificationStatus status,
            String recipient,
            String subject,
            String body,
            Instant scheduledAt,
            Instant nextAttemptAt,
            Instant sentAt,
            int retryCount,
            int maxRetries,
            String lastError,
            Instant createdAt
    ) {
    }
}
