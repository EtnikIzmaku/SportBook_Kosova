package com.sportbook.business.payment.service;

import com.sportbook.business.payment.model.PriceRule;
import com.sportbook.data.facility.repository.CourtRepository;
import com.sportbook.data.payment.entity.PriceRuleEntity;
import com.sportbook.data.payment.mapper.PriceRuleMapper;
import com.sportbook.data.payment.repository.PriceRuleRepository;
import com.sportbook.common.security.User;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PricingServiceImpl implements PricingService {

    private final PriceRuleRepository priceRuleRepository;
    private final PriceRuleMapper priceRuleMapper;
    private final CourtRepository courtRepository;

    public PricingServiceImpl(PriceRuleRepository priceRuleRepository,
                              PriceRuleMapper priceRuleMapper,
                              CourtRepository courtRepository) {
        this.priceRuleRepository = priceRuleRepository;
        this.priceRuleMapper = priceRuleMapper;
        this.courtRepository = courtRepository;
    }

    @Override
    @Transactional
    public PriceRule createPriceRule(User actor, PriceRule rule) {
        requireOwner(actor);
        validateRule(rule);
        requireCourt(rule.getCourtID());
        rule.setPRuleID(0);
        if (rule.isActive()) {
            requireNoOverlap(rule, null);
        }
        return priceRuleMapper.toDomain(priceRuleRepository.save(priceRuleMapper.toEntity(rule)));
    }

    @Override
    @Transactional
    public PriceRule updatePriceRule(User actor, int ruleID, PriceRule changes) {
        requireOwner(actor);
        if (changes == null) throw new IllegalArgumentException("Price rule changes are required");
        PriceRuleEntity entity = findEntity(ruleID);
        PriceRule current = priceRuleMapper.toDomain(entity);
        changes.setPRuleID(ruleID);
        // A rule cannot be moved to a different court by updating it.
        changes.setCourtID(current.getCourtID());
        validateRule(changes);
        if (changes.isActive()) requireNoOverlap(changes, ruleID);
        PriceRuleEntity updated = priceRuleMapper.toEntity(changes);
        return priceRuleMapper.toDomain(priceRuleRepository.save(updated));
    }

    @Override
    @Transactional
    public PriceRule activatePriceRule(User actor, int ruleID) {
        requireOwner(actor);
        PriceRuleEntity entity = findEntity(ruleID);
        PriceRule rule = priceRuleMapper.toDomain(entity);
        validateRule(rule);
        requireNoOverlap(rule, ruleID);
        entity.setActive(true);
        return priceRuleMapper.toDomain(priceRuleRepository.save(entity));
    }

    @Override
    @Transactional
    public PriceRule deactivatePriceRule(User actor, int ruleID) {
        requireOwner(actor);
        PriceRuleEntity entity = findEntity(ruleID);
        entity.setActive(false);
        return priceRuleMapper.toDomain(priceRuleRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public PriceRule getPriceRule(int ruleID) {
        return priceRuleMapper.toDomain(findEntity(ruleID));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PriceRule> getPriceRulesForCourt(int courtID) {
        if (courtID <= 0) throw new IllegalArgumentException("courtID must be positive");
        return priceRuleRepository.findByCourtIDAndIsActiveTrueOrderByPricePerHourAsc(courtID)
                .stream().map(priceRuleMapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCurrentPrice(int courtID) {
        if (courtID <= 0) throw new IllegalArgumentException("courtID must be positive");
        LocalDate today = LocalDate.now();
        DayOfWeek day = today.getDayOfWeek();
        LocalTime now = LocalTime.now();
        return priceRuleRepository.findApplicableRules(courtID, day, today, now, now.plusNanos(1))
                .stream().findFirst().map(PriceRuleEntity::getPricePerHour)
                .orElseThrow(() -> new IllegalArgumentException("No active price for court " + courtID));
    }

    private PriceRuleEntity findEntity(int ruleID) {
        if (ruleID <= 0) throw new IllegalArgumentException("ruleID must be positive");
        return priceRuleRepository.findById(ruleID)
                .orElseThrow(() -> new IllegalArgumentException("Price rule not found: " + ruleID));
    }

    private void requireCourt(int courtID) {
        if (courtID <= 0 || courtRepository.findById(courtID).isEmpty()) {
            throw new IllegalArgumentException("Court not found: " + courtID);
        }
    }

    private void requireOwner(User actor) {
        if (actor == null || !actor.hasRole(User.OWNER) && !actor.hasRole(User.ADMIN)) {
            throw new SecurityException("Only a court owner or admin can manage price rules");
        }
    }

    private void requireNoOverlap(PriceRule rule, Integer excludedRuleID) {
        boolean overlap = priceRuleRepository.existsActiveOverlap(rule.getCourtID(), rule.getDayOfWeek(),
                rule.getValidFrom(), rule.getValidTo(), rule.getStartTime(), rule.getEndTime(), excludedRuleID);
        if (overlap) throw new IllegalArgumentException("Active price rules cannot overlap");
    }

    private void validateRule(PriceRule rule) {
        if (rule == null) throw new IllegalArgumentException("Price rule is required");
        if (rule.getCourtID() <= 0) throw new IllegalArgumentException("courtID must be positive");
        if (rule.getName() == null || rule.getName().isBlank()) throw new IllegalArgumentException("Rule name is required");
        if (rule.getDayOfWeek() == null) throw new IllegalArgumentException("dayOfWeek is required");
        if (rule.getStartTime() == null || rule.getEndTime() == null || !rule.getEndTime().isAfter(rule.getStartTime()))
            throw new IllegalArgumentException("Rule end time must be after start time");
        if (rule.getPricePerHour() == null || rule.getPricePerHour().signum() <= 0)
            throw new IllegalArgumentException("pricePerHour must be positive");
        if (rule.getCurrency() == null || !rule.getCurrency().matches("[A-Z]{3}"))
            throw new IllegalArgumentException("currency must be a 3-letter uppercase code");
        if (rule.getValidFrom() == null || rule.getValidTo() == null || rule.getValidTo().isBefore(rule.getValidFrom()))
            throw new IllegalArgumentException("Rule validTo must not be before validFrom");
    }
}
