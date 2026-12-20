package com.sportbook.service;

import com.sportbook.repository.PriceRuleEntity;
import com.sportbook.repository.PriceRuleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourtPricingImpl implements CourtPricing {

    private final PriceRuleRepository priceRuleRepository;

    public CourtPricingImpl(PriceRuleRepository priceRuleRepository) {
        this.priceRuleRepository = priceRuleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getStartingPrice(int courtID) {
        if (courtID <= 0) return null;
        LocalDate today = LocalDate.now();
        return priceRuleRepository.findByCourtIDAndIsActiveTrueOrderByPricePerHourAsc(courtID).stream()
                .filter(rule -> !rule.getValidTo().isBefore(today))
                .findFirst()
                .map(PriceRuleEntity::getPricePerHour)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCurrentPrice(int courtID) {
        if (courtID <= 0) return null;
        LocalDateTime now = LocalDateTime.now();
        LocalTime currentTime = now.toLocalTime();
        LocalTime requestedEnd = currentTime.equals(LocalTime.MAX) ? currentTime : currentTime.plusNanos(1);
        return priceRuleRepository.findApplicableRules(courtID, now.getDayOfWeek(), now.toLocalDate(),
                        currentTime, requestedEnd)
                .stream()
                .findFirst()
                .map(PriceRuleEntity::getPricePerHour)
                .orElse(null);
    }
}
