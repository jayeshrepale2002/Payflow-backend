package com.payflow.fraud.service;

import com.payflow.fraud.entity.Decision;
import com.payflow.fraud.entity.FraudCheck;
import com.payflow.fraud.event.TransactionInitiatedEvent;
import com.payflow.fraud.repository.FraudCheckRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FraudServiceTest {

    @Mock FraudCheckRepository checks;

    @InjectMocks FraudService service;

    @BeforeEach
    void setUp() {
        // by default: this payment has not been checked before, and saving just returns what it is given
        lenient().when(checks.findById(any())).thenReturn(Optional.empty());
        lenient().when(checks.saveAndFlush(any(FraudCheck.class))).thenAnswer(call -> call.getArgument(0));
    }

    private TransactionInitiatedEvent payment(String amount) {
        return new TransactionInitiatedEvent(UUID.randomUUID().toString(), 1L, "Demo User",
                2L, "Admin", new BigDecimal(amount), Instant.now().toString());
    }

    private void userAlreadyMade(long earlierPayments) {
        when(checks.countByFromUserIdAndTxnCreatedAtBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(earlierPayments);
    }

    @Test
    void normalPaymentIsApproved() {
        userAlreadyMade(0);

        FraudCheck result = service.evaluate(payment("200.00"));

        assertThat(result.getDecision()).isEqualTo(Decision.APPROVED);
    }

    @Test
    void paymentAboveTheLimitIsRejected() {
        userAlreadyMade(0);

        FraudCheck result = service.evaluate(payment("50000.01"));

        assertThat(result.getDecision()).isEqualTo(Decision.REJECTED);
        assertThat(result.getRuleName()).isEqualTo("AMOUNT_LIMIT");
        assertThat(result.getDetail()).isEqualTo("amount above 50000");
    }

    @Test
    void paymentExactlyAtTheLimitIsAllowed() {
        userAlreadyMade(0);

        FraudCheck result = service.evaluate(payment("50000.00"));

        assertThat(result.getDecision()).isEqualTo(Decision.APPROVED);
    }

    @Test
    void thirdPaymentInAMinuteIsStillAllowed() {
        userAlreadyMade(2);

        FraudCheck result = service.evaluate(payment("10.00"));

        assertThat(result.getDecision()).isEqualTo(Decision.APPROVED);
    }

    @Test
    void fourthPaymentInAMinuteIsRejected() {
        userAlreadyMade(3);

        FraudCheck result = service.evaluate(payment("10.00"));

        assertThat(result.getDecision()).isEqualTo(Decision.REJECTED);
        assertThat(result.getRuleName()).isEqualTo("VELOCITY");
    }

    @Test
    void paymentCheckedBeforeReturnsTheSavedVerdictWithoutDecidingAgain() {
        TransactionInitiatedEvent event = payment("200.00");
        FraudCheck saved = FraudCheck.rejected(UUID.fromString(event.transactionId()), event,
                Instant.parse(event.createdAt()), "VELOCITY", "more than 3 payments in a minute");
        when(checks.findById(UUID.fromString(event.transactionId()))).thenReturn(Optional.of(saved));

        FraudCheck result = service.evaluate(event);

        assertThat(result).isSameAs(saved);
        verify(checks, never()).saveAndFlush(any());
    }
}