package com.sportbook.presentation.payment.dto;

import com.sportbook.business.payment.model.PriceRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

public record PriceRuleRequest(
        @Positive int courtID,
        @NotBlank String name,
        @NotBlank String dayOfWeek,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @NotNull @Positive BigDecimal pricePerHour,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
        @NotNull LocalDate validFrom,
        @NotNull LocalDate validTo,
        boolean active) {

    public PriceRule toModel() {
        PriceRule rule = new PriceRule();
        rule.setCourtID(courtID);
        rule.setName(name.trim());
        try {
            rule.setDayOfWeek(DayOfWeek.valueOf(dayOfWeek.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("dayOfWeek must be a valid day name, for example MONDAY", exception);
        }
        rule.setStartTime(startTime);
        rule.setEndTime(endTime);
        rule.setPricePerHour(pricePerHour);
        rule.setCurrency(currency);
        rule.setValidFrom(validFrom);
        rule.setValidTo(validTo);
        rule.setActive(active);
        return rule;
    }
}
