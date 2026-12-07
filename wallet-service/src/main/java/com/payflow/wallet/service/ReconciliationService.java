package com.payflow.wallet.service;

import com.payflow.wallet.entity.ReconciliationRun;
import com.payflow.wallet.repository.ReconciliationRunRepository;
import com.payflow.wallet.repository.WalletRepository;
import com.payflow.wallet.repository.WalletTotals;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReconciliationService {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationService.class);

    private final WalletRepository wallets;
    private final ReconciliationRunRepository runs;

    public ReconciliationService(WalletRepository wallets, ReconciliationRunRepository runs) {
        this.wallets = wallets;
        this.runs = runs;
    }

    @Transactional
    public ReconciliationRun reconcile() {
        List<WalletTotals> totals = wallets.walletTotals();

        List<String> problems = new ArrayList<>();
        for (WalletTotals t : totals) {
            if (t.getBalance().compareTo(t.getLedgerTotal()) != 0) {
                problems.add("user " + t.getUserId() + ": balance " + t.getBalance()
                        + " but ledger says " + t.getLedgerTotal());
            }
        }

        String details = problems.isEmpty() ? null : shorten(String.join("; ", problems), 2000);
        ReconciliationRun run = runs.save(new ReconciliationRun(Instant.now(), totals.size(), problems.size(), details));

        if (problems.isEmpty()) {
            log.info("Reconciliation OK: checked {} wallets, every balance matches its ledger", totals.size());
        } else {
            log.error("Reconciliation MISMATCH in {} of {} wallets: {}", problems.size(), totals.size(), details);
        }
        return run;
    }

    private static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max);
    }
}