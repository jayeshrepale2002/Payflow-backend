package com.payflow.transaction.repository;

import com.payflow.transaction.entity.Transaction;
import com.payflow.transaction.entity.TxnStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByFromUserIdAndIdempotencyKey(Long fromUserId, String idempotencyKey);

    List<Transaction> findByFromUserIdOrToUserIdOrderByCreatedAtDesc(Long fromUserId, Long toUserId);

    List<Transaction> findTop200ByOrderByCreatedAtDesc();

    // used by the stuck payment recovery job
    List<Transaction> findByStatusAndCreatedAtBetween(TxnStatus status, Instant from, Instant to);

    long countByStatusInAndCreatedAtBefore(Collection<TxnStatus> statuses, Instant before);

    // used by the daily settlement job
    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(Instant from, Instant to);

    long countByStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(TxnStatus status, Instant from, Instant to);

    @Query("select sum(t.amount) from Transaction t "
            + "where t.status = :status and t.createdAt >= :from and t.createdAt < :to")
    BigDecimal sumAmount(@Param("status") TxnStatus status,
                         @Param("from") Instant from,
                         @Param("to") Instant to);
}