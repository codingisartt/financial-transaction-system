package com.yui.finance.reporting.dto;

import java.math.BigDecimal;

public record TransactionPeriodReportResponse(
        String period,
        BigDecimal totalDeposits,
        BigDecimal totalWithdrawals,
        BigDecimal totalTransfers,
        long transactionCount
) {}