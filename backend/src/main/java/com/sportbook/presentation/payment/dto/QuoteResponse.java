package com.sportbook.presentation.payment.dto;

import com.sportbook.business.payment.model.Quote;
import java.math.BigDecimal;

public record QuoteResponse(int pRuleID, BigDecimal amount, String currency, BigDecimal durationHours) {

    public static QuoteResponse from(Quote quote) {
        return new QuoteResponse(quote.getPriceRule().getPRuleID(), quote.getAmount(),
                quote.getCurrency(), quote.getDurationHours());
    }
}
