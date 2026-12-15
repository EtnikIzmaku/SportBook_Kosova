package com.sportbook.data.facility.repository;

import com.sportbook.data.facility.entity.CourtEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface CourtRepository extends Repository<CourtEntity, Integer> {

    Optional<CourtEntity> findById(int courtID);

    @Query("""
            select c from CourtEntity c
            join fetch c.facility f
            join fetch c.sport s
            where s.sportID = :sportID
            and f.city = :city
            and c.status = 'AVAILABLE'
            and f.status = 'APPROVED'
            """)
    List<CourtEntity> findBookable(int sportID, String city);

    @Query("""
            select c from CourtEntity c
            join fetch c.facility f
            join fetch c.sport s
            where f.facilityID = :facilityID
            order by c.courtID
            """)
    List<CourtEntity> findByFacilityID(int facilityID);

    CourtEntity save(CourtEntity entity);
}
