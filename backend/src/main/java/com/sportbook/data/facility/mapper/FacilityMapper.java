package com.sportbook.data.facility.mapper;

import com.sportbook.business.facility.model.Facility;
import com.sportbook.business.facility.model.FacilityStatus;
import com.sportbook.business.facility.model.GeoLocation;
import com.sportbook.data.facility.entity.FacilityEntity;
import org.springframework.stereotype.Component;

@Component
public class FacilityMapper {

    public Facility toModel(FacilityEntity entity) {
        return new Facility(
                entity.getFacilityID(),
                entity.getOwnerID(),
                entity.getName(),
                entity.getDescription(),
                entity.getAddress(),
                entity.getCity(),
                new GeoLocation(entity.getLatitude(), entity.getLongitude()),
                FacilityStatus.valueOf(entity.getStatus()),
                entity.getAvgRating());
    }

    public FacilityEntity toEntity(Facility facility) {
        FacilityEntity entity = new FacilityEntity();
        entity.setFacilityID(facility.getFacilityID());
        entity.setOwnerID(facility.getOwnerID());
        entity.setName(facility.getName());
        entity.setDescription(facility.getDescription());
        entity.setAddress(facility.getAddress());
        entity.setCity(facility.getCity());
        entity.setLatitude(facility.getLocation().latitude());
        entity.setLongitude(facility.getLocation().longitude());
        entity.setStatus(facility.getStatus().name());
        entity.setAvgRating(facility.getAvgRating());
        return entity;
    }
}
