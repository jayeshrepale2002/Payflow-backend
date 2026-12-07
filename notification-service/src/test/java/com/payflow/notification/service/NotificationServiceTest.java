package com.payflow.notification.service;

import com.payflow.notification.entity.Notification;
import com.payflow.notification.event.PaymentResultEvent;
import com.payflow.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock NotificationRepository notifications;

    @InjectMocks NotificationService service;

    private PaymentResultEvent result(boolean success, String reason) {
        return new PaymentResultEvent(UUID.randomUUID().toString(), success, reason,
                1L, "Demo User", 2L, "Admin", new BigDecimal("200.00"));
    }

    @Test
    void successfulPaymentNotifiesTheSenderAndTheReceiverOnBothChannels() {
        service.handle(result(true, null));

        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(notifications, times(4)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(Notification::getUserId)
                .containsExactlyInAnyOrder(1L, 1L, 2L, 2L);
        assertThat(saved.getAllValues()).extracting(Notification::getMessage)
                .anyMatch(m -> m.contains("you sent INR 200.00 to Admin"))
                .anyMatch(m -> m.contains("You received INR 200.00 from Demo User"));
    }

    @Test
    void failedPaymentNotifiesOnlyTheSender() {
        service.handle(result(false, "Insufficient balance"));

        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(notifications, times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(Notification::getUserId).containsOnly(1L);
        assertThat(saved.getAllValues()).extracting(Notification::getMessage)
                .allMatch(m -> m.contains("Payment failed") && m.contains("Insufficient balance"));
    }

    @Test
    void messagesAlreadySentAreNotSentAgain() {
        when(notifications.existsByTransactionIdAndUserIdAndChannel(any(), any(), any())).thenReturn(true);

        service.handle(result(true, null));

        verify(notifications, never()).save(any());
    }

    @Test
    void oldFormatMessagesWithoutNamesAreSkipped() {
        PaymentResultEvent old = new PaymentResultEvent(UUID.randomUUID().toString(), true, null,
                null, null, null, null, null);

        service.handle(old);

        verifyNoInteractions(notifications);
    }
}