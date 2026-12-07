package com.payflow.wallet.repository;

import com.payflow.wallet.entity.EntryType;
import com.payflow.wallet.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

    boolean existsByReferenceAndType(String reference, EntryType type);
}