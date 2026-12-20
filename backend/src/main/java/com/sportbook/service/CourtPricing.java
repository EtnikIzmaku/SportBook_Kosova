package com.sportbook.service;

import java.math.BigDecimal;

/** Price lookup contract offered by Payment to other business modules. */
public interface CourtPricing {

    BigDecimal getCurrentPrice(int courtID);

    BigDecimal getStartingPrice(int courtID);
}
