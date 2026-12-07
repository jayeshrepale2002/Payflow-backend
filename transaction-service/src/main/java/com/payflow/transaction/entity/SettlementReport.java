package com.payflow.transaction.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "settlement_reports")
public class SettlementReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_date", nullable = false, unique = true, updatable = false)
    private LocalDate reportDate;

    @Column(name = "total_count", nullable = false)
    private long totalCount;

    @Column(name = "success_count", nullable = false)
    private long successCount;

    @Column(name = "failed_count", nullable = false)
    private long failedCount;

    @Column(name = "in_progress_count", nullable = false)
    private long inProgressCount;

    @Column(name = "success_volume", nullable = false, precision = 19, scale = 2)
    private BigDecimal successVolume;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    protected SettlementReport() {
        // required by JPA
    }

    public SettlementReport(LocalDate reportDate, long totalCount, long successCount,
                            long failedCount, long inProgressCount, BigDecimal successVolume) {
        this.reportDate = reportDate;
        update(totalCount, successCount, failedCount, inProgressCount, successVolume);
    }

    public void update(long totalCount, long successCount, long failedCount,
                       long inProgressCount, BigDecimal successVolume) {
        this.totalCount = totalCount;
        this.successCount = successCount;
        this.failedCount = failedCount;
        this.inProgressCount = inProgressCount;
        this.successVolume = successVolume;
        this.generatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public LocalDate getReportDate() { return reportDate; }
    public long getTotalCount() { return totalCount; }
    public long getSuccessCount() { return successCount; }
    public long getFailedCount() { return failedCount; }
    public long getInProgressCount() { return inProgressCount; }
    public BigDecimal getSuccessVolume() { return successVolume; }
    public Instant getGeneratedAt() { return generatedAt; }
}