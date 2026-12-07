package com.yui.finance.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String transactionNumber,
        String transactionType,
        Long sourceAccountId,
        Long targetAccountId,
        BigDecimal amount,
        String status,
        String description,
        LocalDateTime createdAt
) {}
