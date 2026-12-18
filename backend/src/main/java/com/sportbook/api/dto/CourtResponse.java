package com.sportbook.api.dto;

import com.sportbook.domain.Court;

public record CourtResponse(
        int courtID,
        int facilityID,
        String facilityName,
        String sportName,
        String name,
        int capacity,
        String surfaceType,
        boolean isIndoor,
        String status) {

    public static CourtResponse from(Court c) {
        return new CourtResponse(c.getCourtID(), c.getFacility().getFacilityID(), c.getFacility().getName(),
                c.getSport().getName(), c.getName(), c.getCapacity(), c.getSurfaceType(), c.isIndoor(),
                c.getStatus().name());
    }
}
