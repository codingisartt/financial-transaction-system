package com.yui.finance.account.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class AccountRequest {

    @NotNull
    private Long customerId;

    @Pattern(regexp = "[A-Z]{3}", message = "Currency must be a 3-letter uppercase code")
    private String currency = "TRY";

    public AccountRequest() {
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
