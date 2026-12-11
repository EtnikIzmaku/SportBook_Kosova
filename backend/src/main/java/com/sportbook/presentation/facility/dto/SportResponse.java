package com.sportbook.presentation.facility.dto;

import com.sportbook.business.facility.model.Sport;

public record SportResponse(int sportID, String name, String description) {

    public static SportResponse from(Sport s) {
        return new SportResponse(s.getSportID(), s.getName(), s.getDescription());
    }
}
