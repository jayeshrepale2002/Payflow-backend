package com.payflow.transaction.service;

import com.payflow.transaction.entity.SettlementReport;
import com.payflow.transaction.entity.TxnStatus;
import com.payflow.transaction.repository.SettlementReportRepository;
import com.payflow.transaction.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class SettlementService {

    public static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private static final Logger log = LoggerFactory.getLogger(SettlementService.class);

    private final TransactionRepository txns;
    private final SettlementReportRepository reports;

    public SettlementService(TransactionRepository txns, SettlementReportRepository reports) {
        this.txns = txns;
        this.reports = reports;
    }

    @Transactional
    public SettlementReport settle(LocalDate date) {
        Instant from = date.atStartOfDay(ZONE).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(ZONE).toInstant();

        long total = txns.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(from, to);
        long success = txns.countByStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(TxnStatus.SUCCESS, from, to);
        long failed = txns.countByStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(TxnStatus.FAILED, from, to);
        long inProgress = total - success - failed;

        BigDecimal volume = txns.sumAmount(TxnStatus.SUCCESS, from, to);
        if (volume == null) {
            volume = BigDecimal.ZERO;
        }

        // one report per day: refresh it if it already exists
        BigDecimal finalVolume = volume;
        SettlementReport report = reports.findByReportDate(date)
                .map(existing -> {
                    existing.update(total, success, failed, inProgress, finalVolume);
                    return existing;
                })
                .orElseGet(() -> new SettlementReport(date, total, success, failed, inProgress, finalVolume));
        reports.save(report);

        log.info("Settlement for {}: {} payments, {} successful, {} failed, {} still in progress, INR {} moved",
                date, total, success, failed, inProgress, volume.setScale(2));
        return report;
    }
}