package com.yui.finance.reporting.dto;

import java.math.BigDecimal;

public class TransactionReportResponse {

    private BigDecimal totalDeposits;
    private BigDecimal totalWithdrawals;
    private BigDecimal totalTransfers;
    private BigDecimal totalInflow;
    private BigDecimal totalOutflow;
    private long successfulTransactions;
    private long failedTransactions;

    public TransactionReportResponse(
            BigDecimal totalDeposits,
            BigDecimal totalWithdrawals,
            BigDecimal totalTransfers,
            BigDecimal totalInflow,
            BigDecimal totalOutflow,
            long successfulTransactions,
            long failedTransactions) {

        this.totalDeposits = totalDeposits;
        this.totalWithdrawals = totalWithdrawals;
        this.totalTransfers = totalTransfers;
        this.totalInflow = totalInflow;
        this.totalOutflow = totalOutflow;
        this.successfulTransactions = successfulTransactions;
        this.failedTransactions = failedTransactions;
    }

    public BigDecimal getTotalDeposits() {
        return totalDeposits;
    }

    public BigDecimal getTotalWithdrawals() {
        return totalWithdrawals;
    }

    public BigDecimal getTotalTransfers() {
        return totalTransfers;
    }

    public BigDecimal getTotalInflow() {
        return totalInflow;
    }

    public BigDecimal getTotalOutflow() {
        return totalOutflow;
    }

    public long getSuccessfulTransactions() {
        return successfulTransactions;
    }

    public long getFailedTransactions() {
        return failedTransactions;
    }
}
