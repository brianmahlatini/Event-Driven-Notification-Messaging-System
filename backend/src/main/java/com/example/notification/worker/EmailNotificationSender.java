package com.example.notification.worker;

import com.example.notification.notification.Channel;
import com.example.notification.notification.NotificationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationSender implements NotificationSender {
    private static final Logger log = LoggerFactory.getLogger(EmailNotificationSender.class);

    @Override
    public Channel channel() {
        return Channel.EMAIL;
    }

    @Override
    public void send(NotificationEntity notification) {
        log.info("EMAIL sent to {} subject='{}'", notification.getRecipient(), notification.getSubject());
    }
}
