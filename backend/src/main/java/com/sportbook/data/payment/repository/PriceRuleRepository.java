package com.sportbook.data.payment.repository;

import com.sportbook.data.payment.entity.PriceRuleEntity;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PriceRuleRepository extends JpaRepository<PriceRuleEntity, Integer> {

    List<PriceRuleEntity> findByCourtIDAndIsActiveTrueOrderByPricePerHourAsc(int courtID);

    List<PriceRuleEntity> findByCourtIDOrderByPricePerHourAsc(int courtID);

    @Query("""
            SELECT rule
            FROM PriceRuleEntity rule
            WHERE rule.courtID = :courtID
              AND rule.dayOfWeek = :dayOfWeek
              AND rule.isActive = true
              AND rule.validFrom <= :date
              AND rule.validTo >= :date
              AND rule.startTime <= :requestedStart
              AND rule.endTime >= :requestedEnd
            """)
    List<PriceRuleEntity> findApplicableRules(
            @Param("courtID") int courtID,
            @Param("dayOfWeek") DayOfWeek dayOfWeek,
            @Param("date") LocalDate date,
            @Param("requestedStart") LocalTime requestedStart,
            @Param("requestedEnd") LocalTime requestedEnd);

    @Query("""
            SELECT CASE WHEN COUNT(rule) > 0 THEN true ELSE false END
            FROM PriceRuleEntity rule
            WHERE rule.courtID = :courtID
              AND rule.dayOfWeek = :dayOfWeek
              AND rule.isActive = true
              AND rule.validFrom <= :validTo
              AND rule.validTo >= :validFrom
              AND rule.startTime < :endTime
              AND rule.endTime > :startTime
              AND (:excludedRuleID IS NULL OR rule.pRuleID <> :excludedRuleID)
            """)
    boolean existsActiveOverlap(
            @Param("courtID") int courtID,
            @Param("dayOfWeek") DayOfWeek dayOfWeek,
            @Param("validFrom") LocalDate validFrom,
            @Param("validTo") LocalDate validTo,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludedRuleID") Integer excludedRuleID);
}
