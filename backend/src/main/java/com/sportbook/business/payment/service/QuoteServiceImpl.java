package com.sportbook.business.payment.service;

import com.sportbook.business.payment.model.PriceRule;
import com.sportbook.business.payment.model.Quote;
import com.sportbook.data.payment.entity.PriceRuleEntity;
import com.sportbook.data.payment.mapper.PriceRuleMapper;
import com.sportbook.data.payment.repository.PriceRuleRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuoteServiceImpl implements QuoteService {

    private final PriceRuleRepository priceRuleRepository;
    private final PriceRuleMapper priceRuleMapper;

    public QuoteServiceImpl(PriceRuleRepository priceRuleRepository, PriceRuleMapper priceRuleMapper) {
        this.priceRuleRepository = priceRuleRepository;
        this.priceRuleMapper = priceRuleMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Quote calculateQuote(int courtID, LocalDateTime start, LocalDateTime end) {
        if (courtID <= 0) throw new IllegalArgumentException("courtID must be positive");
        if (start == null || end == null || !end.isAfter(start))
            throw new IllegalArgumentException("Quote end must be after start");
        if (!start.toLocalDate().equals(end.minusNanos(1).toLocalDate()))
            throw new IllegalArgumentException("A quote cannot span multiple calendar days");
        List<PriceRuleEntity> applicable = priceRuleRepository.findApplicableRules(courtID,
                start.getDayOfWeek(), start.toLocalDate(), start.toLocalTime(), end.toLocalTime());
        if (applicable.isEmpty()) throw new IllegalArgumentException("No active price rule covers the requested time");
        if (applicable.size() > 1) throw new IllegalStateException("Multiple active price rules cover the requested time");
        PriceRule priceRule = priceRuleMapper.toDomain(applicable.getFirst());
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes <= 0 || Duration.between(start, end).minusMinutes(minutes).isZero() == false)
            throw new IllegalArgumentException("Booking duration must be a positive whole number of minutes");
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
        BigDecimal amount = priceRule.getPricePerHour().multiply(hours).setScale(2, RoundingMode.HALF_UP);
        return new Quote(priceRule, amount, priceRule.getCurrency(), hours);
    }
}
