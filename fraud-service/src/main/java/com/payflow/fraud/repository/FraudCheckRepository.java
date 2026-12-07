package com.payflow.fraud.repository;

import com.payflow.fraud.entity.Decision;
import com.payflow.fraud.entity.FraudCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface FraudCheckRepository extends JpaRepository<FraudCheck, UUID> {

    long countByFromUserIdAndTxnCreatedAtBetween(Long fromUserId, Instant from, Instant to);

    List<FraudCheck> findTop200ByDecisionOrderByCheckedAtDesc(Decision decision);
}