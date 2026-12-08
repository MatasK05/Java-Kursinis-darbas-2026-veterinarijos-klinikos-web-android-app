package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.TimeOff;
import java.time.LocalDateTime;

public record TimeOffResponse(Long id, LocalDateTime startTime, LocalDateTime endTime, String type, String typeLabel,
                              String reason) {
    public static TimeOffResponse from(TimeOff timeOff) {
        return new TimeOffResponse(timeOff.getId(), timeOff.getStartTime(), timeOff.getEndTime(),
                timeOff.getType().name(), timeOff.getType().toString(), timeOff.getReason());
    }
}
