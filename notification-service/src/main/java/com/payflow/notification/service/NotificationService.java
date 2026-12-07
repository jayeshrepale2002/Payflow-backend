package com.payflow.notification.service;

import com.payflow.notification.entity.Channel;
import com.payflow.notification.entity.Notification;
import com.payflow.notification.event.PaymentResultEvent;
import com.payflow.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Transactional
    public void handle(PaymentResultEvent event) {
        // messages from before this feature existed have no names or amount: skip them
        if (event.fromName() == null || event.toName() == null || event.amount() == null) {
            log.info("Skipping old-format result for {}", event.transactionId());
            return;
        }

        UUID transactionId = UUID.fromString(event.transactionId());
        String money = "INR " + event.amount().setScale(2, RoundingMode.HALF_UP).toPlainString();

        if (event.success()) {
            send(transactionId, event.fromUserId(), event.fromName(),
                    "Payment successful: you sent " + money + " to " + event.toName() + ".");
            send(transactionId, event.toUserId(), event.toName(),
                    "You received " + money + " from " + event.fromName() + ".");
        } else {
            send(transactionId, event.fromUserId(), event.fromName(),
                    "Payment failed: your payment of " + money + " to " + event.toName()
                            + " could not be completed (" + event.reason() + ").");
        }
    }

    private void send(UUID transactionId, Long userId, String name, String message) {
        for (Channel channel : Channel.values()) {
            // already sent this one? then skip, so repeat messages don't cause repeat SMS
            if (notifications.existsByTransactionIdAndUserIdAndChannel(transactionId, userId, channel)) {
                continue;
            }

            // a real system would call an email or SMS provider here; we just print it
            log.info("[{}] to {} (user {}): {}", channel, name, userId, message);

            notifications.save(new Notification(transactionId, userId, channel, message));
        }
    }
}