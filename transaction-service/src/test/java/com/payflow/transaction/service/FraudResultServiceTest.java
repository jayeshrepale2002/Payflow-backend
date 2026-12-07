package com.payflow.transaction.service;

import com.payflow.transaction.entity.Transaction;
import com.payflow.transaction.entity.TxnStatus;
import com.payflow.transaction.event.FraudCheckedEvent;
import com.payflow.transaction.event.TransactionApprovedEvent;
import com.payflow.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FraudResultServiceTest {

    @Mock TransactionRepository txns;
    @Mock ApplicationEventPublisher events;

    @InjectMocks FraudResultService service;

    private Transaction newPayment() {
        return new Transaction("pay-001", 1L, "Demo User", 2L, "Admin", new BigDecimal("200.00"));
    }

    @Test
    void approvedPaymentBecomesPendingAndIsAnnounced() {
        Transaction payment = newPayment();
        when(txns.findById(payment.getId())).thenReturn(Optional.of(payment));

        service.apply(new FraudCheckedEvent(payment.getId().toString(), true, null, null));

        assertThat(payment.getStatus()).isEqualTo(TxnStatus.PENDING);
        verify(events).publishEvent(any(TransactionApprovedEvent.class));
    }

    @Test
    void rejectedPaymentFailsWithTheReasonAndIsNotAnnounced() {
        Transaction payment = newPayment();
        when(txns.findById(payment.getId())).thenReturn(Optional.of(payment));

        service.apply(new FraudCheckedEvent(payment.getId().toString(), false, "AMOUNT_LIMIT",
                "Blocked by fraud rules: amount above 50000"));

        assertThat(payment.getStatus()).isEqualTo(TxnStatus.FAILED);
        assertThat(payment.getFailureReason()).isEqualTo("Blocked by fraud rules: amount above 50000");
        verifyNoInteractions(events);
    }

    @Test
    void repeatedVerdictIsIgnored() {
        Transaction payment = newPayment();
        payment.transitionTo(TxnStatus.FRAUD_CHECK, null);
        payment.transitionTo(TxnStatus.PENDING, null);
        when(txns.findById(payment.getId())).thenReturn(Optional.of(payment));

        service.apply(new FraudCheckedEvent(payment.getId().toString(), true, null, null));

        assertThat(payment.getStatus()).isEqualTo(TxnStatus.PENDING);
        verifyNoInteractions(events);
    }

    @Test
    void unknownPaymentIsAnError() {
        Transaction payment = newPayment();
        when(txns.findById(payment.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                service.apply(new FraudCheckedEvent(payment.getId().toString(), true, null, null)))
                .isInstanceOf(IllegalStateException.class);
    }
}