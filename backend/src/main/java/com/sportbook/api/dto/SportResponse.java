package com.sportbook.api.dto;

import com.sportbook.domain.Sport;

public record SportResponse(int sportID, String name, String description) {

    public static SportResponse from(Sport s) {
        return new SportResponse(s.getSportID(), s.getName(), s.getDescription());
    }
}
