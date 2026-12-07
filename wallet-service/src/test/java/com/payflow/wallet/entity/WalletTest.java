package com.payflow.wallet.entity;

import com.payflow.wallet.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.BeanUtils;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WalletTest {

    private Wallet walletWith(String balance) {
        // the constructor is protected on purpose, so a test builds one this way
        Wallet wallet = BeanUtils.instantiateClass(Wallet.class);
        ReflectionTestUtils.setField(wallet, "balance", new BigDecimal(balance));
        return wallet;
    }

    @Test
    void creditAddsToTheBalance() {
        Wallet wallet = walletWith("100.00");

        wallet.credit(new BigDecimal("50.25"));

        assertThat(wallet.getBalance()).isEqualByComparingTo("150.25");
    }

    @Test
    void debitSubtractsFromTheBalance() {
        Wallet wallet = walletWith("100.00");

        wallet.debit(new BigDecimal("40.00"));

        assertThat(wallet.getBalance()).isEqualByComparingTo("60.00");
    }

    @Test
    void youCanSpendTheWholeBalance() {
        Wallet wallet = walletWith("100.00");

        wallet.debit(new BigDecimal("100.00"));

        assertThat(wallet.getBalance()).isEqualByComparingTo("0.00");
    }

    @Test
    void balanceCanNeverGoBelowZero() {
        Wallet wallet = walletWith("100.00");

        assertThatThrownBy(() -> wallet.debit(new BigDecimal("100.01")))
                .isInstanceOf(InsufficientFundsException.class)
                .hasMessage("Insufficient balance");

        assertThat(wallet.getBalance()).isEqualByComparingTo("100.00");
    }

    @Test
    void zeroAndNegativeAmountsAreRefused() {
        Wallet wallet = walletWith("100.00");

        assertThatThrownBy(() -> wallet.credit(BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wallet.credit(new BigDecimal("-5"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wallet.debit(BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wallet.debit(new BigDecimal("-5"))).isInstanceOf(IllegalArgumentException.class);

        assertThat(wallet.getBalance()).isEqualByComparingTo("100.00");
    }
}