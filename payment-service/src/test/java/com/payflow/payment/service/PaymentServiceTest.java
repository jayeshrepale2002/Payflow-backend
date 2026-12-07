package com.payflow.payment.service;

import com.payflow.payment.client.TransferRequest;
import com.payflow.payment.client.WalletGateway;
import com.payflow.payment.entity.Payment;
import com.payflow.payment.entity.PaymentStatus;
import com.payflow.payment.event.TransactionApprovedEvent;
import com.payflow.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static com.payflow.payment.FeignTestSupport.conflict;
import static com.payflow.payment.FeignTestSupport.serviceUnavailable;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock PaymentRepository payments;
    @Mock WalletGateway wallet;

    @InjectMocks PaymentService service;

    private final TransactionApprovedEvent event = new TransactionApprovedEvent(
            UUID.randomUUID().toString(), 1L, "Demo User", 2L, "Admin", new BigDecimal("200.00"));

    @BeforeEach
    void setUp() {
        lenient().when(payments.findById(any())).thenReturn(Optional.empty());
        lenient().when(payments.saveAndFlush(any(Payment.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void successfulTransferGivesASuccessPaymentUsingThePaymentIdAsReference() {
        Payment result = service.process(event);

        assertThat(result.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(result.getFailureReason()).isNull();

        ArgumentCaptor<TransferRequest> sent = ArgumentCaptor.forClass(TransferRequest.class);
        verify(wallet).transfer(sent.capture());
        assertThat(sent.getValue().reference()).isEqualTo(event.transactionId());
        assertThat(sent.getValue().fromUserId()).isEqualTo(1L);
        assertThat(sent.getValue().toUserId()).isEqualTo(2L);
        assertThat(sent.getValue().amount()).isEqualByComparingTo("200.00");
    }

    @Test
    void notEnoughMoneyGivesANormalFailedPayment() {
        doThrow(conflict()).when(wallet).transfer(any());

        Payment result = service.process(event);

        assertThat(result.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(result.getFailureReason()).isEqualTo("Insufficient balance");
        verify(payments).saveAndFlush(any(Payment.class));
    }

    @Test
    void paymentHandledBeforeDoesNotTouchTheWalletAgain() {
        Payment already = Payment.succeeded(UUID.fromString(event.transactionId()), event);
        when(payments.findById(UUID.fromString(event.transactionId()))).thenReturn(Optional.of(already));

        Payment result = service.process(event);

        assertThat(result).isSameAs(already);
        verifyNoInteractions(wallet);
        verify(payments, never()).saveAndFlush(any());
    }

    @Test
    void aRealOutageIsNotHiddenAndNothingIsSaved() {
        doThrow(serviceUnavailable()).when(wallet).transfer(any());

        assertThatThrownBy(() -> service.process(event)).isInstanceOf(feign.FeignException.class);

        verify(payments, never()).saveAndFlush(any());
    }
}