package com.sportbook.data.payment.mapper;

import com.sportbook.business.payment.model.PriceRule;
import com.sportbook.data.payment.entity.PriceRuleEntity;
import org.springframework.stereotype.Component;

@Component
public class PriceRuleMapper {

    public PriceRule toDomain(PriceRuleEntity entity) {
        PriceRule priceRule = new PriceRule();
        priceRule.setPRuleID(entity.getPRuleID());
        priceRule.setCourtID(entity.getCourtID());
        priceRule.setName(entity.getName());
        priceRule.setDayOfWeek(entity.getDayOfWeek());
        priceRule.setStartTime(entity.getStartTime());
        priceRule.setEndTime(entity.getEndTime());
        priceRule.setPricePerHour(entity.getPricePerHour());
        priceRule.setCurrency(entity.getCurrency());
        priceRule.setValidFrom(entity.getValidFrom());
        priceRule.setValidTo(entity.getValidTo());
        priceRule.setActive(entity.isActive());
        return priceRule;
    }

    public PriceRuleEntity toEntity(PriceRule priceRule) {
        PriceRuleEntity entity = new PriceRuleEntity();
        entity.setPRuleID(priceRule.getPRuleID());
        entity.setCourtID(priceRule.getCourtID());
        entity.setName(priceRule.getName());
        entity.setDayOfWeek(priceRule.getDayOfWeek());
        entity.setStartTime(priceRule.getStartTime());
        entity.setEndTime(priceRule.getEndTime());
        entity.setPricePerHour(priceRule.getPricePerHour());
        entity.setCurrency(priceRule.getCurrency());
        entity.setValidFrom(priceRule.getValidFrom());
        entity.setValidTo(priceRule.getValidTo());
        entity.setActive(priceRule.isActive());
        return entity;
    }
}
