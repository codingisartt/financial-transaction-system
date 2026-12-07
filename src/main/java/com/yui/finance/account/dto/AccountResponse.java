package com.yui.finance.account.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        Long customerId,
        String accountNumber,
        BigDecimal balance,
        String currency,
        String status,
        LocalDateTime createdAt
) {}
