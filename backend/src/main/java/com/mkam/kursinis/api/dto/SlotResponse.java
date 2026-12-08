package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.service.AvailabilityService.TimeSlot;
import java.time.LocalDateTime;

public record SlotResponse(LocalDateTime start, LocalDateTime end, Long employeeId, String employeeName, int freePlaces) {
    public static SlotResponse from(TimeSlot slot) {
        return new SlotResponse(slot.start(), slot.end(), slot.employeeId(), slot.employeeName(), slot.freePlaces());
    }
}
