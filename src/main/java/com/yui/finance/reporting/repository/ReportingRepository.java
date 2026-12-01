package com.yui.finance.reporting.repository;

import com.yui.finance.reporting.dto.AccountMovementResponse;
import com.yui.finance.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ReportingRepository extends JpaRepository<Transaction, Long> {

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.transactionType = 'DEPOSIT'
        AND t.status = 'SUCCESS'
        AND t.createdAt >= :fromDate
        AND t.createdAt <= :toDate
        """)
    BigDecimal getTotalDeposits(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.transactionType = 'WITHDRAWAL'
        AND t.status = 'SUCCESS'
        AND t.createdAt >= :fromDate
        AND t.createdAt <= :toDate
        """)
    BigDecimal getTotalWithdrawals(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.transactionType = 'TRANSFER'
        AND t.status = 'SUCCESS'
        AND t.createdAt >= :fromDate
        AND t.createdAt <= :toDate
        """)
    BigDecimal getTotalTransfers(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    long countByStatus(String status);

    @Query("""
        SELECT new com.yui.finance.reporting.dto.AccountMovementResponse(
            a.id,
            t.transactionNumber,
            t.transactionType,
            le.amount,
            le.entryType,
            le.createdAt
        )
        FROM LedgerEntry le
        JOIN le.account a
        JOIN le.transaction t
        WHERE a.id = :accountId
        AND le.createdAt >= :fromDate
        AND le.createdAt <= :toDate
        ORDER BY le.createdAt DESC
        """)
    List<AccountMovementResponse> getAccountMovements(
            @Param("accountId") Long accountId,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    @Query("""
    SELECT COUNT(t)
    FROM Transaction t
    WHERE t.status = :status
    AND t.createdAt >= :fromDate
    AND t.createdAt <= :toDate
    """)
    long countTransactionsByStatus(
            @Param("status") String status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );


    @Query("""
    SELECT COALESCE(SUM(le.amount), 0)
    FROM LedgerEntry le
    JOIN le.transaction t
    WHERE le.entryType = 'CREDIT'
    AND t.status = 'SUCCESS'
    AND le.createdAt >= :fromDate
    AND le.createdAt <= :toDate
    """)
    BigDecimal getTotalInflow(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    @Query("""
    SELECT COALESCE(ABS(SUM(le.amount)), 0)
    FROM LedgerEntry le
    JOIN le.transaction t
    WHERE le.entryType = 'DEBIT'
    AND t.status = 'SUCCESS'
    AND le.createdAt >= :fromDate
    AND le.createdAt <= :toDate
    """)
    BigDecimal getTotalOutflow(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );


    @Query(value = """
    SELECT
        CASE
            WHEN :period = 'DAILY'
                THEN TO_CHAR(created_at, 'YYYY-MM-DD')
            WHEN :period = 'WEEKLY'
                THEN TO_CHAR(DATE_TRUNC('week', created_at), 'YYYY-MM-DD')
            WHEN :period = 'MONTHLY'
                THEN TO_CHAR(created_at, 'YYYY-MM')
        END AS period,
        COALESCE(SUM(CASE WHEN transaction_type = 'DEPOSIT'
            AND status = 'SUCCESS' THEN amount ELSE 0 END), 0) AS deposits,
        COALESCE(SUM(CASE WHEN transaction_type = 'WITHDRAWAL'
            AND status = 'SUCCESS' THEN amount ELSE 0 END), 0) AS withdrawals,
        COALESCE(SUM(CASE WHEN transaction_type = 'TRANSFER'
            AND status = 'SUCCESS' THEN amount ELSE 0 END), 0) AS transfers,
        COUNT(*) AS transaction_count
    FROM transactions
    WHERE created_at >= :fromDate
      AND created_at <= :toDate
    GROUP BY 1
    ORDER BY 1
    """, nativeQuery = true)
    List<Map<String, Object>> getPeriodReport(
            @Param("period") String period,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

}
