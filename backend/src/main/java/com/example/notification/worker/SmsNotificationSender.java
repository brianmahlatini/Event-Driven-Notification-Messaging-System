package com.example.notification.worker;

import com.example.notification.notification.Channel;
import com.example.notification.notification.NotificationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsNotificationSender implements NotificationSender {
    private static final Logger log = LoggerFactory.getLogger(SmsNotificationSender.class);

    @Override
    public Channel channel() {
        return Channel.SMS;
    }

    @Override
    public void send(NotificationEntity notification) {
        log.info("SMS sent to {}", notification.getRecipient());
    }
}
