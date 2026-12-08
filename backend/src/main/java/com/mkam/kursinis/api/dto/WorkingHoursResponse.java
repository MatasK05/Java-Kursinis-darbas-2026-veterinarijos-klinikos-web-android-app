package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.WorkingHours;
import java.time.LocalTime;

public record WorkingHoursResponse(Long id, String dayOfWeek, String dayName, LocalTime startTime, LocalTime endTime,
                                   LocalTime breakStart, LocalTime breakEnd, int maxPets) {
    public static WorkingHoursResponse from(WorkingHours hours) {
        return new WorkingHoursResponse(hours.getId(), hours.getDayOfWeek().name(), hours.getDayName(),
                hours.getStartTime(), hours.getEndTime(), hours.getBreakStart(), hours.getBreakEnd(), hours.getMaxPets());
    }
}
