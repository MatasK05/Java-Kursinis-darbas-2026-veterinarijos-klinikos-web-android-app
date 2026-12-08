package com.mkam.kursinis.api.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record WorkingHoursRequest(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime,
                                  LocalTime breakStart, LocalTime breakEnd, int maxPets) {
}
