package com.sportbook.data.facility.repository;

import com.sportbook.data.facility.entity.SportEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface SportRepository extends Repository<SportEntity, Integer> {

    Optional<SportEntity> findById(int sportID);

    List<SportEntity> findAll();
}
