package com.sportbook.service;

import com.sportbook.domain.PriceRule;
import com.sportbook.domain.Court;
import com.sportbook.service.CourtService;
import com.sportbook.repository.PriceRuleEntity;
import com.sportbook.repository.PriceRuleMapper;
import com.sportbook.repository.PriceRuleRepository;
import com.sportbook.common.security.User;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PricingServiceImpl implements PricingService {

    private final PriceRuleRepository priceRuleRepository;
    private final PriceRuleMapper priceRuleMapper;
    private final CourtService courtService;

    public PricingServiceImpl(PriceRuleRepository priceRuleRepository,
                              PriceRuleMapper priceRuleMapper,
                              CourtService courtService) {
        this.priceRuleRepository = priceRuleRepository;
        this.priceRuleMapper = priceRuleMapper;
        this.courtService = courtService;
    }

    @Override
    @Transactional
    public PriceRule createPriceRule(User actor, PriceRule rule) {
        validateRule(rule);
        requireCourtOwner(actor, rule.getCourtID());
        rule.setPRuleID(0);
        if (rule.isActive()) {
            requireNoOverlap(rule, null);
        }
        return priceRuleMapper.toDomain(priceRuleRepository.save(priceRuleMapper.toEntity(rule)));
    }

    @Override
    @Transactional
    public List<PriceRule> createWeeklyPriceRules(User actor, PriceRule rule) {
        List<PriceRule> created = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            rule.setDayOfWeek(day);
            created.add(createPriceRule(actor, rule));
        }
        return created;
    }

    @Override
    @Transactional
    public PriceRule updatePriceRule(User actor, int ruleID, PriceRule changes) {
        if (changes == null) throw new IllegalArgumentException("Price rule changes are required");
        PriceRuleEntity entity = findEntity(ruleID);
        PriceRule current = priceRuleMapper.toDomain(entity);
        requireCourtOwner(actor, current.getCourtID());
        changes.setPRuleID(ruleID);
        changes.setCourtID(current.getCourtID());
        validateRule(changes);
        if (changes.isActive()) requireNoOverlap(changes, ruleID);
        PriceRuleEntity updated = priceRuleMapper.toEntity(changes);
        return priceRuleMapper.toDomain(priceRuleRepository.save(updated));
    }

    @Override
    @Transactional
    public PriceRule activatePriceRule(User actor, int ruleID) {
        PriceRuleEntity entity = findEntity(ruleID);
        PriceRule rule = priceRuleMapper.toDomain(entity);
        requireCourtOwner(actor, rule.getCourtID());
        validateRule(rule);
        requireNoOverlap(rule, ruleID);
        entity.setActive(true);
        return priceRuleMapper.toDomain(priceRuleRepository.save(entity));
    }

    @Override
    @Transactional
    public PriceRule deactivatePriceRule(User actor, int ruleID) {
        PriceRuleEntity entity = findEntity(ruleID);
        requireCourtOwner(actor, entity.getCourtID());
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
    public List<PriceRule> getPriceRulesForCourt(User actor, int courtID) {
        if (courtID <= 0) throw new IllegalArgumentException("courtID must be positive");
        requireCourtOwner(actor, courtID);
        return priceRuleRepository.findByCourtIDOrderByPricePerHourAsc(courtID)
                .stream().map(priceRuleMapper::toDomain).toList();
    }

    private PriceRuleEntity findEntity(int ruleID) {
        if (ruleID <= 0) throw new IllegalArgumentException("ruleID must be positive");
        return priceRuleRepository.findById(ruleID)
                .orElseThrow(() -> new IllegalArgumentException("Price rule not found: " + ruleID));
    }

    private void requireCourtOwner(User actor, int courtID) {
        if (courtID <= 0) throw new IllegalArgumentException("courtID must be positive");
        Court court = courtService.getCourtDetails(courtID)
                .orElseThrow(() -> new IllegalArgumentException("Court not found: " + courtID));
        if (actor == null || !court.getFacility().isOwnedBy(actor.userID()) && !actor.hasRole(User.ADMIN)) {
            throw new SecurityException("Only the court owner or an admin can manage price rules");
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
