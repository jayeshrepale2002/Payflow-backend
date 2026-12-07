package com.payflow.transaction.event;

import com.payflow.transaction.config.KafkaConfig;
import com.payflow.transaction.service.PaymentResultService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentResultListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentResultListener.class);

    private final PaymentResultService service;

    public PaymentResultListener(PaymentResultService service) {
        this.service = service;
    }

    @KafkaListener(
            topics = KafkaConfig.TXN_PAYMENT_RESULT,
            properties = "spring.json.value.default.type=com.payflow.transaction.event.PaymentResultEvent")
    public void onPaymentResult(PaymentResultEvent event) {
        log.info("Received {} for {} (success={})",
                KafkaConfig.TXN_PAYMENT_RESULT, event.transactionId(), event.success());
        service.apply(event);
    }
}