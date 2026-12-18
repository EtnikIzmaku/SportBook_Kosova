package com.sportbook.api.dto;

import com.sportbook.domain.CourtSearchResult;
import java.math.BigDecimal;

public record CourtSearchResponse(
        int courtID,
        String courtName,
        String facilityName,
        String address,
        double distanceKm,
        BigDecimal currentPrice,
        BigDecimal avgRating) {

    public static CourtSearchResponse from(CourtSearchResult r) {
        return new CourtSearchResponse(r.court().getCourtID(), r.court().getName(),
                r.court().getFacility().getName(), r.court().getFacility().getAddress(), r.distanceKm(),
                r.currentPrice(), r.court().getFacility().getAvgRating());
    }
}
