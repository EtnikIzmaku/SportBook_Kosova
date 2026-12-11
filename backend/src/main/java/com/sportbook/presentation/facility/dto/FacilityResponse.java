package com.sportbook.presentation.facility.dto;

import com.sportbook.business.facility.model.Facility;
import java.math.BigDecimal;

public record FacilityResponse(
        int facilityID,
        String name,
        String description,
        String address,
        String city,
        String status,
        BigDecimal avgRating) {

    public static FacilityResponse from(Facility f) {
        return new FacilityResponse(f.getFacilityID(), f.getName(), f.getDescription(), f.getAddress(),
                f.getCity(), f.getStatus().name(), f.getAvgRating());
    }
}
