package com.payflow.wallet.repository;

import com.payflow.wallet.entity.Wallet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Wallet w where w.userId = :userId")
    Optional<Wallet> findByUserIdForUpdate(@Param("userId") Long userId);

    @Modifying
    @Query(value = "INSERT INTO wallets (user_id) VALUES (:userId) ON CONFLICT (user_id) DO NOTHING",
           nativeQuery = true)
    void createIfAbsent(@Param("userId") Long userId);

    @Query(value = """
            select w.user_id as "userId",
                   w.balance as "balance",
                   coalesce(sum(case when l.type = 'CREDIT' then l.amount else -l.amount end), 0) as "ledgerTotal"
            from wallets w
            left join ledger_entries l on l.wallet_id = w.id
            group by w.user_id, w.balance
            order by w.user_id
            """, nativeQuery = true)
    List<WalletTotals> walletTotals();
}