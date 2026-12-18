package com.sportbook.repository;

import com.sportbook.domain.Sport;
import com.sportbook.repository.SportEntity;
import org.springframework.stereotype.Component;

@Component
public class SportMapper {

    public Sport toModel(SportEntity entity) {
        return new Sport(entity.getSportID(), entity.getName(), entity.getDescription());
    }
}
