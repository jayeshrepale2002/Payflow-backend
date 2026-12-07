package com.payflow.transaction.dto;

import com.payflow.transaction.entity.Transaction;
import com.payflow.transaction.entity.TxnStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public final class TransactionDtos {

    private TransactionDtos() { }

    public record SendMoneyRequest(
            @NotBlank(message = "Receiver email is required")
            @Email(message = "Receiver email is not valid") String receiverEmail,
            @NotNull(message = "Amount is required")
            @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
            @Digits(integer = 7, fraction = 2, message = "Amount can have at most 2 decimal places")
            BigDecimal amount) { }

    public record TransactionResponse(
            String id,
            Long fromUserId,
            Long toUserId,
            String fromName,
            String toName,
            BigDecimal amount,
            TxnStatus status,
            String failureReason,
            Instant createdAt) {

        public static TransactionResponse from(Transaction t) {
            return new TransactionResponse(t.getId().toString(), t.getFromUserId(), t.getToUserId(),
                    t.getFromName(), t.getToName(), t.getAmount(), t.getStatus(),
                    t.getFailureReason(), t.getCreatedAt());
        }
    }
}