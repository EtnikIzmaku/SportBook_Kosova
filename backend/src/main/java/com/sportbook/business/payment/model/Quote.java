package com.sportbook.business.payment.model;

import java.math.BigDecimal;

public class Quote {

    private final PriceRule priceRule;
    private final BigDecimal amount;
    private final String currency;
    private final BigDecimal durationHours;

    public Quote(PriceRule priceRule, BigDecimal amount, String currency, BigDecimal durationHours) {
        this.priceRule = priceRule;
        this.amount = amount;
        this.currency = currency;
        this.durationHours = durationHours;
    }

    public PriceRule getPriceRule() {
        return priceRule;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getDurationHours() {
        return durationHours;
    }
}
