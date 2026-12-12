package com.sportbook.presentation.payment.dto;

import com.sportbook.business.payment.model.PriceRule;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public record PriceRuleResponse(
        int pRuleID,
        int courtID,
        String name,
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        BigDecimal pricePerHour,
        String currency,
        LocalDate validFrom,
        LocalDate validTo,
        boolean active) {

    public static PriceRuleResponse from(PriceRule rule) {
        return new PriceRuleResponse(rule.getPRuleID(), rule.getCourtID(), rule.getName(),
                rule.getDayOfWeek(), rule.getStartTime(), rule.getEndTime(), rule.getPricePerHour(),
                rule.getCurrency(), rule.getValidFrom(), rule.getValidTo(), rule.isActive());
    }
}
