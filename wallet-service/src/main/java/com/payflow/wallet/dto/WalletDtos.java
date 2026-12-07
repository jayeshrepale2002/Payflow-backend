package com.payflow.wallet.dto;

import com.payflow.wallet.entity.Wallet;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class WalletDtos {

    private WalletDtos() { }

    public record AddMoneyRequest(
            @NotNull(message = "Amount is required")
            @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
            @DecimalMax(value = "100000", message = "Maximum 100000 per top-up")
            @Digits(integer = 6, fraction = 2, message = "Amount can have at most 2 decimal places")
            BigDecimal amount) { }

    public record WalletResponse(BigDecimal balance, String currency) {
        public static WalletResponse from(Wallet wallet) {
            return new WalletResponse(wallet.getBalance(), wallet.getCurrency());
        }
    }

    public record TransferRequest(
            @NotNull(message = "fromUserId is required") Long fromUserId,
            @NotNull(message = "toUserId is required") Long toUserId,
            @NotNull(message = "Amount is required")
            @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
            @Digits(integer = 15, fraction = 2, message = "Amount can have at most 2 decimal places")
            BigDecimal amount,
            @NotBlank(message = "Reference is required")
            @Size(max = 64, message = "Reference is too long") String reference) { }
}