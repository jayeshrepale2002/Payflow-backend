package com.payflow.wallet.job;

import com.payflow.wallet.service.ReconciliationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReconciliationJob {

    private final ReconciliationService service;

    public ReconciliationJob(ReconciliationService service) {
        this.service = service;
    }

    @Scheduled(cron = "${app.reconciliation.cron:0 0 2 * * *}")
    public void run() {
        service.reconcile();
    }
}