package com.payflow.transaction.job;

import com.payflow.transaction.service.SettlementService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class SettlementJob {

    private final SettlementService service;
    private final int daysBack;

    public SettlementJob(SettlementService service, @Value("${app.settlement.days-back:1}") int daysBack) {
        this.service = service;
        this.daysBack = daysBack;
    }

    @Scheduled(cron = "${app.settlement.cron:0 5 0 * * *}")
    public void run() {
        service.settle(LocalDate.now(SettlementService.ZONE).minusDays(daysBack));
    }
}