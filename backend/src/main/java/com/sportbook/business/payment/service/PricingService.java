package com.sportbook.business.payment.service;

import com.sportbook.business.payment.model.PriceRule;
import com.sportbook.common.security.User;
import java.util.List;

public interface PricingService extends CourtPricing {

    PriceRule createPriceRule(User actor, PriceRule rule);

    PriceRule updatePriceRule(User actor, int ruleID, PriceRule changes);

    PriceRule activatePriceRule(User actor, int ruleID);

    PriceRule deactivatePriceRule(User actor, int ruleID);

    PriceRule getPriceRule(int ruleID);

    List<PriceRule> getPriceRulesForCourt(int courtID);
}
