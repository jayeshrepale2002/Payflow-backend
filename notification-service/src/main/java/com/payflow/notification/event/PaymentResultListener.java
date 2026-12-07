package com.payflow.notification.event;

import com.payflow.notification.config.KafkaConfig;
import com.payflow.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentResultListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentResultListener.class);

    private final NotificationService service;

    public PaymentResultListener(NotificationService service) {
        this.service = service;
    }

    @KafkaListener(topics = KafkaConfig.TXN_PAYMENT_RESULT)
    public void onPaymentResult(PaymentResultEvent event) {
        log.info("Received {} for {} (success={})",
                KafkaConfig.TXN_PAYMENT_RESULT, event.transactionId(), event.success());
        service.handle(event);
    }
}