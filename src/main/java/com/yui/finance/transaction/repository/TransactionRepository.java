
package com.yui.finance.transaction.repository;

import com.yui.finance.transaction.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    @Query("""
        SELECT t FROM Transaction t
        WHERE (:accountId IS NULL
            OR t.sourceAccount.id = :accountId
            OR t.targetAccount.id = :accountId)
        AND (:type IS NULL OR t.transactionType = :type)
        AND (:status IS NULL OR t.status = :status)
        AND t.createdAt >= COALESCE(:fromDate, t.createdAt)
        AND t.createdAt <= COALESCE(:toDate, t.createdAt)
        """)
    Page<Transaction> findTransactions(
            @Param("accountId") Long accountId,
            @Param("type") String type,
            @Param("status") String status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );
}
