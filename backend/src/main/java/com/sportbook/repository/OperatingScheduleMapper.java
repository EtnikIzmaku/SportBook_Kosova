package com.sportbook.repository;

import com.sportbook.domain.OperatingSchedule;
import com.sportbook.domain.ScheduleType;
import com.sportbook.repository.OperatingScheduleEntity;
import java.time.DayOfWeek;
import org.springframework.stereotype.Component;

@Component
public class OperatingScheduleMapper {

    private final CourtMapper courtMapper;

    public OperatingScheduleMapper(CourtMapper courtMapper) {
        this.courtMapper = courtMapper;
    }

    public OperatingSchedule toModel(OperatingScheduleEntity entity) {
        return new OperatingSchedule(
                entity.getScheduleID(),
                entity.getDayOfWeek() == null ? null : DayOfWeek.valueOf(entity.getDayOfWeek()),
                entity.getStartTime(),
                entity.getEndTime(),
                ScheduleType.valueOf(entity.getScheduleType()),
                entity.getValidFrom(),
                entity.getValidTo(),
                entity.getClosureReason(),
                courtMapper.toModel(entity.getCourt()));
    }

    public OperatingScheduleEntity toEntity(OperatingSchedule schedule) {
        OperatingScheduleEntity entity = new OperatingScheduleEntity();
        entity.setScheduleID(schedule.getScheduleID());
        entity.setDayOfWeek(schedule.getDayOfWeek() == null ? null : schedule.getDayOfWeek().name());
        entity.setStartTime(schedule.getStartTime());
        entity.setEndTime(schedule.getEndTime());
        entity.setScheduleType(schedule.getScheduleType().name());
        entity.setValidFrom(schedule.getValidFrom());
        entity.setValidTo(schedule.getValidTo());
        entity.setClosureReason(schedule.getClosureReason());
        entity.setCourt(courtMapper.toEntity(schedule.getCourt()));
        return entity;
    }
}
