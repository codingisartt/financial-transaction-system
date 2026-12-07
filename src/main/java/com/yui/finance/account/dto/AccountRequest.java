package com.yui.finance.account.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AccountRequest(

        @NotNull
        Long customerId,

        @Pattern(regexp = "[A-Z]{3}", message = "Currency must be a 3-letter uppercase code")
        String currency

) {
    public AccountRequest {
        if (currency == null) {
            currency = "TRY";
        }
    }
}