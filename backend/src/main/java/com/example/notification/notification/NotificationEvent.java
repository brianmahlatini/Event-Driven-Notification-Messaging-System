package com.example.notification.notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationEvent(UUID notificationId, Instant requestedAt) {
}
