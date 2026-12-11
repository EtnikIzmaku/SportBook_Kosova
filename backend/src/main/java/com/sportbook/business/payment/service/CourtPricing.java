package com.sportbook.business.payment.service;

import java.math.BigDecimal;

/** Price lookup contract offered by Payment to other business modules. */
public interface CourtPricing {

    BigDecimal getCurrentPrice(int courtID);
}
