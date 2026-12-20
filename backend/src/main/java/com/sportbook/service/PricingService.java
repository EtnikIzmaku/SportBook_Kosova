package com.sportbook.service;

import com.sportbook.domain.PriceRule;
import com.sportbook.common.security.User;
import java.util.List;

public interface PricingService {

    PriceRule createPriceRule(User actor, PriceRule rule);

    List<PriceRule> createWeeklyPriceRules(User actor, PriceRule rule);

    PriceRule updatePriceRule(User actor, int ruleID, PriceRule changes);

    PriceRule activatePriceRule(User actor, int ruleID);

    PriceRule deactivatePriceRule(User actor, int ruleID);

    PriceRule getPriceRule(int ruleID);

    List<PriceRule> getPriceRulesForCourt(User actor, int courtID);
}
