package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.TimeOffType;
import java.time.LocalDateTime;

public record TimeOffRequest(LocalDateTime startTime, LocalDateTime endTime, TimeOffType type, String reason) {
}
