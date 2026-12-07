package com.payflow.wallet.service;

import com.payflow.wallet.entity.EntryType;
import com.payflow.wallet.entity.LedgerEntry;
import com.payflow.wallet.entity.Wallet;
import com.payflow.wallet.repository.LedgerEntryRepository;
import com.payflow.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {

    private final WalletRepository wallets;
    private final LedgerEntryRepository ledger;

    public WalletService(WalletRepository wallets, LedgerEntryRepository ledger) {
        this.wallets = wallets;
        this.ledger = ledger;
    }

    @Transactional
    public Wallet getWallet(Long userId) {
        wallets.createIfAbsent(userId);
        return wallets.findByUserId(userId).orElseThrow();
    }

    @Transactional
    public Wallet addMoney(Long userId, BigDecimal amount) {
        wallets.createIfAbsent(userId);
        Wallet wallet = wallets.findByUserIdForUpdate(userId).orElseThrow();

        wallet.credit(amount);
        ledger.save(new LedgerEntry(wallet.getId(), EntryType.CREDIT, amount,
                wallet.getBalance(), "Wallet top-up"));

        return wallet;
    }

    @Transactional
    public void transfer(Long fromUserId, Long toUserId, BigDecimal amount, String reference) {
        if (fromUserId.equals(toUserId)) {
            throw new IllegalArgumentException("Cannot transfer to the same wallet");
        }

        // already done before? then do nothing, so calling twice is safe
        if (ledger.existsByReferenceAndType(reference, EntryType.DEBIT)) {
            return;
        }

        wallets.createIfAbsent(fromUserId);
        wallets.createIfAbsent(toUserId);

        // lock the wallet with the smaller user id first, so two transfers can never block each other forever
        Wallet first = wallets.findByUserIdForUpdate(Math.min(fromUserId, toUserId)).orElseThrow();
        Wallet second = wallets.findByUserIdForUpdate(Math.max(fromUserId, toUserId)).orElseThrow();
        Wallet from = first.getUserId().equals(fromUserId) ? first : second;
        Wallet to = (from == first) ? second : first;

        from.debit(amount);
        to.credit(amount);

        ledger.save(new LedgerEntry(from.getId(), EntryType.DEBIT, amount, from.getBalance(),
                "Sent to user " + toUserId, reference));
        ledger.save(new LedgerEntry(to.getId(), EntryType.CREDIT, amount, to.getBalance(),
                "Received from user " + fromUserId, reference));
    }
}