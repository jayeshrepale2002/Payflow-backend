package com.payflow.wallet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "reconciliation_runs")
public class ReconciliationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ran_at", nullable = false, updatable = false)
    private Instant ranAt;

    @Column(name = "wallets_checked", nullable = false, updatable = false)
    private int walletsChecked;

    @Column(nullable = false, updatable = false)
    private int mismatches;

    @Column(length = 2000, updatable = false)
    private String details;

    protected ReconciliationRun() {
        // required by JPA
    }

    public ReconciliationRun(Instant ranAt, int walletsChecked, int mismatches, String details) {
        this.ranAt = ranAt;
        this.walletsChecked = walletsChecked;
        this.mismatches = mismatches;
        this.details = details;
    }

    public Long getId() { return id; }
    public Instant getRanAt() { return ranAt; }
    public int getWalletsChecked() { return walletsChecked; }
    public int getMismatches() { return mismatches; }
    public String getDetails() { return details; }
}