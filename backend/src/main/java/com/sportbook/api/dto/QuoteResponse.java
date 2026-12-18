package com.sportbook.api.dto;

import com.sportbook.domain.Quote;
import java.math.BigDecimal;

public record QuoteResponse(int pRuleID, BigDecimal amount, String currency, BigDecimal durationHours) {

    public static QuoteResponse from(Quote quote) {
        return new QuoteResponse(quote.getPriceRule().getPRuleID(), quote.getAmount(),
                quote.getCurrency(), quote.getDurationHours());
    }
}
