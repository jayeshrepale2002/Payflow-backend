package com.payflow.transaction.service;

import com.payflow.transaction.client.UserSummary;
import com.payflow.transaction.dto.TransactionDtos.SendMoneyRequest;
import com.payflow.transaction.entity.Transaction;
import com.payflow.transaction.entity.TxnStatus;
import com.payflow.transaction.event.TransactionInitiatedEvent;
import com.payflow.transaction.exception.ApiException;
import com.payflow.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static com.payflow.transaction.FeignTestSupport.notFound;
import static com.payflow.transaction.FeignTestSupport.serviceUnavailable;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    private static final Long USER_ID = 1L;
    private static final String KEY = "pay-001";

    @Mock TransactionRepository txns;
    @Mock ReceiverLookupService receivers;
    @Mock TransactionTemplate tx;
    @Mock ApplicationEventPublisher events;

    @InjectMocks TransactionService service;

    private final SendMoneyRequest request = new SendMoneyRequest("admin@payflow.com", new BigDecimal("200.00"));

    private Transaction payment() {
        return new Transaction(KEY, USER_ID, "Demo User", 2L, "Admin", new BigDecimal("200.00"));
    }

    private void assertApiError(Throwable error, HttpStatus status, String message) {
        assertThat(error).isInstanceOf(ApiException.class).hasMessage(message);
        assertThat(((ApiException) error).getStatus()).isEqualTo(status);
    }

    @Test
    void sameKeyReturnsTheOriginalPaymentAndDoesNothingElse() {
        Transaction original = payment();
        when(txns.findByFromUserIdAndIdempotencyKey(USER_ID, KEY)).thenReturn(Optional.of(original));

        Transaction result = service.initiate(USER_ID, "Demo User", KEY, request);

        assertThat(result).isSameAs(original);
        verifyNoInteractions(receivers, events, tx);
        verify(txns, never()).saveAndFlush(any());
    }

    @Test
    void newPaymentIsSavedAsInitiatedAndAnnounced() {
        when(txns.findByFromUserIdAndIdempotencyKey(USER_ID, KEY)).thenReturn(Optional.empty());
        when(receivers.lookup("admin@payflow.com")).thenReturn(new UserSummary(2L, "Admin"));
        runsTheCallbackInsideTheTransaction();
        when(txns.saveAndFlush(any(Transaction.class))).thenAnswer(call -> call.getArgument(0));

        Transaction result = service.initiate(USER_ID, "Demo User", KEY, request);

        assertThat(result.getStatus()).isEqualTo(TxnStatus.INITIATED);
        assertThat(result.getFromUserId()).isEqualTo(USER_ID);
        assertThat(result.getToUserId()).isEqualTo(2L);
        assertThat(result.getToName()).isEqualTo("Admin");
        assertThat(result.getAmount()).isEqualByComparingTo("200.00");
        verify(events).publishEvent(any(TransactionInitiatedEvent.class));
    }

    @Test
    void twoIdenticalRequestsAtTheSameTimeReturnTheFirstPayment() {
        Transaction first = payment();
        // first lookup: nothing yet; second lookup (after the clash): the payment saved by the other request
        when(txns.findByFromUserIdAndIdempotencyKey(USER_ID, KEY))
                .thenReturn(Optional.empty(), Optional.of(first));
        when(receivers.lookup("admin@payflow.com")).thenReturn(new UserSummary(2L, "Admin"));
        when(tx.execute(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));

        Transaction result = service.initiate(USER_ID, "Demo User", KEY, request);

        assertThat(result).isSameAs(first);
    }

    @Test
    void youCannotPayYourself() {
        when(txns.findByFromUserIdAndIdempotencyKey(USER_ID, KEY)).thenReturn(Optional.empty());
        when(receivers.lookup("admin@payflow.com")).thenReturn(new UserSummary(USER_ID, "Demo User"));

        Throwable error = catchThrowable(() -> service.initiate(USER_ID, "Demo User", KEY, request));

        assertApiError(error, HttpStatus.BAD_REQUEST, "You cannot send money to yourself");
        verifyNoInteractions(events);
    }

    @Test
    void unknownReceiverGives404() {
        when(txns.findByFromUserIdAndIdempotencyKey(USER_ID, KEY)).thenReturn(Optional.empty());
        when(receivers.lookup("admin@payflow.com")).thenThrow(notFound());

        Throwable error = catchThrowable(() -> service.initiate(USER_ID, "Demo User", KEY, request));

        assertApiError(error, HttpStatus.NOT_FOUND, "Receiver not found");
        verifyNoInteractions(events);
    }

    @Test
    void userServiceProblemGives503() {
        when(txns.findByFromUserIdAndIdempotencyKey(USER_ID, KEY)).thenReturn(Optional.empty());
        when(receivers.lookup("admin@payflow.com")).thenThrow(serviceUnavailable());

        Throwable error = catchThrowable(() -> service.initiate(USER_ID, "Demo User", KEY, request));

        assertApiError(error, HttpStatus.SERVICE_UNAVAILABLE, "Could not verify the receiver, please try again");
    }

    @Test
    void blankIdempotencyKeyIsRefused() {
        Throwable error = catchThrowable(() -> service.initiate(USER_ID, "Demo User", "  ", request));

        assertApiError(error, HttpStatus.BAD_REQUEST, "Idempotency-Key must be 1 to 100 characters");
        verifyNoInteractions(txns, receivers, events);
    }

    // the transaction template is a mock, so we tell it to simply run the code it is given
    @SuppressWarnings("unchecked")
    private void runsTheCallbackInsideTheTransaction() {
        when(tx.execute(any())).thenAnswer(call ->
                ((TransactionCallback<Object>) call.getArgument(0)).doInTransaction(null));
    }
}