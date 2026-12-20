package com.sportbook.api.controller;

import com.sportbook.domain.PriceRule;
import com.sportbook.service.CourtPricing;
import com.sportbook.service.PricingService;
import com.sportbook.common.security.CurrentUser;
import com.sportbook.api.dto.PriceRuleRequest;
import com.sportbook.api.dto.PriceRuleResponse;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
@Validated
public class PricingController {

    private final PricingService pricingService;
    private final CourtPricing courtPricing;
    private final CurrentUser currentUser;

    public PricingController(PricingService pricingService, CourtPricing courtPricing, CurrentUser currentUser) {
        this.pricingService = pricingService;
        this.courtPricing = courtPricing;
        this.currentUser = currentUser;
    }

    @PostMapping("/price-rules")
    @ResponseStatus(HttpStatus.CREATED)
    public PriceRuleResponse create(@Valid @RequestBody PriceRuleRequest request) {
        return PriceRuleResponse.from(pricingService.createPriceRule(currentUser.getCurrentUser(), request.toModel()));
    }

    @PostMapping("/price-rules/weekly")
    @ResponseStatus(HttpStatus.CREATED)
    public List<PriceRuleResponse> createWeekly(@Valid @RequestBody PriceRuleRequest request) {
        return pricingService.createWeeklyPriceRules(currentUser.getCurrentUser(), request.toModel())
                .stream().map(PriceRuleResponse::from).toList();
    }

    @PutMapping("/price-rules/{ruleID}")
    public PriceRuleResponse update(@PathVariable int ruleID, @Valid @RequestBody PriceRuleRequest request) {
        PriceRule changes = request.toModel();
        return PriceRuleResponse.from(pricingService.updatePriceRule(currentUser.getCurrentUser(), ruleID, changes));
    }

    @PutMapping("/price-rules/{ruleID}/activate")
    public PriceRuleResponse activate(@PathVariable int ruleID) {
        return PriceRuleResponse.from(pricingService.activatePriceRule(currentUser.getCurrentUser(), ruleID));
    }

    @PutMapping("/price-rules/{ruleID}/deactivate")
    public PriceRuleResponse deactivate(@PathVariable int ruleID) {
        return PriceRuleResponse.from(pricingService.deactivatePriceRule(currentUser.getCurrentUser(), ruleID));
    }

    @GetMapping("/price-rules/{ruleID}")
    public PriceRuleResponse get(@PathVariable int ruleID) {
        return PriceRuleResponse.from(pricingService.getPriceRule(ruleID));
    }

    @GetMapping("/price-rules")
    public List<PriceRuleResponse> getForCourt(@RequestParam int courtID) {
        return pricingService.getPriceRulesForCourt(currentUser.getCurrentUser(), courtID)
                .stream().map(PriceRuleResponse::from).toList();
    }

    @GetMapping("/courts/{courtID}/current-price")
    public BigDecimal getCurrentPrice(@PathVariable int courtID) {
        return courtPricing.getCurrentPrice(courtID);
    }
}
