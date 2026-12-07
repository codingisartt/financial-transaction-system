package com.yui.finance.reporting.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountMovementResponse(
        Long accountId,
        String transactionNumber,
        String transactionType,
        BigDecimal amount,
        String entryType,
        LocalDateTime createdAt
) {}