package com.sportbook.domain;

import java.math.BigDecimal;

public record CourtSearchResult(Court court, double distanceKm, BigDecimal currentPrice) {
}
