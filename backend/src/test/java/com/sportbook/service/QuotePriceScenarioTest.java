package com.sportbook.service;

import com.sportbook.repository.PriceRuleEntity;
import com.sportbook.repository.PriceRuleMapper;
import com.sportbook.repository.PriceRuleRepository;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class QuotePriceScenarioTest {
    private final PriceRuleRepository repository = mock(PriceRuleRepository.class);
    private final QuoteService quotes = new QuoteServiceImpl(repository, new PriceRuleMapper());
    private final LocalDate monday = LocalDate.of(2026, 12, 21);

    @Test
    void rejectsTimeBeforeThePriceStarts() {
        assertThrows(IllegalArgumentException.class, () -> quotes.calculateQuote(1,
                monday.atTime(7, 0), monday.atTime(9, 0)));
    }

    @Test
    void calculatesNinetyMinutesAtTwentyEurosPerHour() {
        PriceRuleEntity rule = new PriceRuleEntity();
        rule.setPricePerHour(new BigDecimal("20.00"));
        rule.setCurrency("EUR");
        when(repository.findApplicableRules(1, DayOfWeek.MONDAY, monday,
                LocalTime.of(10, 0), LocalTime.of(11, 30))).thenReturn(List.of(rule));

        var quote = quotes.calculateQuote(1, LocalDateTime.of(monday, LocalTime.of(10, 0)),
                LocalDateTime.of(monday, LocalTime.of(11, 30)));
        assertEquals(new BigDecimal("30.00"), quote.getAmount());
        assertEquals("EUR", quote.getCurrency());
    }
}
