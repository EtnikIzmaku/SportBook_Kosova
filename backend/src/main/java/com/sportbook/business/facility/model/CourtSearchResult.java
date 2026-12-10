package com.sportbook.business.facility.model;

import java.math.BigDecimal;

public record CourtSearchResult(Court court, double distanceKm, BigDecimal currentPrice) {
}
