package com.yui.finance.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionResponse {

    private Long id;
    private String transactionNumber;
    private String transactionType;
    private Long sourceAccountId;
    private Long targetAccountId;
    private BigDecimal amount;
    private String status;
    private String description;
    private LocalDateTime createdAt;

    public TransactionResponse(Long id, String transactionNumber,
                               String transactionType, Long sourceAccountId,
                               Long targetAccountId, BigDecimal amount,
                               String status, String description,
                               LocalDateTime createdAt) {
        this.id = id;
        this.transactionNumber = transactionNumber;
        this.transactionType = transactionType;
        this.sourceAccountId = sourceAccountId;
        this.targetAccountId = targetAccountId;
        this.amount = amount;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getTransactionNumber() {
        return transactionNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public Long getSourceAccountId() {
        return sourceAccountId;
    }

    public Long getTargetAccountId() {
        return targetAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
