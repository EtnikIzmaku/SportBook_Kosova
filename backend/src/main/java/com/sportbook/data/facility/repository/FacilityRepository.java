package com.sportbook.data.facility.repository;

import com.sportbook.data.facility.entity.FacilityEntity;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface FacilityRepository extends Repository<FacilityEntity, Integer> {

    Optional<FacilityEntity> findById(int facilityID);

    FacilityEntity save(FacilityEntity entity);
}
