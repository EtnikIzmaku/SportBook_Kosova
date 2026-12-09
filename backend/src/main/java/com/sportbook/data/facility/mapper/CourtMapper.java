package com.sportbook.data.facility.mapper;

import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.model.CourtStatus;
import com.sportbook.business.facility.model.Sport;
import com.sportbook.data.facility.entity.CourtEntity;
import com.sportbook.data.facility.entity.SportEntity;
import org.springframework.stereotype.Component;

@Component
public class CourtMapper {

    private final FacilityMapper facilityMapper;
    private final SportMapper sportMapper;

    public CourtMapper(FacilityMapper facilityMapper, SportMapper sportMapper) {
        this.facilityMapper = facilityMapper;
        this.sportMapper = sportMapper;
    }

    public Court toModel(CourtEntity entity) {
        return new Court(
                entity.getCourtID(),
                entity.getName(),
                entity.getCapacity(),
                entity.getSurfaceType(),
                entity.isIndoor(),
                CourtStatus.valueOf(entity.getStatus()),
                facilityMapper.toModel(entity.getFacility()),
                sportMapper.toModel(entity.getSport()));
    }

    public CourtEntity toEntity(Court court) {
        CourtEntity entity = new CourtEntity();
        entity.setCourtID(court.getCourtID());
        entity.setName(court.getName());
        entity.setCapacity(court.getCapacity());
        entity.setSurfaceType(court.getSurfaceType());
        entity.setIndoor(court.isIndoor());
        entity.setStatus(court.getStatus().name());
        entity.setFacility(facilityMapper.toEntity(court.getFacility()));
        entity.setSport(toSportEntity(court.getSport()));
        return entity;
    }

    private SportEntity toSportEntity(Sport sport) {
        SportEntity entity = new SportEntity();
        entity.setSportID(sport.getSportID());
        entity.setName(sport.getName());
        entity.setDescription(sport.getDescription());
        return entity;
    }
}
