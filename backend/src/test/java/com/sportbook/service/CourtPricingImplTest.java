package com.sportbook.service;

import com.sportbook.repository.PriceRuleEntity;
import com.sportbook.repository.PriceRuleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CourtPricingImplTest {

    private final PriceRuleRepository repository = mock(PriceRuleRepository.class);
    private final CourtPricing pricing = new CourtPricingImpl(repository);

    @Test
    void returnsLowestPriceFromUnexpiredActiveRules() {
        PriceRuleEntity expired = rule("10.00", LocalDate.now().minusDays(1));
        PriceRuleEntity valid = rule("20.00", LocalDate.now());
        PriceRuleEntity higher = rule("30.00", LocalDate.now().plusDays(1));
        when(repository.findByCourtIDAndIsActiveTrueOrderByPricePerHourAsc(1))
                .thenReturn(List.of(expired, valid, higher));

        assertEquals(new BigDecimal("20.00"), pricing.getStartingPrice(1));
    }

    @Test
    void returnsNullWithoutAnUnexpiredRule() {
        when(repository.findByCourtIDAndIsActiveTrueOrderByPricePerHourAsc(2))
                .thenReturn(List.of(rule("20.00", LocalDate.now().minusDays(1))));

        assertNull(pricing.getStartingPrice(2));
        assertNull(pricing.getStartingPrice(0));
    }

    private PriceRuleEntity rule(String price, LocalDate validTo) {
        PriceRuleEntity rule = new PriceRuleEntity();
        rule.setPricePerHour(new BigDecimal(price));
        rule.setValidTo(validTo);
        return rule;
    }
}
