package com.yui.finance.reporting.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountMovementResponse {

    private Long accountId;
    private String transactionNumber;
    private String transactionType;
    private BigDecimal amount;
    private String entryType;
    private LocalDateTime createdAt;

    public AccountMovementResponse(Long accountId, String transactionNumber,
                                   String transactionType, BigDecimal amount,
                                   String entryType, LocalDateTime createdAt) {
        this.accountId = accountId;
        this.transactionNumber = transactionNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.entryType = entryType;
        this.createdAt = createdAt;
    }

    public Long getAccountId() {
        return accountId;
    }

    public String getTransactionNumber() {
        return transactionNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getEntryType() {
        return entryType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
