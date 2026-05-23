package com.example.notification.worker;

import com.example.notification.notification.Channel;
import com.example.notification.notification.NotificationEntity;

public interface NotificationSender {
    Channel channel();

    void send(NotificationEntity notification);
}
