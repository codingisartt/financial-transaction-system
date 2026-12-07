package com.yui.finance.reporting.dto;

import java.math.BigDecimal;

public record TransactionReportResponse(
        BigDecimal totalDeposits,
        BigDecimal totalWithdrawals,
        BigDecimal totalTransfers,
        BigDecimal totalInflow,
        BigDecimal totalOutflow,
        long successfulTransactions,
        long failedTransactions
) {}