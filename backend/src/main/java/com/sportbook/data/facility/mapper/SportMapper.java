package com.sportbook.data.facility.mapper;

import com.sportbook.business.facility.model.Sport;
import com.sportbook.data.facility.entity.SportEntity;
import org.springframework.stereotype.Component;

@Component
public class SportMapper {

    public Sport toModel(SportEntity entity) {
        return new Sport(entity.getSportID(), entity.getName(), entity.getDescription());
    }
}
