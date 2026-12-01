package com.yui.finance.reporting.dto;

import java.math.BigDecimal;

public class TransactionPeriodReportResponse {

    private String period;
    private BigDecimal totalDeposits;
    private BigDecimal totalWithdrawals;
    private BigDecimal totalTransfers;
    private long transactionCount;

    public TransactionPeriodReportResponse(
            String period,
            BigDecimal totalDeposits,
            BigDecimal totalWithdrawals,
            BigDecimal totalTransfers,
            long transactionCount) {
        this.period = period;
        this.totalDeposits = totalDeposits;
        this.totalWithdrawals = totalWithdrawals;
        this.totalTransfers = totalTransfers;
        this.transactionCount = transactionCount;
    }

    public String getPeriod() {
        return period;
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

    public long getTransactionCount() {
        return transactionCount;
    }
}
