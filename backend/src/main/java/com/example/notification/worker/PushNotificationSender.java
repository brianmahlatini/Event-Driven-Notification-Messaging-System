package com.example.notification.worker;

import com.example.notification.notification.Channel;
import com.example.notification.notification.NotificationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PushNotificationSender implements NotificationSender {
    private static final Logger log = LoggerFactory.getLogger(PushNotificationSender.class);

    @Override
    public Channel channel() {
        return Channel.PUSH;
    }

    @Override
    public void send(NotificationEntity notification) {
        log.info("PUSH sent to {}", notification.getRecipient());
    }
}
