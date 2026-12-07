package com.payflow.transaction.repository;

import com.payflow.transaction.entity.SettlementReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface SettlementReportRepository extends JpaRepository<SettlementReport, Long> {

    Optional<SettlementReport> findByReportDate(LocalDate reportDate);
}