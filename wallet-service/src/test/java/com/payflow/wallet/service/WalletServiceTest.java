package com.payflow.wallet.service;

import com.payflow.wallet.entity.EntryType;
import com.payflow.wallet.entity.LedgerEntry;
import com.payflow.wallet.entity.Wallet;
import com.payflow.wallet.exception.InsufficientFundsException;
import com.payflow.wallet.repository.LedgerEntryRepository;
import com.payflow.wallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock WalletRepository wallets;
    @Mock LedgerEntryRepository ledger;

    @InjectMocks WalletService service;

    private Wallet wallet(long id, long userId, String balance) {
        Wallet wallet = BeanUtils.instantiateClass(Wallet.class);
        ReflectionTestUtils.setField(wallet, "id", id);
        ReflectionTestUtils.setField(wallet, "userId", userId);
        ReflectionTestUtils.setField(wallet, "balance", new BigDecimal(balance));
        return wallet;
    }

    @Test
    void transferMovesTheMoneyAndWritesTwoLedgerLines() {
        Wallet from = wallet(10L, 1L, "500.00");
        Wallet to = wallet(20L, 2L, "0.00");
        when(wallets.findByUserIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(wallets.findByUserIdForUpdate(2L)).thenReturn(Optional.of(to));

        service.transfer(1L, 2L, new BigDecimal("200.00"), "ref-1");

        assertThat(from.getBalance()).isEqualByComparingTo("300.00");
        assertThat(to.getBalance()).isEqualByComparingTo("200.00");

        ArgumentCaptor<LedgerEntry> lines = ArgumentCaptor.forClass(LedgerEntry.class);
        verify(ledger, times(2)).save(lines.capture());
        assertThat(lines.getAllValues()).extracting(LedgerEntry::getType)
                .containsExactlyInAnyOrder(EntryType.DEBIT, EntryType.CREDIT);
        assertThat(lines.getAllValues()).extracting(LedgerEntry::getReference)
                .containsOnly("ref-1");
    }

    @Test
    void sameReferenceTwiceMovesNothingTheSecondTime() {
        when(ledger.existsByReferenceAndType("ref-1", EntryType.DEBIT)).thenReturn(true);

        service.transfer(1L, 2L, new BigDecimal("200.00"), "ref-1");

        verifyNoInteractions(wallets);
        verify(ledger, never()).save(any());
    }

    @Test
    void notEnoughMoneyChangesNothing() {
        Wallet from = wallet(10L, 1L, "100.00");
        Wallet to = wallet(20L, 2L, "0.00");
        when(wallets.findByUserIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(wallets.findByUserIdForUpdate(2L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> service.transfer(1L, 2L, new BigDecimal("200.00"), "ref-1"))
                .isInstanceOf(InsufficientFundsException.class);

        assertThat(from.getBalance()).isEqualByComparingTo("100.00");
        assertThat(to.getBalance()).isEqualByComparingTo("0.00");
        verify(ledger, never()).save(any());
    }

    @Test
    void youCannotTransferToTheSameWallet() {
        assertThatThrownBy(() -> service.transfer(1L, 1L, new BigDecimal("10.00"), "ref-1"))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(wallets, ledger);
    }

    @Test
    void walletsAreAlwaysLockedSmallestUserIdFirst() {
        // user 2 pays user 1, but the wallet of user 1 must still be locked first (prevents deadlocks)
        Wallet from = wallet(20L, 2L, "500.00");
        Wallet to = wallet(10L, 1L, "0.00");
        when(wallets.findByUserIdForUpdate(2L)).thenReturn(Optional.of(from));
        when(wallets.findByUserIdForUpdate(1L)).thenReturn(Optional.of(to));

        service.transfer(2L, 1L, new BigDecimal("50.00"), "ref-1");

        InOrder order = inOrder(wallets);
        order.verify(wallets).findByUserIdForUpdate(1L);
        order.verify(wallets).findByUserIdForUpdate(2L);
        assertThat(from.getBalance()).isEqualByComparingTo("450.00");
        assertThat(to.getBalance()).isEqualByComparingTo("50.00");
    }

    @Test
    void topUpAddsMoneyAndWritesALedgerLine() {
        Wallet wallet = wallet(10L, 1L, "100.00");
        when(wallets.findByUserIdForUpdate(1L)).thenReturn(Optional.of(wallet));

        service.addMoney(1L, new BigDecimal("50.00"));

        assertThat(wallet.getBalance()).isEqualByComparingTo("150.00");
        ArgumentCaptor<LedgerEntry> line = ArgumentCaptor.forClass(LedgerEntry.class);
        verify(ledger).save(line.capture());
        assertThat(line.getValue().getType()).isEqualTo(EntryType.CREDIT);
        assertThat(line.getValue().getBalanceAfter()).isEqualByComparingTo("150.00");
    }
}