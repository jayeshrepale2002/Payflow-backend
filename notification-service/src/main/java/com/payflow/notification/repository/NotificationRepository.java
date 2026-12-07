package com.payflow.notification.repository;

import com.payflow.notification.entity.Channel;
import com.payflow.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByTransactionIdAndUserIdAndChannel(UUID transactionId, Long userId, Channel channel);
}