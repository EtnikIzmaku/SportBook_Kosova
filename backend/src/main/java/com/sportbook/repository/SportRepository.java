package com.sportbook.repository;

import com.sportbook.repository.SportEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface SportRepository extends Repository<SportEntity, Integer> {

    Optional<SportEntity> findById(int sportID);

    List<SportEntity> findAll();
}
