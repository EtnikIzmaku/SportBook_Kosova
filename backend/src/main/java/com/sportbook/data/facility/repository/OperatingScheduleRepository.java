package com.sportbook.data.facility.repository;

import com.sportbook.data.facility.entity.OperatingScheduleEntity;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface OperatingScheduleRepository extends Repository<OperatingScheduleEntity, Integer> {

    @Query("select s from OperatingScheduleEntity s where s.court.courtID = :courtID")
    List<OperatingScheduleEntity> findByCourtID(int courtID);

    OperatingScheduleEntity save(OperatingScheduleEntity entity);

    void deleteById(int scheduleID);
}
